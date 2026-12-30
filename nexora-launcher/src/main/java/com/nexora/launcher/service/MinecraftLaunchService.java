package com.nexora.launcher.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.nexora.shared.model.LauncherProfile;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Stage 2 launcher engine for official installed Minecraft + Fabric 1.21.4.
 * Resolves version JSON (including inheritsFrom), builds the classpath, and launches
 * the game process strictly using an official Microsoft OAuth MinecraftSession.
 */
public class MinecraftLaunchService {

    public record LaunchResult(boolean started, String message) {
    }

    private final Gson gson = new Gson();

    /**
     * Scans installed Minecraft / Fabric version directories inside gameDir/versions.
     */
    public List<String> scanInstalledVersions(Path gameDir) {
        List<String> found = new ArrayList<>();
        Path versionsDir = gameDir.resolve("versions");
        if (!Files.isDirectory(versionsDir)) {
            return found;
        }
        try (Stream<Path> stream = Files.list(versionsDir)) {
            stream.filter(Files::isDirectory)
                    .map(p -> p.getFileName().toString())
                    .filter(name -> Files.exists(versionsDir.resolve(name).resolve(name + ".json")))
                    .sorted()
                    .forEach(found::add);
        } catch (Exception ignored) {
        }
        return found;
    }

    /**
     * Launches the installed Minecraft version asynchronously.
     */
    public CompletableFuture<LaunchResult> launchAsync(
            Path gameDir,
            LauncherProfile profile,
            String versionId,
            int ramMb,
            String jvmArgsRaw,
            boolean fullscreen,
            String resolution,
            MicrosoftAuthService.MinecraftSession session,
            Consumer<String> onStatus
    ) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (session == null) {
                    return new LaunchResult(false,
                            "Please sign in with your official Microsoft account before launching.");
                }
                if (gameDir == null || !Files.isDirectory(gameDir)) {
                    return new LaunchResult(false,
                            "Minecraft folder not found: " + gameDir + ". Check path in Settings.");
                }

                onStatus.accept("RESOLVING VERSION...");
                Path versionDir = gameDir.resolve("versions").resolve(versionId);
                Path versionJsonFile = versionDir.resolve(versionId + ".json");
                if (!Files.exists(versionJsonFile)) {
                    return new LaunchResult(false,
                            "Version '" + versionId + "' is not installed in " + gameDir.resolve("versions")
                                    + ". Install Fabric 1.21.4 via the official Fabric Installer first.");
                }

                JsonObject versionJson = readJson(versionJsonFile);
                JsonObject parentJson = null;
                String baseVersionId = versionId;
                if (versionJson.has("inheritsFrom")) {
                    baseVersionId = versionJson.get("inheritsFrom").getAsString();
                    Path parentJsonFile = gameDir.resolve("versions").resolve(baseVersionId)
                            .resolve(baseVersionId + ".json");
                    if (!Files.exists(parentJsonFile)) {
                        return new LaunchResult(false,
                                "Missing base vanilla version '" + baseVersionId + "'. Launch it once in the official Minecraft Launcher.");
                    }
                    parentJson = readJson(parentJsonFile);
                }

                String mainClass = versionJson.has("mainClass")
                        ? versionJson.get("mainClass").getAsString()
                        : (parentJson != null && parentJson.has("mainClass")
                                ? parentJson.get("mainClass").getAsString()
                                : "net.minecraft.client.main.Main");

                String assetIndexId = extractAssetIndex(versionJson, parentJson, baseVersionId);

                onStatus.accept("BUILDING CLASSPATH...");
                Path librariesDir = gameDir.resolve("libraries");
                Set<String> classpath = new LinkedHashSet<>();
                if (parentJson != null) {
                    collectLibraries(parentJson, librariesDir, classpath);
                }
                collectLibraries(versionJson, librariesDir, classpath);

                Path clientJar = gameDir.resolve("versions").resolve(baseVersionId)
                        .resolve(baseVersionId + ".jar");
                if (Files.exists(clientJar)) {
                    classpath.add(clientJar.toAbsolutePath().toString());
                }

                if (classpath.isEmpty()) {
                    return new LaunchResult(false, "No Minecraft libraries found in " + librariesDir);
                }

                String javaBin = Path.of(System.getProperty("java.home"), "bin",
                        isWindows() ? "java.exe" : "java").toString();

                List<String> cmd = new ArrayList<>();
                cmd.add(javaBin);
                cmd.add("-Xms512M");
                cmd.add("-Xmx" + Math.max(1024, ramMb) + "M");
                if (jvmArgsRaw != null && !jvmArgsRaw.isBlank()) {
                    Arrays.stream(jvmArgsRaw.trim().split("\\s+"))
                            .filter(s -> !s.isBlank())
                            .forEach(cmd::add);
                }
                cmd.add("-Djava.library.path=" + gameDir.resolve("versions").resolve(baseVersionId).resolve("natives"));
                cmd.add("-cp");
                cmd.add(String.join(File.pathSeparator, classpath));
                cmd.add(mainClass);

                cmd.add("--username");
                cmd.add(session.username());
                cmd.add("--version");
                cmd.add(versionId);
                cmd.add("--gameDir");
                cmd.add(gameDir.toAbsolutePath().toString());
                cmd.add("--assetsDir");
                cmd.add(gameDir.resolve("assets").toAbsolutePath().toString());
                cmd.add("--assetIndex");
                cmd.add(assetIndexId);
                cmd.add("--uuid");
                cmd.add(session.uuid());
                cmd.add("--accessToken");
                cmd.add(session.accessToken());
                cmd.add("--userType");
                cmd.add("msa");

                if (fullscreen) {
                    cmd.add("--fullscreen");
                } else if (resolution != null && resolution.contains("x")) {
                    String[] parts = resolution.split("x");
                    if (parts.length == 2) {
                        cmd.add("--width");
                        cmd.add(parts[0].trim());
                        cmd.add("--height");
                        cmd.add(parts[1].trim());
                    }
                }

                ensureClientModInstalled(gameDir, versionId, onStatus);

                onStatus.accept("LAUNCHING " + (profile != null ? profile.getName().toUpperCase() : "MINECRAFT") + "...");
                ProcessBuilder pb = new ProcessBuilder(cmd);
                pb.directory(gameDir.toFile());
                pb.redirectErrorStream(true);
                Process process = pb.start();

                // Drain process logs on daemon thread
                Thread logThread = new Thread(() -> {
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            System.out.println("[MC] " + line);
                        }
                    } catch (Exception ignored) {
                    }
                }, "nexora-mc-logger");
                logThread.setDaemon(true);
                logThread.start();

                return new LaunchResult(true, "Minecraft launched (" + versionId + ") as " + session.username() + "!");
            } catch (Exception e) {
                return new LaunchResult(false, "Launch error: " + e.getMessage());
            }
        });
    }


    /**
     * Automatically installs the bundled NEXORA Fabric 1.21.4 client mod into gameDir/mods
     * when launched with a Fabric version, so friends only need one Windows installer.
     */
    private void ensureClientModInstalled(Path gameDir, String versionId, Consumer<String> onStatus) {
        if (versionId == null || !versionId.toLowerCase().contains("fabric")) {
            return;
        }
        try {
            Path modsDir = gameDir.resolve("mods");
            Files.createDirectories(modsDir);
            Path targetJar = modsDir.resolve("nexora-client-1.0.0-alpha.jar");

            // Check bundled resource inside launcher JAR first, then ./mods fallback
            try (var in = getClass().getResourceAsStream("/com/nexora/launcher/mods/nexora-client.jar")) {
                if (in != null) {
                    onStatus.accept("INSTALLING NEXORA CLIENT...");
                    Files.copy(in, targetJar, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    return;
                }
            }
            Path localJar = Path.of("mods", "nexora-client.jar");
            if (Files.exists(localJar)) {
                onStatus.accept("INSTALLING NEXORA CLIENT...");
                Files.copy(localJar, targetJar, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception ignored) {
        }
    }

    private void collectLibraries(JsonObject versionJson, Path librariesDir, Set<String> classpath) {
        if (!versionJson.has("libraries")) {
            return;
        }
        JsonArray libs = versionJson.getAsJsonArray("libraries");
        for (JsonElement el : libs) {
            if (!el.isJsonObject()) {
                continue;
            }
            JsonObject lib = el.getAsJsonObject();
            if (!isAllowedOnCurrentOs(lib)) {
                continue;
            }
            Path jarPath = null;
            if (lib.has("downloads") && lib.getAsJsonObject("downloads").has("artifact")) {
                String rel = lib.getAsJsonObject("downloads").getAsJsonObject("artifact")
                        .get("path").getAsString();
                jarPath = librariesDir.resolve(rel);
            } else if (lib.has("name")) {
                jarPath = resolveMavenPath(librariesDir, lib.get("name").getAsString());
            }
            if (jarPath != null && Files.exists(jarPath)) {
                classpath.add(jarPath.toAbsolutePath().toString());
            }
        }
    }

    private Path resolveMavenPath(Path librariesDir, String coord) {
        String[] parts = coord.split(":");
        if (parts.length < 3) {
            return null;
        }
        String groupPath = parts[0].replace('.', '/');
        String artifact = parts[1];
        String version = parts[2];
        String classifier = parts.length >= 4 ? "-" + parts[3] : "";
        String fileName = artifact + "-" + version + classifier + ".jar";
        return librariesDir.resolve(groupPath).resolve(artifact).resolve(version).resolve(fileName);
    }

    private boolean isAllowedOnCurrentOs(JsonObject lib) {
        if (!lib.has("rules")) {
            return true;
        }
        String osName = currentOsRuleName();
        boolean allowed = false;
        for (JsonElement rEl : lib.getAsJsonArray("rules")) {
            JsonObject rule = rEl.getAsJsonObject();
            String action = rule.get("action").getAsString();
            boolean matches = true;
            if (rule.has("os") && rule.getAsJsonObject("os").has("name")) {
                matches = osName.equals(rule.getAsJsonObject("os").get("name").getAsString());
            }
            if (matches) {
                allowed = "allow".equals(action);
            }
        }
        return allowed;
    }

    private String extractAssetIndex(JsonObject versionJson, JsonObject parentJson, String fallback) {
        if (versionJson.has("assetIndex")) {
            return versionJson.getAsJsonObject("assetIndex").get("id").getAsString();
        }
        if (parentJson != null && parentJson.has("assetIndex")) {
            return parentJson.getAsJsonObject("assetIndex").get("id").getAsString();
        }
        return fallback;
    }

    private JsonObject readJson(Path file) throws Exception {
        String raw = Files.readString(file, StandardCharsets.UTF_8);
        return gson.fromJson(raw, JsonObject.class);
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }

    private static String currentOsRuleName() {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) return "windows";
        if (os.contains("mac")) return "osx";
        return "linux";
    }
}
