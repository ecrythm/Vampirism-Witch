package com.vampirismwitch.item;

import com.vampirismwitch.faction.WitchFactions;
import com.vampirismwitch.faction.WitchPlayer;
import com.vampirismwitch.faction.WitchSkills;
import de.teamlapen.faction.common.factions.FactionPlayerHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public final class BroomItem extends Item {
    public BroomItem(Properties properties) { super(properties); }

    public static boolean canUseBroom(Player player) {
        var handler = FactionPlayerHandler.get(player);
        return handler.isInFaction(WitchFactions.WITCH)
                && handler.getCurrentLevel(WitchFactions.WITCH) >= 4
                && WitchPlayer.get(player).getSkillHandler().isSkillEnabled(WitchSkills.BROOM_MASTERY);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!canUseBroom(player)) {
            if (!level.isClientSide()) player.displayClientMessage(Component.translatable("message.vampirismwitch.broom_locked"), true);
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide() && player instanceof net.minecraft.server.level.ServerPlayer server) {
            com.vampirismwitch.behavior.BroomFlight.toggle(server);
        }
        return InteractionResult.SUCCESS;
    }
}
