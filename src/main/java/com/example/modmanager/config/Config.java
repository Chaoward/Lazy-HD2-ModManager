package com.example.modmanager.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Thread-safe JSON-backed singleton for global application paths. */
public final class Config {
    private static volatile Config instance;

    private Path modsDirectory;
    private Path installDirectory;
    private Path saveFile;

    private Config() {
    }

    public static Config getInstance(Path configFile) throws IOException {
        Config result = instance;
        if (result == null) {
            synchronized (Config.class) {
                result = instance;
                if (result == null) {
                    result = read(configFile);
                    instance = result;
                }
            }
        }
        return result;
    }

    public static Config getInstance() throws IOException {
        return getInstance(Path.of("config.json"));
    }

    private static Config read(Path configFile) throws IOException {
        if (!Files.exists(configFile)) {
            throw new IOException("Config file does not exist: " + configFile.toAbsolutePath());
        }
        String json = Files.readString(configFile);
        Config config = new Config();
        config.modsDirectory = Path.of(requiredJsonString(json, "modsDirectory"));
        config.installDirectory = Path.of(requiredJsonString(json, "installDirectory"));
        config.saveFile = Path.of(requiredJsonString(json, "saveFile"));
        return config;
    }

    private static String requiredJsonString(String json, String key) throws IOException {
        Pattern pattern = Pattern.compile("\\\"" + Pattern.quote(key) + "\\\"\\s*:\\s*\\\"((?:\\\\.|[^\\\"\\\\])*)\\\"");
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            throw new IOException("Config must define string field: " + key);
        }
        return matcher.group(1).replace("\\\\\\\"", "\\\"").replace("\\\\\\\\", "\\\\");
    }

    public Path getModsDirectory() {
        return modsDirectory;
    }

    public Path getInstallDirectory() {
        return installDirectory;
    }

    public Path getSaveFile() {
        return saveFile;
    }

    public void setModsDirectory(Path modsDirectory) {
        this.modsDirectory = Objects.requireNonNull(modsDirectory);
    }

    public void setInstallDirectory(Path installDirectory) {
        this.installDirectory = Objects.requireNonNull(installDirectory);
    }

    public void setSaveFile(Path saveFile) {
        this.saveFile = Objects.requireNonNull(saveFile);
    }
}
