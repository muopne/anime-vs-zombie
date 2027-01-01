package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.AppScreen
import com.example.game.MainViewModel
import com.example.ui.screens.BattleScreen
import com.example.ui.screens.DeckPickerScreen
import com.example.ui.screens.LobbyOverlayHost
import com.example.ui.screens.LobbyScreen
import com.example.ui.theme.FortressPanelElevated
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LastFortressTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LastFortressTheme {
                val screen by viewModel.screen.collectAsStateWithLifecycle()
                val overlay by viewModel.overlay.collectAsStateWithLifecycle()
                val profile by viewModel.profile.collectAsStateWithLifecycle()
                val leaderboard by viewModel.leaderboard.collectAsStateWithLifecycle()
                val pendingMode by viewModel.pendingMode.collectAsStateWithLifecycle()
                val selectedDeck by viewModel.selectedDeck.collectAsStateWithLifecycle()
                val battleUi by viewModel.battleUi.collectAsStateWithLifecycle()
                val frameTick by viewModel.frameTick.collectAsStateWithLifecycle()
                val gachaResults by viewModel.lastGachaResults.collectAsStateWithLifecycle()
                val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

                val snackbarHostState = remember { SnackbarHostState() }
                LaunchedEffect(toastMessage) {
                    val msg = toastMessage ?: return@LaunchedEffect
                    snackbarHostState.showSnackbar(msg)
                    viewModel.clearToast()
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    when (screen) {
                        AppScreen.LOBBY -> {
                            LobbyScreen(
                                profile = profile,
                                sprites = viewModel.sprites,
                                onPlayMode = viewModel::openDeckPicker,
                                onOpenOverlay = viewModel::openOverlay
                            )
                            LobbyOverlayHost(
                                overlay = overlay,
                                profile = profile,
                                leaderboard = leaderboard,
                                gachaResults = gachaResults,
                                sprites = viewModel.sprites,
                                onDismiss = viewModel::closeOverlay,
                                onPullGacha = viewModel::pullGacha,
                                onClearGachaResults = viewModel::clearGachaResults,
                                onBuyHero = viewModel::buyHero,
                                onUpgradeHero = viewModel::upgradeHeroInRoster,
                                onRedeemCode = viewModel::redeemGiftCode,
                                onUpdateUsername = viewModel::updateUsername,
                                onToggleSound = viewModel::toggleSound,
                                onResetProgress = viewModel::resetProgress
                            )
                        }
                        AppScreen.DECK_PICKER -> {
                            DeckPickerScreen(
                                mode = pendingMode,
                                profile = profile,
                                selectedDeck = selectedDeck,
                                sprites = viewModel.sprites,
                                onToggleCard = viewModel::toggleDeckCard,
                                onFillRecommended = viewModel::fillRecommendedDeck,
                                onStartBattle = viewModel::startBattleFromDeck,
                                onBack = viewModel::returnToLobby
                            )
                        }
                        AppScreen.BATTLE -> {
                            BattleScreen(
                                engine = viewModel.engine,
                                sprites = viewModel.sprites,
                                uiState = battleUi,
                                frameTick = frameTick,
                                soundEnabled = profile.soundEnabled,
                                onFrame = viewModel::onGameFrame,
                                onArenaTap = viewModel::handleArenaTap,
                                onSelectCard = viewModel::selectBattleCard,
                                onToggleShovel = viewModel::toggleShovel,
                                onTogglePause = viewModel::togglePause,
                                onToggleSpeed = viewModel::toggleSpeed,
                                onTriggerWaveNow = viewModel::triggerWaveNow,
                                onUpgradeSelected = viewModel::upgradeSelectedDefender,
                                onSellSelected = viewModel::sellSelectedDefender,
                                onResearchTech = viewModel::researchTech,
                                onReplay = { viewModel.openDeckPicker(battleUi.mode) },
                                onReturnLobby = viewModel::returnToLobby
                            )
                        }
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .safeDrawingPadding()
                            .padding(bottom = 18.dp, start = 16.dp, end = 16.dp)
                    ) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = FortressPanelElevated,
                            contentColor = GoldBright,
                            actionColor = Color.White
                        )
                    }
                }
            }
        }
    }
}
