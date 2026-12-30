package com.nexora.launcher.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.nexora.shared.model.HudElementConfig;
import com.nexora.shared.model.LauncherProfile;
import com.nexora.shared.model.ModuleConfig;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Full Stage 2 JSON configuration persistence manager.
 * Stores non-sensitive launcher preferences, profiles, modules, and HUD layout in ~/.nexora/.
 * Never stores passwords, access tokens, or raw user credentials on disk.
 */
public class ConfigManager {

    public static class LauncherSettingsData {
        public String selectedVersion = "1.21.4 (Fabric 0.16.10)";
        public String activeProfileId = "pvp-arena";
        public int allocatedRamMb = 4096;
        public String resolution = "1920 x 1080";
        public boolean fullscreen = false;
        public boolean closeOnLaunch = false;
        public boolean animationsEnabled = true;
        public boolean hardwareAcceleration = true;
        public String accentTheme = "Void Purple";
        public double hudGlobalScale = 1.0;
        public String jvmArgs = "-XX:+UseG1GC -XX:+UnlockExperimentalVMOptions -XX:G1NewSizePercent=20";
        public String gameDirectory = "";
        public String microsoftClientId = "";
    }

    private final Path configDir;
    private final Path settingsFile;
    private final Path profilesFile;
    private final Path modulesFile;
    private final Path hudFile;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public ConfigManager() {
        this.configDir = Path.of(System.getProperty("user.home"), ".nexora");
        this.settingsFile = configDir.resolve("launcher-settings.json");
        this.profilesFile = configDir.resolve("profiles.json");
        this.modulesFile = configDir.resolve("modules.json");
        this.hudFile = configDir.resolve("hud.json");
        ensureDir();
    }

    private void ensureDir() {
        try {
            Files.createDirectories(configDir);
        } catch (IOException ignored) {
        }
    }

    public Path getConfigDirectory() {
        return configDir;
    }

    public LauncherSettingsData loadSettings() {
        return readJson(settingsFile, LauncherSettingsData.class).orElseGet(LauncherSettingsData::new);
    }

    public void saveSettings(LauncherSettingsData data) {
        writeJson(settingsFile, data);
    }

    public Optional<List<LauncherProfile>> loadProfiles() {
        Type type = new TypeToken<List<LauncherProfile>>() {}.getType();
        return readJson(profilesFile, type);
    }

    public void saveProfiles(List<LauncherProfile> profiles) {
        writeJson(profilesFile, profiles);
    }

    public Optional<List<ModuleConfig>> loadModules() {
        Type type = new TypeToken<List<ModuleConfig>>() {}.getType();
        return readJson(modulesFile, type);
    }

    public void saveModules(List<ModuleConfig> modules) {
        writeJson(modulesFile, modules);
    }

    public Optional<List<HudElementConfig>> loadHudElements() {
        Type type = new TypeToken<List<HudElementConfig>>() {}.getType();
        return readJson(hudFile, type);
    }

    public void saveHudElements(List<HudElementConfig> elements) {
        writeJson(hudFile, elements);
    }

    private <T> Optional<T> readJson(Path path, Type type) {
        if (!Files.exists(path)) {
            return Optional.empty();
        }
        try {
            String raw = Files.readString(path, StandardCharsets.UTF_8);
            T parsed = gson.fromJson(raw, type);
            return Optional.ofNullable(parsed);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private void writeJson(Path path, Object value) {
        ensureDir();
        try {
            Files.writeString(path, gson.toJson(value), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    public static Path resolveDefaultMinecraftDir() {
        String appData = System.getenv("APPDATA");
        if (appData != null && !appData.isBlank()) {
            return Path.of(appData, ".minecraft");
        }
        return Path.of(System.getProperty("user.home"), ".minecraft");
    }
}
