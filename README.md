# Vampirism: Witch v0.5.5

## Isolated skill point budget

The FactionAPI server config was contributing two standard skill points per level, not one. At level 14 this meant 26 standard points plus 10 Witch bonus points, or 35 remaining after purchasing Potion Resistance.

The Witch skill tree now uses the independent `vampirismwitch:witch` skill-point tag and is **not registered** in `factionapi:type/level`. Only our point provider contributes to it. The skill handler still subtracts purchased skill costs within the same custom tag.

Budget by level: level 1: 0, level 2: 1, level 3: 2, level 4: 3, level 5: 5, level 6: 7, level 14: 23.

If Potion Resistance (cost 1) is purchased, level 14 has 22 remaining points. Vampire/Hunter skill-point settings are unaffected.

Install the latest GitHub Actions artifact `Vampirism-Witch-0.5.5`, removing the old JAR first.
