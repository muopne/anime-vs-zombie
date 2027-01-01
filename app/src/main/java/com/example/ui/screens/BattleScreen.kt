package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.BattleUiSnapshot
import com.example.game.BoardMetrics
import com.example.game.GameCatalog
import com.example.game.GameEngine
import com.example.game.SpriteRepository
import com.example.game.computeBoardMetrics
import com.example.game.drawBattleArena
import com.example.ui.components.CurrencyPill
import com.example.ui.components.SpriteImage
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EpicPurple
import com.example.ui.theme.FortressBorderSteel
import com.example.ui.theme.FortressDeepNavy
import com.example.ui.theme.FortressPanelBg
import com.example.ui.theme.FortressPanelElevated
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import kotlin.math.ceil
import kotlin.math.roundToInt

@Composable
fun BattleScreen(
    engine: GameEngine,
    sprites: SpriteRepository,
    uiState: BattleUiSnapshot,
    frameTick: Long,
    soundEnabled: Boolean,
    onFrame: (Float) -> Unit,
    onArenaTap: (Float, Float) -> Unit,
    onSelectCard: (String?) -> Unit,
    onToggleShovel: () -> Unit,
    onTogglePause: () -> Unit,
    onToggleSpeed: () -> Unit,
    onTriggerWaveNow: () -> Unit,
    onUpgradeSelected: () -> Unit,
    onSellSelected: () -> Unit,
    onResearchTech: (String) -> Unit,
    onReplay: () -> Unit,
    onReturnLobby: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var showResearch by remember { mutableStateOf(false) }
    var lastMetrics by remember { mutableStateOf(BoardMetrics(0f, 0f, 1f, 1f)) }

    // Frame loop driven by Compose Choreographer clock
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    onFrame(dt)
                }
                lastNanos = now
            }
        }
    }

    BackHandler {
        if (showResearch) showResearch = false
        else onTogglePause()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FortressDeepNavy)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Compact Top Battle HUD
            BattleTopHud(
                uiState = uiState,
                onTriggerWaveNow = {
                    if (soundEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onTriggerWaveNow()
                },
                onOpenResearch = { showResearch = true },
                onToggleSpeed = onToggleSpeed,
                onTogglePause = onTogglePause
            )

            // 2. Main Real-Time Canvas Arena
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("battle_canvas")
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val xCol = lastMetrics.xColFromX(offset.x)
                                val laneF = lastMetrics.laneFloatFromY(offset.y)
                                if (soundEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onArenaTap(xCol, laneF)
                            }
                        }
                ) {
                    // Read frameTick so Compose invalidates draw cleanly at 60 FPS
                    @Suppress("UNUSED_EXPRESSION")
                    frameTick
                    val metrics = computeBoardMetrics(size.width, size.height)
                    lastMetrics = metrics
                    drawBattleArena(engine = engine, sprites = sprites, metrics = metrics)
                }

                // Active Wave / Event Banner
                uiState.activeBannerText?.let { banner ->
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 8.dp),
                        shape = RoundedCornerShape(50),
                        color = FortressDeepNavy.copy(alpha = 0.90f),
                        border = BorderStroke(1.2.dp, GoldAmber)
                    ) {
                        Text(
                            text = banner,
                            color = GoldBright,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                // Floating Inspector Bar for Selected Placed Unit/Plant
                uiState.selectedDefender?.let { placed ->
                    val def = GameCatalog.DEFENDER_BY_ID[placed.defId]
                    if (def != null) {
                        val upCost = (GameCatalog.getUpgradeCost(def, placed.level) *
                            if (uiState.researchedTechs.contains("tech_build")) 0.85f else 1f).roundToInt()
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp, start = 12.dp, end = 12.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = FortressPanelBg,
                            border = BorderStroke(1.5.dp, GoldAmber)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SpriteImage(sprites, def.cardSprite, def.name, Modifier.size(38.dp))
                                Column {
                                    Text(
                                        "${def.shortName} • LV.${placed.level}",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        "HP ${placed.hp.roundToInt()}/${placed.maxHp.roundToInt()}",
                                        color = EmeraldBright,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp
                                    )
                                }
                                if (placed.level < 5) {
                                    Button(
                                        onClick = onUpgradeSelected,
                                        enabled = uiState.gold >= upCost,
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldAmber, contentColor = FortressDeepNavy),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("inspector_upgrade_button")
                                    ) {
                                        Icon(Icons.Filled.ArrowUpward, null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text("$upCost", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                IconButton(
                                    onClick = onSellSelected,
                                    modifier = Modifier.testTag("inspector_sell_button")
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.cd_sell), tint = DangerRed)
                                }
                            }
                        }
                    }
                }
            }

            // 3. Bottom Seed Deck Bar + Shovel
            BattleSeedBar(
                uiState = uiState,
                engine = engine,
                sprites = sprites,
                onSelectCard = onSelectCard,
                onToggleShovel = onToggleShovel
            )
        }

        // Modals
        if (showResearch) {
            ResearchModal(
                uiState = uiState,
                onResearch = onResearchTech,
                onClose = { showResearch = false }
            )
        }
        if (uiState.isPaused && uiState.endResult == null) {
            PauseModal(
                uiState = uiState,
                onResume = onTogglePause,
                onReplay = onReplay,
                onLobby = onReturnLobby
            )
        }
        uiState.endResult?.let { result ->
            EndBattleModal(
                result = result,
                onReplay = onReplay,
                onLobby = onReturnLobby
            )
        }
    }
}

@Composable
private fun BattleTopHud(
    uiState: BattleUiSnapshot,
    onTriggerWaveNow: () -> Unit,
    onOpenResearch: () -> Unit,
    onToggleSpeed: () -> Unit,
    onTogglePause: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = FortressPanelBg,
        border = BorderStroke(1.dp, FortressBorderSteel.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Day, Wave Status & Base HP
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = FortressPanelElevated,
                    border = BorderStroke(1.dp, GoldAmber.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "NGÀY ${uiState.day}",
                        color = GoldBright,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Favorite, null, tint = DangerRed, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(
                        "${uiState.baseHp.roundToInt()}",
                        color = Color.White,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                CurrencyPill(uiState.gold, isDiamond = false)
                CurrencyPill(uiState.diamonds, isDiamond = true)
            }

            // Right: Wave CTA + Research + Speed + Pause
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                if (!uiState.wavePhase) {
                    Button(
                        onClick = onTriggerWaveNow,
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed, contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("call_wave_button")
                    ) {
                        Text(
                            "WAVE (${ceil(uiState.waveTimer).toInt()}s)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                } else {
                    Surface(shape = RoundedCornerShape(8.dp), color = DangerRed.copy(alpha = 0.25f)) {
                        Text(
                            "☠️ ${uiState.zombiesAlive + uiState.waveRemaining}",
                            color = Color(0xFFFCA5A5),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                IconButton(onClick = onOpenResearch, modifier = Modifier.testTag("battle_research_button")) {
                    Icon(Icons.Filled.Science, contentDescription = "Nghiên cứu", tint = EpicPurple)
                }
                IconButton(onClick = onToggleSpeed, modifier = Modifier.testTag("battle_speed_button")) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.FastForward,
                            contentDescription = stringResource(R.string.cd_speed),
                            tint = if (uiState.speed == 2) GoldBright else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            "${uiState.speed}x",
                            color = if (uiState.speed == 2) GoldBright else Color.White,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }
                IconButton(onClick = onTogglePause, modifier = Modifier.testTag("battle_pause_button")) {
                    Icon(
                        if (uiState.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        contentDescription = stringResource(R.string.cd_pause),
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun BattleSeedBar(
    uiState: BattleUiSnapshot,
    engine: GameEngine,
    sprites: SpriteRepository,
    onSelectCard: (String?) -> Unit,
    onToggleShovel: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = FortressPanelBg,
        border = BorderStroke(1.dp, FortressBorderSteel.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(uiState.deckIds, key = { it }) { id ->
                    val def = GameCatalog.DEFENDER_BY_ID[id] ?: return@items
                    val cost = engine.getEffectiveCost(def)
                    val cd = uiState.cardCooldowns[id] ?: 0f
                    val canAfford = uiState.gold >= cost && cd <= 0f
                    val selected = uiState.selectedCardId == id

                    Box(
                        modifier = Modifier
                            .width(66.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    selected -> EmeraldBright.copy(alpha = 0.25f)
                                    canAfford -> FortressPanelElevated
                                    else -> FortressDeepNavy.copy(alpha = 0.75f)
                                }
                            )
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = when {
                                    selected -> EmeraldBright
                                    def.isHero -> def.heroRarity.color.copy(alpha = 0.8f)
                                    else -> FortressBorderSteel
                                },
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable(enabled = cd <= 0f) { onSelectCard(id) }
                            .padding(vertical = 4.dp, horizontal = 4.dp)
                            .testTag("seed_card_$id"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            SpriteImage(sprites, def.cardSprite, def.name, Modifier.size(34.dp))
                            Text(
                                text = def.shortName,
                                color = if (canAfford) Color.White else MutedSlate,
                                fontSize = 9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "$cost",
                                color = if (uiState.gold >= cost) GoldBright else DangerRed,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (cd > 0f) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.Black.copy(alpha = 0.65f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    String.format("%.1f", cd),
                                    color = Color.White,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // Shovel tool
            Surface(
                modifier = Modifier
                    .size(56.dp)
                    .testTag("battle_shovel_button"),
                shape = RoundedCornerShape(12.dp),
                color = if (uiState.shovelActive) DangerRed.copy(alpha = 0.35f) else FortressPanelElevated,
                border = BorderStroke(
                    width = if (uiState.shovelActive) 2.dp else 1.dp,
                    color = if (uiState.shovelActive) DangerRed else FortressBorderSteel
                ),
                onClick = onToggleShovel
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Filled.CleaningServices,
                        contentDescription = stringResource(R.string.cd_shovel),
                        tint = if (uiState.shovelActive) DangerRed else DiamondCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Text("XÓA", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
