package com.example.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

data class BoardMetrics(
    val left: Float,
    val top: Float,
    val cellW: Float,
    val cellH: Float
) {
    val width: Float get() = cellW * GameCatalog.GRID_COLS
    val height: Float get() = cellH * GameCatalog.GRID_LANES

    fun colFromX(x: Float): Int = ((x - left) / cellW).toInt()
    fun laneFromY(y: Float): Int = ((y - top) / cellH).toInt()
    fun xColFromX(x: Float): Float = (x - left) / cellW
    fun laneFloatFromY(y: Float): Float = (y - top) / cellH
}

fun computeBoardMetrics(canvasW: Float, canvasH: Float): BoardMetrics {
    val bunkerMargin = canvasW * 0.08f
    val rightMargin = canvasW * 0.025f
    val topMargin = canvasH * 0.04f
    val bottomMargin = canvasH * 0.04f
    val availW = max(1f, canvasW - bunkerMargin - rightMargin)
    val availH = max(1f, canvasH - topMargin - bottomMargin)
    val maxCellW = availW / GameCatalog.GRID_COLS
    val maxCellH = availH / GameCatalog.GRID_LANES
    val cellW = min(maxCellW, maxCellH * 1.12f)
    val cellH = min(maxCellH, cellW * 1.05f)
    val boardW = cellW * GameCatalog.GRID_COLS
    val boardH = cellH * GameCatalog.GRID_LANES
    val left = bunkerMargin + (availW - boardW) * 0.4f
    val top = topMargin + (availH - boardH) * 0.5f
    return BoardMetrics(left, top, cellW, cellH)
}

fun DrawScope.drawBattleArena(
    engine: GameEngine,
    sprites: SpriteRepository,
    metrics: BoardMetrics
) {
    val shakeX = if (engine.screenShake > 0f) sin(engine.worldTime * 68f) * engine.screenShake * 14f else 0f
    val shakeY = if (engine.screenShake > 0f) cos(engine.worldTime * 54f) * engine.screenShake * 10f else 0f

    // 1. Night Fortress Sky / Surround
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF0A1422), Color(0xFF102033), Color(0xFF0B1928))
        )
    )

    val bLeft = metrics.left + shakeX
    val bTop = metrics.top + shakeY
    val cw = metrics.cellW
    val ch = metrics.cellH

    // 2. Left Steel Bunker Wall & Hazard Stripe
    val bunkerRight = bLeft - 6f
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFF0E1726), Color(0xFF1E2D45), Color(0xFF334155))
        ),
        topLeft = Offset(0f, bTop - 8f),
        size = Size(max(0f, bunkerRight), metrics.height + 16f)
    )
    // Amber hazard stripe along bunker edge
    drawRect(
        color = Color(0xFFF59E0B),
        topLeft = Offset(max(0f, bunkerRight - 8f), bTop - 6f),
        size = Size(6f, metrics.height + 12f)
    )
    // Subtle sweeping bunker searchlight
    val sweepY = bTop + metrics.height * (0.5f + 0.36f * sin(engine.worldTime * 0.7f))
    val lightPath = Path().apply {
        moveTo(max(0f, bunkerRight), bTop + metrics.height * 0.5f)
        lineTo(bLeft + metrics.width * 0.65f, sweepY - ch * 0.85f)
        lineTo(bLeft + metrics.width * 0.65f, sweepY + ch * 0.85f)
        close()
    }
    drawPath(
        path = lightPath,
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0x2838BDF8), Color(0x0A38BDF8), Color.Transparent),
            startX = bunkerRight,
            endX = bLeft + metrics.width * 0.65f
        )
    )

    // 3. Checkered 9x5 Emerald/Night Lawn
    for (lane in 0 until GameCatalog.GRID_LANES) {
        val zoneKey = "zone_${(lane % 5) + 1}"
        for (col in 0 until GameCatalog.GRID_COLS) {
            val isAlt = (lane + col) % 2 == 0
            val baseColor = when {
                col >= 7 && isAlt -> Color(0xFF1F3834)
                col >= 7 -> Color(0xFF192E2C)
                isAlt -> Color(0xFF1B4332)
                else -> Color(0xFF153628)
            }
            val x = bLeft + col * cw
            val y = bTop + lane * ch
            drawRect(
                color = baseColor,
                topLeft = Offset(x, y),
                size = Size(cw + 0.5f, ch + 0.5f)
            )
            // Subtle zone texture strip on far right grave lane
            if (col == GameCatalog.GRID_COLS - 1) {
                val zBmp = sprites.getImageBitmap(zoneKey)
                if (zBmp != null) {
                    drawImage(
                        image = zBmp,
                        dstOffset = IntOffset(x.roundToInt(), y.roundToInt()),
                        dstSize = IntSize(cw.roundToInt(), ch.roundToInt()),
                        alpha = 0.22f
                    )
                }
            }
            // Crisp tactical grid border
            drawRect(
                color = Color(0x224ADE80),
                topLeft = Offset(x, y),
                size = Size(cw, ch),
                style = Stroke(width = 1f)
            )
        }
        // Subtle lane marker glow on bunker edge
        drawRect(
            color = if (lane % 2 == 0) Color(0x5510B981) else Color(0x5538BDF8),
            topLeft = Offset(bLeft - 4f, bTop + lane * ch + ch * 0.22f),
            size = Size(3f, ch * 0.56f)
        )
    }

    // Placement / Shovel grid highlight border
    if (engine.selectedCardId != null) {
        drawRoundRect(
            color = Color(0x664ADE80),
            topLeft = Offset(bLeft - 2f, bTop - 2f),
            size = Size(metrics.width + 4f, metrics.height + 4f),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = 2.5f)
        )
    } else if (engine.shovelActive) {
        drawRoundRect(
            color = Color(0x77EF4444),
            topLeft = Offset(bLeft - 2f, bTop - 2f),
            size = Size(metrics.width + 4f, metrics.height + 4f),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = 2.5f)
        )
    }

    // 4. Right graveyard mist strip
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color.Transparent, Color(0x660B1220)),
            startX = bLeft + metrics.width - cw * 0.9f,
            endX = size.width
        ),
        topLeft = Offset(bLeft + metrics.width - cw * 0.9f, bTop),
        size = Size(size.width - (bLeft + metrics.width - cw * 0.9f), metrics.height)
    )

    // 5. Lane Sweepers
    for (sw in engine.sweepers) {
        if (sw.finished) continue
        val sx = bLeft + sw.xCol * cw
        val sy = bTop + (sw.lane + 0.5f) * ch
        drawRoundRect(
            color = if (sw.triggered) Color(0xFFF59E0B) else Color(0xFF475569),
            topLeft = Offset(sx - cw * 0.25f, sy - ch * 0.22f),
            size = Size(cw * 0.44f, ch * 0.44f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawCircle(
            color = if (sw.triggered) Color(0xFFFACC15) else Color(0xFF38BDF8),
            radius = min(cw, ch) * 0.11f,
            center = Offset(sx, sy)
        )
    }

    // 6. Placed Defenders (Sorted by lane for clean depth overlap)
    for (d in engine.defenders.sortedBy { it.lane }) {
        val def = GameCatalog.DEFENDER_BY_ID[d.defId] ?: continue
        val cx = bLeft + (d.col + 0.5f) * cw
        val cy = bTop + (d.lane + 0.55f) * ch

        // Selected highlight ring
        if (d.uid == engine.selectedDefenderUid) {
            drawOval(
                color = Color(0x55FACC15),
                topLeft = Offset(cx - cw * 0.44f, cy + ch * 0.1f),
                size = Size(cw * 0.88f, ch * 0.32f)
            )
            drawOval(
                color = Color(0xFFFACC15),
                topLeft = Offset(cx - cw * 0.44f, cy + ch * 0.1f),
                size = Size(cw * 0.88f, ch * 0.32f),
                style = Stroke(width = 2.5f)
            )
        }

        // Ground shadow
        drawOval(
            color = Color(0x55000000),
            topLeft = Offset(cx - cw * 0.32f, cy + ch * 0.16f),
            size = Size(cw * 0.64f, ch * 0.22f)
        )

        // Hero aura ring
        if (def.isHero) {
            drawOval(
                color = def.accentHex.copy(alpha = 0.28f + 0.1f * sin(engine.worldTime * 4f)),
                topLeft = Offset(cx - cw * 0.4f, cy + ch * 0.08f),
                size = Size(cw * 0.8f, ch * 0.28f),
                style = Stroke(width = 2.2f)
            )
        }

        val spriteKey = resolveDefenderSprite(def, d, engine.worldTime)
        val bmp = sprites.getImageBitmap(spriteKey) ?: sprites.getImageBitmap(def.spriteIdle0)
        val bob = sin(engine.worldTime * (if (def.isHero) 4.2f else 3.2f) + d.uid) * (ch * 0.03f)
        val drawScale = if (def.isHero) 0.92f else 0.80f
        val spriteSize = min(cw, ch) * drawScale

        if (bmp != null) {
            val w = spriteSize.roundToInt()
            val h = spriteSize.roundToInt()
            drawImage(
                image = bmp,
                dstOffset = IntOffset((cx - w * 0.5f).roundToInt(), (cy - h * 0.58f + bob).roundToInt()),
                dstSize = IntSize(w, h),
                filterQuality = FilterQuality.None
            )
        } else {
            drawCircle(color = def.tintColor, radius = spriteSize * 0.35f, center = Offset(cx, cy))
        }

        // Hit or skill glow
        if (d.hitFlash > 0f) {
            drawCircle(color = Color(0x66EF4444), radius = spriteSize * 0.42f, center = Offset(cx, cy - ch * 0.08f))
        } else if (d.skillFlash > 0f) {
            drawCircle(color = def.accentHex.copy(alpha = 0.4f), radius = spriteSize * 0.5f, center = Offset(cx, cy - ch * 0.08f))
        }

        // Defender HP bar (only show if damaged or level > 1 or hero)
        if (d.hp < d.maxHp || d.level > 1 || def.isHero) {
            val bw = cw * 0.68f
            val bh = max(4f, ch * 0.07f)
            val bx = cx - bw / 2f
            val by = bTop + d.lane * ch + ch * 0.07f
            val ratio = (d.hp / d.maxHp).coerceIn(0f, 1f)
            drawRoundRect(Color(0xBB0A1422), Offset(bx, by), Size(bw, bh), CornerRadius(3f, 3f))
            drawRoundRect(
                color = if (ratio > 0.5f) Color(0xFF4ADE80) else if (ratio > 0.25f) Color(0xFFFACC15) else Color(0xFFEF4444),
                topLeft = Offset(bx, by),
                size = Size(bw * ratio, bh),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }
        // Level pip badge
        if (d.level > 1) {
            drawCircle(
                color = Color(0xFFF59E0B),
                radius = min(cw, ch) * 0.11f,
                center = Offset(cx + cw * 0.28f, cy + ch * 0.18f)
            )
            drawContext.canvas.nativeCanvas.drawText(
                "${d.level}",
                cx + cw * 0.28f,
                cy + ch * 0.22f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.BLACK
                    textSize = min(cw, ch) * 0.15f
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.DEFAULT_BOLD
                }
            )
        }
    }

    // 7. Zombies
    for (z in engine.zombies.sortedBy { it.lane }) {
        val zDef = GameCatalog.ZOMBIES[z.type] ?: continue
        val zx = bLeft + z.xCol * cw
        val zy = bTop + (z.lane + 0.56f) * ch
        val frame = ((z.animTime * 4.5f).toInt() % 2)
        val spriteKey = if (frame == 0) zDef.sprite0 else zDef.sprite1
        val bmp = sprites.getImageBitmap(spriteKey)
        val sz = min(cw, ch) * 0.86f * zDef.radiusScale
        val alpha = if (zDef.isStealth && !z.revealed) 0.42f else 1f

        // Shadow
        drawOval(
            color = Color(0x55000000),
            topLeft = Offset(zx - sz * 0.36f, zy + sz * 0.18f),
            size = Size(sz * 0.72f, sz * 0.22f)
        )
        // Boss / mutant aura
        zDef.auraColor?.let { aura ->
            drawCircle(
                color = aura.copy(alpha = if (zDef.isBoss) 0.32f else 0.18f),
                radius = sz * 0.48f,
                center = Offset(zx, zy - sz * 0.08f)
            )
        }
        val bob = sin(z.animTime * 7f + z.uid) * (ch * 0.03f)
        if (bmp != null) {
            val w = sz.roundToInt()
            val h = sz.roundToInt()
            drawImage(
                image = bmp,
                dstOffset = IntOffset((zx - w * 0.5f).roundToInt(), (zy - h * 0.62f + bob).roundToInt()),
                dstSize = IntSize(w, h),
                alpha = alpha,
                filterQuality = FilterQuality.None
            )
        } else {
            drawCircle(color = Color(0xFF4ADE80), radius = sz * 0.3f, center = Offset(zx, zy), alpha = alpha)
        }

        // Hit / slow / stun tint
        if (z.hitFlash > 0f) {
            drawCircle(color = Color(0x88FFFFFF), radius = sz * 0.32f, center = Offset(zx, zy - sz * 0.1f))
        } else if (z.slowTimer > 0f) {
            drawCircle(color = Color(0x4438BDF8), radius = sz * 0.35f, center = Offset(zx, zy - sz * 0.1f))
        }
        if (z.stunTimer > 0f) {
            drawCircle(
                color = Color(0xFFFACC15),
                radius = 5f,
                center = Offset(zx + cos(engine.worldTime * 10f) * sz * 0.24f, zy - sz * 0.55f)
            )
        }

        // Zombie HP bar
        val bw = sz * 0.72f
        val bh = if (zDef.isBoss) 7f else 4.5f
        val bx = zx - bw / 2f
        val by = zy - sz * 0.68f
        val ratio = (z.hp / z.maxHp).coerceIn(0f, 1f)
        drawRoundRect(Color(0xCC0A1422), Offset(bx, by), Size(bw, bh), CornerRadius(3f, 3f))
        drawRoundRect(
            color = if (zDef.isBoss) Color(0xFFEF4444) else Color(0xFFFB923C),
            topLeft = Offset(bx, by),
            size = Size(bw * ratio, bh),
            cornerRadius = CornerRadius(3f, 3f)
        )
    }

    // 8. Projectiles
    for (p in engine.projectiles) {
        val px = bLeft + p.xCol * cw
        val py = bTop + (p.lane + 0.45f) * ch
        val bmp = sprites.getImageBitmap(p.spriteKey)
        val sz = min(cw, ch) * 0.34f * p.scale
        if (bmp != null) {
            val w = sz.roundToInt()
            drawImage(
                image = bmp,
                dstOffset = IntOffset((px - w * 0.5f).roundToInt(), (py - w * 0.5f).roundToInt()),
                dstSize = IntSize(w, w),
                filterQuality = FilterQuality.None
            )
        } else {
            drawCircle(color = p.tintColor, radius = sz * 0.4f, center = Offset(px, py))
        }
    }

    // 9. FX Bursts
    for (fx in engine.fxBursts) {
        val t = (fx.age / fx.duration).coerceIn(0f, 1f)
        val scale = fx.startScale + (fx.endScale - fx.startScale) * t
        val alpha = (1f - t).coerceIn(0f, 1f)
        val fxX = bLeft + fx.xCol * cw
        val fxY = bTop + fx.lane * ch
        val sz = min(cw, ch) * 0.85f * scale
        val bmp = sprites.getImageBitmap(fx.spriteKey)
        if (bmp != null) {
            val w = sz.roundToInt()
            drawImage(
                image = bmp,
                dstOffset = IntOffset((fxX - w * 0.5f).roundToInt(), (fxY - w * 0.5f).roundToInt()),
                dstSize = IntSize(w, w),
                alpha = alpha
            )
        } else {
            drawCircle(color = fx.color.copy(alpha = alpha * 0.7f), radius = sz * 0.4f, center = Offset(fxX, fxY))
        }
    }

    // 10. Collectible Pickups (Gold / Diamond)
    for (pk in engine.pickups) {
        val pulse = 1f + 0.12f * sin(engine.worldTime * 6f + pk.uid)
        val px = bLeft + pk.xCol * cw
        val py = bTop + pk.lane * ch - sin(pk.age * 3f) * 4f
        val r = min(cw, ch) * 0.21f * pulse
        val mainCol = if (pk.diamond > 0) Color(0xFF38BDF8) else Color(0xFFFACC15)
        drawCircle(color = mainCol.copy(alpha = 0.28f), radius = r * 1.45f, center = Offset(px, py))
        drawCircle(color = mainCol, radius = r, center = Offset(px, py))
        drawCircle(color = Color.White, radius = r, center = Offset(px, py), style = Stroke(width = 1.6f))
        val label = if (pk.diamond > 0) "💎" else "+${pk.gold}"
        drawContext.canvas.nativeCanvas.drawText(
            label,
            px,
            py + r * 0.32f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.BLACK
                textSize = r * 0.78f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT_BOLD
            }
        )
    }

    // 11. Floating Combat & Reward Popups
    for (ft in engine.floatingTexts) {
        val t = (ft.age / ft.duration).coerceIn(0f, 1f)
        val fxX = bLeft + ft.xCol * cw
        val fxY = bTop + ft.lane * ch - t * ch * 0.75f
        val alpha = ((1f - t) * 255).toInt().coerceIn(0, 255)
        val sizePx = min(cw, ch) * (if (ft.isBig) 0.32f else 0.23f)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = sizePx
            typeface = Typeface.DEFAULT_BOLD
            color = ft.color.copy(alpha = alpha / 255f).toArgb()
            setShadowLayer(4f, 0f, 2f, android.graphics.Color.argb(alpha, 0, 0, 0))
        }
        drawContext.canvas.nativeCanvas.drawText(ft.text, fxX, fxY, paint)
    }
}

private fun resolveDefenderSprite(def: DefenderDef, d: PlacedDefender, worldTime: Float): String {
    if (!def.isHero) {
        return if (((worldTime * 3.0f + d.uid).toInt() % 2) == 0) def.spriteIdle0 else def.spriteIdle1
    }
    return when (d.animState) {
        "skill" -> {
            val f = ((d.animTimer * 8f).toInt()).coerceIn(0, max(0, def.skillFrames - 1))
            "${def.spritePrefix}_skill_$f"
        }
        "attack" -> {
            val f = ((d.animTimer * 10f).toInt()).coerceIn(0, max(0, def.atkFrames - 1))
            "${def.spritePrefix}_attack_$f"
        }
        else -> {
            val f = ((worldTime * 5f + d.uid).toInt() % max(1, def.idleFrames))
            "${def.spritePrefix}_idle_$f"
        }
    }
}
