package com.example.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.util.concurrent.ConcurrentHashMap

/**
 * Loads and caches the 354 real pixel-art PNG/WEBP sprite assets extracted into
 * app/src/main/assets/assets/.
 */
class SpriteRepository(private val context: Context) {

    private val fileMap: Map<String, String> by lazy {
        val map = HashMap<String, String>(400)
        try {
            val files = context.assets.list("assets") ?: emptyArray()
            for (file in files) {
                val base = file.substringBeforeLast('.')
                map[base] = "assets/$file"
            }
        } catch (_: Exception) {
        }
        map
    }

    private val bitmapCache = ConcurrentHashMap<String, Bitmap>()
    private val imageBitmapCache = ConcurrentHashMap<String, ImageBitmap>()
    private val missingKeys = ConcurrentHashMap.newKeySet<String>()

    fun getBitmap(key: String?): Bitmap? {
        if (key.isNullOrBlank() || missingKeys.contains(key)) return null
        bitmapCache[key]?.let { return it }
        val path = fileMap[key] ?: run {
            missingKeys.add(key)
            return null
        }
        return try {
            context.assets.open(path).use { stream ->
                val bmp = BitmapFactory.decodeStream(stream)
                if (bmp != null) {
                    bitmapCache[key] = bmp
                } else {
                    missingKeys.add(key)
                }
                bmp
            }
        } catch (_: Exception) {
            missingKeys.add(key)
            null
        }
    }

    fun getImageBitmap(key: String?): ImageBitmap? {
        if (key.isNullOrBlank()) return null
        imageBitmapCache[key]?.let { return it }
        val bmp = getBitmap(key) ?: return null
        val img = bmp.asImageBitmap()
        imageBitmapCache[key] = img
        return img
    }

    fun preloadEssential() {
        val keys = mutableListOf<String>()
        for (def in GameCatalog.DEFENDERS) {
            keys.add(def.cardSprite)
            keys.add(def.spriteIdle0)
            keys.add(def.spriteIdle1)
            if (def.projSprite != null) keys.add(def.projSprite)
            if (def.isHero) {
                keys.add(def.skillFx)
                keys.add(def.atkFx)
            }
        }
        for (z in GameCatalog.ZOMBIES.values) {
            keys.add(z.sprite0)
            keys.add(z.sprite1)
        }
        keys.addAll(
            listOf("fx_explosion", "fx_ice_wave", "fx_splat_green", "fx_smoke", "zone_1", "zone_2", "zone_3", "zone_4", "zone_5")
        )
        for (k in keys) {
            getBitmap(k)
        }
    }
}
