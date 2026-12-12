package com.example.modmanager.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Composite node representing a ZIP mod or a directory/option inside it. */
public final class ModCollection implements Mod {
    private final String id;
    private final String displayName;
    private final List<Mod> children = new ArrayList<>();
    private boolean enabled = true;

    public ModCollection(String id, String displayName) {
        this.id = Objects.requireNonNull(id);
        this.displayName = Objects.requireNonNull(displayName);
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public List<Mod> getChildren() {
        return Collections.unmodifiableList(children);
    }

    @Override
    public void add(Mod child) {
        children.add(Objects.requireNonNull(child));
    }
}
