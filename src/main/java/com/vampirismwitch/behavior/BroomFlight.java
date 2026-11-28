package com.vampirismwitch.behavior;

import com.vampirismwitch.VampirismWitch;
import com.vampirismwitch.item.BroomItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import java.util.WeakHashMap;
import java.util.Map;

@EventBusSubscriber(modid = VampirismWitch.MOD_ID)
public final class BroomFlight {
    private record Previous(boolean mayfly, boolean flying, float speed) {}
    private static final Map<ServerPlayer, Previous> ACTIVE = new WeakHashMap<>();
    private BroomFlight() {}

    public static void toggle(ServerPlayer player) {
        if (ACTIVE.containsKey(player)) {
            stop(player);
            return;
        }
        if (!BroomItem.canUseBroom(player)) return;
        var abilities = player.getAbilities();
        ACTIVE.put(player, new Previous(abilities.mayfly, abilities.flying, abilities.getFlyingSpeed()));
        abilities.mayfly = true;
        abilities.flying = true;
        abilities.setFlyingSpeed(0.075F);
        player.onUpdateAbilities();
        player.displayClientMessage(Component.literal("Broom flight enabled"), true);
    }

    private static void stop(ServerPlayer player) {
        Previous previous = ACTIVE.remove(player);
        if (previous == null) return;
        var abilities = player.getAbilities();
        abilities.mayfly = previous.mayfly() || player.isCreative() || player.isSpectator();
        abilities.flying = abilities.mayfly && previous.flying();
        abilities.setFlyingSpeed(previous.speed());
        player.onUpdateAbilities();
        player.resetFallDistance();
        player.displayClientMessage(Component.literal("Broom flight disabled"), true);
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !ACTIVE.containsKey(player)) return;
        if (!player.isAlive() || !BroomItem.canUseBroom(player)
                || (!player.getMainHandItem().is(VampirismWitch.BROOM.get())
                    && !player.getOffhandItem().is(VampirismWitch.BROOM.get()))) {
            stop(player);
        }
    }
}
