# Vampirism: Witch 0.5.4

Minecraft 26.1.2 / NeoForge / FactionAPI

## Skill point fix

**Root cause:** the Witch skill tree was missing from the `factionapi:type/level` data tag. The stock FactionAPI leveling provider only rewards skill points for trees that belong to `factionapi:default`, which includes `factionapi:type/level`. As a result the Witch custom bonus provider gave exactly 10 points at level 14, while the normal 13 points were absent.

The Witch level tree is now explicitly added to `data/factionapi/tags/factionapi/skill_tree/type/level.json` with `replace: false` so other factions' trees remain intact.

- Level 1: 0 total points
- Levels 2/3/4: 1/2/3 total points
- Level 5: 5 total points
- Level 14: 23 total points (13 normal + 10 Witch bonuses)

Purchasing Potion Resistance costs 1 point. The displayed balance subtracts purchased skills.

## Installation and verification

Use the JAR from GitHub Actions under **Vampirism-Witch-0.5.4**. Remove previous versions from the mods directory. Install on both client and server if using LAN. Level 14 with Potion Resistance already purchased should show 22 remaining points. Level 2 before buying it should show 1 point.
