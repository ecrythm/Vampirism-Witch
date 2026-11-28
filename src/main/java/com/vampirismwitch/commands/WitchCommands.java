package com.vampirismwitch.commands;

import com.vampirismwitch.VampirismWitch;
import com.vampirismwitch.faction.WitchAttachments;
import com.vampirismwitch.faction.WitchFactions;
import com.vampirismwitch.faction.WitchSkillPoints;
import com.vampirismwitch.faction.WitchPlayer;
import com.vampirismwitch.faction.WitchSkills;
import de.teamlapen.faction.api.factions.level.FactionUpdate;
import de.teamlapen.faction.common.factions.FactionPlayerHandler;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Collection;
import java.util.List;

@EventBusSubscriber(modid = VampirismWitch.MOD_ID)
public final class WitchCommands {
    private WitchCommands() { }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        // Add a child to FactionAPI's existing command tree.
        // Brigadier merges matching literal nodes, preserving "level" and "lord".
        event.getDispatcher().register(Commands.literal("factions")
                .then(Commands.literal("faction")
                        .then(Commands.literal("set")
                                .then(Commands.literal("vampirismwitch:witch")
                                        .then(Commands.literal("archmage")
                                                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                                .executes(ctx -> grantArchmage(ctx.getSource(),
                                                        List.of(ctx.getSource().getPlayerOrException())))
                                                .then(Commands.argument("players", EntityArgument.players())
                                                        .executes(ctx -> grantArchmage(ctx.getSource(),
                                                                EntityArgument.getPlayers(ctx, "players")))))))));
        event.getDispatcher().register(Commands.literal("witchpoints")
                .executes(ctx -> diagnosePoints(ctx.getSource(), ctx.getSource().getPlayerOrException())));
        VampirismWitch.LOGGER.info("Registered /witchpoints and Witch Archmage command");
    }

    /** Shows the real saved purchase state and the FactionAPI balance in-game. */
    private static int diagnosePoints(CommandSourceStack source, ServerPlayer player) {
        var handler = FactionPlayerHandler.get(player);
        if (!handler.isInFaction(WitchFactions.WITCH)) {
            source.sendFailure(Component.literal("You must be a Witch to use /witchpoints"));
            return 0;
        }
        int level = handler.getCurrentLevel(WitchFactions.WITCH);
        int total = WitchSkillPoints.pointBudget(level);
        var skills = WitchPlayer.get(player).getSkillHandler();
        boolean root = skills.isSkillEnabled(WitchSkills.CAULDRON_MASTERY);
        boolean resistance = skills.isSkillEnabled(WitchSkills.POTION_RESISTANCE);
        boolean buff = skills.isSkillEnabled(WitchSkills.POTION_BUFF);
        var witchTree = skills.unlockedSkillTrees().stream()
                .filter(tree -> tree.unwrapKey().map(key ->
                        key.identifier().toString().equals("vampirismwitch:witch/level")).orElse(false))
                .findFirst();
        int available = witchTree.map(skills::getLeftSkillPoints).orElse(-1);
        source.sendSuccess(() -> Component.literal(
                "Witch 0.5.10 | level=" + level + " | earned=" + total
                + " | Potion Resistance=" + (resistance ? "UNLOCKED (cost 1)" : "LOCKED")
                + " | Becoming a Witch=" + (root ? "UNLOCKED (cost 0)" : "LOCKED")
                + " | root runtime cost=" + WitchSkills.CAULDRON_MASTERY.value().getSkillPointCost()
                + " | resistance runtime cost=" + WitchSkills.POTION_RESISTANCE.value().getSkillPointCost()
                + " | FactionAPI available=" + available
                + " | Potion Buff=" + (buff ? "UNLOCKED (cost 1)" : "LOCKED")
                + " | expected available=" + (total - (resistance ? 1 : 0) - (buff ? 1 : 0))), false);
        return 1;
    }

    private static int grantArchmage(CommandSourceStack source, Collection<ServerPlayer> players) {
        int succeeded = 0;
        for (ServerPlayer player : players) {
            FactionPlayerHandler handler = FactionPlayerHandler.get(player);
            if (handler.setFaction(FactionUpdate.maxLord(WitchFactions.WITCH).build())) {
                player.setData(WitchAttachments.ARCHMAGE, true);
                player.refreshDisplayName();
                source.sendSuccess(() ->
                        Component.translatable("command.vampirismwitch.archmage.success", player.getName()), true);
                succeeded++;
            } else {
                source.sendFailure(Component.literal("Could not grant Archmage rank to " + player.getName().getString()));
            }
        }
        return succeeded;
    }
}
