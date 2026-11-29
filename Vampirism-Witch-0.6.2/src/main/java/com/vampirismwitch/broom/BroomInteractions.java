package com.vampirismwitch.broom;

import com.vampirismwitch.VampirismWitch;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Right click sits on the broom, Shift + right click picks it up. Plain sneaking never dismounts. */
@EventBusSubscriber(modid = VampirismWitch.MOD_ID)
public final class BroomInteractions {
    private BroomInteractions() { }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof BroomEntity broom)) return;
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getLevel().isClientSide()) return;

        Player player = event.getEntity();
        if (!BroomRules.canUse(player)) {
            BroomRules.denyMessage(player);
            return;
        }
        if (player.isShiftKeyDown()) {
            pickUp(player, broom);
        } else if (!broom.isVehicle() && !player.isPassenger()) {
            broom.clearControls();
            player.startRiding(broom);
        }
    }

    private static void pickUp(Player player, BroomEntity broom) {
        if (broom.isVehicle()) return;
        ItemStack stack = new ItemStack(VampirismWitch.WITCH_BROOM.get());
        broom.discard();
        if (!player.addItem(stack)) player.drop(stack, false);
    }

    /**
     * Prevent ordinary sneak-dismount while preserving non-sneak removal paths.
     */
    @SubscribeEvent
    public static void onMount(EntityMountEvent event) {
        if (!event.isDismounting()) return;
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntityBeingMounted() instanceof BroomEntity broom)) return;
        if (!(event.getEntityMounting() instanceof Player player)) return;
        if (broom.isRemoved() || !player.isAlive() || broom.isDismountAllowed()) return;
        if (player.isShiftKeyDown()) event.setCanceled(true);
    }
}
