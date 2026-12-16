package com.example.upgradedwolves.entities;

import java.util.ArrayList;
import java.util.List;

import com.example.upgradedwolves.UpgradedWolves;
import com.example.upgradedwolves.capabilities.IWolfStats;
import com.example.upgradedwolves.capabilities.WolfStatsHandler;
import com.example.upgradedwolves.init.ModModelLayers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.WolfArmorLayer;
import net.minecraft.client.renderer.entity.layers.WolfCollarLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

/**
 * Renderer for the mod's upgraded wolves. Replaces the vanilla wolf model with
 * {@link UpgradedWolfModel} (backpack + custom mesh), renders the item carried in
 * the wolf's mouth and draws the tug-of-war rope stored in the wolf stats capability.
 */
public class UpgradedWolfRenderer extends AgeableMobRenderer<Wolf, UpgradedWolfRenderState, UpgradedWolfModel> {
    protected final List<Identifier> showWolfTextures = Util.make(new ArrayList<Identifier>(), (textureList) -> {
        textureList.add(UpgradedWolves.getId("textures/entity/silver_wolf.png"));
        textureList.add(UpgradedWolves.getId("textures/entity/dark_wolf.png"));
        textureList.add(UpgradedWolves.getId("textures/entity/spotted_wolf.png"));
    });

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public UpgradedWolfRenderer(EntityRendererProvider.Context rendererManager) {
        // The mod uses a single custom model for both adults and babies (vanilla behavior).
        super(rendererManager, new UpgradedWolfModel(rendererManager.bakeLayer(ModModelLayers.UPGRADED_WOLF)),
                new UpgradedWolfModel(rendererManager.bakeLayer(ModModelLayers.UPGRADED_WOLF)), 0.5F);

        // Re-add the vanilla wolf layers. They are typed against the vanilla state/model,
        // so an adapter + raw cast is needed to plug them into this subclassed renderer.
        RenderLayerParent<WolfRenderState, net.minecraft.client.model.animal.wolf.WolfModel> layerParent = new RenderLayerParent<>() {
            @Override
            public net.minecraft.client.model.animal.wolf.WolfModel getModel() {
                return (net.minecraft.client.model.animal.wolf.WolfModel) UpgradedWolfRenderer.this.getModel();
            }
        };
        this.addLayer((RenderLayer) new WolfCollarLayer(layerParent));
        this.addLayer((RenderLayer) new WolfArmorLayer(layerParent, rendererManager.getModelSet(), rendererManager.getEquipmentRenderer()));
    }

    @Override
    public UpgradedWolfRenderState createRenderState() {
        return new UpgradedWolfRenderState();
    }

    @Override
    public void extractRenderState(Wolf wolf, UpgradedWolfRenderState state, float partialTicks) {
        super.extractRenderState(wolf, state, partialTicks);
        // Vanilla wolf state fields (normally filled in by WolfRenderer, which we do not extend).
        state.isAngry = wolf.isAngry();
        state.isSitting = wolf.isInSittingPose();
        state.tailAngle = wolf.getTailAngle();
        state.headRollAngle = wolf.getHeadRollAngle(partialTicks);
        state.shakeAnim = wolf.getShakeAnim(partialTicks);
        state.texture = getTextureFor(wolf);
        state.wetShade = wolf.getWetShade(partialTicks);
        state.collarColor = wolf.isTame() ? wolf.getCollarColor() : null;
        state.bodyArmorItem = wolf.getBodyArmorItem().copy();

        // Held item (rendered in the wolf's mouth by submit).
        ItemStack held = wolf.getMainHandItem();
        state.hasHeldItem = !held.isEmpty();
        if (state.hasHeldItem) {
            state.heldItemIsSword = held.is(ItemTags.SWORDS);
            this.itemModelResolver.updateForLiving(state.heldItemState, held, ItemDisplayContext.NONE, wolf);
        }

        // Tug-of-war rope from the wolf stats capability.
        IWolfStats stats = WolfStatsHandler.getHandler(wolf);
        if (stats != null) {
            Entity ropeHolder = stats.getRopeHolder();
            if (ropeHolder != null && ropeHolder.isAlive() && ropeHolder.level() == wolf.level()) {
                float entityYRot = wolf.getPreciseBodyRotation(partialTicks) * ((float) Math.PI / 180.0F);
                Vec3 rotatedAttachOffset = wolf.getLeashOffset(partialTicks).yRot(-entityYRot);
                Vec3 start = wolf.getPosition(partialTicks).add(rotatedAttachOffset);
                Vec3 end = ropeHolder.getRopeHoldPosition(partialTicks);

                BlockPos wolfEyePos = BlockPos.containing(wolf.getEyePosition(partialTicks));
                BlockPos holderEyePos = BlockPos.containing(ropeHolder.getEyePosition(partialTicks));
                EntityRenderState.LeashState leashState = new EntityRenderState.LeashState();
                leashState.offset = rotatedAttachOffset;
                leashState.start = start;
                leashState.end = end;
                leashState.startBlockLight = wolf.level().getBrightness(LightLayer.BLOCK, wolfEyePos);
                leashState.endBlockLight = wolf.level().getBrightness(LightLayer.BLOCK, holderEyePos);
                leashState.startSkyLight = wolf.level().getBrightness(LightLayer.SKY, wolfEyePos);
                leashState.endSkyLight = wolf.level().getBrightness(LightLayer.SKY, holderEyePos);
                leashState.slack = true;
                if (state.leashStates == null) {
                    state.leashStates = new ArrayList<>();
                }
                state.leashStates.add(leashState);
            }
        }
    }

    protected Identifier getTextureFor(Wolf wolf) {
        if (!wolf.isTame()) {
            return wolf.getTexture();
        }
        IWolfStats handler = WolfStatsHandler.getHandler(wolf);
        if (handler == null) {
            return wolf.getTexture();
        }
        switch (handler.getWolfType()) {
            case 0:
                return wolf.getTexture();
            case 1:
                return UpgradedWolves.getId("textures/entity/fighterwolf.png");
            case 2:
                return UpgradedWolves.getId("textures/entity/scavengerwolf.png");
            case 3:
                if (wolf.hasCustomName() && wolf.getCustomName().getString().equals("Strobe")) {
                    return showWolfTextures.get(wolf.getRandom().nextInt(showWolfTextures.size()));
                }
                int fur = handler.getWolfFur();
                if (fur < 0 || fur >= showWolfTextures.size()) {
                    fur = 0;
                }
                return showWolfTextures.get(fur);
            default:
                return UpgradedWolves.getId("textures/entity/pet_dog.png");
        }
    }

    @Override
    protected int getModelTint(UpgradedWolfRenderState state) {
        float wetShade = state.wetShade;
        return wetShade == 1.0F ? -1 : ARGB.colorFromFloat(1.0F, wetShade, wetShade, wetShade);
    }

    @Override
    public Identifier getTextureLocation(UpgradedWolfRenderState state) {
        return state.texture;
    }

    @Override
    public void submit(UpgradedWolfRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
            CameraRenderState camera) {
        super.submit(state, poseStack, submitNodeCollector, camera);

        // Item carried in the wolf's mouth (replaces the old renderStatic call).
        if (state.hasHeldItem) {
            poseStack.pushPose();
            poseStack.rotateDegrees(Axis.YP, -state.bodyRot);
            poseStack.translate(-1 * 0.0625, 0, 7 * 0.0625);
            poseStack.rotateDegrees(Axis.YN, -state.bodyRot);
            poseStack.rotateDegrees(Axis.YP, -(state.bodyRot + state.yRot));
            poseStack.translate(1 * 0.0625, 8.5 * 0.0625, 5.5 * 0.0625);
            poseStack.rotateDegrees(Axis.XN, -state.xRot);
            poseStack.translate(-1 * 0.0625, 0, 0);

            poseStack.translate(0, 1.0 * 0.0625, 0);
            poseStack.rotateDegrees(Axis.XP, 75F);
            poseStack.scale(0.5F, 0.5F, 0.5F);

            poseStack.rotateDegrees(Axis.YP, 90F);
            poseStack.rotateDegrees(Axis.XP, 90F);
            if (state.heldItemIsSword) {
                poseStack.rotateDegrees(Axis.YP, 90F);
                poseStack.rotateDegrees(Axis.ZP, 45F);
                poseStack.translate(6 * 0.0625, 6 * 0.0625, 0);
            }

            state.heldItemState.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY,
                    state.outlineColor);
            poseStack.popPose();
        }
    }
}