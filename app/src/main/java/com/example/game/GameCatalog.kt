package com.example.game

import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.roundToInt

object GameCatalog {

    const val GRID_COLS = 9
    const val GRID_LANES = 5
    const val MAX_DECK_SLOTS = 8
    const val STORY_VICTORY_DAY = 10

    const val GACHA_PULL_COST_COINS = 1500
    const val GACHA_PULL_COST_GEMS = 2
    const val GACHA_MISS_COINS = 120
    const val GACHA_PITY_LIMIT = 30
    private const val PRICE_PER_POWER = 500

    val DEFENDERS: List<DefenderDef> = listOf(
        // --- 12 PvZ Defense Plants ---
        DefenderDef(
            id = "solar_blossom", type = "gold_mine",
            name = "Hướng Dương Pixel", shortName = "Hướng D.",
            kind = DefenderKind.PLANT_BUILDING, costGold = 50, cooldownSec = 3.5f,
            maxHp = 280f, dmg = 0f, attackRateSec = 0f, rangeCols = 0f,
            spriteIdle0 = "p_solar_0", spriteIdle1 = "p_solar_1", cardSprite = "p_solar_0",
            desc = "Tạo 25 xu mỗi chu kỳ để mở rộng phòng tuyến.",
            goldPerSec = 5.5f, tintColor = Color(0xFFFACC15)
        ),
        DefenderDef(
            id = "leaf_cannon", type = "infantry",
            name = "Bắn Đậu Pixel", shortName = "Bắn Đậu",
            kind = DefenderKind.PLANT_UNIT, costGold = 100, cooldownSec = 2.8f,
            maxHp = 190f, dmg = 24f, attackRateSec = 1.05f, rangeCols = 9f,
            spriteIdle0 = "p_leaf_0", spriteIdle1 = "p_leaf_1", cardSprite = "p_leaf_0",
            desc = "Bắn đậu liên thanh ổn định dọc theo làn cỏ.",
            projSprite = "fx_pea", tintColor = Color(0xFF4ADE80)
        ),
        DefenderDef(
            id = "iron_shield_nut", type = "wall_concrete",
            name = "Hạt Dẻ Khiên", shortName = "Hạt Dẻ",
            kind = DefenderKind.PLANT_BUILDING, costGold = 50, cooldownSec = 6.0f,
            maxHp = 950f, dmg = 0f, attackRateSec = 0f, rangeCols = 0f,
            spriteIdle0 = "p_nut_0", spriteIdle1 = "p_nut_1", cardSprite = "p_nut_0",
            desc = "Lá chắn siêu trâu chặn đứng bầy zombie.",
            tintColor = Color(0xFFD97706)
        ),
        DefenderDef(
            id = "potato_mine", type = "trench",
            name = "Mìn Khoai Tây", shortName = "Mìn Khoai",
            kind = DefenderKind.PLANT_BUILDING, costGold = 25, cooldownSec = 6.0f,
            maxHp = 220f, dmg = 260f, attackRateSec = 0f, rangeCols = 1.2f,
            spriteIdle0 = "p_potato", spriteIdle1 = "p_potato", cardSprite = "p_potato",
            desc = "Cài mìn giá rẻ, nổ tung zombie đầu tiên chạm vào.",
            isMine = true, isExplosive = true, tintColor = Color(0xFFFB923C)
        ),
        DefenderDef(
            id = "puff_shroom", type = "scout",
            name = "Nấm Nhỏ Pixel", shortName = "Nấm Nhỏ",
            kind = DefenderKind.PLANT_UNIT, costGold = 25, cooldownSec = 3.0f,
            maxHp = 130f, dmg = 16f, attackRateSec = 0.88f, rangeCols = 4.2f,
            spriteIdle0 = "p_puff", spriteIdle1 = "p_puff", cardSprite = "p_puff",
            desc = "Chi phí thấp, bắn tầm gần và soi Shadow.",
            projSprite = "fx_smoke", tintColor = Color(0xFFC084FC)
        ),
        DefenderDef(
            id = "frost_fern", type = "sniper",
            name = "Đậu Băng Pixel", shortName = "Đậu Băng",
            kind = DefenderKind.PLANT_UNIT, costGold = 175, cooldownSec = 4.5f,
            maxHp = 175f, dmg = 34f, attackRateSec = 1.1f, rangeCols = 9f,
            spriteIdle0 = "p_frost_0", spriteIdle1 = "p_frost_1", cardSprite = "p_frost_0",
            desc = "Bắn đậu băng làm chậm tốc độ zombie 45%.",
            isSlowing = true, projSprite = "fx_ice_pea", tintColor = Color(0xFF38BDF8)
        ),
        DefenderDef(
            id = "volt_cactus", type = "specops",
            name = "Xương Rồng Sét", shortName = "Rồng Sét",
            kind = DefenderKind.PLANT_UNIT, costGold = 125, cooldownSec = 5.5f,
            maxHp = 220f, dmg = 32f, attackRateSec = 0.92f, rangeCols = 9f,
            spriteIdle0 = "p_volt_0", spriteIdle1 = "p_volt_1", cardSprite = "p_volt_0",
            desc = "Bắn gai sét xuyên giáp, làm choáng ngắn.",
            isPiercing = true, stunSec = 0.35f, projSprite = "fx_thorn", tintColor = Color(0xFFA855F7)
        ),
        DefenderDef(
            id = "flame_pepper", type = "heavy",
            name = "Ớt Lửa Pixel", shortName = "Ớt Lửa",
            kind = DefenderKind.PLANT_UNIT, costGold = 150, cooldownSec = 5.5f,
            maxHp = 260f, dmg = 58f, attackRateSec = 1.25f, rangeCols = 8.5f,
            spriteIdle0 = "p_flame_0", spriteIdle1 = "p_flame_1", cardSprite = "p_flame_0",
            desc = "Hỏa lực lớn, thiêu cháy zombie giáp dày.",
            projSprite = "fx_fire", tintColor = Color(0xFFEF4444)
        ),
        DefenderDef(
            id = "fume_shroom", type = "cannon",
            name = "Nấm Khói Tím", shortName = "Nấm Khói",
            kind = DefenderKind.PLANT_BUILDING, costGold = 75, cooldownSec = 5.0f,
            maxHp = 260f, dmg = 28f, attackRateSec = 1.25f, rangeCols = 5.0f,
            spriteIdle0 = "p_fume", spriteIdle1 = "p_fume", cardSprite = "p_fume",
            desc = "Phun khói tím xuyên toàn bộ zombie trong tầm.",
            isPiercing = true, projSprite = "fx_splat_purple", tintColor = Color(0xFFC084FC)
        ),
        DefenderDef(
            id = "chomper", type = "engineer",
            name = "Cây Ăn Thịt", shortName = "Ăn Thịt",
            kind = DefenderKind.PLANT_UNIT, costGold = 150, cooldownSec = 6.5f,
            maxHp = 340f, dmg = 190f, attackRateSec = 2.6f, rangeCols = 1.8f,
            spriteIdle0 = "p_chomper", spriteIdle1 = "p_chomper", cardSprite = "p_chomper",
            desc = "Tấn công cận chiến cực mạnh, nuốt zombie yếu.",
            isChomper = true, tintColor = Color(0xFFEC4899)
        ),
        DefenderDef(
            id = "cherry_bomb", type = "emp_trap",
            name = "Bom Cherry", shortName = "Cherry",
            kind = DefenderKind.PLANT_BUILDING, costGold = 150, cooldownSec = 8.0f,
            maxHp = 100f, dmg = 460f, attackRateSec = 0f, rangeCols = 2.2f,
            spriteIdle0 = "p_cherry", spriteIdle1 = "p_cherry", cardSprite = "p_cherry",
            desc = "Phát nổ lửa diện rộng 3×3 tiêu diệt cả bầy.",
            isExplosive = true, tintColor = Color(0xFFEF4444)
        ),
        DefenderDef(
            id = "ice_shroom", type = "laser",
            name = "Nấm Băng Toàn Sân", shortName = "Nấm Băng",
            kind = DefenderKind.PLANT_BUILDING, costGold = 75, cooldownSec = 8.5f,
            maxHp = 100f, dmg = 90f, attackRateSec = 0f, rangeCols = 12f,
            spriteIdle0 = "p_ice", spriteIdle1 = "p_ice", cardSprite = "p_ice",
            desc = "Đóng băng & làm chậm toàn bộ zombie trên bản đồ.",
            isIceWave = true, tintColor = Color(0xFF38BDF8)
        ),

        // --- 6 Anime Pixel Heroes ---
        DefenderDef(
            id = "straw_hero", type = "straw_hero",
            name = "Luf.y Pixel", shortName = "Luf.y",
            kind = DefenderKind.HERO, costGold = 120, cooldownSec = 4.0f,
            maxHp = 460f, dmg = 54f, attackRateSec = 0.72f, rangeCols = 8.2f,
            spriteIdle0 = "hero_idle_0", spriteIdle1 = "hero_idle_1", cardSprite = "hero_card",
            desc = "Đấm cao su liên hoàn & tuyệt kỹ Lốc Xoáy đẩy lùi.",
            isHero = true, spritePrefix = "hero", heroRarity = HeroRarity.RARE,
            power = 100, skillLabel = "LỐC XOÁY!", skillMult = 2.2f, skillCooldown = 8.0f,
            skillFx = "fx_swirl_wind", atkFx = "fx_speed_lines", ringFx = "fx_ground_dust",
            stunSec = 0.55f, gachaRate = 8.0f, accentHex = Color(0xFFFACC15),
            idleFrames = 4, atkFrames = 4, skillFrames = 3, tintColor = Color(0xFFFACC15)
        ),
        DefenderDef(
            id = "ninja_hero", type = "ninja_hero",
            name = "Nar.u Pixel", shortName = "Nar.u",
            kind = DefenderKind.HERO, costGold = 135, cooldownSec = 4.5f,
            maxHp = 400f, dmg = 48f, attackRateSec = 0.65f, rangeCols = 9f,
            spriteIdle0 = "ninja_idle_0", spriteIdle1 = "ninja_idle_1", cardSprite = "ninja_card",
            desc = "Phi tiêu Phong Độn & tuyệt kỹ Rasengan xuyên làn.",
            isHero = true, spritePrefix = "ninja", heroRarity = HeroRarity.RARE,
            power = 130, skillLabel = "RASENGAN!", skillMult = 2.5f, skillCooldown = 7.5f,
            skillFx = "fx_ninja_rasengan", atkFx = "fx_ninja_crescent", ringFx = "fx_ninja_debris",
            stunSec = 0.65f, gachaRate = 4.5f, accentHex = Color(0xFF38BDF8),
            idleFrames = 5, atkFrames = 5, skillFrames = 4, isPiercing = true, tintColor = Color(0xFF38BDF8)
        ),
        DefenderDef(
            id = "tanjiro_hero", type = "tanjiro_hero",
            name = "Tan.j Pixel", shortName = "Tan.j",
            kind = DefenderKind.HERO, costGold = 145, cooldownSec = 4.4f,
            maxHp = 490f, dmg = 62f, attackRateSec = 0.68f, rangeCols = 8.5f,
            spriteIdle0 = "tanjiro_idle_0", spriteIdle1 = "tanjiro_idle_1", cardSprite = "tanjiro_card",
            desc = "Hơi Thở Nước & tuyệt kỹ Thủy Long làm chậm diện rộng.",
            isHero = true, spritePrefix = "tanjiro", heroRarity = HeroRarity.EPIC,
            power = 165, skillLabel = "THỦY LONG!", skillMult = 2.7f, skillCooldown = 7.4f,
            skillFx = "fx_tanjiro_dragon", atkFx = "fx_tanjiro_slash", ringFx = "fx_tanjiro_debris",
            stunSec = 0.70f, gachaRate = 2.8f, accentHex = Color(0xFF0EA5E9),
            idleFrames = 5, atkFrames = 5, skillFrames = 4, isSlowing = true, tintColor = Color(0xFF0EA5E9)
        ),
        DefenderDef(
            id = "sasuke_hero", type = "sasuke_hero",
            name = "Sas.k Pixel", shortName = "Sas.k",
            kind = DefenderKind.HERO, costGold = 155, cooldownSec = 4.8f,
            maxHp = 470f, dmg = 68f, attackRateSec = 0.66f, rangeCols = 9f,
            spriteIdle0 = "sasuke_idle_0", spriteIdle1 = "sasuke_idle_1", cardSprite = "sasuke_card",
            desc = "Kiếm Lôi & tuyệt kỹ Susanoo Lôi giật choáng cả đàn.",
            isHero = true, spritePrefix = "sasuke", heroRarity = HeroRarity.EPIC,
            power = 200, skillLabel = "SUSANOO LÔI!", skillMult = 2.9f, skillCooldown = 7.8f,
            skillFx = "fx_sasuke_burst", atkFx = "fx_sasuke_slash", ringFx = "fx_sasuke_debris",
            stunSec = 0.85f, gachaRate = 1.5f, accentHex = Color(0xFFA855F7),
            idleFrames = 5, atkFrames = 5, skillFrames = 4, isPiercing = true, tintColor = Color(0xFFA855F7)
        ),
        DefenderDef(
            id = "goku_hero", type = "goku_hero",
            name = "Gok.u Pixel", shortName = "Gok.u",
            kind = DefenderKind.HERO, costGold = 170, cooldownSec = 5.2f,
            maxHp = 610f, dmg = 84f, attackRateSec = 0.68f, rangeCols = 9f,
            spriteIdle0 = "goku_idle_0", spriteIdle1 = "goku_idle_1", cardSprite = "goku_card",
            desc = "Chiến binh Ki xanh & siêu tuyệt kỹ Kamehameha xuyên thấu.",
            isHero = true, spritePrefix = "goku", heroRarity = HeroRarity.LEGENDARY,
            power = 250, skillLabel = "KAMEHAMEHA!", skillMult = 3.2f, skillCooldown = 8.0f,
            skillFx = "fx_goku_kame", atkFx = "fx_goku_wave", ringFx = "fx_goku_debris",
            stunSec = 0.90f, gachaRate = 0.8f, accentHex = Color(0xFF38BDF8),
            idleFrames = 5, atkFrames = 5, skillFrames = 4, isPiercing = true, tintColor = Color(0xFF38BDF8)
        ),
        DefenderDef(
            id = "saitama_hero", type = "saitama_hero",
            name = "Sai.T Pixel", shortName = "Sai.T",
            kind = DefenderKind.HERO, costGold = 180, cooldownSec = 5.5f,
            maxHp = 720f, dmg = 98f, attackRateSec = 0.78f, rangeCols = 8.2f,
            spriteIdle0 = "saitama_idle_0", spriteIdle1 = "saitama_idle_1", cardSprite = "saitama_card",
            desc = "Áo choàng trắng bất bại & Đấm Nghiêm Túc hủy diệt.",
            isHero = true, spritePrefix = "saitama", heroRarity = HeroRarity.MYTHIC,
            power = 300, skillLabel = "ĐẤM NGHIÊM TÚC!", skillMult = 3.6f, skillCooldown = 8.5f,
            skillFx = "fx_sai_burst", atkFx = "fx_sai_wave", ringFx = "fx_sai_debris",
            stunSec = 1.0f, gachaRate = 0.5f, accentHex = Color(0xFFFB923C),
            idleFrames = 5, atkFrames = 5, skillFrames = 4, isPiercing = true, tintColor = Color(0xFFFB923C)
        )
    )

    val DEFENDER_BY_ID: Map<String, DefenderDef> = DEFENDERS.associateBy { it.id }
    val HEROES: List<DefenderDef> = DEFENDERS.filter { it.isHero }
    val PLANTS: List<DefenderDef> = DEFENDERS.filter { !it.isHero }

    val ZOMBIES: Map<String, ZombieDef> = listOf(
        ZombieDef("walker", "Zombie thường", 95f, 0.34f, 18f, 16, 0, 20, 1, "z_walk_0", "z_walk_1"),
        ZombieDef("runner", "Runner", 75f, 0.62f, 16f, 20, 0, 30, 2, "z_cone_0", "z_cone_1", 0.96f),
        ZombieDef("cone", "Zombie Nón", 170f, 0.32f, 22f, 24, 0, 35, 2, "z_cone_0", "z_cone_1", 1.02f),
        ZombieDef("spitter", "Spitter", 110f, 0.30f, 20f, 28, 0, 45, 3, "z_spit_0", "z_spit_1", 1.0f, isRanged = true),
        ZombieDef("bucket", "Zombie Xô", 310f, 0.28f, 26f, 36, 1, 60, 3, "z_bucket_0", "z_bucket_1", 1.06f),
        ZombieDef("shadow", "Shadow", 145f, 0.56f, 28f, 34, 1, 70, 4, "z_walk_0", "z_walk_1", 0.95f, isStealth = true, auraColor = Color(0xFF6366F1)),
        ZombieDef("brute", "Brute", 360f, 0.26f, 46f, 42, 1, 80, 4, "z_bucket_0", "z_bucket_1", 1.15f, auraColor = Color(0xFFEA580C)),
        ZombieDef("tank", "Tank Cơ Khí", 480f, 0.22f, 38f, 52, 2, 110, 5, "z_mech_0", "z_mech_1", 1.22f),
        ZombieDef("mutant", "Mutant", 440f, 0.36f, 40f, 58, 2, 125, 6, "z_spit_0", "z_spit_1", 1.18f, regenPerSec = 9f, auraColor = Color(0xFFC084FC)),
        ZombieDef("boss", "ZOMBIE BOSS", 2200f, 0.19f, 95f, 260, 15, 600, 5, "z_boss_0", "z_boss_1", 1.55f, isBoss = true, auraColor = Color(0xFFEF4444))
    ).associateBy { it.type }

    val TECHS: List<TechDef> = listOf(
        TechDef("tech_def", "Công nghệ Phòng thủ", "+25% Máu tối đa cho toàn bộ cây & anh hùng.", 120, 2, accentColor = Color(0xFF10B981)),
        TechDef("tech_mil", "Công nghệ Quân sự", "+22% Sát thương toàn đội hình chiến đấu.", 140, 3, accentColor = Color(0xFFEF4444)),
        TechDef("tech_energy", "Công nghệ Năng lượng", "+30% Xu rơi ra từ Hướng Dương & tiêu diệt.", 150, 3, accentColor = Color(0xFFFACC15)),
        TechDef("tech_build", "Công nghệ Xây dựng", "Giảm 15% chi phí đặt cây & nâng cấp.", 130, 2, accentColor = Color(0xFF38BDF8)),
        TechDef("tech_radar", "Radar Phát Hiện", "Tự động soi rõ Zombie Shadow trên toàn sân.", 140, 2, accentColor = Color(0xFFA855F7)),
        TechDef("tech_antivirus", "Huyết Thanh M-ZERO", "+35% sát thương lên Boss & hồi đầy máu pháo đài.", 380, 10, requires = listOf("tech_mil", "tech_energy"), accentColor = Color(0xFF4ADE80))
    )

    val GIFT_CODES: List<GiftCodeEntry> = listOf(
        GiftCodeEntry("MUOP2027", coins = 2000, gems = 5, label = "Quà tân thủ MUOP"),
        GiftCodeEntry("FORTRESS", coins = 3000, gems = 8, label = "Tiếp tế Pháo đài"),
        GiftCodeEntry("ANIMEVIP", coins = 1500, gems = 10, heroId = "ninja_hero", label = "Triệu hồi Nar.u Pixel")
    )

    /** Progressive power-based shop pricing matching original formula */
    fun getHeroShopPrice(hero: DefenderDef): Int {
        val base100 = PRICE_PER_POWER * 100.0
        val t = max(0, hero.power) / 100.0
        val raw = base100 * t * (t + 1.0) / 2.0
        return max(500, ((raw / 500.0).roundToInt() * 500))
    }

    fun getUpgradeCost(def: DefenderDef, currentLevel: Int): Int {
        val base = max(40, def.costGold)
        return (base * (0.7 + currentLevel * 0.55)).roundToInt()
    }

    fun formatCompact(value: Int): String {
        return when {
            value >= 1_000_000 -> String.format("%.1fM", value / 1_000_000f)
            value >= 10_000 -> String.format("%.1fK", value / 1_000f)
            else -> "%,d".format(value)
        }
    }
}
