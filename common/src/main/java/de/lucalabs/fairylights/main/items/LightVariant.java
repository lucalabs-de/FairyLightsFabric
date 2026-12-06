package de.lucalabs.fairylights.main.items;

import de.lucalabs.fairylights.main.feature.light.LightBehavior;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

public abstract class LightVariant<T extends LightBehavior> {
    public static final int MAX_LIGHT_LEVEL = 15;

    private int lightLevel = MAX_LIGHT_LEVEL;

    public int getLightLevel() {
        return this.lightLevel;
    }

    void setLightLevel(final int lightLevel) {
        this.lightLevel = lightLevel;
    }

    public abstract boolean parallelsCord();

    public abstract float getSpacing();

    public abstract AABB getBounds();

    public abstract double getFloorOffset();

    public abstract T createBehavior(final ItemStack stack);

    public abstract boolean isOrientable();

    public static synchronized Optional<LightVariant<?>> get(final ItemStack provider) {
        return provider.getItem() instanceof LightItem item ? Optional.of(item.getBlock().getVariant()) : Optional.empty();
    }
}
