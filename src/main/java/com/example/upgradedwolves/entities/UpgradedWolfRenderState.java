package com.example.upgradedwolves.entities;

import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;

/**
 * Render state for {@link UpgradedWolfRenderer}. Extends the vanilla wolf render state with
 * the data needed to render the wolf's held item (mouth-carried toy/weapon) after the model
 * has been submitted. The tug-of-war rope is appended to {@code leashStates} by the renderer,
 * so it needs no extra field here.
 */
public class UpgradedWolfRenderState extends WolfRenderState {
    /** Resolved model for the item carried in the wolf's mouth (empty when nothing is held). */
    public final ItemStackRenderState heldItemState = new ItemStackRenderState();
    /** Whether the wolf is holding something in its main hand. */
    public boolean hasHeldItem;
    /** Whether the held item is a sword (swords get an extra diagonal rotation). */
    public boolean heldItemIsSword;
}