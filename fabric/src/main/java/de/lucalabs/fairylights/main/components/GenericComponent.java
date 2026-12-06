package de.lucalabs.fairylights.main.components;

import de.lucalabs.fairylights.main.fastener.Fastener;
import org.ladysnake.cca.api.v3.component.Component;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public abstract class GenericComponent<T> implements Component {

    @Nullable
    protected T delegate;

    public GenericComponent() {
        this.delegate = null;
    }

    public Optional<T> get() {
        return Optional.ofNullable(this.delegate);
    }

    public GenericComponent<T> set(T delegate) {
        this.delegate = delegate;
        return this;
    }

    public boolean isEmpty() {
        return delegate == null;
    }
}
