# Vampirism: Witch 0.5.11

Minecraft 26.1.2 / NeoForge / FactionAPI beta.2.

## Skill points

The Witch point provider reads the current faction level directly. The free Becoming a Witch root explicitly returns a runtime cost of zero; Potion Resistance explicitly costs one point. No extra points are granted to compensate for purchases. The level 5 reward is restored to +2.

| Level | Gain | Total before purchases |
|---|---:|---:|
| 1 | 0 | 0 |
| 2 | 1 | 1 |
| 3 | 1 | 2 |
| 4 | 1 | 3 |
| 5 | 2 | 5 |
| 6 | 2 | 7 |
| 7 | 2 | 9 |
| 8 | 2 | 11 |
| 9 | 2 | 13 |
| 10 | 2 | 15 |
| 11 | 2 | 17 |
| 12 | 2 | 19 |
| 13 | 2 | 21 |
| 14 | 2 | 23 |

## Testing and installation

Download the artifact **Vampirism-Witch-0.5.11** from [GitHub Actions](https://github.com/ecrythm/Vampirism-Witch/actions) after a successful build. Remove older Witch JARs from client and server mods folders.

On a fresh Witch at level 2, the expected available balance is 1 before purchasing Potion Resistance and 0 afterward. `/witchpoints` reports the installed version, level, earned budget, actual runtime skill costs, saved unlock state, and FactionAPI balance. Existing purchased skills are preserved. At level 14 the expected budget is 23, 22 after Potion Resistance, or 21 after both paid skills.

The automated progression check validates the budget; an in-game test is still needed to establish whether the reported level-2 issue is resolved.

## Potion Buff

Costs 1 skill point, unlocked after Potion Resistance. Activate through the FactionAPI action menu. Grants one of 11 equally likely effect/level combinations for 60 seconds. Cooldown: 180 seconds from activation. Strength, Speed, Regeneration and Resistance I–II; Absorption I–III. Existing point progression is unchanged.

### 0.5.11
Replaced the Potion Buff icon with the original player-created Piskel artwork, preserving colors, transparent background and positioning. No gameplay changes.

Potion Buff icon: original Piskel pixel art enlarged to 30×26 within a centered 32×32 transparent texture, without interpolation. No gameplay changes.

## Broom development preview
Adds a craftable broom and Broom Mastery skill (1 point). Item use requires Witch level 4 and the skill. Right-click the broom to toggle an initial survival-flight implementation. Double-tap jump to fly; use normal creative-flight controls. Right-click again to stop. This prototype does not yet have a separate rideable entity, OBJ renderer or Right Shift dismount.
