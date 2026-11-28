package com.vampirismwitch.faction;

/**
 * Standalone executable progression assertion. Intentionally no Minecraft dependency.
 * Run from GitHub Actions with Java 25 on every push.
 */
public final class WitchPointScheduleCheck {
    private WitchPointScheduleCheck() {}

    private static int earned(int level) {
        if (level <= 1) return 0;
        if (level <= 4) return level - 1;
        return 3 + (level - 4) * 2;
    }

    public static void main(String[] args) {
        int[] expected = {0, 0, 1, 2, 3, 5, 7, 9, 11, 13, 15, 17, 19, 21, 23};
        for (int level = 1; level <= 14; level++) {
            int total = earned(level);
            if (total != expected[level]) {
                throw new AssertionError("Level " + level + ": expected " + expected[level] + ", got " + total);
            }
            int gained = total - earned(level - 1);
            int expectedGained = level == 1 ? 0 : (level <= 4 ? 1 : 2);
            if (gained != expectedGained) {
                throw new AssertionError("Level " + level + " gives " + gained + ", expected " + expectedGained);
            }
            System.out.println("level=" + level + " gained=" + gained + " earned=" + total
                    + " after_potion_resistance=" + Math.max(0, total - 1));
        }
    }
}
