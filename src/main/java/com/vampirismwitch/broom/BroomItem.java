package com.vampirismwitch.broom;

import com.vampirismwitch.VampirismWitch;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/** Right-click a block to place the broom as an entity. Only level 4+ witches with the skill can. */
public class BroomItem extends Item {
    public BroomItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        if (player == null || level.isClientSide()) return InteractionResult.SUCCESS;

        if (!BroomRules.canUse(player)) {
            BroomRules.denyMessage(player);
            return InteractionResult.SUCCESS;
        }

        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
            return InteractionResult.FAIL;
        }

        BroomEntity broom = new BroomEntity(VampirismWitch.BROOM.get(), level);
        broom.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        broom.setYRot(player.getYRot());
        if (!level.noCollision(broom) || !level.addFreshEntity(broom)) {
            return InteractionResult.FAIL;
        }
        if (!player.getAbilities().instabuild) context.getItemInHand().shrink(1);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context,
                                TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.empty());
        tooltip.accept(Component.translatable("tooltip.vampirismwitch.faction_specifics")
                .withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("tooltip.vampirismwitch.witch").withColor(0x74517F));
        tooltip.accept(Component.translatable("tooltip.vampirismwitch.broom_required_level")
                .withStyle(ChatFormatting.RED));
    }
}
