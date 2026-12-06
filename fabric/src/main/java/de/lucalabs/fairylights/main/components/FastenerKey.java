package de.lucalabs.fairylights.main.components;

import de.lucalabs.fairylights.main.fastener.Fastener;
import org.jetbrains.annotations.Nullable;
import org.ladysnake.cca.api.v3.component.ComponentAccess;

/**
 * Exposes the Cardinal Components fastener component through the loader independent {@link Key} API.
 */
public class FastenerKey implements Key<Fastener<?>> {

    @Override
    public @Nullable Fastener<?> tryGetFor(final Object o) {
        if (!(o instanceof ComponentAccess)) {
            return null;
        }
        return FairyLightComponents.FASTENER.maybeGet(o).flatMap(GenericComponent::get).orElse(null);
    }

    public void syncFor(final Object o) {
        if (o instanceof ComponentAccess) {
            FairyLightComponents.FASTENER.sync(o);
        }
    }
}
