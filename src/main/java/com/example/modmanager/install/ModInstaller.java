package com.example.modmanager.install;

import com.example.modmanager.config.Config;
import com.example.modmanager.loader.Modloader;
import com.example.modmanager.model.ConcreteMod;
import com.example.modmanager.model.Mod;
import com.example.modmanager.reader.ModReader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

/** Facade for installing enabled patch files from discovered ZIP mods. */
public final class ModInstaller {
    private final Config config;
    private final Modloader modloader;
    private final ModReader modReader;

    public ModInstaller(Config config, Modloader modloader) {
        this.config = Objects.requireNonNull(config);
        this.modloader = Objects.requireNonNull(modloader);
        this.modReader = modloader.getModReader();
    }

    public int install() throws IOException {
        return install(modloader.loadMods(config.getModsDirectory()));
    }

    public int install(Iterable<Mod> mods) throws IOException {
        Files.createDirectories(config.getInstallDirectory());
        int copied = 0;
        for (Mod mod : mods) {
            if (mod.isEnabled()) {
                copied += copyEnabled(mod, mod.getId());
            }
        }
        return copied;
    }

    private int copyEnabled(Mod mod, String archiveId) throws IOException {
        if (!mod.isEnabled()) {
            return 0;
        }
        if (mod instanceof ConcreteMod concrete) {
            Path archive = Path.of(archiveId);
            String entryName = concrete.getFilePath();
            Path destination = config.getInstallDirectory().resolve(withReadCount(entryName));
            Files.createDirectories(destination.getParent());
            try (java.util.zip.ZipFile zip = new java.util.zip.ZipFile(archive.toFile());
                 InputStream input = zip.getInputStream(zip.getEntry(entryName))) {
                Files.copy(input, destination, StandardCopyOption.REPLACE_EXISTING);
            }
            return 1;
        }

        int copied = 0;
        for (Mod child : mod.getChildren()) {
            copied += copyEnabled(child, archiveId);
        }
        return copied;
    }

    private String withReadCount(String entryName) {
        int marker = entryName.indexOf(".patch_");
        if (marker < 0) {
            return entryName;
        }
        String prefix = entryName.substring(0, marker);
        String suffix = entryName.substring(marker + ".patch_".length());
        String relativeDirectory = "";
        int slash = prefix.lastIndexOf('/');
        if (slash >= 0) {
            relativeDirectory = prefix.substring(0, slash + 1);
            prefix = prefix.substring(slash + 1);
        }
        return relativeDirectory + prefix + "_" + modReader.getReadCount() + ".patch_" + suffix;
    }
}
