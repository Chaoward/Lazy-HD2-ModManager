package com.example.modmanager.model;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Leaf component for an installable .patch_ file in a ZIP archive. */
public final class ConcreteMod implements Mod {
    private final String filePath;
    private final String prefix;
    private final String id;
    private final String displayName;
    private boolean enabled = true;

    public ConcreteMod(String filePath, String prefix, String id, String displayName) {
        this.filePath = Objects.requireNonNull(filePath);
        this.prefix = Objects.requireNonNull(prefix);
        this.id = Objects.requireNonNull(id);
        this.displayName = Objects.requireNonNull(displayName);
    }

    public String getFilePath() {
        return filePath;
    }

    public String getPrefix() {
        return prefix;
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
        return Collections.emptyList();
    }
}
