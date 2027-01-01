package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val sprites = SpriteRepository(application.applicationContext)
    private val storage = LocalStorage(application.applicationContext)
    val engine = GameEngine()

    private val _screen = MutableStateFlow(AppScreen.LOBBY)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _overlay = MutableStateFlow(LobbyOverlay.NONE)
    val overlay: StateFlow<LobbyOverlay> = _overlay.asStateFlow()

    private val _profile = MutableStateFlow(storage.loadProfile())
    val profile: StateFlow<PlayerProfile> = _profile.asStateFlow()

    private val _leaderboard = MutableStateFlow(storage.loadLeaderboard())
    val leaderboard: StateFlow<List<LeaderboardEntry>> = _leaderboard.asStateFlow()

    private val _pendingMode = MutableStateFlow(GameMode.STORY)
    val pendingMode: StateFlow<GameMode> = _pendingMode.asStateFlow()

    private val _selectedDeck = MutableStateFlow(_profile.value.preferredDeck)
    val selectedDeck: StateFlow<List<String>> = _selectedDeck.asStateFlow()

    private val _battleUi = MutableStateFlow(engine.snapshot())
    val battleUi: StateFlow<BattleUiSnapshot> = _battleUi.asStateFlow()

    private val _frameTick = MutableStateFlow(0L)
    val frameTick: StateFlow<Long> = _frameTick.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _lastGachaResults = MutableStateFlow<List<GachaPullResult>>(emptyList())
    val lastGachaResults: StateFlow<List<GachaPullResult>> = _lastGachaResults.asStateFlow()

    private var recordedEndResult = false

    init {
        viewModelScope.launch(Dispatchers.IO) {
            sprites.preloadEssential()
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun openOverlay(target: LobbyOverlay) {
        _overlay.value = target
        if (target == LobbyOverlay.LEADERBOARD) {
            _leaderboard.value = storage.loadLeaderboard()
        }
    }

    fun closeOverlay() {
        _overlay.value = LobbyOverlay.NONE
    }

    fun openDeckPicker(mode: GameMode) {
        _pendingMode.value = mode
        val unlocked = _profile.value.unlockedHeroes
        val filtered = _profile.value.preferredDeck.filter { id ->
            val def = GameCatalog.DEFENDER_BY_ID[id] ?: return@filter false
            !def.isHero || unlocked.contains(id)
        }
        _selectedDeck.value = if (filtered.isNotEmpty()) filtered else listOf("solar_blossom", "leaf_cannon", "iron_shield_nut", "straw_hero")
        _screen.value = AppScreen.DECK_PICKER
    }

    fun toggleDeckCard(id: String) {
        val current = _selectedDeck.value.toMutableList()
        if (current.contains(id)) {
            if (current.size > 1) current.remove(id)
        } else {
            val def = GameCatalog.DEFENDER_BY_ID[id] ?: return
            if (def.isHero && !_profile.value.unlockedHeroes.contains(id)) {
                showToast("Hãy mở khóa ${def.name} trong Gacha hoặc Cửa hàng!")
                return
            }
            if (current.size >= GameCatalog.MAX_DECK_SLOTS) {
                showToast("Tối đa ${GameCatalog.MAX_DECK_SLOTS} thẻ trong đội hình!")
                return
            }
            current.add(id)
        }
        _selectedDeck.value = current
    }

    fun fillRecommendedDeck() {
        val unlocked = _profile.value.unlockedHeroes
        val rec = mutableListOf("solar_blossom", "leaf_cannon", "iron_shield_nut", "frost_fern", "flame_pepper", "cherry_bomb")
        val bestHeroes = GameCatalog.HEROES
            .filter { unlocked.contains(it.id) }
            .sortedByDescending { it.power }
            .take(2)
            .map { it.id }
        for (h in bestHeroes) {
            if (rec.size < GameCatalog.MAX_DECK_SLOTS) rec.add(h)
        }
        _selectedDeck.value = rec.take(GameCatalog.MAX_DECK_SLOTS)
    }

    fun startBattleFromDeck() {
        val deck = _selectedDeck.value
        if (deck.isEmpty()) return
        val updated = _profile.value.copy(preferredDeck = deck)
        saveProfile(updated)
        recordedEndResult = false
        engine.startNewMatch(
            mode = _pendingMode.value,
            deck = deck,
            heroLevels = updated.heroLevels,
            preferredSpeed = updated.preferredSpeed
        )
        _battleUi.value = engine.snapshot()
        _screen.value = AppScreen.BATTLE
    }

    fun returnToLobby() {
        engine.isRunning = false
        _screen.value = AppScreen.LOBBY
        _battleUi.value = engine.snapshot()
    }

    fun onGameFrame(dt: Float) {
        if (_screen.value != AppScreen.BATTLE) return
        engine.step(dt)
        _frameTick.value = _frameTick.value + 1L
        val snap = engine.snapshot()
        _battleUi.value = snap

        val end = snap.endResult
        if (end != null && !recordedEndResult) {
            recordedEndResult = true
            val current = _profile.value
            val updated = current.copy(
                coins = current.coins + end.earnedLobbyCoins,
                gems = current.gems + end.earnedLobbyGems
            )
            saveProfile(updated)
            storage.recordScore(
                LeaderboardEntry(
                    username = updated.username,
                    mode = end.mode.id,
                    score = end.score,
                    day = end.dayReached,
                    timestamp = System.currentTimeMillis()
                )
            )
            _leaderboard.value = storage.loadLeaderboard()
        }
    }

    fun togglePause() {
        engine.isPaused = !engine.isPaused
        _battleUi.value = engine.snapshot()
    }

    fun toggleSpeed() {
        engine.speed = if (engine.speed == 1) 2 else 1
        saveProfile(_profile.value.copy(preferredSpeed = engine.speed))
        _battleUi.value = engine.snapshot()
    }

    fun triggerWaveNow() {
        engine.triggerWaveNow()
        _battleUi.value = engine.snapshot()
    }

    fun selectBattleCard(id: String?) {
        engine.selectCard(id)
        _battleUi.value = engine.snapshot()
    }

    fun toggleShovel() {
        engine.toggleShovel()
        _battleUi.value = engine.snapshot()
    }

    fun handleArenaTap(xCol: Float, laneFloat: Float) {
        if (engine.tryCollectPickup(xCol, laneFloat)) {
            _battleUi.value = engine.snapshot()
            return
        }
        val col = xCol.toInt()
        val lane = laneFloat.toInt()
        engine.tapGridCell(lane, col)
        _battleUi.value = engine.snapshot()
    }

    fun upgradeSelectedDefender() {
        if (!engine.upgradeSelectedDefender()) {
            showToast("Không đủ Xu hoặc đã đạt cấp tối đa!")
        }
        _battleUi.value = engine.snapshot()
    }

    fun sellSelectedDefender() {
        engine.sellSelectedDefender()
        _battleUi.value = engine.snapshot()
    }

    fun researchTech(techId: String) {
        if (engine.researchTech(techId)) {
            showToast("Nghiên cứu thành công!")
        } else {
            showToast("Chưa đủ tài nguyên hoặc công nghệ tiên quyết.")
        }
        _battleUi.value = engine.snapshot()
    }

    fun clearGachaResults() {
        _lastGachaResults.value = emptyList()
    }

    fun pullGacha(count: Int, useGems: Boolean) {
        val current = _profile.value
        val cost = if (useGems) GameCatalog.GACHA_PULL_COST_GEMS * count else GameCatalog.GACHA_PULL_COST_COINS * count
        if (useGems && current.gems < cost) {
            showToast("Không đủ Kim cương! Cần $cost KC.")
            return
        }
        if (!useGems && current.coins < cost) {
            showToast("Không đủ Xu! Cần ${GameCatalog.formatCompact(cost)} Xu.")
            return
        }

        var coins = current.coins - if (useGems) 0 else cost
        val gems = current.gems - if (useGems) cost else 0
        var pity = current.pityCount
        val unlocked = current.unlockedHeroes.toMutableSet()
        val levels = current.heroLevels.toMutableMap()
        val results = mutableListOf<GachaPullResult>()

        repeat(count) {
            pity += 1
            val forcePity = pity >= GameCatalog.GACHA_PITY_LIMIT
            val hero = rollHero(forcePity)
            if (hero != null) {
                pity = 0
                val isNew = unlocked.add(hero.id)
                val refund = if (!isNew) {
                    levels[hero.id] = (levels[hero.id] ?: 1) + 1
                    350
                } else {
                    levels[hero.id] = 1
                    0
                }
                coins += refund
                results.add(
                    GachaPullResult(
                        heroId = hero.id,
                        heroName = hero.name,
                        heroCardSprite = hero.cardSprite,
                        rarity = hero.heroRarity,
                        isNew = isNew,
                        refundCoins = refund,
                        pityUsed = forcePity
                    )
                )
            } else {
                coins += GameCatalog.GACHA_MISS_COINS
                results.add(
                    GachaPullResult(
                        heroId = null,
                        heroName = null,
                        heroCardSprite = null,
                        rarity = null,
                        isNew = false,
                        refundCoins = GameCatalog.GACHA_MISS_COINS,
                        pityUsed = false
                    )
                )
            }
        }

        saveProfile(
            current.copy(
                coins = coins,
                gems = gems,
                pityCount = pity,
                unlockedHeroes = unlocked,
                heroLevels = levels
            )
        )
        _lastGachaResults.value = results
    }

    private fun rollHero(forcePity: Boolean): DefenderDef? {
        if (forcePity) {
            val highPool = GameCatalog.HEROES.filter { it.heroRarity != HeroRarity.RARE }
            return highPool[Random.nextInt(highPool.size)]
        }
        val roll = Random.nextFloat() * 100f
        var acc = 0f
        // Rarest first for accurate cumulative thresholds
        for (hero in GameCatalog.HEROES.sortedBy { it.gachaRate }) {
            acc += hero.gachaRate
            if (roll <= acc) return hero
        }
        return null
    }

    fun buyHero(hero: DefenderDef) {
        val current = _profile.value
        if (current.unlockedHeroes.contains(hero.id)) {
            showToast("Bạn đã sở hữu ${hero.name}!")
            return
        }
        val price = GameCatalog.getHeroShopPrice(hero)
        if (current.coins < price) {
            showToast("Cần ${GameCatalog.formatCompact(price)} Xu để chiêu mộ ${hero.name}!")
            return
        }
        val unlocked = current.unlockedHeroes + hero.id
        val levels = current.heroLevels.toMutableMap().apply { put(hero.id, 1) }
        saveProfile(current.copy(coins = current.coins - price, unlockedHeroes = unlocked, heroLevels = levels))
        showToast("Đã chiêu mộ thành công ${hero.name}!")
    }

    fun upgradeHeroInRoster(heroId: String) {
        val current = _profile.value
        if (!current.unlockedHeroes.contains(heroId)) return
        val lv = current.heroLevels[heroId] ?: 1
        val cost = lv * 1200
        if (current.coins < cost) {
            showToast("Cần ${GameCatalog.formatCompact(cost)} Xu để nâng cấp!")
            return
        }
        val levels = current.heroLevels.toMutableMap().apply { put(heroId, lv + 1) }
        saveProfile(current.copy(coins = current.coins - cost, heroLevels = levels))
        showToast("Đã nâng cấp anh hùng lên Lv.${lv + 1}!")
    }

    fun redeemGiftCode(raw: String): Pair<Boolean, String> {
        val code = raw.trim().uppercase()
        if (code.isEmpty()) return false to "Vui lòng nhập mã Giftcode!"
        val current = _profile.value
        val entry = GameCatalog.GIFT_CODES.find { it.code == code }
            ?: return false to "Mã \"$code\" không tồn tại!"
        if (current.redeemedCodes.contains(code)) {
            return false to "Bạn đã nhận mã \"$code\" rồi!"
        }
        val unlocked = current.unlockedHeroes.toMutableSet()
        val levels = current.heroLevels.toMutableMap()
        val heroNote = if (entry.heroId != null) {
            val h = GameCatalog.DEFENDER_BY_ID[entry.heroId]
            if (h != null && unlocked.add(h.id)) {
                levels[h.id] = 1
                " + ${h.name}"
            } else ""
        } else ""

        saveProfile(
            current.copy(
                coins = current.coins + entry.coins,
                gems = current.gems + entry.gems,
                unlockedHeroes = unlocked,
                heroLevels = levels,
                redeemedCodes = current.redeemedCodes + code
            )
        )
        val msg = "Nhận +${entry.coins} Xu, +${entry.gems} KC$heroNote!"
        showToast(msg)
        return true to msg
    }

    fun updateUsername(name: String) {
        val clean = name.trim().take(20).ifBlank { "Chỉ huy MUOP" }
        saveProfile(_profile.value.copy(username = clean))
    }

    fun toggleSound() {
        saveProfile(_profile.value.copy(soundEnabled = !_profile.value.soundEnabled))
    }

    fun resetProgress() {
        storage.resetAll()
        val fresh = PlayerProfile()
        _profile.value = fresh
        _leaderboard.value = emptyList()
        _selectedDeck.value = fresh.preferredDeck
        showToast("Đã đặt lại dữ liệu Local!")
    }

    private fun saveProfile(profile: PlayerProfile) {
        _profile.value = profile
        storage.saveProfile(profile)
    }
}
