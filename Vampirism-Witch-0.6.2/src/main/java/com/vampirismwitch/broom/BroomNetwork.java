package com.vampirismwitch.broom;

import com.vampirismwitch.VampirismWitch;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = VampirismWitch.MOD_ID)
public final class BroomNetwork {
    private BroomNetwork() { }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(BroomControlPayload.TYPE, BroomControlPayload.STREAM_CODEC, BroomNetwork::handle);
    }

    private static void handle(BroomControlPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (!(player.getVehicle() instanceof BroomEntity broom)) return;
            if (broom.getFirstPassenger() != player) return;
            if (payload.dismount() || !BroomRules.canUse(player)) {
                broom.dismountRider();
                return;
            }
            broom.setControls(payload.forward(), payload.strafe(), payload.ascend(), payload.descend());
        });
    }
}
