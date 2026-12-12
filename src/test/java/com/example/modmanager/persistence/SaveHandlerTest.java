package com.example.modmanager.persistence;

import com.example.modmanager.model.ConcreteMod;
import com.example.modmanager.model.ModCollection;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SaveHandlerTest {
    @Test
    void persistsRootAndChildStates() throws Exception {
        ModCollection root = new ModCollection("/mods/a.zip", "a.zip");
        ConcreteMod child = new ConcreteMod("option/file.patch_a", "file", "/mods/a.zip::option/file.patch_a", "file.patch_a");
        root.add(child);
        root.setEnabled(false);
        child.setEnabled(true);

        Path saveFile = Files.createTempFile("mod-state", ".csv");
        SaveHandler writer = new SaveHandler();
        writer.write(saveFile, List.of(root));

        ModCollection loadedRoot = new ModCollection("/mods/a.zip", "a.zip");
        ConcreteMod loadedChild = new ConcreteMod("option/file.patch_a", "file", "/mods/a.zip::option/file.patch_a", "file.patch_a");
        loadedRoot.add(loadedChild);
        SaveHandler reader = new SaveHandler();
        reader.read(saveFile);
        reader.apply(List.of(loadedRoot));

        assertFalse(loadedRoot.isEnabled());
        assertTrue(loadedChild.isEnabled());
    }
}
