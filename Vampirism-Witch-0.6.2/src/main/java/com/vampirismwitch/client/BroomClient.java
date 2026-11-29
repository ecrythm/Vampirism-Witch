package com.vampirismwitch.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.vampirismwitch.VampirismWitch;
import com.vampirismwitch.broom.BroomControlPayload;
import com.vampirismwitch.broom.BroomEntity;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Renderer, the Right Shift dismount key and the control packets sent while riding. */
@EventBusSubscriber(modid = VampirismWitch.MOD_ID, value = Dist.CLIENT)
public final class BroomClient {
    private BroomClient() { }

    /** Default: Right Shift. Left shift (sneak) flies down instead of dismounting. */
    public static final KeyMapping DISMOUNT = new KeyMapping(
            "key.vampirismwitch.broom_dismount",
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_RSHIFT,
            KeyMapping.Category.MOVEMENT);

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(VampirismWitch.BROOM.get(), BroomRenderer::new);
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(DISMOUNT);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.getConnection() == null) return;
        if (!(player.getVehicle() instanceof BroomEntity)) {
            while (DISMOUNT.consumeClick()) { }
            return;
        }

        Options options = mc.options;
        float forward = (options.keyUp.isDown() ? 1.0F : 0.0F) - (options.keyDown.isDown() ? 1.0F : 0.0F);
        float strafe = (options.keyLeft.isDown() ? 1.0F : 0.0F) - (options.keyRight.isDown() ? 1.0F : 0.0F);
        boolean dismount = false;
        while (DISMOUNT.consumeClick()) dismount = true;

        boolean active = mc.screen == null;
        mc.getConnection().send(new ServerboundCustomPayloadPacket(new BroomControlPayload(
                active ? forward : 0.0F, active ? strafe : 0.0F,
                active && options.keyJump.isDown(), active && options.keyShift.isDown(), active && dismount)));
    }
}
