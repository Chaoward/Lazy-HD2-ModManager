package com.example.modmanager.model;

import java.util.List;

/** Component in the mod Composite tree. */
public interface Mod {
    String getId();

    String getDisplayName();

    boolean isEnabled();

    void setEnabled(boolean enabled);

    List<Mod> getChildren();

    default boolean isLeaf() {
        return getChildren().isEmpty();
    }

    default void add(Mod child) {
        throw new UnsupportedOperationException("Only ModCollection can contain children");
    }
}
