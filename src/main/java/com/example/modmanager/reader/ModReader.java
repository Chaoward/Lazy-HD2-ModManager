package com.example.modmanager.reader;

import com.example.modmanager.model.Mod;

import java.io.IOException;
import java.nio.file.Path;

/** Reads one mod archive into a Composite tree. */
public interface ModReader {
    /**
     * Reads a mod when the implementation already has a source configured.
     * Implementations used by Modloader normally use the path-aware overload.
     */
    default Mod readMod() throws IOException {
        throw new UnsupportedOperationException("This ModReader requires a mod path");
    }

    Mod readMod(Path modPath) throws IOException;

    default int getReadCount() {
        return 0;
    }
}
