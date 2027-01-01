package com.example.game

import androidx.compose.ui.graphics.Color

enum class AppScreen {
    LOBBY,
    DECK_PICKER,
    BATTLE
}

enum class LobbyOverlay {
    NONE,
    GACHA,
    SHOP,
    HEROES,
    GIFTCODE,
    LEADERBOARD,
    SETTINGS
}

enum class GameMode(val id: String, val label: String) {
    STORY("story", "Cốt truyện"),
    ENDLESS("endless", "Vô tận")
}

enum class DefenderKind {
    PLANT_UNIT,
    PLANT_BUILDING,
    HERO
}

enum class HeroRarity(val label: String, val color: Color) {
    RARE("RARE", Color(0xFF38BDF8)),
    EPIC("EPIC", Color(0xFFA855F7)),
    LEGENDARY("LEGENDARY", Color(0xFFFACC15)),
    MYTHIC("MYTHIC", Color(0xFFFB923C))
}

data class DefenderDef(
    val id: String,
    val type: String,
    val name: String,
    val shortName: String,
    val kind: DefenderKind,
    val costGold: Int,
    val cooldownSec: Float,
    val reqLevel: Int = 1,
    val maxHp: Float,
    val dmg: Float,
    val attackRateSec: Float,
    val rangeCols: Float,
    val spriteIdle0: String,
    val spriteIdle1: String,
    val cardSprite: String,
    val desc: String,
    val isSlowing: Boolean = false,
    val isPiercing: Boolean = false,
    val isExplosive: Boolean = false,
    val isMine: Boolean = false,
    val isIceWave: Boolean = false,
    val isChomper: Boolean = false,
    val goldPerSec: Float = 0f,
    val projSprite: String? = null,
    val tintColor: Color = Color(0xFF4ADE80),
    // Hero-specific metadata
    val isHero: Boolean = false,
    val spritePrefix: String = "",
    val heroRarity: HeroRarity = HeroRarity.RARE,
    val power: Int = 0,
    val skillLabel: String = "",
    val skillMult: Float = 2.0f,
    val skillCooldown: Float = 8.0f,
    val skillFx: String = "",
    val atkFx: String = "",
    val ringFx: String = "",
    val stunSec: Float = 0f,
    val gachaRate: Float = 0f,
    val accentHex: Color = Color(0xFFFACC15),
    val idleFrames: Int = 4,
    val atkFrames: Int = 4,
    val skillFrames: Int = 3
)

data class ZombieDef(
    val type: String,
    val name: String,
    val hp: Float,
    val speedColsPerSec: Float,
    val dps: Float,
    val rewardGold: Int,
    val rewardDiamond: Int = 0,
    val rewardScore: Int,
    val minDay: Int,
    val sprite0: String,
    val sprite1: String,
    val radiusScale: Float = 1f,
    val isRanged: Boolean = false,
    val isStealth: Boolean = false,
    val isBoss: Boolean = false,
    val regenPerSec: Float = 0f,
    val auraColor: Color? = null
)

data class TechDef(
    val id: String,
    val name: String,
    val desc: String,
    val costGold: Int,
    val costDiamond: Int,
    val requires: List<String> = emptyList(),
    val accentColor: Color
)

data class GiftCodeEntry(
    val code: String,
    val coins: Int,
    val gems: Int,
    val heroId: String? = null,
    val label: String
)

data class LeaderboardEntry(
    val username: String,
    val mode: String,
    val score: Int,
    val day: Int,
    val timestamp: Long
)

data class GachaPullResult(
    val heroId: String?,
    val heroName: String?,
    val heroCardSprite: String?,
    val rarity: HeroRarity?,
    val isNew: Boolean,
    val refundCoins: Int,
    val pityUsed: Boolean
)

data class PlayerProfile(
    val username: String = "Chỉ huy MUOP",
    val coins: Int = 5000,
    val gems: Int = 15,
    val pityCount: Int = 0,
    val unlockedHeroes: Set<String> = setOf("straw_hero"),
    val heroLevels: Map<String, Int> = mapOf("straw_hero" to 1),
    val redeemedCodes: Set<String> = emptySet(),
    val soundEnabled: Boolean = true,
    val preferredSpeed: Int = 1,
    val preferredDeck: List<String> = listOf(
        "solar_blossom", "leaf_cannon", "iron_shield_nut",
        "frost_fern", "potato_mine", "flame_pepper",
        "straw_hero", "cherry_bomb"
    )
)

data class PlacedDefender(
    val uid: Long,
    val defId: String,
    val lane: Int,
    val col: Int,
    var level: Int = 1,
    var hp: Float,
    var maxHp: Float,
    var atkTimer: Float = 0f,
    var prodTimer: Float = 0f,
    var skillTimer: Float = 4.5f,
    var animState: String = "idle",
    var animTimer: Float = 0f,
    var hitFlash: Float = 0f,
    var skillFlash: Float = 0f,
    var isArmed: Boolean = false
)

data class ZombieEntity(
    val uid: Long,
    val type: String,
    val lane: Int,
    var xCol: Float, // 0f = left bunker edge, 9f = right spawn edge
    var hp: Float,
    val maxHp: Float,
    var slowTimer: Float = 0f,
    var stunTimer: Float = 0f,
    var hitFlash: Float = 0f,
    var animTime: Float = 0f,
    var attackTimer: Float = 0f,
    var revealed: Boolean = true
)

data class Projectile(
    val uid: Long,
    val lane: Int,
    var xCol: Float,
    val speedColsPerSec: Float,
    val dmg: Float,
    val isZombieShot: Boolean = false,
    val isSlowing: Boolean = false,
    val isPiercing: Boolean = false,
    val stunSec: Float = 0f,
    val spriteKey: String?,
    val tintColor: Color,
    val hitZombieIds: MutableSet<Long> = mutableSetOf(),
    var scale: Float = 1f
)

data class FxBurst(
    val uid: Long,
    val xCol: Float,
    val lane: Float,
    val spriteKey: String?,
    val color: Color,
    var age: Float = 0f,
    val duration: Float = 0.45f,
    val startScale: Float = 0.5f,
    val endScale: Float = 1.6f
)

data class FloatingText(
    val uid: Long,
    val xCol: Float,
    val lane: Float,
    val text: String,
    val color: Color,
    var age: Float = 0f,
    val duration: Float = 0.95f,
    val isBig: Boolean = false
)

data class ResourcePickup(
    val uid: Long,
    val xCol: Float,
    val lane: Float,
    val gold: Int = 0,
    val diamond: Int = 0,
    var age: Float = 0f
)

data class LaneSweeper(
    val lane: Int,
    var xCol: Float = -0.35f,
    var triggered: Boolean = false,
    var finished: Boolean = false
)

data class BattleResult(
    val victory: Boolean,
    val mode: GameMode,
    val dayReached: Int,
    val score: Int,
    val kills: Int,
    val bossKills: Int,
    val earnedLobbyCoins: Int,
    val earnedLobbyGems: Int
)

data class BattleUiSnapshot(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val speed: Int = 1,
    val mode: GameMode = GameMode.STORY,
    val day: Int = 1,
    val wavePhase: Boolean = false,
    val waveTimer: Float = 0f,
    val waveRemaining: Int = 0,
    val zombiesAlive: Int = 0,
    val gold: Int = 250,
    val diamonds: Int = 4,
    val baseHp: Float = 100f,
    val maxBaseHp: Float = 100f,
    val score: Int = 0,
    val kills: Int = 0,
    val bossKills: Int = 0,
    val deckIds: List<String> = emptyList(),
    val selectedCardId: String? = null,
    val shovelActive: Boolean = false,
    val cardCooldowns: Map<String, Float> = emptyMap(),
    val selectedDefender: PlacedDefender? = null,
    val researchedTechs: Set<String> = emptySet(),
    val activeBannerText: String? = null,
    val endResult: BattleResult? = null,
    val deployedCount: Int = 0,
    val maxDeploy: Int = 30
)
