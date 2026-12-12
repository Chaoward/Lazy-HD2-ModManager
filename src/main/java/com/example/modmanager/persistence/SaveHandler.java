package com.example.modmanager.persistence;

import com.example.modmanager.model.Mod;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Reads and writes the enabled state of mod Composite nodes as CSV. */
public final class SaveHandler {
    private final Map<String, Boolean> states = new HashMap<>();

    public void read(Path saveFile) throws IOException {
        states.clear();
        if (!Files.exists(saveFile)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(saveFile, StandardCharsets.UTF_8)) {
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                if (first && line.trim().equalsIgnoreCase("modPath,enable")) {
                    first = false;
                    continue;
                }
                first = false;
                if (line.isBlank()) {
                    continue;
                }
                int separator = line.lastIndexOf(',');
                if (separator <= 0) {
                    continue;
                }
                String id = line.substring(0, separator).trim();
                String enabled = line.substring(separator + 1).trim();
                states.put(id, Boolean.parseBoolean(enabled));
            }
        }
    }

    public void write(Path saveFile, List<Mod> mods) throws IOException {
        Path parent = saveFile.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(saveFile, StandardCharsets.UTF_8)) {
            writer.write("modPath,enable");
            writer.newLine();
            for (Mod mod : mods) {
                writeTree(writer, mod);
            }
        }
    }

    public void apply(List<Mod> mods) {
        for (Mod mod : mods) {
            applyTree(mod);
        }
    }

    public boolean getState(String id, boolean defaultValue) {
        return states.getOrDefault(id, defaultValue);
    }

    public void setState(String id, boolean enabled) {
        states.put(id, enabled);
    }

    private void applyTree(Mod mod) {
        mod.setEnabled(states.getOrDefault(mod.getId(), mod.isEnabled()));
        for (Mod child : mod.getChildren()) {
            applyTree(child);
        }
    }

    private void writeTree(BufferedWriter writer, Mod mod) throws IOException {
        writer.write(escape(mod.getId()));
        writer.write(',');
        writer.write(Boolean.toString(mod.isEnabled()));
        writer.newLine();
        for (Mod child : mod.getChildren()) {
            writeTree(writer, child);
        }
    }

    private String escape(String value) {
        return value.replace("\"", "\"\"");
    }
}
