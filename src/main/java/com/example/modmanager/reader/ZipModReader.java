package com.example.modmanager.reader;

import com.example.modmanager.model.ConcreteMod;
import com.example.modmanager.model.Mod;
import com.example.modmanager.model.ModCollection;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** ModReader implementation for ZIP archives. */
public final class ZipModReader implements ModReader {
    public static final String PATCH_MARKER = ".patch_";
    private final AtomicInteger readCount = new AtomicInteger();

    @Override
    public Mod readMod(Path modPath) throws IOException {
        int currentRead = readCount.incrementAndGet();
        String absolutePath = modPath.toAbsolutePath().normalize().toString();
        ModCollection root = new ModCollection(absolutePath, modPath.getFileName().toString());

        try (ZipFile zip = new ZipFile(modPath.toFile())) {
            zip.stream()
                    .filter(entry -> !entry.isDirectory())
                    .filter(entry -> entry.getName().contains(PATCH_MARKER))
                    .forEach(entry -> addEntry(root, absolutePath, entry, currentRead));
        }
        return root;
    }

    @Override
    public int getReadCount() {
        return readCount.get();
    }

    private void addEntry(ModCollection root, String archiveId, ZipEntry entry, int readNumber) {
        String normalized = entry.getName().replace('\\', '/');
        String[] pieces = normalized.split("/");
        ModCollection parent = root;
        StringBuilder id = new StringBuilder(archiveId);

        for (int i = 0; i < pieces.length - 1; i++) {
            id.append("::").append(pieces[i]);
            String childId = id.toString();
            Mod existing = parent.getChildren().stream()
                    .filter(child -> child instanceof ModCollection && child.getId().equals(childId))
                    .findFirst()
                    .orElse(null);
            if (existing == null) {
                existing = new ModCollection(childId, pieces[i]);
                parent.add(existing);
            }
            parent = (ModCollection) existing;
        }

        String fileName = pieces[pieces.length - 1];
        int markerIndex = fileName.indexOf(PATCH_MARKER);
        String prefix = fileName.substring(0, markerIndex);
        String fileId = archiveId + "::" + normalized;
        parent.add(new ConcreteMod(normalized, prefix, fileId, fileName));
    }
}
