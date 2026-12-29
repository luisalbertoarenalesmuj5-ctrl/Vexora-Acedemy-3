package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AcademyContent
import com.example.model.ShopCategory
import com.example.model.ShopItem
import com.example.model.StudentProfile
import com.example.ui.components.AvatarBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.components.StatsTopPills
import com.example.ui.components.XpProgressBar
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraElectricBlue
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraVoid

@Composable
fun ShopScreen(
    profile: StudentProfile,
    onBack: () -> Unit = {},
    onBuyOrEquip: (ShopItem) -> Unit,
) {
    var activeCategory by remember { mutableStateOf<ShopCategory?>(null) }
    val filtered = remember(activeCategory) {
        if (activeCategory == null) AcademyContent.shopItems
        else AcademyContent.shopItems.filter { it.category == activeCategory }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                val ownedTotal = AcademyContent.shopItems.count { it.id in profile.ownedItemIds }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("shop_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver al inicio", tint = VexoraTextPrimary)
                        }
                        Spacer(Modifier.width(4.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Tienda Virtual Vexora", style = MaterialTheme.typography.headlineMedium, color = VexoraTextPrimary)
                            Text("Usa únicamente las monedas y gemas ganadas estudiando y jugando.", style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                        }
                    }
                    StatsTopPills(profile.coins, profile.gems, profile.streakDays, onShopClick = {})
                    GlassCard(glowColor = VexoraCyan) {
                        Row(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            AvatarBadge(profile.avatarId, profile.equippedFrame, profile.equippedPet, size = 58.dp)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Vista previa equipada", style = MaterialTheme.typography.titleSmall, color = VexoraCyan)
                                Text(profile.displayName, style = MaterialTheme.typography.bodyMedium, color = VexoraTextPrimary)
                                Text("Los cambios se aplican al instante en todo el juego.", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                            }
                        }
                    }
                    GlassCard(glowColor = VexoraGold) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Colección desbloqueada", style = MaterialTheme.typography.labelLarge, color = VexoraGold)
                                Text("$ownedTotal / ${AcademyContent.shopItems.size}", style = MaterialTheme.typography.labelLarge, color = VexoraCyan)
                            }
                            XpProgressBar(
                                ownedTotal.toFloat() / AcademyContent.shopItems.size.coerceAtLeast(1).toFloat(),
                                Modifier.fillMaxWidth(),
                                VexoraGold,
                                VexoraCyan,
                            )
                        }
                    }
                }
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        CategoryChip("Todos", activeCategory == null) { activeCategory = null }
                    }
                    items(ShopCategory.entries) { cat ->
                        CategoryChip(cat.label, activeCategory == cat) { activeCategory = cat }
                    }
                }
            }
            items(filtered.chunked(2)) { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { item ->
                        val owned = item.id in profile.ownedItemIds
                        val equipped = profile.avatarId == item.id || profile.equippedFrame == item.id || profile.equippedPet == item.id
                        GlassCard(
                            glowColor = if (equipped) VexoraEmerald else item.primaryColor,
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(item.primaryColor, item.secondaryColor))),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(item.symbol, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                                }
                                Text(item.name, style = MaterialTheme.typography.titleSmall, color = VexoraTextPrimary, textAlign = TextAlign.Center)
                                Text(item.category.label, style = MaterialTheme.typography.labelSmall, color = VexoraCyan)
                                Text(item.description, style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary, textAlign = TextAlign.Center, maxLines = 2)
                                val priceText = when {
                                    equipped -> "Equipado ✓"
                                    owned -> "Equipar"
                                    item.gemPrice > 0 -> "${item.coinPrice}🪙 + ${item.gemPrice}💎"
                                    else -> "${item.coinPrice} monedas"
                                }
                                NeonGameButton(
                                    text = priceText,
                                    enabled = !equipped,
                                    startColor = when {
                                        equipped -> VexoraEmerald
                                        owned -> VexoraElectricBlue
                                        else -> VexoraAmber
                                    },
                                    endColor = when {
                                        equipped -> VexoraCyan
                                        owned -> VexoraPurple
                                        else -> VexoraGold
                                    },
                                    textColor = if (!owned) VexoraVoid else Color.White,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "shop_item_${item.id}",
                                    onClick = { onBuyOrEquip(item) },
                                )
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            item { Spacer(Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun CategoryChip(label: String, active: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (active) VexoraCyan.copy(alpha = 0.25f) else VexoraSurface,
        border = BorderStroke(1.dp, if (active) VexoraCyan else VexoraBorder),
        modifier = Modifier.minimumInteractiveComponentSize().clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) VexoraCyan else VexoraTextSecondary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
        )
    }
}
