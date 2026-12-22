package de.lucalabs.fairylights.client.renderer;

import de.lucalabs.fairylights.Common;
import de.lucalabs.fairylights.platform.Services;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Standalone models that are rendered by the mod's renderers but don't belong to a block or item.
 * Loading them is loader specific, see {@link de.lucalabs.fairylights.client.model.ModelLoader}.
 */
public final class ExtraModels {
    public record Baked(QuadCollection quads, ItemTransforms transforms) {}

    public record Key(Identifier id) {}

    public static final Key FENCE_FASTENER = new Key(Common.id("block/fence_fastener"));
    public static final Key TRIANGLE_PENNANT = new Key(Common.id("entity/triangle_pennant"));
    public static final Key SQUARE_PENNANT = new Key(Common.id("entity/square_pennant"));

    public static final Key SPEARHEAD_PENNANT = new Key(Common.id("entity/spearhead_pennant"));
    public static final Key SWALLOWTAIL_PENNANT = new Key(Common.id("entity/swallowtail_pennant"));

    /** The models of the letter bunting, by character. */
    public static final Map<Character, Key> LETTERS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ&!?".chars().boxed()
            .collect(Collectors.toUnmodifiableMap(cp -> (char) (int) cp, ExtraModels::letter));

    public static final List<Key> ALL = Stream.concat(
            Stream.of(FENCE_FASTENER, TRIANGLE_PENNANT, SPEARHEAD_PENNANT, SWALLOWTAIL_PENNANT, SQUARE_PENNANT),
            LETTERS.values().stream()).toList();

    private ExtraModels() {}

    private static Key letter(final int codepoint) {
        final String name = Character.getName(codepoint).toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "_");
        return new Key(Common.id("entity/letter/" + name));
    }

    public static Baked get(final Key key) {
        return Services.Client.MODELS.get(key);
    }

    /**
     * Bakes the model with the given id. The model has to be marked as a dependency during model resolution.
     */
    public static Baked bake(final ModelBaker baker, final Identifier id) {
        final ResolvedModel model = baker.getModel(id);
        return new Baked(
                model.bakeTopGeometry(model.getTopTextureSlots(), baker, BlockModelRotation.IDENTITY),
                model.getTopTransforms());
    }
}
