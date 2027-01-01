package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameCatalog
import com.example.game.GameMode
import com.example.game.LobbyOverlay
import com.example.game.PlayerProfile
import com.example.game.SpriteRepository
import com.example.ui.components.CurrencyPill
import com.example.ui.components.SpriteImage
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EpicPurple
import com.example.ui.theme.FortressBgDark
import com.example.ui.theme.FortressBorderSteel
import com.example.ui.theme.FortressDeepNavy
import com.example.ui.theme.FortressPanelBg
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBright
import com.example.ui.theme.MutedSlate

@Composable
fun LobbyScreen(
    profile: PlayerProfile,
    sprites: SpriteRepository,
    onPlayMode: (GameMode) -> Unit,
    onOpenOverlay: (LobbyOverlay) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FortressBgDark)
    ) {
        // Full-bleed atmospheric fortress artwork
        Image(
            painter = painterResource(id = R.drawable.lobby_hero_banner),
            contentDescription = stringResource(R.string.cd_lobby_banner),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        // Rich readability gradient scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            FortressDeepNavy.copy(alpha = 0.72f),
                            FortressBgDark.copy(alpha = 0.45f),
                            FortressDeepNavy.copy(alpha = 0.90f)
                        )
                    )
                )
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            val isWide = maxWidth >= 600.dp
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        LobbyTopBar(profile = profile, onOpenSettings = { onOpenOverlay(LobbyOverlay.SETTINGS) })
                        LobbyHeroTitleBlock(profile = profile, sprites = sprites)
                        LobbyActionDock(onOpenOverlay = onOpenOverlay)
                    }
                    Column(
                        modifier = Modifier
                            .weight(0.85f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LobbyModeCards(onPlayMode = onPlayMode)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    LobbyTopBar(profile = profile, onOpenSettings = { onOpenOverlay(LobbyOverlay.SETTINGS) })
                    Spacer(Modifier.height(22.dp))
                    LobbyHeroTitleBlock(profile = profile, sprites = sprites)
                    Spacer(Modifier.height(22.dp))
                    LobbyModeCards(onPlayMode = onPlayMode)
                    Spacer(Modifier.height(18.dp))
                    LobbyActionDock(onOpenOverlay = onOpenOverlay)
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun LobbyTopBar(
    profile: PlayerProfile,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = FortressPanelBg,
            border = BorderStroke(1.dp, FortressBorderSteel)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(EmeraldBright)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = profile.username,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.mode_local_badge),
                        color = MutedSlate,
                        fontSize = 10.sp
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CurrencyPill(value = profile.coins, isDiamond = false)
            CurrencyPill(value = profile.gems, isDiamond = true)
            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .testTag("lobby_settings_button"),
                shape = CircleShape,
                color = FortressPanelBg,
                border = BorderStroke(1.dp, FortressBorderSteel),
                onClick = onOpenSettings
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LobbyHeroTitleBlock(
    profile: PlayerProfile,
    sprites: SpriteRepository
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Surface(
            shape = RoundedCornerShape(50),
            color = GoldAmber.copy(alpha = 0.2f),
            border = BorderStroke(1.dp, GoldAmber.copy(alpha = 0.7f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "ANIME VS ZOMBIE • EDITION 2027",
                    color = GoldBright,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "MUOP –\nLAST FORTRESS",
            style = MaterialTheme.typography.displayLarge,
            color = Color.White,
            fontSize = 36.sp,
            lineHeight = 38.sp
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Triệu hồi 6 anh hùng Pixel & 12 cây phòng thủ bảo vệ pháo đài.",
            color = MutedSlate,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(14.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 8.dp)
        ) {
            items(GameCatalog.HEROES, key = { it.id }) { hero ->
                val owned = profile.unlockedHeroes.contains(hero.id)
                val borderCol = if (owned) hero.heroRarity.color else FortressBorderSteel.copy(alpha = 0.5f)
                Column(
                    modifier = Modifier
                        .width(74.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(FortressPanelBg.copy(alpha = if (owned) 0.92f else 0.55f))
                        .border(1.5.dp, borderCol, RoundedCornerShape(14.dp))
                        .padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SpriteImage(
                        sprites = sprites,
                        key = hero.cardSprite,
                        contentDescription = hero.name,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = hero.shortName,
                        color = if (owned) Color.White else MutedSlate,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = if (owned) "LV.${profile.heroLevels[hero.id] ?: 1}" else "KHÓA",
                        color = if (owned) hero.heroRarity.color else MutedSlate,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun LobbyModeCards(onPlayMode: (GameMode) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Primary Story Mode CTA
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 78.dp)
                .testTag("lobby_play_story_button"),
            shape = RoundedCornerShape(20.dp),
            color = Color.Transparent,
            shadowElevation = 10.dp,
            onClick = { onPlayMode(GameMode.STORY) }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFFFACC15), Color(0xFFF59E0B), Color(0xFFEA580C))
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.lobby_play),
                            color = FortressDeepNavy,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "Cốt truyện • 10 Ngày + Trùm Zombie Boss",
                            color = FortressDeepNavy.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(FortressDeepNavy.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = FortressDeepNavy,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }

        // Secondary Endless Mode CTA
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .testTag("lobby_play_endless_button"),
            shape = RoundedCornerShape(18.dp),
            color = FortressPanelBg.copy(alpha = 0.92f),
            border = BorderStroke(1.5.dp, DiamondCyan.copy(alpha = 0.7f)),
            onClick = { onPlayMode(GameMode.ENDLESS) }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.lobby_endless),
                        color = DiamondCyan,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Sinh tồn vô tận • Săn điểm kỷ lục",
                        color = MutedSlate,
                        fontSize = 12.sp
                    )
                }
                Icon(
                    imageVector = Icons.Filled.AllInclusive,
                    contentDescription = null,
                    tint = DiamondCyan,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun LobbyActionDock(onOpenOverlay: (LobbyOverlay) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DockButton(
            label = stringResource(R.string.lobby_gacha),
            icon = Icons.Filled.AutoAwesome,
            accent = EpicPurple,
            testTag = "lobby_gacha_button",
            modifier = Modifier.weight(1f),
            onClick = { onOpenOverlay(LobbyOverlay.GACHA) }
        )
        DockButton(
            label = stringResource(R.string.lobby_shop),
            icon = Icons.Filled.Storefront,
            accent = GoldBright,
            testTag = "lobby_shop_button",
            modifier = Modifier.weight(1f),
            onClick = { onOpenOverlay(LobbyOverlay.SHOP) }
        )
        DockButton(
            label = stringResource(R.string.lobby_heroes),
            icon = Icons.Filled.Groups,
            accent = EmeraldBright,
            testTag = "lobby_heroes_button",
            modifier = Modifier.weight(1f),
            onClick = { onOpenOverlay(LobbyOverlay.HEROES) }
        )
        DockButton(
            label = stringResource(R.string.lobby_giftcode),
            icon = Icons.Filled.CardGiftcard,
            accent = Color(0xFFFB923C),
            testTag = "lobby_giftcode_button",
            modifier = Modifier.weight(1f),
            onClick = { onOpenOverlay(LobbyOverlay.GIFTCODE) }
        )
        DockButton(
            label = stringResource(R.string.lobby_leaderboard),
            icon = Icons.Filled.EmojiEvents,
            accent = DiamondCyan,
            testTag = "lobby_leaderboard_button",
            modifier = Modifier.weight(1f),
            onClick = { onOpenOverlay(LobbyOverlay.LEADERBOARD) }
        )
    }
}

@Composable
private fun DockButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .heightIn(min = 66.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = FortressPanelBg.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
