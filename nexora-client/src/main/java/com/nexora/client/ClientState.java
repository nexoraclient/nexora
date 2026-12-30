package com.nexora.client;

import com.nexora.shared.model.HudElementConfig;
import com.nexora.shared.model.ModuleConfig;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe in-game state synchronized with NEXORA Launcher via IPC.
 */
public final class ClientState {

    private final Map<String, ModuleConfig> modulesById = new ConcurrentHashMap<>();
    private final List<HudElementConfig> hudElements = new CopyOnWriteArrayList<>();
    private volatile boolean launcherConnected = false;

    public void updateModules(List<ModuleConfig> modules) {
        modulesById.clear();
        if (modules != null) {
            for (ModuleConfig m : modules) {
                if (m.getId() != null) {
                    modulesById.put(m.getId(), m);
                }
            }
        }
    }

    public void updateHudElements(List<HudElementConfig> elements) {
        hudElements.clear();
        if (elements != null) {
            hudElements.addAll(elements);
        }
    }

    public boolean isModuleEnabled(String id) {
        ModuleConfig m = modulesById.get(id);
        return m != null && m.isEnabled();
    }

    public List<HudElementConfig> getHudElements() {
        return hudElements;
    }

    public boolean isLauncherConnected() {
        return launcherConnected;
    }

    public void setLauncherConnected(boolean connected) {
        this.launcherConnected = connected;
    }
}
