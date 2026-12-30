# NEXORA — Stage 1 (Launcher UI & Architecture)

Futuristic Neon desktop launcher & modular Fabric 1.21.4 client architecture built with **Java 21**, **JavaFX 21**, **Gradle**, and **JSON**.

## Project Modules
- `nexora-shared` — Shared JSON models (`LauncherProfile`, `ModuleConfig`, `HudElementConfig`, `UpdateInfo`) and IPC protocol contract (`NexoraIpcProtocol`).
- `nexora-launcher` — **Stage 1 implemented**: Frameless Futuristic Neon JavaFX launcher with animated sidebar navigation across all 7 pages (`Home`, `Modules`, `HUD Editor`, `Profiles`, `Cosmetics`, `Settings`, `Updates`).
- `nexora-client` — **Stage 3 scaffold**: Separate Fabric 1.21.4 client module (disabled in `settings.gradle.kts` until Stage 3 so Stage 1 builds immediately).

## Requirements (Windows)
- **JDK 21** (e.g., Eclipse Temurin 21)
- **Gradle 8.8+** (or open the root folder in IntelliJ IDEA, which downloads Gradle automatically)

## Build & Run Stage 1
```powershell
gradle :nexora-launcher:run
```

Or build without launching:
```powershell
gradle :nexora-launcher:build
```

## Security Policy
- Official Microsoft OAuth 2.0 flow only (planned for Stage 2).
- No fake authentication and no password storage.

## Roadmap
- **Stage 1 (Done):** Premium Futuristic Neon Launcher UI, custom vector icons, animations, interactive HUD drag editor, and working navigation.
- **Stage 2 (Next):** JSON persistence in `~/.nexora/`, full profile CRUD, official Microsoft OAuth 2.0 Device Code login, and Fabric 1.21.4 launch pipeline.
- **Stage 3:** Enable `nexora-client` (Fabric 1.21.4) and connect via localhost IPC (`127.0.0.1:47291`).
