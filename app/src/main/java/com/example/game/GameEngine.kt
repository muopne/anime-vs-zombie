package com.example.game

import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

class GameEngine {

    private var nextUid = 1L
    private fun newId(): Long = nextUid++

    // Live mutable collections read by GameRenderer every frame
    val defenders = mutableListOf<PlacedDefender>()
    val zombies = mutableListOf<ZombieEntity>()
    val projectiles = mutableListOf<Projectile>()
    val fxBursts = mutableListOf<FxBurst>()
    val floatingTexts = mutableListOf<FloatingText>()
    val pickups = mutableListOf<ResourcePickup>()
    val sweepers = mutableListOf<LaneSweeper>()

    var worldTime: Float = 0f
        private set
    var screenShake: Float = 0f
        private set

    // Match state
    var mode: GameMode = GameMode.STORY
    var isRunning: Boolean = false
    var isPaused: Boolean = false
    var speed: Int = 1
    var day: Int = 1
    var wavePhase: Boolean = false
    var waveTimer: Float = 7f
    var waveSpawnQueue = mutableListOf<String>()
    var spawnIntervalTimer: Float = 0f
    var passiveGoldTimer: Float = 0f
    var bannerText: String? = null
    var bannerTimer: Float = 0f

    var gold: Int = 300
    var diamonds: Int = 4
    var baseHp: Float = 100f
    var maxBaseHp: Float = 100f
    var score: Int = 0
    var kills: Int = 0
    var bossKills: Int = 0

    var deckIds: List<String> = emptyList()
    var selectedCardId: String? = null
    var shovelActive: Boolean = false
    var selectedDefenderUid: Long? = null
    val cardCooldowns = mutableMapOf<String, Float>()
    val researchedTechs = mutableSetOf<String>()
    var heroLevels: Map<String, Int> = emptyMap()
    var endResult: BattleResult? = null

    fun startNewMatch(
        mode: GameMode,
        deck: List<String>,
        heroLevels: Map<String, Int>,
        preferredSpeed: Int
    ) {
        this.mode = mode
        this.deckIds = deck.take(GameCatalog.MAX_DECK_SLOTS)
        this.heroLevels = heroLevels
        this.speed = preferredSpeed.coerceIn(1, 2)
        this.isRunning = true
        this.isPaused = false
        this.day = 1
        this.wavePhase = false
        this.waveTimer = 7.5f
        this.gold = 300
        this.diamonds = 4
        this.baseHp = 100f
        this.maxBaseHp = 100f
        this.score = 0
        this.kills = 0
        this.bossKills = 0
        this.selectedCardId = this.deckIds.firstOrNull()
        this.shovelActive = false
        this.selectedDefenderUid = null
        this.endResult = null
        this.screenShake = 0f
        this.worldTime = 0f

        defenders.clear()
        zombies.clear()
        projectiles.clear()
        fxBursts.clear()
        floatingTexts.clear()
        pickups.clear()
        waveSpawnQueue.clear()
        cardCooldowns.clear()
        researchedTechs.clear()
        sweepers.clear()
        for (lane in 0 until GameCatalog.GRID_LANES) {
            sweepers.add(LaneSweeper(lane = lane))
        }
        showBanner("NGÀY 1 — CHUẨN BỊ PHÒNG TUYẾN!", 2.6f)
    }

    fun getEffectiveCost(def: DefenderDef): Int {
        val discount = if (researchedTechs.contains("tech_build")) 0.85f else 1f
        return max(15, (def.costGold * discount).roundToInt())
    }

    fun getEffectiveDmg(def: DefenderDef, level: Int): Float {
        val heroBonus = if (def.isHero) 1f + ((heroLevels[def.id] ?: 1) - 1) * 0.14f else 1f
        val techBonus = if (researchedTechs.contains("tech_mil")) 1.22f else 1f
        return def.dmg * (1f + (level - 1) * 0.30f) * heroBonus * techBonus
    }

    fun getEffectiveMaxHp(def: DefenderDef, level: Int): Float {
        val heroBonus = if (def.isHero) 1f + ((heroLevels[def.id] ?: 1) - 1) * 0.12f else 1f
        val techBonus = if (researchedTechs.contains("tech_def")) 1.25f else 1f
        return def.maxHp * (1f + (level - 1) * 0.28f) * heroBonus * techBonus
    }

    fun getMaxDeploy(): Int = 30 + (day - 1) * 3

    fun triggerWaveNow() {
        if (!isRunning || isPaused || endResult != null || wavePhase) return
        gold += 30
        score += 25
        floatingTexts.add(FloatingText(newId(), 1.2f, 0.5f, "+30 XU SỚM", Color(0xFFFACC15), isBig = true))
        startWave()
    }

    private fun startWave() {
        wavePhase = true
        waveSpawnQueue.clear()
        val count = (5 + day * 3 + if (mode == GameMode.ENDLESS) (day * 1.2f).toInt() else 0)
            .coerceAtMost(48)
        val pool = GameCatalog.ZOMBIES.values.filter { !it.isBoss && it.minDay <= day }.map { it.type }
        val safePool = if (pool.isNotEmpty()) pool else listOf("walker")
        for (i in 0 until count) {
            waveSpawnQueue.add(safePool[Random.nextInt(safePool.size)])
        }
        if (day % 5 == 0 || (mode == GameMode.STORY && day == GameCatalog.STORY_VICTORY_DAY)) {
            waveSpawnQueue.add("boss")
            showBanner("⚠️ ĐỢT $day — ZOMBIE BOSS XUẤT HIỆN!", 3.0f)
        } else {
            showBanner("☠️ ĐỢT ZOMBIE NGÀY $day BẮT ĐẦU!", 2.4f)
        }
        spawnIntervalTimer = 0.4f
    }

    private fun spawnZombie(type: String) {
        val def = GameCatalog.ZOMBIES[type] ?: return
        val lane = Random.nextInt(GameCatalog.GRID_LANES)
        val dayScale = 1f + (day - 1) * (if (mode == GameMode.ENDLESS) 0.24f else 0.17f)
        val maxHp = def.hp * dayScale
        zombies.add(
            ZombieEntity(
                uid = newId(),
                type = type,
                lane = lane,
                xCol = GameCatalog.GRID_COLS + 0.18f + Random.nextFloat() * 0.35f,
                hp = maxHp,
                maxHp = maxHp,
                revealed = !def.isStealth || researchedTechs.contains("tech_radar")
            )
        )
    }

    fun selectCard(cardId: String?) {
        if (selectedCardId == cardId) {
            selectedCardId = null
        } else {
            selectedCardId = cardId
            shovelActive = false
            selectedDefenderUid = null
        }
    }

    fun toggleShovel() {
        shovelActive = !shovelActive
        if (shovelActive) {
            selectedCardId = null
            selectedDefenderUid = null
        }
    }

    fun tapGridCell(lane: Int, col: Int): Boolean {
        if (!isRunning || isPaused || endResult != null) return false
        if (lane !in 0 until GameCatalog.GRID_LANES || col !in 0 until GameCatalog.GRID_COLS) return false

        val existing = defenders.find { it.lane == lane && it.col == col }

        if (shovelActive) {
            if (existing != null) {
                val def = GameCatalog.DEFENDER_BY_ID[existing.defId]
                val refund = ((def?.costGold ?: 40) * 0.65f).roundToInt()
                gold += refund
                defenders.remove(existing)
                if (selectedDefenderUid == existing.uid) selectedDefenderUid = null
                floatingTexts.add(FloatingText(newId(), col + 0.5f, lane + 0.3f, "+$refund XU", Color(0xFFFACC15)))
                fxBursts.add(FxBurst(newId(), col + 0.5f, lane + 0.5f, "fx_smoke", Color(0xFF94A3B8), duration = 0.35f))
                return true
            }
            return false
        }

        val cardId = selectedCardId
        if (cardId != null) {
            val def = GameCatalog.DEFENDER_BY_ID[cardId] ?: return false
            if (existing != null) {
                selectedDefenderUid = existing.uid
                selectedCardId = null
                return true
            }
            val cd = cardCooldowns[cardId] ?: 0f
            val cost = getEffectiveCost(def)
            if (cd > 0f || gold < cost || defenders.size >= getMaxDeploy()) {
                return false
            }
            gold -= cost
            cardCooldowns[cardId] = def.cooldownSec
            val maxHp = getEffectiveMaxHp(def, 1)
            val placed = PlacedDefender(
                uid = newId(),
                defId = def.id,
                lane = lane,
                col = col,
                level = 1,
                hp = maxHp,
                maxHp = maxHp,
                skillTimer = if (def.isHero) 4.0f else 0f,
                prodTimer = if (def.goldPerSec > 0f) 2.5f else 0f,
                isArmed = def.isMine
            )
            // Instant-use plants trigger immediately
            if (def.isExplosive && !def.isMine) {
                triggerCherryBomb(lane, col, def)
                return true
            }
            if (def.isIceWave) {
                triggerIceWave(def)
                return true
            }
            defenders.add(placed)
            selectedDefenderUid = null
            fxBursts.add(FxBurst(newId(), col + 0.5f, lane + 0.5f, "fx_smoke", def.tintColor, duration = 0.30f, startScale = 0.4f, endScale = 1.2f))
            return true
        }

        // Otherwise inspect/deselect
        selectedDefenderUid = existing?.uid
        return existing != null
    }

    fun tryCollectPickup(xCol: Float, laneFloat: Float): Boolean {
        val hit = pickups.find { abs(it.xCol - xCol) < 0.85f && abs(it.lane - laneFloat) < 0.85f }
            ?: return false
        collectPickup(hit)
        return true
    }

    private fun collectPickup(p: ResourcePickup) {
        pickups.remove(p)
        if (p.gold > 0) {
            gold += p.gold
            floatingTexts.add(FloatingText(newId(), p.xCol, p.lane - 0.15f, "+${p.gold} XU", Color(0xFFFACC15)))
        }
        if (p.diamond > 0) {
            diamonds += p.diamond
            floatingTexts.add(FloatingText(newId(), p.xCol, p.lane - 0.3f, "+${p.diamond} KC", Color(0xFF38BDF8)))
        }
    }

    fun upgradeSelectedDefender(): Boolean {
        val uid = selectedDefenderUid ?: return false
        val d = defenders.find { it.uid == uid } ?: return false
        val def = GameCatalog.DEFENDER_BY_ID[d.defId] ?: return false
        if (d.level >= 5) return false
        val discount = if (researchedTechs.contains("tech_build")) 0.85f else 1f
        val cost = (GameCatalog.getUpgradeCost(def, d.level) * discount).roundToInt()
        if (gold < cost) return false
        gold -= cost
        d.level += 1
        val newMaxHp = getEffectiveMaxHp(def, d.level)
        val hpGain = newMaxHp - d.maxHp
        d.maxHp = newMaxHp
        d.hp = min(newMaxHp, d.hp + max(hpGain, newMaxHp * 0.35f))
        floatingTexts.add(FloatingText(newId(), d.col + 0.5f, d.lane + 0.15f, "LV.${d.level}!", Color(0xFFFACC15), isBig = true))
        fxBursts.add(FxBurst(newId(), d.col + 0.5f, d.lane + 0.5f, "fx_ground_dust", Color(0xFFFACC15), duration = 0.45f, startScale = 0.5f, endScale = 1.6f))
        return true
    }

    fun sellSelectedDefender(): Boolean {
        val uid = selectedDefenderUid ?: return false
        val d = defenders.find { it.uid == uid } ?: return false
        val def = GameCatalog.DEFENDER_BY_ID[d.defId] ?: return false
        val refund = (def.costGold * (0.65f + (d.level - 1) * 0.35f)).roundToInt()
        gold += refund
        defenders.remove(d)
        selectedDefenderUid = null
        floatingTexts.add(FloatingText(newId(), d.col + 0.5f, d.lane + 0.2f, "+$refund XU", Color(0xFFFACC15)))
        return true
    }

    fun researchTech(techId: String): Boolean {
        val tech = GameCatalog.TECHS.find { it.id == techId } ?: return false
        if (researchedTechs.contains(techId)) return false
        if (tech.requires.any { !researchedTechs.contains(it) }) return false
        if (gold < tech.costGold || diamonds < tech.costDiamond) return false
        gold -= tech.costGold
        diamonds -= tech.costDiamond
        researchedTechs.add(techId)
        if (techId == "tech_def") {
            defenders.forEach { d ->
                val def = GameCatalog.DEFENDER_BY_ID[d.defId] ?: return@forEach
                val newMax = getEffectiveMaxHp(def, d.level)
                val diff = newMax - d.maxHp
                d.maxHp = newMax
                d.hp = min(newMax, d.hp + max(0f, diff))
            }
        } else if (techId == "tech_radar") {
            zombies.forEach { it.revealed = true }
        } else if (techId == "tech_antivirus") {
            baseHp = maxBaseHp
        }
        showBanner("🔬 ĐÃ NGHIÊN CỨU: ${tech.name.uppercase()}!", 2.5f)
        score += 120
        return true
    }

    private fun triggerCherryBomb(lane: Int, col: Int, def: DefenderDef) {
        val dmg = getEffectiveDmg(def, 1)
        screenShake = 0.35f
        fxBursts.add(FxBurst(newId(), col + 0.5f, lane + 0.5f, "fx_explosion", Color(0xFFEF4444), duration = 0.65f, startScale = 0.6f, endScale = 2.8f))
        floatingTexts.add(FloatingText(newId(), col + 0.5f, lane + 0.2f, "BOOM!", Color(0xFFFB923C), isBig = true))
        val hits = zombies.filter { abs(it.lane - lane) <= 1 && abs(it.xCol - (col + 0.5f)) <= 2.2f }
        for (z in hits) {
            damageZombie(z, dmg)
        }
    }

    private fun triggerIceWave(def: DefenderDef) {
        val dmg = getEffectiveDmg(def, 1)
        screenShake = 0.18f
        fxBursts.add(FxBurst(newId(), 4.5f, 2.5f, "fx_ice_wave", Color(0xFF38BDF8), duration = 0.75f, startScale = 0.8f, endScale = 4.6f))
        floatingTexts.add(FloatingText(newId(), 4.5f, 1.5f, "ĐÓNG BĂNG!", Color(0xFF38BDF8), isBig = true))
        for (z in zombies.toList()) {
            z.slowTimer = max(z.slowTimer, 6.5f)
            z.stunTimer = max(z.stunTimer, 1.8f)
            damageZombie(z, dmg)
        }
    }

    private fun damageZombie(z: ZombieEntity, rawDmg: Float) {
        val def = GameCatalog.ZOMBIES[z.type] ?: return
        val bossBonus = if (def.isBoss && researchedTechs.contains("tech_antivirus")) 1.35f else 1f
        val dmg = rawDmg * bossBonus
        z.hp -= dmg
        z.hitFlash = 0.12f
        if (z.hp <= 0f) {
            z.hp = 0f
        }
    }

    private fun showBanner(text: String, duration: Float) {
        bannerText = text
        bannerTimer = duration
    }

    fun step(rawDt: Float) {
        if (!isRunning || isPaused || endResult != null) return
        val dt = (rawDt.coerceIn(0f, 0.05f)) * speed
        worldTime += dt

        if (screenShake > 0f) screenShake = max(0f, screenShake - dt * 1.4f)
        if (bannerTimer > 0f) {
            bannerTimer -= dt
            if (bannerTimer <= 0f) bannerText = null
        }

        // Card cooldowns
        val keys = cardCooldowns.keys.toList()
        for (k in keys) {
            val v = (cardCooldowns[k] ?: 0f) - dt
            if (v <= 0f) cardCooldowns.remove(k) else cardCooldowns[k] = v
        }

        // Passive gold income
        passiveGoldTimer += dt
        if (passiveGoldTimer >= 4.0f) {
            passiveGoldTimer = 0f
            gold += 15
        }

        // Wave progression
        if (!wavePhase) {
            waveTimer -= dt
            if (waveTimer <= 0f) {
                startWave()
            }
        } else {
            if (waveSpawnQueue.isNotEmpty()) {
                spawnIntervalTimer -= dt
                if (spawnIntervalTimer <= 0f) {
                    val nextType = waveSpawnQueue.removeAt(0)
                    spawnZombie(nextType)
                    spawnIntervalTimer = (1.55f - day * 0.06f).coerceIn(0.45f, 1.55f)
                }
            } else if (zombies.isEmpty()) {
                // Day cleared!
                val clearGold = 60 + day * 20
                val clearGem = if (day % 2 == 0) 2 else 1
                gold += clearGold
                diamonds += clearGem
                score += 150 + day * 40
                floatingTexts.add(
                    FloatingText(newId(), 4.5f, 2.2f, "NGÀY $day HOÀN THÀNH +$clearGold XU!", Color(0xFF4ADE80), isBig = true, duration = 1.6f)
                )
                if (mode == GameMode.STORY && day >= GameCatalog.STORY_VICTORY_DAY) {
                    finishBattle(victory = true)
                    return
                }
                day += 1
                wavePhase = false
                waveTimer = 7.0f
                showBanner("NGÀY $day — CHUẨN BỊ ĐỢT MỚI", 2.5f)
            }
        }

        // Update defenders
        val defendersToRemove = mutableListOf<Long>()
        for (d in defenders.toList()) {
            val def = GameCatalog.DEFENDER_BY_ID[d.defId] ?: continue
            if (d.hitFlash > 0f) d.hitFlash = max(0f, d.hitFlash - dt)
            if (d.skillFlash > 0f) d.skillFlash = max(0f, d.skillFlash - dt)
            d.animTimer += dt

            if (d.hp <= 0f) {
                defendersToRemove.add(d.uid)
                continue
            }

            // Gold production (Solar Blossom)
            if (def.goldPerSec > 0f) {
                d.prodTimer -= dt
                if (d.prodTimer <= 0f) {
                    val energyMult = if (researchedTechs.contains("tech_energy")) 1.3f else 1f
                    val produced = (25f * (1f + (d.level - 1) * 0.25f) * energyMult).roundToInt()
                    pickups.add(ResourcePickup(newId(), d.col + 0.5f + (Random.nextFloat() - 0.5f) * 0.25f, d.lane + 0.55f, gold = produced))
                    d.prodTimer = 4.6f
                    d.skillFlash = 0.25f
                }
            }

            // Potato Mine armed check
            if (def.isMine && d.isArmed) {
                val triggered = zombies.any { it.lane == d.lane && abs(it.xCol - (d.col + 0.5f)) < 0.72f }
                if (triggered) {
                    val dmg = getEffectiveDmg(def, d.level)
                    fxBursts.add(FxBurst(newId(), d.col + 0.5f, d.lane + 0.5f, "fx_explosion", Color(0xFFFB923C), duration = 0.5f, startScale = 0.5f, endScale = 1.9f))
                    zombies.filter { it.lane == d.lane && abs(it.xCol - (d.col + 0.5f)) < 1.3f }
                        .forEach { damageZombie(it, dmg) }
                    floatingTexts.add(FloatingText(newId(), d.col + 0.5f, d.lane + 0.2f, "BÙM!", Color(0xFFFB923C), isBig = true))
                    screenShake = 0.22f
                    defendersToRemove.add(d.uid)
                }
                continue
            }

            // Combat target check
            if (def.dmg > 0f && def.attackRateSec > 0f) {
                val target = zombies
                    .filter {
                        it.lane == d.lane &&
                            it.xCol >= d.col - 0.1f &&
                            it.xCol <= d.col + def.rangeCols + 0.4f &&
                            it.hp > 0f
                    }
                    .minByOrNull { it.xCol }

                // Hero special skill auto-cast when target in lane!
                if (def.isHero) {
                    d.skillTimer -= dt
                    if (d.skillTimer <= 0f && target != null) {
                        val skillDmg = getEffectiveDmg(def, d.level) * def.skillMult
                        d.skillTimer = def.skillCooldown
                        d.animState = "skill"
                        d.animTimer = 0f
                        d.skillFlash = 0.55f
                        screenShake = 0.26f
                        floatingTexts.add(
                            FloatingText(newId(), d.col + 0.5f, d.lane + 0.05f, def.skillLabel, def.accentHex, isBig = true, duration = 1.2f)
                        )
                        fxBursts.add(FxBurst(newId(), d.col + 1.2f, d.lane + 0.5f, def.skillFx, def.accentHex, duration = 0.65f, startScale = 0.8f, endScale = 2.5f))
                        // Pierce entire lane!
                        zombies.filter { it.lane == d.lane && it.xCol >= d.col - 0.2f }.forEach { z ->
                            damageZombie(z, skillDmg)
                            z.stunTimer = max(z.stunTimer, def.stunSec)
                            if (def.isSlowing) z.slowTimer = max(z.slowTimer, 4.0f)
                            z.xCol = min(GameCatalog.GRID_COLS + 0.2f, z.xCol + 0.42f)
                        }
                        continue
                    }
                }

                d.atkTimer -= dt
                if (target != null && d.atkTimer <= 0f) {
                    val dmg = getEffectiveDmg(def, d.level)
                    d.atkTimer = def.attackRateSec
                    d.animState = "attack"
                    d.animTimer = 0f
                    if (def.isChomper) {
                        damageZombie(target, dmg)
                        fxBursts.add(FxBurst(newId(), target.xCol, target.lane + 0.5f, "fx_splat_green", Color(0xFFEC4899), duration = 0.4f))
                    } else {
                        projectiles.add(
                            Projectile(
                                uid = newId(),
                                lane = d.lane,
                                xCol = d.col + 0.72f,
                                speedColsPerSec = if (def.isHero) 7.4f else 5.8f,
                                dmg = dmg,
                                isSlowing = def.isSlowing,
                                isPiercing = def.isPiercing,
                                stunSec = if (def.isHero) 0.15f else def.stunSec,
                                spriteKey = if (def.isHero) def.atkFx else def.projSprite,
                                tintColor = def.tintColor,
                                scale = if (def.isHero) 1.35f else 1.0f
                            )
                        )
                    }
                } else if (target == null && d.animTimer > 0.6f) {
                    d.animState = "idle"
                }
            }
        }
        defenders.removeAll { it.uid in defendersToRemove }
        if (selectedDefenderUid in defendersToRemove) selectedDefenderUid = null

        // Update projectiles
        val projToRemove = mutableListOf<Long>()
        for (p in projectiles.toList()) {
            p.xCol += p.speedColsPerSec * dt
            if (p.xCol > GameCatalog.GRID_COLS + 0.6f || p.xCol < -0.5f) {
                projToRemove.add(p.uid)
                continue
            }
            if (p.isZombieShot) {
                val target = defenders.find { it.lane == p.lane && abs((it.col + 0.5f) - p.xCol) < 0.45f }
                if (target != null) {
                    target.hp -= p.dmg
                    target.hitFlash = 0.14f
                    fxBursts.add(FxBurst(newId(), p.xCol, p.lane + 0.5f, "fx_splat_green", Color(0xFFA3E635), duration = 0.25f))
                    projToRemove.add(p.uid)
                }
            } else {
                val hitZombies = zombies.filter {
                    it.lane == p.lane &&
                        it.hp > 0f &&
                        abs(it.xCol - p.xCol) < 0.48f &&
                        !p.hitZombieIds.contains(it.uid)
                }
                if (hitZombies.isNotEmpty()) {
                    val z = hitZombies.first()
                    p.hitZombieIds.add(z.uid)
                    damageZombie(z, p.dmg)
                    if (p.isSlowing) z.slowTimer = max(z.slowTimer, 3.2f)
                    if (p.stunSec > 0f) z.stunTimer = max(z.stunTimer, p.stunSec)
                    fxBursts.add(
                        FxBurst(
                            newId(), z.xCol, z.lane + 0.5f,
                            if (p.isSlowing) "fx_ice_pea" else "fx_splat_green",
                            p.tintColor, duration = 0.22f, startScale = 0.5f, endScale = 1.1f
                        )
                    )
                    if (!p.isPiercing) {
                        projToRemove.add(p.uid)
                    }
                }
            }
        }
        projectiles.removeAll { it.uid in projToRemove }

        // Update zombies
        val deadZombies = mutableListOf<ZombieEntity>()
        for (z in zombies.toList()) {
            val zDef = GameCatalog.ZOMBIES[z.type] ?: continue
            if (z.hp <= 0f) {
                deadZombies.add(z)
                continue
            }
            z.animTime += dt
            if (z.hitFlash > 0f) z.hitFlash = max(0f, z.hitFlash - dt)
            if (z.slowTimer > 0f) z.slowTimer = max(0f, z.slowTimer - dt)
            if (z.stunTimer > 0f) {
                z.stunTimer = max(0f, z.stunTimer - dt)
                continue
            }
            if (zDef.regenPerSec > 0f && z.hp < z.maxHp) {
                z.hp = min(z.maxHp, z.hp + zDef.regenPerSec * dt)
            }
            if (zDef.isStealth && !z.revealed && researchedTechs.contains("tech_radar")) {
                z.revealed = true
            }
            val speedMult = if (z.slowTimer > 0f) 0.55f else 1.0f

            // Check blocker defender
            val blocker = defenders
                .filter { it.lane == z.lane && it.hp > 0f && z.xCol > it.col + 0.15f && z.xCol < it.col + 0.92f }
                .maxByOrNull { it.col }

            if (blocker != null) {
                val bDef = GameCatalog.DEFENDER_BY_ID[blocker.defId]
                if (bDef?.isMine != true) {
                    z.attackTimer -= dt
                    if (z.attackTimer <= 0f) {
                        blocker.hp -= zDef.dps * 0.65f
                        blocker.hitFlash = 0.15f
                        z.attackTimer = 0.65f
                    }
                    continue
                }
            }

            // Spitter ranged shot
            if (zDef.isRanged) {
                val rangedTarget = defenders
                    .filter { it.lane == z.lane && it.col + 0.5f < z.xCol && z.xCol - (it.col + 0.5f) < 3.4f }
                    .maxByOrNull { it.col }
                if (rangedTarget != null) {
                    z.attackTimer -= dt
                    if (z.attackTimer <= 0f) {
                        projectiles.add(
                            Projectile(
                                uid = newId(), lane = z.lane, xCol = z.xCol - 0.3f,
                                speedColsPerSec = -4.2f, dmg = zDef.dps * 0.55f,
                                isZombieShot = true, spriteKey = "fx_splat_green",
                                tintColor = Color(0xFFA3E635), scale = 0.85f
                            )
                        )
                        z.attackTimer = 1.8f
                    }
                    continue
                }
            }

            z.xCol -= zDef.speedColsPerSec * speedMult * dt

            // Lane Sweeper trigger!
            if (z.xCol <= 0.18f) {
                val sw = sweepers.find { it.lane == z.lane }
                if (sw != null && !sw.triggered && !sw.finished) {
                    sw.triggered = true
                    showBanner("⚙️ MÁY DỌN LÀN ${z.lane + 1} KÍCH HOẠT!", 1.8f)
                    screenShake = 0.2f
                } else if (z.xCol <= -0.15f) {
                    baseHp -= if (zDef.isBoss) 55f else 22f
                    deadZombies.add(z)
                    screenShake = 0.35f
                    floatingTexts.add(FloatingText(newId(), 0.4f, z.lane + 0.3f, "PHÁO ĐÀI TRÚNG ĐÒN!", Color(0xFFEF4444), isBig = true))
                    if (baseHp <= 0f) {
                        baseHp = 0f
                        finishBattle(victory = false)
                        return
                    }
                }
            }
        }

        // Handle zombie deaths
        for (z in deadZombies) {
            if (!zombies.remove(z)) continue
            if (z.xCol > -0.1f) {
                val zDef = GameCatalog.ZOMBIES[z.type] ?: continue
                kills += 1
                if (zDef.isBoss) bossKills += 1
                val energyMult = if (researchedTechs.contains("tech_energy")) 1.3f else 1f
                val rewardGold = (zDef.rewardGold * energyMult).roundToInt()
                gold += rewardGold
                diamonds += zDef.rewardDiamond
                score += zDef.rewardScore
                fxBursts.add(FxBurst(newId(), z.xCol, z.lane + 0.5f, "fx_splat_green", Color(0xFF4ADE80), duration = 0.38f))
                if (zDef.isBoss || zDef.rewardDiamond > 0) {
                    pickups.add(ResourcePickup(newId(), z.xCol, z.lane + 0.55f, gold = rewardGold / 2, diamond = zDef.rewardDiamond))
                }
            }
        }

        // Update sweepers
        for (sw in sweepers) {
            if (sw.triggered && !sw.finished) {
                sw.xCol += 8.2f * dt
                zombies.filter { it.lane == sw.lane && abs(it.xCol - sw.xCol) < 0.7f }.forEach {
                    damageZombie(it, 9999f)
                }
                if (sw.xCol > GameCatalog.GRID_COLS + 0.6f) {
                    sw.finished = true
                }
            }
        }

        // Update pickups (auto collect after 6.5s)
        for (p in pickups.toList()) {
            p.age += dt
            if (p.age >= 6.5f) {
                collectPickup(p)
            }
        }

        // Update FX and floating texts
        fxBursts.forEach { it.age += dt }
        fxBursts.removeAll { it.age >= it.duration }
        floatingTexts.forEach { it.age += dt }
        floatingTexts.removeAll { it.age >= it.duration }
    }

    fun finishBattle(victory: Boolean) {
        if (endResult != null) return
        val earnedCoins = (score * 2.2f + day * 220 + if (victory) 1500 else 250).roundToInt()
        val earnedGems = (day / 2) + bossKills * 3 + if (victory) 8 else 1
        endResult = BattleResult(
            victory = victory,
            mode = mode,
            dayReached = day,
            score = score,
            kills = kills,
            bossKills = bossKills,
            earnedLobbyCoins = earnedCoins,
            earnedLobbyGems = earnedGems
        )
        isRunning = false
    }

    fun snapshot(): BattleUiSnapshot = BattleUiSnapshot(
        isRunning = isRunning,
        isPaused = isPaused,
        speed = speed,
        mode = mode,
        day = day,
        wavePhase = wavePhase,
        waveTimer = waveTimer,
        waveRemaining = waveSpawnQueue.size,
        zombiesAlive = zombies.size,
        gold = gold,
        diamonds = diamonds,
        baseHp = baseHp,
        maxBaseHp = maxBaseHp,
        score = score,
        kills = kills,
        bossKills = bossKills,
        deckIds = deckIds,
        selectedCardId = selectedCardId,
        shovelActive = shovelActive,
        cardCooldowns = cardCooldowns.toMap(),
        selectedDefender = defenders.find { it.uid == selectedDefenderUid }?.copy(),
        researchedTechs = researchedTechs.toSet(),
        activeBannerText = bannerText,
        endResult = endResult,
        deployedCount = defenders.size,
        maxDeploy = getMaxDeploy()
    )
}
