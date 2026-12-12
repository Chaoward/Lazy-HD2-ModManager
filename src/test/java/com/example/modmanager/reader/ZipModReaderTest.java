package com.example.modmanager.reader;

import com.example.modmanager.model.Mod;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ZipModReaderTest {
    @Test
    void readsPatchFilesAndBuildsOptionCollections() throws IOException {
        Path archive = Files.createTempFile("mod-reader", ".zip");
        try (ZipOutputStream output = new ZipOutputStream(Files.newOutputStream(archive))) {
            add(output, "base.patch_main");
            add(output, "hd/textures.patch_hd");
            add(output, "ignored.txt");
        }

        ZipModReader reader = new ZipModReader();
        Mod mod = reader.readMod(archive);

        assertEquals(1, reader.getReadCount());
        assertEquals(2, countLeaves(mod));
        assertTrue(mod.getChildren().stream().anyMatch(child -> child.getDisplayName().equals("hd")));
    }

    private static void add(ZipOutputStream output, String name) throws IOException {
        output.putNextEntry(new ZipEntry(name));
        output.write(name.getBytes());
        output.closeEntry();
    }

    private static int countLeaves(Mod mod) {
        if (mod.isLeaf()) return 1;
        return mod.getChildren().stream().mapToInt(ZipModReaderTest::countLeaves).sum();
    }
}
