package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.BattleResult
import com.example.game.BattleUiSnapshot
import com.example.game.GameCatalog
import com.example.ui.components.CurrencyPill
import com.example.ui.components.GlassDialogSurface
import com.example.ui.components.GradientActionButton
import com.example.ui.components.ModalHeader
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
fun ResearchModal(
    uiState: BattleUiSnapshot,
    onResearch: (String) -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(onClick = onClose)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassDialogSurface(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .clickable(enabled = false) {},
            borderColor = EpicPurple
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                ModalHeader(
                    title = "CÂY NGHIÊN CỨU",
                    subtitle = "Nâng sức mạnh phòng tuyến trong trận",
                    accent = EpicPurple,
                    onClose = onClose
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CurrencyPill(uiState.gold, isDiamond = false)
                    CurrencyPill(uiState.diamonds, isDiamond = true)
                }
                Spacer(Modifier.height(10.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GameCatalog.TECHS, key = { it.id }) { tech ->
                        val done = uiState.researchedTechs.contains(tech.id)
                        val reqMet = tech.requires.all { uiState.researchedTechs.contains(it) }
                        val affordable = uiState.gold >= tech.costGold && uiState.diamonds >= tech.costDiamond
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(FortressPanelElevated)
                                .border(1.dp, if (done) EmeraldBright else tech.accentColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(tech.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(tech.desc, color = MutedSlate, fontSize = 11.sp)
                                if (!reqMet) {
                                    Text("Cần nghiên cứu công nghệ tiên quyết.", color = DangerRed, fontSize = 10.sp)
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            if (done) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "Đã xong", tint = EmeraldBright, modifier = Modifier.size(22.dp))
                            } else {
                                Button(
                                    onClick = { onResearch(tech.id) },
                                    enabled = reqMet && affordable,
                                    colors = ButtonDefaults.buttonColors(containerColor = tech.accentColor, contentColor = FortressDeepNavy),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text("${tech.costGold} / ${tech.costDiamond}💎", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PauseModal(
    uiState: BattleUiSnapshot,
    onResume: () -> Unit,
    onReplay: () -> Unit,
    onLobby: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassDialogSurface(modifier = Modifier.widthIn(max = 380.dp).fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("TẠM DỪNG", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Ngày ${uiState.day} • Điểm: ${GameCatalog.formatCompact(uiState.score)} • Hạ: ${uiState.kills}",
                    color = MutedSlate,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(18.dp))
                GradientActionButton(
                    text = "TIẾP TỤC CHIẾN ĐẤU",
                    onClick = onResume,
                    modifier = Modifier.fillMaxWidth().testTag("pause_resume_button")
                )
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onReplay,
                    border = BorderStroke(1.dp, DiamondCyan),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("CHƠI LẠI", color = DiamondCyan, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onLobby,
                    border = BorderStroke(1.dp, FortressBorderSteel),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("VỀ SẢNH CHÍNH", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun EndBattleModal(
    result: BattleResult,
    onReplay: () -> Unit,
    onLobby: () -> Unit
) {
    val accent = if (result.victory) GoldBright else DangerRed
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassDialogSurface(
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
            borderColor = accent
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(52.dp)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (result.victory) "CHIẾN THẮNG PHÁO ĐÀI!" else "PHÁO ĐÀI THẤT THỦ",
                    color = accent,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(FortressPanelElevated)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatLine("Chế độ", result.mode.label, Color.White)
                    StatLine("Đạt ngày", "${result.dayReached}", GoldBright)
                    StatLine("Điểm số", GameCatalog.formatCompact(result.score), DiamondCyan)
                    StatLine("Zombie hạ gục", "${result.kills} (Boss: ${result.bossKills})", EmeraldBright)
                    StatLine("Thưởng Xu sảnh", "+${GameCatalog.formatCompact(result.earnedLobbyCoins)}", GoldBright)
                    StatLine("Thưởng Kim cương", "+${result.earnedLobbyGems}", DiamondCyan)
                }
                Spacer(Modifier.height(16.dp))
                GradientActionButton(
                    text = "CHƠI TRẬN MỚI",
                    onClick = onReplay,
                    modifier = Modifier.fillMaxWidth().testTag("end_replay_button")
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onLobby,
                    border = BorderStroke(1.dp, GoldAmber),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("end_lobby_button")
                ) {
                    Text("VỀ SẢNH CHÍNH", color = GoldBright, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StatLine(label: String, value: String, valueColor: Color) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MutedSlate, fontSize = 13.sp)
        Text(value, color = valueColor, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}
