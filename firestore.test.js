const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const ADMIN_UID = "admin_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, now) {
  return {
    userId: uid,
    displayName: "LeoGamer",
    avatarId: "hero_blue",
    equippedFrame: "frame_default",
    equippedPet: "pet_none",
    xp: 720,
    weeklyXp: 350,
    coins: 1200,
    gems: 50,
    streakDays: 3,
    lastStudyDate: "2026-12-28",
    lastDailyClaimDate: "",
    soundEnabled: true,
    musicEnabled: true,
    favoriteSubjects: ["programacion", "matematicas"],
    completedLessonIds: ["math_1"],
    ownedItemIds: ["hero_blue", "frame_default"],
    unlockedAchievements: ["first_login"],
    claimedMissionIds: [],
    mathLessonsCompleted: 1,
    pythonLessonsCompleted: 0,
    examsCompleted: 0,
    codeChallengesCompleted: 0,
    role: "student",
    createdAt: now,
    updatedAt: now,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated user cannot read or write student profiles or leaderboard", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, now)));
  await assertFails(unauthDb.collection("leaderboard").where("isPublic", "==", true).get());
  await assertFails(unauthDb.collection("studyRooms").where("active", "==", true).get());
});

test("Student can create and update own profile, cannot escalate role or access other student", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, now)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 850,
      coins: 1350,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject role escalation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject cross-user read and write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ coins: 999999 }));

  // Reject @DocumentId 'id' leakage
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({ ...validProfile(BOB_UID, now), id: BOB_UID })
  );
});

test("Public leaderboard enforces isPublic filter and ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      avatarId: "hero_blue",
      xp: 1500,
      weeklyXp: 400,
      level: 5,
      streakDays: 4,
      isPublic: true,
      updatedAt: now,
    })
  );

  // Filtered query succeeds, unfiltered fails
  await assertSucceeds(bobDb.collection("leaderboard").where("isPublic", "==", true).get());
  await assertFails(bobDb.collection("leaderboard").get());
  // Bob cannot overwrite Alice's leaderboard entry
  await assertFails(bobDb.collection("leaderboard").doc(ALICE_UID).update({ xp: 10 }));
});

test("Subcollections examResults and certificates are owner-scoped", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("examResults").doc("res_1").set({
      subjectId: "matematicas",
      title: "Examen Rápido de Matemáticas",
      score: 4,
      totalQuestions: 5,
      xpEarned: 180,
      coinsEarned: 120,
      durationSeconds: 45,
      createdAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("certificates").doc("cert_math").set({
      certificateCode: "VX-MATH-1001",
      studentName: "Alice",
      subjectId: "matematicas",
      subjectName: "Matemáticas",
      levelReached: 5,
      completedDate: "2026-12-28",
      createdAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("examResults").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("examResults").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("certificates").get());
});

test("Only admins can manage customLessons and read moderation reports", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "luisalbertoarenalesmuj5@gmail.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 2000);

  const lesson = {
    subjectId: "programacion",
    title: "Funciones en Python",
    summary: "Aprende a crear funciones reutilizables.",
    content: "En Python, usamos def para declarar funciones con parámetros y retorno.",
    difficulty: "Intermedio",
    xpReward: 150,
    coinsReward: 100,
    active: true,
    createdBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
  };

  await assertFails(aliceDb.collection("customLessons").doc("les_1").set({ ...lesson, createdBy: ALICE_UID }));
  await assertSucceeds(adminDb.collection("customLessons").doc("les_1").set(lesson));
  await assertSucceeds(aliceDb.collection("customLessons").where("active", "==", true).get());

  // Unverified spoofed admin email must fail
  const spoofDb = testEnv.authenticatedContext("spoof_1", {
    email: "luisalbertoarenalesmuj5@gmail.com",
    email_verified: false,
  }).firestore();
  await assertFails(spoofDb.collection("customLessons").doc("les_2").set({ ...lesson, createdBy: "spoof_1" }));

  // Moderation reports: student can create, only admin can read
  await assertSucceeds(
    aliceDb.collection("reports").doc("rep_1").set({
      reporterUid: ALICE_UID,
      targetType: "studyRoom",
      targetId: "room_1",
      reason: "Contenido inapropiado",
      status: "open",
      createdAt: now,
    })
  );
  await assertFails(aliceDb.collection("reports").get());
  await assertSucceeds(adminDb.collection("reports").get());
});
