package com.vampirismwitch.broom;

import com.vampirismwitch.VampirismWitch;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;

@EventBusSubscriber(modid = VampirismWitch.MOD_ID)
public final class BroomFallProtection {
    private BroomFallProtection() {}

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player && player.getVehicle() instanceof BroomEntity) {
            event.setCanceled(true);
            player.resetFallDistance();
        }
    }
}
