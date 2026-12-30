package com.nexora.launcher.core;

import com.nexora.launcher.service.ConfigManager;
import com.nexora.launcher.service.NexoraIpcServer;
import com.nexora.shared.model.HudElementConfig;
import com.nexora.shared.model.LauncherProfile;
import com.nexora.shared.model.ModuleConfig;
import com.nexora.shared.model.UpdateInfo;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Observable launcher state backed by JSON files in ~/.nexora/ via ConfigManager.
 */
public class LauncherState {

    private final ConfigManager configManager;
    private NexoraIpcServer ipcServer;

    private final StringProperty selectedVersion = new SimpleStringProperty("1.21.4 (Fabric 0.16.10)");
    private final StringProperty clientStatus = new SimpleStringProperty("READY TO LAUNCH");
    private final StringProperty accountLabel = new SimpleStringProperty("Sign in (Microsoft)");
    private final StringProperty accentTheme = new SimpleStringProperty("Void Purple");
    private final IntegerProperty allocatedRamMb = new SimpleIntegerProperty(4096);
    private final BooleanProperty fullscreen = new SimpleBooleanProperty(false);
    private final BooleanProperty closeOnLaunch = new SimpleBooleanProperty(false);
    private final BooleanProperty animationsEnabled = new SimpleBooleanProperty(true);
    private final BooleanProperty hardwareAcceleration = new SimpleBooleanProperty(true);
    private final DoubleProperty hudGlobalScale = new SimpleDoubleProperty(1.0);
    private final StringProperty resolution = new SimpleStringProperty("1920 x 1080");
    private final StringProperty jvmArgs = new SimpleStringProperty(
            "-XX:+UseG1GC -XX:+UnlockExperimentalVMOptions -XX:G1NewSizePercent=20");
    private final StringProperty gameDirectory = new SimpleStringProperty(
            ConfigManager.resolveDefaultMinecraftDir().toString());
    private final StringProperty microsoftClientId = new SimpleStringProperty("");

    private final ObservableList<String> availableVersions = FXCollections.observableArrayList(
            "fabric-loader-0.16.10-1.21.4",
            "1.21.4",
            "1.21.1"
    );

    private final ObservableList<LauncherProfile> profiles = FXCollections.observableArrayList();
    private final ObjectProperty<LauncherProfile> activeProfile = new SimpleObjectProperty<>();
    private final ObservableList<ModuleConfig> modules = FXCollections.observableArrayList();
    private final ObservableList<HudElementConfig> hudElements = FXCollections.observableArrayList();
    private final ObservableList<UpdateInfo> updates = FXCollections.observableArrayList();

    public LauncherState(ConfigManager configManager) {
        this.configManager = configManager;
        loadOrSeedData();
        seedUpdates();
    }

    private void loadOrSeedData() {
        ConfigManager.LauncherSettingsData s = configManager.loadSettings();
        selectedVersion.set(s.selectedVersion != null ? s.selectedVersion : "fabric-loader-0.16.10-1.21.4");
        allocatedRamMb.set(Math.max(1024, s.allocatedRamMb));
        resolution.set(s.resolution != null ? s.resolution : "1920 x 1080");
        fullscreen.set(s.fullscreen);
        closeOnLaunch.set(s.closeOnLaunch);
        animationsEnabled.set(s.animationsEnabled);
        hardwareAcceleration.set(s.hardwareAcceleration);
        accentTheme.set(s.accentTheme != null ? s.accentTheme : "Void Purple");
        hudGlobalScale.set(s.hudGlobalScale > 0 ? s.hudGlobalScale : 1.0);
        jvmArgs.set(s.jvmArgs != null ? s.jvmArgs : "");
        if (s.gameDirectory != null && !s.gameDirectory.isBlank()) {
            gameDirectory.set(s.gameDirectory);
        }
        if (s.microsoftClientId != null) {
            microsoftClientId.set(s.microsoftClientId);
        }

        List<LauncherProfile> loadedProfiles = configManager.loadProfiles().orElseGet(this::defaultProfiles);
        profiles.setAll(loadedProfiles);
        LauncherProfile chosen = profiles.stream()
                .filter(p -> p.getId().equals(s.activeProfileId) || p.isActive())
                .findFirst()
                .orElse(profiles.isEmpty() ? null : profiles.get(0));
        activeProfile.set(chosen);

        List<ModuleConfig> loadedModules = configManager.loadModules().orElseGet(this::defaultModules);
        modules.setAll(loadedModules);

        List<HudElementConfig> loadedHud = configManager.loadHudElements().orElseGet(this::defaultHudElements);
        hudElements.setAll(loadedHud);
    }

    public void saveSettings() {
        ConfigManager.LauncherSettingsData s = new ConfigManager.LauncherSettingsData();
        s.selectedVersion = selectedVersion.get();
        s.activeProfileId = activeProfile.get() != null ? activeProfile.get().getId() : "";
        s.allocatedRamMb = allocatedRamMb.get();
        s.resolution = resolution.get();
        s.fullscreen = fullscreen.get();
        s.closeOnLaunch = closeOnLaunch.get();
        s.animationsEnabled = animationsEnabled.get();
        s.hardwareAcceleration = hardwareAcceleration.get();
        s.accentTheme = accentTheme.get();
        s.hudGlobalScale = hudGlobalScale.get();
        s.jvmArgs = jvmArgs.get();
        s.gameDirectory = gameDirectory.get();
        s.microsoftClientId = microsoftClientId.get();
        configManager.saveSettings(s);
    }

    public void saveProfiles() {
        configManager.saveProfiles(new ArrayList<>(profiles));
    }

    public void setIpcServer(NexoraIpcServer ipcServer) {
        this.ipcServer = ipcServer;
    }

    public void saveModules() {
        List<ModuleConfig> copy = new ArrayList<>(modules);
        configManager.saveModules(copy);
        if (ipcServer != null) ipcServer.broadcastModules(copy);
    }

    public void saveHud() {
        List<HudElementConfig> copy = new ArrayList<>(hudElements);
        configManager.saveHudElements(copy);
        saveSettings();
        if (ipcServer != null) ipcServer.broadcastHud(copy);
    }

    private List<LauncherProfile> defaultProfiles() {
        return List.of(
                new LauncherProfile("pvp-arena", "PvP Arena", "1.21.4",
                        "Fabric 0.16.10", 4096, 14,
                        "High-FPS competitive preset tuned for low latency and crisp visibility.", true),
                new LauncherProfile("survival-plus", "Survival Plus", "1.21.4",
                        "Fabric 0.16.10", 6144, 28,
                        "Enhanced visuals, quality-of-life HUD widgets, and balanced shaders.", false),
                new LauncherProfile("minimal-fps", "Minimal FPS", "1.21.1",
                        "Fabric 0.16.9", 3072, 8,
                        "Ultra-lightweight performance profile for maximum frame stability.", false)
        );
    }

    private List<ModuleConfig> defaultModules() {
        return List.of(
                new ModuleConfig("fps-boost", "FPS Boost", "Performance",
                        "Smart entity culling, particle throttling, and frame pacing optimizer.", true, "v2.4"),
                new ModuleConfig("toggle-sprint", "Toggle Sprint", "Utility",
                        "Hold-free sprint & sneak state with subtle HUD status indicator.", true, "v1.6"),
                new ModuleConfig("keystrokes", "Keystrokes", "HUD",
                        "Minimal neon WASD + LMB/RMB input overlay with live CPS readout.", true, "v1.9"),
                new ModuleConfig("freelook", "Freelook 360", "Visual",
                        "Orbit the camera smoothly around your character without rotating.", false, "v1.3"),
                new ModuleConfig("fullbright", "Fullbright", "Visual",
                        "Balanced night visibility boost preserving deep cave contrast.", true, "v1.2"),
                new ModuleConfig("motion-blur", "Motion Blur", "Visual",
                        "Cinematic radial velocity blur tuned for 144Hz+ displays.", false, "v1.5"),
                new ModuleConfig("zoom", "Tactical Zoom", "Utility",
                        "Smooth scroll-adjustable optical zoom with cinematic mouse dampening.", true, "v1.8"),
                new ModuleConfig("armor-hud", "Armor Status", "HUD",
                        "Compact durability bars and enchantment pips for equipped gear.", true, "v1.4"),
                new ModuleConfig("crosshair-plus", "Crosshair+", "Visual",
                        "Vector reticle customization with dynamic hit-color accents.", false, "v1.1")
        );
    }

    private List<HudElementConfig> defaultHudElements() {
        return List.of(
                new HudElementConfig("watermark", "NEXORA Watermark", "NEXORA  •  1.21.4", 20, 18, 1.0, true),
                new HudElementConfig("fps", "FPS Counter", "240 FPS", 20, 62, 1.0, true),
                new HudElementConfig("ping", "Ping Monitor", "18 ms", 132, 62, 1.0, true),
                new HudElementConfig("coords", "Coordinates", "X 142  Y 64  Z -318", 20, 106, 1.0, true),
                new HudElementConfig("keystrokes", "Keystrokes", "W\nA  S  D", 500, 170, 1.0, true),
                new HudElementConfig("armor", "Armor HUD", "Armor 98%  •  Blade 100%", 20, 260, 1.0, true)
        );
    }

    private void seedUpdates() {
        updates.addAll(
                new UpdateInfo(
                        "v1.1.0-stage2",
                        "Dec 30, 2026",
                        "JSON Persistence, Microsoft OAuth & Launch Engine",
                        "STAGE 2",
                        List.of(
                                "Full JSON persistence in ~/.nexora/ for settings, profiles, modules, and HUD layout.",
                                "Official Microsoft OAuth 2.0 Device Code flow (XBL -> XSTS -> Minecraft Services, zero stored passwords).",
                                "Real Fabric 1.21.4 & vanilla launch engine reading installed .minecraft/versions.",
                                "Profile creation & deletion dialogs synced across Home and Profiles."
                        )
                ),
                new UpdateInfo(
                        "v1.0.0-alpha",
                        "Dec 30, 2026",
                        "Obsidian Glass Launcher UI & NX Branding",
                        "UI",
                        List.of(
                                "Custom frameless JavaFX 21 launcher with minimalist NX monogram logo.",
                                "Obsidian Aurora hero banner, ambient particle background, and 7 working pages.",
                                "GitHub Actions workflow for automated Windows .exe packaging via jpackage."
                        )
                )
        );
    }

    public Path getGameDirPath() {
        return Path.of(gameDirectory.get());
    }

    public StringProperty selectedVersionProperty() { return selectedVersion; }
    public StringProperty clientStatusProperty() { return clientStatus; }
    public StringProperty accountLabelProperty() { return accountLabel; }
    public StringProperty accentThemeProperty() { return accentTheme; }
    public IntegerProperty allocatedRamMbProperty() { return allocatedRamMb; }
    public BooleanProperty fullscreenProperty() { return fullscreen; }
    public BooleanProperty closeOnLaunchProperty() { return closeOnLaunch; }
    public BooleanProperty animationsEnabledProperty() { return animationsEnabled; }
    public BooleanProperty hardwareAccelerationProperty() { return hardwareAcceleration; }
    public DoubleProperty hudGlobalScaleProperty() { return hudGlobalScale; }
    public StringProperty resolutionProperty() { return resolution; }
    public StringProperty jvmArgsProperty() { return jvmArgs; }
    public StringProperty gameDirectoryProperty() { return gameDirectory; }
    public StringProperty microsoftClientIdProperty() { return microsoftClientId; }
    public ObservableList<String> getAvailableVersions() { return availableVersions; }
    public ObservableList<LauncherProfile> getProfiles() { return profiles; }
    public ObjectProperty<LauncherProfile> activeProfileProperty() { return activeProfile; }
    public ObservableList<ModuleConfig> getModules() { return modules; }
    public ObservableList<HudElementConfig> getHudElements() { return hudElements; }
    public ObservableList<UpdateInfo> getUpdates() { return updates; }

    public int countEnabledModules() {
        return (int) modules.stream().filter(ModuleConfig::isEnabled).count();
    }

    public void activateProfile(LauncherProfile target) {
        for (LauncherProfile p : profiles) {
            p.setActive(p == target);
        }
        activeProfile.set(target);
        if (target != null) {
            allocatedRamMb.set(target.getAllocatedRamMb());
        }
        saveProfiles();
        saveSettings();
    }

    public void addProfile(LauncherProfile profile) {
        profiles.add(profile);
        saveProfiles();
    }

    public void deleteProfile(LauncherProfile profile) {
        if (profiles.size() <= 1 || profile == null) {
            return;
        }
        profiles.remove(profile);
        if (activeProfile.get() == profile) {
            activateProfile(profiles.get(0));
        } else {
            saveProfiles();
        }
    }
}
