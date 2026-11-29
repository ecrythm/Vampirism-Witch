# Vampirism: Witch 0.6.5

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

Download the artifact **Vampirism-Witch-0.6.5** from [GitHub Actions](https://github.com/ecrythm/Vampirism-Witch/actions) after a successful build. Remove older Witch JARs from client and server mods folders.

On a fresh Witch at level 2, the expected available balance is 1 before purchasing Potion Resistance and 0 afterward. `/witchpoints` reports the installed version, level, earned budget, actual runtime skill costs, saved unlock state, and FactionAPI balance. Existing purchased skills are preserved. At level 14 the expected budget is 23, 22 after Potion Resistance, or 21 after both paid skills.

The automated progression check validates the budget; an in-game test is still needed to establish whether the reported level-2 issue is resolved.

## Witch's Broom

Skill **Broom Mastery** (1 point, unlocked after Potion Buff) plus **witch level 4** are required. Without either, using the broom shows "I don't know how to use that...".

- Craft: 2 sticks and 1 hay block in one horizontal row.
- Right click a block to place it. Right click the placed broom to sit on it.
- Fly: WASD to move, jump to go up, **left shift to go down**.
- **Right Shift** (rebindable: "Dismount Broom") gets off. Left shift never dismounts.
- **Shift + right click** the placed broom to pick it back up.
- Speed: `BroomEntity.SPEED` (0.70 blocks/tick). Tune it to be slightly faster than the Vampirism bat form.

## Potion Buff

Costs 1 skill point, unlocked after Potion Resistance. Activate through the FactionAPI action menu. Grants one of 11 equally likely effect/level combinations for 60 seconds. Cooldown: 120 seconds from activation. Strength, Speed, Regeneration and Resistance I–II; Absorption I–III. Existing point progression is unchanged.

### 0.6.2
Added the Witch's Broom: new item, placeable rideable entity with flight, Broom Mastery skill, level 4 requirement, Right Shift dismount, Shift + right click pickup, recipe and 3D model.

### 0.5.10
Replaced the Potion Buff icon with the original player-created Piskel artwork, preserving colors, transparent background and positioning. No gameplay changes.

Potion Buff icon: original Piskel pixel art enlarged to 30×26 within a centered 32×32 transparent texture, without interpolation. No gameplay changes.

## 0.6.2 source update

- Level 4 required to purchase Broom Mastery, not just to use the broom.
- Reject obstructed placements and consume the item only after successful spawning.
- Clear stale controls on dismount and empty vehicles; ignore non-finite inputs.
- Only the actual rider can control the broom. Prevent a second rider and stale dismount key presses.
- Preserve the original OBJ, textures and recipe.
- Speed remains 0.62 blocks/tick pending actual bat-form comparison.
- Full Java 25/NeoForge compilation and in-game controls still need verification.

## 0.6.3
- Correct collision override for Minecraft 26.1.2; the hovering broom is intended to support standing players.
- Cancel fall damage while mounted, reset fall distance each tick.
- Broom Mastery follows Potion Buff in a single skill chain; level 4 still required.
- Potion Buff cooldown: 120 seconds.

## 0.6.4
- Smooth shortest-path yaw turns and client interpolation of network position/rotation.
- Stop empty brooms immediately, and allow collision only for entities approaching the top surface; no invisible side wall.
- In-game validation of standing and multiplayer movement is pending.

## 0.6.5
- Increased broom flight speed from 0.62 to 0.70 blocks per tick (about 13% faster). Existing controls, smoothing and collision behavior are unchanged.
