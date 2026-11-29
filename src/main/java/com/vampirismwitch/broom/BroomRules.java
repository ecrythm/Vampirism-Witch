package com.vampirismwitch.broom;

import com.vampirismwitch.faction.WitchFactions;
import com.vampirismwitch.faction.WitchPlayer;
import com.vampirismwitch.faction.WitchSkills;
import de.teamlapen.faction.common.factions.FactionPlayerHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/** Single place that decides who may use the broom. */
public final class BroomRules {
    public static final int REQUIRED_LEVEL = 4;

    private BroomRules() { }

    /** Witch, level 4+ and the Broom Flight skill unlocked. */
    public static boolean canUse(Player player) {
        return meetsLevel(player)
                && WitchPlayer.get(player).getSkillHandler().isSkillEnabled(WitchSkills.BROOM_MASTERY);
    }

    public static boolean meetsLevel(Player player) {
        FactionPlayerHandler handler = FactionPlayerHandler.get(player);
        return handler.isInFaction(WitchFactions.WITCH)
                && handler.getCurrentLevel(WitchFactions.WITCH) >= REQUIRED_LEVEL;
    }

    /** "I don't know how to use that..." shown above the hotbar. Server side only. */
    public static void denyMessage(Player player) {
        if (!player.level().isClientSide()) {
            player.sendOverlayMessage(Component.translatable("message.vampirismwitch.broom_unknown"));
        }
    }
}
