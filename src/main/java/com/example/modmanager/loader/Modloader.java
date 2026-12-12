package com.example.modmanager.loader;

import com.example.modmanager.model.Mod;
import com.example.modmanager.reader.ModReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/** Discovers ZIP files and delegates the actual structure parsing to ModReader. */
public final class Modloader {
    private final ModReader modReader;

    public Modloader(ModReader modReader) {
        this.modReader = Objects.requireNonNull(modReader);
    }

    public List<Mod> loadMods(Path modsDirectory) throws IOException {
        if (!Files.exists(modsDirectory)) {
            Files.createDirectories(modsDirectory);
        }
        try (Stream<Path> paths = Files.list(modsDirectory)) {
            return paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase().endsWith(".zip"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString().toLowerCase()))
                    .map(path -> read(path))
                    .toList();
        }
    }

    private Mod read(Path path) {
        try {
            return modReader.readMod(path);
        } catch (IOException exception) {
            throw new ModLoadException("Could not read mod archive: " + path, exception);
        }
    }

    public ModReader getModReader() {
        return modReader;
    }

    public static final class ModLoadException extends RuntimeException {
        public ModLoadException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
