# Last Fortress (MUOP – Anime vs Zombie)

Native Android (Kotlin + Jetpack Compose) rewrite of **MUOP – LAST FORTRESS**, built from the repository's cloud pack assets (`muop_last_fortress_cloud_pack.zip`).

## Features
- **9×5 Real-Time Lane Defense**: Defend the fortress bunker across Story Mode (10 days + Zombie Boss) or Endless Mode using animated Compose Canvas rendering and all 354 extracted pixel-art sprites.
- **6 Anime Pixel Heroes & 12 Defense Plants**: Equip up to 8 cards per match (`Luf.y`, `Nar.u`, `Tan.j`, `Sas.k`, `Gok.u`, `Sai.T` with auto-casting signature skills and FX bursts, plus Sunflower, Peashooter, Wall-nut, Frost Pea, Flame Pepper, Volt Cactus, Chomper, Fume-shroom, Puff-shroom, Cherry Bomb, Potato Mine, and Ice-shroom).
- **10 Zombie Types & Lane Sweepers**: Includes runners, cone/bucket zombies, spitters, stealth Shadows, brutes, tanks, regenerating mutants, and Zombie Boss, plus one-time emergency lane sweepers.
- **In-Match Upgrades & Research Tree**: Tap placed defenders to upgrade or sell; spend Gold and Diamonds on 6 research buffs including Radar and M-ZERO Serum.
- **Lobby Economy & Local Persistence**: Hero Gacha machine with 30-pull pity guarantee, progressive-pricing Hero Shop, Heroes Roster & level upgrades, Giftcode redemption (`MUOP2027`, `FORTRESS`, `ANIMEVIP`), Local Leaderboard, and Settings stored on-device via `SharedPreferences`.

## Notes & Limitations
- **Offline-first Local Mode**: Runs locally without requiring Firebase credentials; cloud auth/sync, online presence, multiplayer rooms, lobby chat, and the admin panel from the original web pack are omitted.
- **Legacy Root File**: The unrelated root TikFinity marble demo (`index.html`) was replaced by the native Android port of MUOP – Last Fortress from `muopne/anime-vs-zombie`.
