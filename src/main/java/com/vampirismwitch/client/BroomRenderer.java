package com.vampirismwitch.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.vampirismwitch.broom.BroomEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * Draws the broom with the 3D model of the witch_broom item (item display context NONE).
 * The model is baked 2 blocks long with the front (stick end) on +Z and centered on the origin.
 */
public class BroomRenderer extends EntityRenderer<BroomEntity, BroomRenderState> {
    /** Height of the stick above the entity's feet. */
    private static final float STICK_HEIGHT = 0.2F;

    private final ItemModelResolver itemModelResolver;

    public BroomRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
    }

    @Override
    public BroomRenderState createRenderState() {
        return new BroomRenderState();
    }

    @Override
    public void extractRenderState(BroomEntity entity, BroomRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.yRot = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
        this.itemModelResolver.updateForTopItem(state.item, entity.getItem(),
                ItemDisplayContext.NONE, entity.level(), null, entity.getId());
    }

    @Override
    public void submit(BroomRenderState state, PoseStack poseStack,
                       SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.0F, STICK_HEIGHT, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-state.yRot));
        state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
