package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameCatalog
import com.example.game.GameMode
import com.example.game.PlayerProfile
import com.example.game.SpriteRepository
import com.example.ui.components.GradientActionButton
import com.example.ui.components.SpriteImage
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.FortressBgDark
import com.example.ui.theme.FortressBorderSteel
import com.example.ui.theme.FortressDeepNavy
import com.example.ui.theme.FortressPanelBg
import com.example.ui.theme.FortressPanelElevated
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate

@Composable
fun DeckPickerScreen(
    mode: GameMode,
    profile: PlayerProfile,
    selectedDeck: List<String>,
    sprites: SpriteRepository,
    onToggleCard: (String) -> Unit,
    onFillRecommended: () -> Unit,
    onStartBattle: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(FortressDeepNavy, FortressBgDark))
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("deck_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại", tint = Color.White)
                }
                Column {
                    Text(
                        text = "CHỌN ĐỘI HÌNH RA TRẬN",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Chế độ: ${mode.label} • Đã chọn ${selectedDeck.size}/${GameCatalog.MAX_DECK_SLOTS} thẻ",
                        color = GoldBright,
                        fontSize = 11.sp
                    )
                }
            }
            OutlinedButton(
                onClick = onFillRecommended,
                border = BorderStroke(1.dp, DiamondCyan),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("Gợi ý", color = DiamondCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(10.dp))

        // Active Deck Strip
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = FortressPanelBg,
            border = BorderStroke(1.dp, GoldAmber.copy(alpha = 0.55f))
        ) {
            LazyRow(
                modifier = Modifier.padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(selectedDeck, key = { it }) { id ->
                    val def = GameCatalog.DEFENDER_BY_ID[id] ?: return@items
                    Column(
                        modifier = Modifier
                            .width(62.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(FortressPanelElevated)
                            .border(1.5.dp, if (def.isHero) def.heroRarity.color else EmeraldBright, RoundedCornerShape(10.dp))
                            .clickable { onToggleCard(id) }
                            .padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        SpriteImage(sprites, def.cardSprite, def.name, Modifier.size(40.dp))
                        Text(
                            text = "${def.costGold}",
                            color = GoldBright,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Catalog Grid (Plants + Heroes)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 104.dp),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            items(GameCatalog.DEFENDERS, key = { it.id }) { def ->
                val isSelected = selectedDeck.contains(def.id)
                val isLocked = def.isHero && !profile.unlockedHeroes.contains(def.id)
                val borderColor = when {
                    isSelected -> EmeraldBright
                    isLocked -> FortressBorderSteel.copy(alpha = 0.45f)
                    def.isHero -> def.heroRarity.color
                    else -> FortressBorderSteel
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(FortressPanelBg.copy(alpha = if (isLocked) 0.5f else 0.95f))
                        .border(if (isSelected) 2.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
                        .clickable { onToggleCard(def.id) }
                        .padding(8.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        SpriteImage(sprites, def.cardSprite, def.name, Modifier.size(50.dp))
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = def.shortName,
                            color = if (isLocked) MutedSlate else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${def.costGold} Xu",
                            color = GoldBright,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (def.isHero) def.heroRarity.label else "CÂY",
                            color = if (def.isHero) def.heroRarity.color else EmeraldBright,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(EmeraldBright),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Check, null, tint = FortressDeepNavy, modifier = Modifier.size(14.dp))
                        }
                    } else if (isLocked) {
                        Icon(
                            Icons.Filled.Lock,
                            contentDescription = "Chưa mở khóa",
                            tint = MutedSlate,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(16.dp)
                        )
                    }
                }
            }
        }

        GradientActionButton(
            text = "BẮT ĐẦU TRẬN ĐẤU (${selectedDeck.size} THẺ)",
            onClick = onStartBattle,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("start_battle_button")
        )
    }
}
