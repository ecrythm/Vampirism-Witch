# Vampirism: Witch 0.5.6

## Witch points verification and diagnostic

No artificial extra point was added. The budget is level 1 = 0; levels 2-4 = +1 per level; levels 5-14 = +2 per level (23 earned at level 14).

The new in-game command `/witchpoints` tells the player:

- current Witch faction level,
- total points earned from the progression formula,
- whether Potion Resistance is currently **unlocked** (including purchases saved from older mod versions),
- whether the free Becoming a Witch skill is active,
- how many points FactionAPI currently reports as **available**, and
- what that available number should be after only Potion Resistance spending.

If a player sees 22 at Witch level 14, run `/witchpoints` and inspect whether Potion Resistance is UNLOCKED. This directly distinguishes 23 earned / 1 spent from an actual point provider bug.

An automatic all-14-level check runs in GitHub Actions. Compile verification cannot validate saved game data or actual mod behavior in Minecraft.
