package com.example.core

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

private const val HEARTS_PREFS_NAME = "vexora_hearts_prefs"
private const val KEY_HEARTS_PREFIX = "hearts_"
private const val KEY_LOCKOUT_PREFIX = "lockout_until_"

data class HeartsState(
    val hearts: Int = VexoraHeartsManager.MAX_HEARTS,
    val lockoutUntilMs: Long = 0L,
    val remainingMs: Long = 0L,
) {
    val isLockedOut: Boolean get() = hearts <= 0 && remainingMs > 0L

    val rechargeProgress: Float
        get() = if (!isLockedOut) 1f
        else (1f - remainingMs.toFloat() / VexoraHeartsManager.LOCKOUT_DURATION_MS.toFloat()).coerceIn(0f, 1f)

    fun formattedCountdown(): String {
        val totalSeconds = (remainingMs.coerceAtLeast(0L) + 999L) / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }
}

/**
 * Persistent 5-heart energy system with a 5-hour recharge cooldown.
 * When all 5 hearts are lost, gameplay in lessons and exams pauses until the
 * 5-hour timer finishes, at which point all 5 hearts are restored automatically.
 */
object VexoraHeartsManager {
    const val MAX_HEARTS = 5
    const val LOCKOUT_DURATION_MS = 5L * 60L * 60L * 1000L // 5 hours

    private var activeUserId: String = "default"
    private var loadedForUserId: String? = null

    private val _state = MutableStateFlow(HeartsState())
    val state: StateFlow<HeartsState> = _state.asStateFlow()

    @Synchronized
    fun ensureLoaded(context: Context, userId: String) {
        val safeId = userId.ifBlank { "default" }
        if (loadedForUserId == safeId) {
            refreshInternal(context.applicationContext)
            return
        }
        activeUserId = safeId
        loadedForUserId = safeId
        refreshInternal(context.applicationContext)
    }

    @Synchronized
    fun refresh(context: Context): HeartsState {
        refreshInternal(context.applicationContext)
        return _state.value
    }

    @Synchronized
    fun loseHeart(context: Context): HeartsState {
        val appContext = context.applicationContext
        refreshInternal(appContext)
        val current = _state.value
        if (current.isLockedOut) return current

        val prefs = appContext.getSharedPreferences(HEARTS_PREFS_NAME, Context.MODE_PRIVATE)
        val nextHearts = (current.hearts - 1).coerceIn(0, MAX_HEARTS)
        val now = System.currentTimeMillis()
        val nextLockout = if (nextHearts <= 0) now + LOCKOUT_DURATION_MS else 0L
        prefs.edit()
            .putInt(KEY_HEARTS_PREFIX + activeUserId, nextHearts)
            .putLong(KEY_LOCKOUT_PREFIX + activeUserId, nextLockout)
            .apply()

        val updated = HeartsState(
            hearts = nextHearts,
            lockoutUntilMs = nextLockout,
            remainingMs = if (nextLockout > now) nextLockout - now else 0L,
        )
        _state.value = updated
        return updated
    }

    private fun refreshInternal(appContext: Context) {
        val prefs = appContext.getSharedPreferences(HEARTS_PREFS_NAME, Context.MODE_PRIVATE)
        val storedHearts = prefs.getInt(KEY_HEARTS_PREFIX + activeUserId, MAX_HEARTS).coerceIn(0, MAX_HEARTS)
        val storedLockout = prefs.getLong(KEY_LOCKOUT_PREFIX + activeUserId, 0L)
        val now = System.currentTimeMillis()

        val resolved = when {
            storedHearts <= 0 && storedLockout > now -> {
                HeartsState(
                    hearts = 0,
                    lockoutUntilMs = storedLockout,
                    remainingMs = storedLockout - now,
                )
            }
            storedHearts <= 0 -> {
                // 5-hour recharge finished (or invalid/expired lockout) -> restore all 5 hearts
                prefs.edit()
                    .putInt(KEY_HEARTS_PREFIX + activeUserId, MAX_HEARTS)
                    .putLong(KEY_LOCKOUT_PREFIX + activeUserId, 0L)
                    .apply()
                HeartsState(hearts = MAX_HEARTS, lockoutUntilMs = 0L, remainingMs = 0L)
            }
            else -> {
                if (storedLockout != 0L) {
                    prefs.edit().putLong(KEY_LOCKOUT_PREFIX + activeUserId, 0L).apply()
                }
                HeartsState(hearts = storedHearts, lockoutUntilMs = 0L, remainingMs = 0L)
            }
        }
        _state.value = resolved
    }
}

/**
 * Observes the persistent 5-heart state and automatically updates the
 * 5-hour countdown timer every second while locked out.
 */
@Composable
fun rememberVexoraHearts(userId: String = ""): HeartsState {
    val context = LocalContext.current
    LaunchedEffect(context, userId) {
        if (userId.isNotBlank()) {
            VexoraHeartsManager.ensureLoaded(context, userId)
        } else {
            VexoraHeartsManager.refresh(context)
        }
    }
    val state by VexoraHeartsManager.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.lockoutUntilMs, state.hearts) {
        if (state.hearts <= 0 && state.lockoutUntilMs > 0L) {
            while (true) {
                val updated = VexoraHeartsManager.refresh(context)
                if (!updated.isLockedOut) break
                delay(1000L)
            }
        }
    }
    return state
}
