package com.example.upgradedwolves.entities.plushy;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;

/**
 * Render state for {@link MobPlushyRenderer}. Holds the resolved plushy model and
 * texture, which depend on which mob plushy item the entity is carrying.
 */
public class MobPlushyRenderState extends EntityRenderState {
    /** Resolved model for the plushy (null when the entity carries no plushy item). */
    public EntityModel<? super MobPlushyRenderState> model;
    /** Texture of the carried plushy (null when the entity carries no plushy item). */
    public Identifier texture;
}