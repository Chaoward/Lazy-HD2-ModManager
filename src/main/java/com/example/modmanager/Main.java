package com.example.modmanager;

import com.example.modmanager.config.Config;
import com.example.modmanager.install.ModInstaller;
import com.example.modmanager.loader.Modloader;
import com.example.modmanager.menu.ModMenu;
import com.example.modmanager.persistence.SaveHandler;
import com.example.modmanager.reader.ZipModReader;

import java.nio.file.Path;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) throws Exception {
        Path configPath = args.length == 0 ? Path.of("config.json") : Path.of(args[0]);
        Config config = Config.getInstance(configPath);
        Modloader loader = new Modloader(new ZipModReader());
        var mods = loader.loadMods(config.getModsDirectory());
        ModInstaller installer = new ModInstaller(config, loader);
        new ModMenu(config, installer, new SaveHandler(), mods).run();
    }
}
