package me.imbanana.whatwemissed.neoforge.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class RegistryManager<B, T extends Consumer<B>> {
    private final List<T> pending = new ArrayList<>();
    private final List<Runnable> hooks = new ArrayList<>();

    public RegistryManager() {}

    public void addToQueue(T value) {
        pending.add(value);
    }

    public void addHook(Runnable runnable) {
        hooks.add(runnable);
    }

    public void processQueue(B registrar) {
        List.copyOf(pending).forEach(entry -> entry.accept(registrar));
        pending.clear();
    }

    public void triggerHooks() {
        List.copyOf(hooks).forEach(Runnable::run);
        hooks.clear();
    }

    public void processRegistry(B registrar) {
        this.triggerHooks();
        this.processQueue(registrar);
    }
}
