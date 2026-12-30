package com.nexora.shared.model;

public class LauncherProfile {
    private String id;
    private String name;
    private String minecraftVersion;
    private String loaderVersion;
    private int allocatedRamMb;
    private int modCount;
    private String description;
    private boolean active;

    public LauncherProfile() {
    }

    public LauncherProfile(String id, String name, String minecraftVersion, String loaderVersion,
                           int allocatedRamMb, int modCount, String description, boolean active) {
        this.id = id;
        this.name = name;
        this.minecraftVersion = minecraftVersion;
        this.loaderVersion = loaderVersion;
        this.allocatedRamMb = allocatedRamMb;
        this.modCount = modCount;
        this.description = description;
        this.active = active;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getMinecraftVersion() { return minecraftVersion; }
    public void setMinecraftVersion(String minecraftVersion) { this.minecraftVersion = minecraftVersion; }
    public String getLoaderVersion() { return loaderVersion; }
    public void setLoaderVersion(String loaderVersion) { this.loaderVersion = loaderVersion; }
    public int getAllocatedRamMb() { return allocatedRamMb; }
    public void setAllocatedRamMb(int allocatedRamMb) { this.allocatedRamMb = allocatedRamMb; }
    public int getModCount() { return modCount; }
    public void setModCount(int modCount) { this.modCount = modCount; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return name;
    }
}
