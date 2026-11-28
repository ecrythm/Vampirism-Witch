package com.vampirismwitch.faction;

import com.vampirismwitch.VampirismWitch;
import de.teamlapen.faction.api.FactionRegistries;
import de.teamlapen.faction.api.factions.skills.ISkillPointProvider;
import de.teamlapen.faction.api.factions.skills.ISkillTree;
import de.teamlapen.faction.common.factions.FactionPlayerHandler;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Isolated Witch point budget. FactionAPI's vanilla leveling provider uses
 * the default skill-tree tag, so Witch must NOT belong to that tag.
 * Points: 0 at level 1, +1 each at levels 2-4, +2 each from level 5.
 */
public final class WitchSkillPoints {
    private WitchSkillPoints() {}

    private static final ResourceKey<ISkillTree> WITCH_TREE = ResourceKey.create(
            FactionRegistries.Keys.SKILL_TREE,
            Identifier.fromNamespaceAndPath(VampirismWitch.MOD_ID, "witch/level"));

    private static final DeferredRegister<ISkillPointProvider> PROVIDERS =
            DeferredRegister.create(FactionRegistries.Keys.SKILL_POINT_PROVIDER, VampirismWitch.MOD_ID);

    static {
        PROVIDERS.register("witch_leveling", () -> (player, tree) -> {
            if (!tree.is(WITCH_TREE)) return 0;
            var handler = FactionPlayerHandler.get(player.asEntity());
            if (!handler.isInFaction(WitchFactions.WITCH)) return 0;
            return pointBudget(handler.getCurrentLevel(WitchFactions.WITCH));
        });
    }

    public static int pointBudget(int level) {
        if (level <= 1) return 0;
        if (level <= 4) return level - 1;
        return 3 + (level - 4) * 2;
    }

    public static void register(IEventBus modBus) {
        PROVIDERS.register(modBus);
    }
}
