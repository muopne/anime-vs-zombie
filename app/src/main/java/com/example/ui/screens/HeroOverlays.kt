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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.DefenderDef
import com.example.game.GachaPullResult
import com.example.game.GameCatalog
import com.example.game.LeaderboardEntry
import com.example.game.LobbyOverlay
import com.example.game.PlayerProfile
import com.example.game.SpriteRepository
import com.example.ui.components.CurrencyPill
import com.example.ui.components.GlassDialogSurface
import com.example.ui.components.GradientActionButton
import com.example.ui.components.ModalHeader
import com.example.ui.components.SpriteImage
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EpicPurple
import com.example.ui.theme.FortressBorderSteel
import com.example.ui.theme.FortressDeepNavy
import com.example.ui.theme.FortressPanelElevated
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate

@Composable
fun LobbyOverlayHost(
    overlay: LobbyOverlay,
    profile: PlayerProfile,
    leaderboard: List<LeaderboardEntry>,
    gachaResults: List<GachaPullResult>,
    sprites: SpriteRepository,
    onDismiss: () -> Unit,
    onPullGacha: (count: Int, useGems: Boolean) -> Unit,
    onClearGachaResults: () -> Unit,
    onBuyHero: (DefenderDef) -> Unit,
    onUpgradeHero: (String) -> Unit,
    onRedeemCode: (String) -> Pair<Boolean, String>,
    onUpdateUsername: (String) -> Unit,
    onToggleSound: () -> Unit,
    onResetProgress: () -> Unit
) {
    if (overlay == LobbyOverlay.NONE) return
    BackHandler { onDismiss() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(onClick = onDismiss)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassDialogSurface(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .clickable(enabled = false) {}
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                when (overlay) {
                    LobbyOverlay.GACHA -> GachaContent(
                        profile = profile,
                        results = gachaResults,
                        sprites = sprites,
                        onPull = onPullGacha,
                        onClearResults = onClearGachaResults,
                        onClose = onDismiss
                    )
                    LobbyOverlay.SHOP -> ShopContent(
                        profile = profile,
                        sprites = sprites,
                        onBuyHero = onBuyHero,
                        onClose = onDismiss
                    )
                    LobbyOverlay.HEROES -> HeroesRosterContent(
                        profile = profile,
                        sprites = sprites,
                        onUpgradeHero = onUpgradeHero,
                        onClose = onDismiss
                    )
                    LobbyOverlay.GIFTCODE -> GiftCodeContent(
                        profile = profile,
                        onRedeem = onRedeemCode,
                        onClose = onDismiss
                    )
                    LobbyOverlay.LEADERBOARD -> LeaderboardContent(
                        entries = leaderboard,
                        onClose = onDismiss
                    )
                    LobbyOverlay.SETTINGS -> SettingsContent(
                        profile = profile,
                        onUpdateUsername = onUpdateUsername,
                        onToggleSound = onToggleSound,
                        onResetProgress = onResetProgress,
                        onClose = onDismiss
                    )
                    LobbyOverlay.NONE -> Unit
                }
            }
        }
    }
}

@Composable
private fun GachaContent(
    profile: PlayerProfile,
    results: List<GachaPullResult>,
    sprites: SpriteRepository,
    onPull: (Int, Boolean) -> Unit,
    onClearResults: () -> Unit,
    onClose: () -> Unit
) {
    ModalHeader(
        title = "MÁY GACHA ANH HÙNG",
        subtitle = "Bảo hiểm Pity Epic+ sau ${GameCatalog.GACHA_PITY_LIMIT} lượt",
        accent = EpicPurple,
        onClose = onClose
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CurrencyPill(profile.coins, isDiamond = false)
        CurrencyPill(profile.gems, isDiamond = true)
    }
    Spacer(Modifier.height(10.dp))

    // Pity bar
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Tiến độ Pity:", color = MutedSlate, fontSize = 12.sp)
        Text(
            "${profile.pityCount}/${GameCatalog.GACHA_PITY_LIMIT}",
            color = EpicPurple,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
    Spacer(Modifier.height(4.dp))
    LinearProgressIndicator(
        progress = { (profile.pityCount.toFloat() / GameCatalog.GACHA_PITY_LIMIT).coerceIn(0f, 1f) },
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp)),
        color = EpicPurple,
        trackColor = FortressPanelElevated
    )
    Spacer(Modifier.height(12.dp))

    if (results.isNotEmpty()) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 86.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 220.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(results.size) { idx ->
                val res = results[idx]
                val borderCol = res.rarity?.color ?: FortressBorderSteel
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(FortressPanelElevated)
                        .border(1.5.dp, borderCol, RoundedCornerShape(12.dp))
                        .padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (res.heroCardSprite != null) {
                        SpriteImage(sprites, res.heroCardSprite, res.heroName ?: "Anh hùng", Modifier.size(44.dp))
                        Text(
                            res.heroName ?: "",
                            color = borderCol,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                        Text(
                            if (res.isNew) "MỚI!" else "+${res.refundCoins} Xu",
                            color = if (res.isNew) EmeraldBright else GoldBright,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                            Text("🪙", fontSize = 22.sp)
                        }
                        Text("+${res.refundCoins} Xu", color = GoldBright, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("An ủi", color = MutedSlate, fontSize = 9.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            TextButton(onClick = onClearResults) {
                Text("Quay lại bảng tỉ lệ", color = MutedSlate)
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(FortressPanelElevated)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("TỈ LỆ RƠI ANH HÙNG:", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            GameCatalog.HEROES.forEach { h ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SpriteImage(sprites, h.cardSprite, h.name, Modifier.size(26.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(h.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        "${h.gachaRate}% (${h.heroRarity.label})",
                        color = h.heroRarity.color,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(14.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GradientActionButton(
            text = "QUAY ×1 (${GameCatalog.formatCompact(GameCatalog.GACHA_PULL_COST_COINS)} Xu)",
            onClick = { onPull(1, false) },
            modifier = Modifier
                .weight(1f)
                .testTag("gacha_pull_1_coin")
        )
        GradientActionButton(
            text = "QUAY ×1 (${GameCatalog.GACHA_PULL_COST_GEMS} KC)",
            onClick = { onPull(1, true) },
            colors = listOf(DiamondCyan, Color(0xFF0284C7)),
            modifier = Modifier
                .weight(1f)
                .testTag("gacha_pull_1_gem")
        )
    }
    Spacer(Modifier.height(8.dp))
    GradientActionButton(
        text = "QUAY ×10 SIÊU TỐC (${GameCatalog.GACHA_PULL_COST_GEMS * 10} KC)",
        onClick = { onPull(10, true) },
        colors = listOf(Color(0xFFC084FC), EpicPurple),
        textColor = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gacha_pull_10_gem")
    )
}

@Composable
private fun ShopContent(
    profile: PlayerProfile,
    sprites: SpriteRepository,
    onBuyHero: (DefenderDef) -> Unit,
    onClose: () -> Unit
) {
    ModalHeader(
        title = "CỬA HÀNG ANH HÙNG",
        subtitle = "Chiêu mộ trực tiếp theo sức mạnh lũy tiến",
        accent = GoldBright,
        onClose = onClose
    )
    CurrencyPill(profile.coins, isDiamond = false)
    Spacer(Modifier.height(10.dp))

    LazyColumn(
        modifier = Modifier.heightIn(max = 380.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(GameCatalog.HEROES) { _, hero ->
            val owned = profile.unlockedHeroes.contains(hero.id)
            val price = GameCatalog.getHeroShopPrice(hero)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(FortressPanelElevated)
                    .border(1.dp, hero.heroRarity.color.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SpriteImage(sprites, hero.cardSprite, hero.name, Modifier.size(56.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(hero.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(
                        "SM ${hero.power} • ${hero.heroRarity.label} • ${hero.skillLabel}",
                        color = hero.heroRarity.color,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(hero.desc, color = MutedSlate, fontSize = 11.sp, maxLines = 2)
                }
                Spacer(Modifier.width(8.dp))
                if (owned) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, null, tint = EmeraldBright, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Đã có", color = EmeraldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                } else {
                    Button(
                        onClick = { onBuyHero(hero) },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAmber, contentColor = FortressDeepNavy),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(GameCatalog.formatCompact(price), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroesRosterContent(
    profile: PlayerProfile,
    sprites: SpriteRepository,
    onUpgradeHero: (String) -> Unit,
    onClose: () -> Unit
) {
    ModalHeader(
        title = "BỘ SƯU TẬP ANH HÙNG",
        subtitle = "Đã sở hữu ${profile.unlockedHeroes.size}/${GameCatalog.HEROES.size} anh hùng Pixel",
        accent = EmeraldBright,
        onClose = onClose
    )
    LazyColumn(
        modifier = Modifier.heightIn(max = 390.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(GameCatalog.HEROES) { _, hero ->
            val owned = profile.unlockedHeroes.contains(hero.id)
            val lv = profile.heroLevels[hero.id] ?: 1
            val upCost = lv * 1200
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(FortressPanelElevated.copy(alpha = if (owned) 1f else 0.55f))
                    .border(1.dp, if (owned) hero.heroRarity.color else FortressBorderSteel, RoundedCornerShape(14.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SpriteImage(sprites, hero.cardSprite, hero.name, Modifier.size(54.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(hero.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(Modifier.width(6.dp))
                        if (owned) {
                            Text("LV.$lv", color = GoldBright, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Filled.Lock, null, tint = MutedSlate, modifier = Modifier.size(14.dp))
                        }
                    }
                    Text(
                        "HP ${hero.maxHp.toInt()} • ST ${hero.dmg.toInt()} • Tuyệt kỹ: ${hero.skillLabel}",
                        color = MutedSlate,
                        fontSize = 11.sp
                    )
                }
                if (owned) {
                    OutlinedButton(
                        onClick = { onUpgradeHero(hero.id) },
                        border = BorderStroke(1.dp, GoldAmber),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Nâng ${GameCatalog.formatCompact(upCost)}", color = GoldBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun GiftCodeContent(
    profile: PlayerProfile,
    onRedeem: (String) -> Pair<Boolean, String>,
    onClose: () -> Unit
) {
    var codeInput by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    ModalHeader(
        title = "NHẬP MÃ GIFTCODE",
        subtitle = "Mỗi tài khoản nhận 1 lần mỗi mã quà tặng",
        accent = Color(0xFFFB923C),
        onClose = onClose
    )
    OutlinedTextField(
        value = codeInput,
        onValueChange = { codeInput = it.uppercase() },
        label = { Text("Mã Giftcode") },
        placeholder = { Text("VD: MUOP2027") },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = GoldAmber,
            unfocusedBorderColor = FortressBorderSteel,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("giftcode_input")
    )
    Spacer(Modifier.height(10.dp))
    GradientActionButton(
        text = "NHẬN QUÀ NGAY",
        onClick = { feedback = onRedeem(codeInput) },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("giftcode_submit_button")
    )
    feedback?.let { (ok, msg) ->
        Spacer(Modifier.height(8.dp))
        Text(
            text = msg,
            color = if (ok) EmeraldBright else DangerRed,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
    Spacer(Modifier.height(14.dp))
    Text("MÃ GỢI Ý CÓ SẴN:", color = MutedSlate, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(6.dp))
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        GameCatalog.GIFT_CODES.forEach { entry ->
            val used = profile.redeemedCodes.contains(entry.code)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(FortressPanelElevated)
                    .clickable(enabled = !used) { codeInput = entry.code }
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(entry.code, color = GoldBright, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(entry.label, color = MutedSlate, fontSize = 11.sp)
                }
                Text(
                    if (used) "ĐÃ NHẬN" else "CHỌN",
                    color = if (used) MutedSlate else EmeraldBright,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun LeaderboardContent(
    entries: List<LeaderboardEntry>,
    onClose: () -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    val modeId = if (tabIndex == 0) "story" else "endless"
    val filtered = entries.filter { it.mode == modeId }.sortedByDescending { it.score }

    ModalHeader(
        title = "BẢNG XẾP HẠNG LOCAL",
        subtitle = "Kỷ lục điểm cao lưu trên thiết bị",
        accent = DiamondCyan,
        onClose = onClose
    )
    TabRow(selectedTabIndex = tabIndex, containerColor = FortressPanelElevated, contentColor = GoldBright) {
        Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("Cốt truyện") })
        Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("Vô tận") })
    }
    Spacer(Modifier.height(10.dp))

    if (filtered.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.EmojiEvents, null, tint = MutedSlate, modifier = Modifier.size(44.dp))
            Spacer(Modifier.height(8.dp))
            Text("Chưa có kỷ lục nào trong chế độ này.", color = MutedSlate, fontSize = 13.sp)
            Text("Hoàn thành trận đấu để ghi danh!", color = MutedSlate, fontSize = 11.sp)
        }
    } else {
        LazyColumn(modifier = Modifier.heightIn(max = 320.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            itemsIndexed(filtered) { index, item ->
                val rankCol = when (index) {
                    0 -> GoldBright
                    1 -> Color(0xFFCBD5E1)
                    2 -> Color(0xFFFB923C)
                    else -> MutedSlate
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(FortressPanelElevated)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("#${index + 1}", color = rankCol, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, modifier = Modifier.width(34.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.username, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Đạt Ngày ${item.day}", color = MutedSlate, fontSize = 11.sp)
                    }
                    Text(
                        "${GameCatalog.formatCompact(item.score)} đ",
                        color = GoldBright,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsContent(
    profile: PlayerProfile,
    onUpdateUsername: (String) -> Unit,
    onToggleSound: () -> Unit,
    onResetProgress: () -> Unit,
    onClose: () -> Unit
) {
    var nameDraft by remember(profile.username) { mutableStateOf(profile.username) }
    var confirmReset by remember { mutableStateOf(false) }

    ModalHeader(
        title = "CÀI ĐẶT",
        subtitle = "Lưu trữ Local trên thiết bị",
        accent = MutedSlate,
        onClose = onClose
    )
    OutlinedTextField(
        value = nameDraft,
        onValueChange = { nameDraft = it },
        label = { Text("Tên chỉ huy") },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = DiamondCyan,
            unfocusedBorderColor = FortressBorderSteel,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        ),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    Button(
        onClick = { onUpdateUsername(nameDraft) },
        colors = ButtonDefaults.buttonColors(containerColor = DiamondCyan, contentColor = FortressDeepNavy),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("LƯU TÊN CHỈ HUY", fontWeight = FontWeight.Bold)
    }
    Spacer(Modifier.height(14.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(FortressPanelElevated)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("Rung & phản hồi hiệu ứng", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text("Bật rung nhẹ khi đặt cây & tung tuyệt kỹ", color = MutedSlate, fontSize = 11.sp)
        }
        Switch(checked = profile.soundEnabled, onCheckedChange = { onToggleSound() })
    }
    Spacer(Modifier.height(14.dp))
    OutlinedButton(
        onClick = { confirmReset = true },
        border = BorderStroke(1.dp, DangerRed),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("ĐẶT LẠI TOÀN BỘ TIẾN TRÌNH LOCAL", color = DangerRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Xác nhận đặt lại?") },
            text = { Text("Toàn bộ xu, kim cương, anh hùng đã mở và BXH Local sẽ trở về mặc định.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    onResetProgress()
                }) { Text("Đặt lại", color = DangerRed) }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Hủy") }
            }
        )
    }
}
