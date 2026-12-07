package com.example.upgradedwolves.capabilities;

import javax.annotation.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.world.item.ItemStack;

/**
 * Tracks the "training attribute" stored on a food item stack (e.g. meat that
 * has been charged to train a wolf).
 *
 * Forge 1.21 does not support capabilities on ItemStack (ItemStack no longer
 * extends CapabilityProvider, and AttachCapabilitiesEvent never fires for
 * ItemStack), so instead the per-stack holder is kept in a weakly-referenced
 * map. The attribute is intentionally volatile: it is lost on world reload and
 * does not persist with the world.
 */
public class TrainingHandler {
    private static final Map<ItemStack, ITraining> TRAINING_HANDLERS = new WeakHashMap<>();

    public interface ITraining {
        public void setAttribute(int value);
        public void resetAttribute();
        public int getAttribute();
    }

    @Nullable
    public static ITraining getHandler(ItemStack item) {
        if (item == null || item.isEmpty())
            return null;
        return TRAINING_HANDLERS.computeIfAbsent(item, k -> new Training());
    }

    static class Training implements ITraining {
        private int currentAttribute;

        @Override
        public void setAttribute(int value) {
            currentAttribute = value;
        }

        @Override
        public void resetAttribute() {
            currentAttribute = 0;
        }

        @Override
        public int getAttribute() {
            return currentAttribute;
        }
    }
}
