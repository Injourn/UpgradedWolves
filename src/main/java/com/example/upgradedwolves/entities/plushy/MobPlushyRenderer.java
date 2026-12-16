package com.example.upgradedwolves.entities.plushy;

import java.util.EnumMap;
import java.util.Map;

import com.example.upgradedwolves.init.ModModelLayers;
import com.example.upgradedwolves.items.MobPlushy;
import com.example.upgradedwolves.utils.MobPlushyType;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemStack;

public class MobPlushyRenderer extends EntityRenderer<MobPlushyEntity, MobPlushyRenderState> {
    private final Map<MobPlushyType, EntityModel<? super MobPlushyRenderState>> models = new EnumMap<>(MobPlushyType.class);

    public MobPlushyRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager);
        models.put(MobPlushyType.ZOMBIE, new ZombiePlushyModel(renderManager.bakeLayer(ModModelLayers.ZOMBIE_PLUSH)));
        models.put(MobPlushyType.SKELETON, new SkeletonPlushyModel(renderManager.bakeLayer(ModModelLayers.SKELETON_PLUSH)));
        models.put(MobPlushyType.CREEPER, new CreeperPlushyModel(renderManager.bakeLayer(ModModelLayers.CREEPER_PLUSH)));
    }

    @Override
    public MobPlushyRenderState createRenderState() {
        return new MobPlushyRenderState();
    }

    @Override
    public void extractRenderState(MobPlushyEntity entityIn, MobPlushyRenderState state, float partialTicks) {
        super.extractRenderState(entityIn, state, partialTicks);

        ItemStack item = entityIn.getItem();
        if (item != null && !item.isEmpty() && item.getItem() instanceof MobPlushy plush) {
            state.model = this.models.get(plush.plushType);
            state.texture = MobPlushy.getPlushTexture(plush);
        }
    }

    @Override
    public void submit(MobPlushyRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
            CameraRenderState camera) {
        super.submit(state, poseStack, submitNodeCollector, camera);

        if (state.model != null && state.texture != null) {
            state.model.setupAnim(state);
            submitNodeCollector.submitModel(state.model, state, poseStack, state.model.renderType(state.texture),
                    state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
    }
}