package de.lucalabs.fairylights.platform;

import de.lucalabs.fairylights.Constants;
import de.lucalabs.fairylights.client.model.ModelLoader;
import de.lucalabs.fairylights.client.net.ClientNetworking;
import de.lucalabs.fairylights.main.components.ComponentAccessor;
import de.lucalabs.fairylights.main.components.Keys;
import de.lucalabs.fairylights.platform.services.IPlatformHelper;

import java.util.ServiceLoader;

// Service loaders are a built-in Java feature that allow us to locate implementations of an interface that vary from one
// environment to another. In the context of MultiLoader we use this feature to access a mock API in the common code that
// is swapped out for the platform specific implementation at runtime.
public final class Services {

    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);

    public static final ComponentAccessor COMPONENTS = load(ComponentAccessor.class);
    public static final Keys KEYS = load(Keys.class);

    private Services() {
    }

    // Client only services are held in a nested class so that they are only looked up when first used on the client.
    public static final class Client {
        public static final ClientNetworking NETWORKING = load(ClientNetworking.class);
        public static final ModelLoader MODELS = load(ModelLoader.class);

        private Client() {
        }
    }

    // This code is used to load a service for the current environment. Your implementation of the service must be defined
    // manually by including a text file in META-INF/services named with the fully qualified class name of the service.
    // Inside the file you should write the fully qualified class name of the implementation to load for the platform.
    public static <T> T load(final Class<T> clazz) {
        final T loadedService = ServiceLoader.load(clazz, Services.class.getClassLoader())
                .findFirst()
                .orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
        Constants.LOG.debug("Loaded {} for service {}", loadedService, clazz);
        return loadedService;
    }
}
