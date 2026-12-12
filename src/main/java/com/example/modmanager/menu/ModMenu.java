package com.example.modmanager.menu;

import com.example.modmanager.config.Config;
import com.example.modmanager.install.ModInstaller;
import com.example.modmanager.model.Mod;
import com.example.modmanager.persistence.SaveHandler;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.List;
import java.util.Objects;

/** Context for the State-pattern console UI. */
public final class ModMenu {
    private final Config config;
    private final ModInstaller installer;
    private final SaveHandler saveHandler;
    private final List<Mod> mods;
    private final ConsoleInput input;
    private MenuState state = new MainMenuState();
    private boolean running = true;

    public ModMenu(Config config, ModInstaller installer, SaveHandler saveHandler, List<Mod> mods) throws IOException {
        this(config, installer, saveHandler, mods, new InputStreamReader(System.in));
    }

    ModMenu(Config config, ModInstaller installer, SaveHandler saveHandler, List<Mod> mods, Reader reader) throws IOException {
        this.config = Objects.requireNonNull(config);
        this.installer = Objects.requireNonNull(installer);
        this.saveHandler = Objects.requireNonNull(saveHandler);
        this.mods = Objects.requireNonNull(mods);
        this.input = new ConsoleInput(reader);
        saveHandler.read(config.getSaveFile());
        saveHandler.apply(mods);
    }

    public void run() {
        while (running) {
            state.display(this);
        }
        save();
    }

    public List<Mod> getMods() { return mods; }
    public Config getConfig() { return config; }
    public void setState(MenuState state) { this.state = state; }
    ConsoleInput.Key readKey() throws IOException { return input.readKey(); }

    void returnToMain() {
        saveNow();
        setState(new MainMenuState());
    }

    int install() throws IOException { return installer.install(mods); }

    void stop() { running = false; }

    void stopWithError(Exception exception) {
        System.err.println("Menu error: " + exception.getMessage());
        running = false;
    }

    void pause() {
        System.out.println("Press Enter to continue.");
    }

    void saveNow() {
        save();
    }

    private void save() {
        try {
            saveHandler.write(config.getSaveFile(), mods);
        } catch (IOException exception) {
            System.err.println("Could not save mod state: " + exception.getMessage());
        }
    }
}
