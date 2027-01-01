package com.example.game

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

class LocalStorage(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("muop_last_fortress_prefs", Context.MODE_PRIVATE)

    fun loadProfile(): PlayerProfile {
        val raw = prefs.getString(KEY_PROFILE, null) ?: return PlayerProfile()
        return try {
            val o = JSONObject(raw)
            val unlocked = mutableSetOf<String>()
            val uArr = o.optJSONArray("unlockedHeroes")
            if (uArr != null) {
                for (i in 0 until uArr.length()) unlocked.add(uArr.getString(i))
            }
            if (unlocked.isEmpty()) unlocked.add("straw_hero")

            val levels = mutableMapOf<String, Int>()
            val lvObj = o.optJSONObject("heroLevels")
            if (lvObj != null) {
                lvObj.keys().forEach { k -> levels[k] = lvObj.optInt(k, 1).coerceAtLeast(1) }
            }

            val codes = mutableSetOf<String>()
            val cArr = o.optJSONArray("redeemedCodes")
            if (cArr != null) {
                for (i in 0 until cArr.length()) codes.add(cArr.getString(i))
            }

            val deck = mutableListOf<String>()
            val dArr = o.optJSONArray("preferredDeck")
            if (dArr != null) {
                for (i in 0 until dArr.length()) {
                    val id = dArr.getString(i)
                    if (GameCatalog.DEFENDER_BY_ID.containsKey(id)) deck.add(id)
                }
            }

            PlayerProfile(
                username = o.optString("username", "Chỉ huy MUOP").ifBlank { "Chỉ huy MUOP" },
                coins = o.optInt("coins", 5000).coerceAtLeast(0),
                gems = o.optInt("gems", 15).coerceAtLeast(0),
                pityCount = o.optInt("pityCount", 0).coerceAtLeast(0),
                unlockedHeroes = unlocked,
                heroLevels = levels,
                redeemedCodes = codes,
                soundEnabled = o.optBoolean("soundEnabled", true),
                preferredSpeed = o.optInt("preferredSpeed", 1).coerceIn(1, 2),
                preferredDeck = if (deck.isNotEmpty()) deck else PlayerProfile().preferredDeck
            )
        } catch (_: Exception) {
            PlayerProfile()
        }
    }

    fun saveProfile(profile: PlayerProfile) {
        val o = JSONObject().apply {
            put("username", profile.username)
            put("coins", profile.coins)
            put("gems", profile.gems)
            put("pityCount", profile.pityCount)
            put("unlockedHeroes", JSONArray(profile.unlockedHeroes.toList()))
            put("heroLevels", JSONObject().apply {
                profile.heroLevels.forEach { (k, v) -> put(k, v) }
            })
            put("redeemedCodes", JSONArray(profile.redeemedCodes.toList()))
            put("soundEnabled", profile.soundEnabled)
            put("preferredSpeed", profile.preferredSpeed)
            put("preferredDeck", JSONArray(profile.preferredDeck))
        }
        prefs.edit().putString(KEY_PROFILE, o.toString()).apply()
    }

    fun loadLeaderboard(): List<LeaderboardEntry> {
        val raw = prefs.getString(KEY_LEADERBOARD, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        LeaderboardEntry(
                            username = o.optString("username", "Chỉ huy"),
                            mode = o.optString("mode", "story"),
                            score = o.optInt("score", 0),
                            day = o.optInt("day", 1),
                            timestamp = o.optLong("timestamp", 0L)
                        )
                    )
                }
            }.sortedByDescending { it.score }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun recordScore(entry: LeaderboardEntry) {
        val current = loadLeaderboard().toMutableList()
        current.add(entry)
        val trimmed = current.sortedByDescending { it.score }.take(30)
        val arr = JSONArray()
        for (item in trimmed) {
            arr.put(
                JSONObject().apply {
                    put("username", item.username)
                    put("mode", item.mode)
                    put("score", item.score)
                    put("day", item.day)
                    put("timestamp", item.timestamp)
                }
            )
        }
        prefs.edit().putString(KEY_LEADERBOARD, arr.toString()).apply()
    }

    fun resetAll() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_PROFILE = "profile_v1"
        private const val KEY_LEADERBOARD = "leaderboard_v1"
    }
}
