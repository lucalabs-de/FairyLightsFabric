package de.lucalabs.fairylights.main.jingle;

import de.lucalabs.fairylights.Common;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/** Loads the jingles of the data packs. The folder a jingle is in names its library. */
public final class JingleManager extends SimpleJsonResourceReloadListener<Jingle> {
    public static final Identifier ID = Common.id("jingles");

    public static final JingleManager INSTANCE = new JingleManager();

    private Map<String, JingleLibrary> libraries = Map.of();

    private JingleManager() {
        super(Jingle.CODEC, FileToIdConverter.json("jingles"));
    }

    public JingleLibrary get(final String library) {
        return this.libraries.getOrDefault(library, JingleLibrary.empty());
    }

    @Override
    protected void apply(final Map<Identifier, Jingle> jingles, final ResourceManager manager, final ProfilerFiller profiler) {
        final Map<String, JingleLibrary.Builder> builders = new HashMap<>();
        jingles.forEach((file, jingle) -> {
            final String path = file.getPath();
            final int slash = path.indexOf('/');
            builders.computeIfAbsent(path.substring(0, Math.max(0, slash)), l -> new JingleLibrary.Builder())
                    .add(file.withPath(path.substring(slash + 1)), jingle);
        });
        final Map<String, JingleLibrary> libraries = new HashMap<>();
        builders.forEach((name, builder) -> libraries.put(name, builder.build()));
        this.libraries = Map.copyOf(libraries);
    }
}
