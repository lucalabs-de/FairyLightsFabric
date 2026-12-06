package de.lucalabs.fairylights.main.string;

import de.lucalabs.fairylights.Constants;
import de.lucalabs.fairylights.main.registries.FairyLightRegistries;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

public class StringTypes {

    public static final StringType BLACK_STRING = register("black_string", () -> new StringType(0x323232));
    public static final StringType WHITE_STRING = register("white_string", () -> new StringType(0xF0F0F0));

    private static StringType register(final String name, Supplier<? extends StringType> supplier) {
        Identifier identifier = Identifier.tryBuild(Constants.MOD_ID, name);
        return Registry.register(FairyLightRegistries.STRING_TYPES, identifier, supplier.get());
    }

    public static void initialize() {
        Constants.LOG.info("Initializing string types");
    }
}
