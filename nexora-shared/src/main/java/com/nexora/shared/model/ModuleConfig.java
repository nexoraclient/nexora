package com.nexora.shared.model;

public class ModuleConfig {
    private String id;
    private String name;
    private String category;
    private String description;
    private boolean enabled;
    private String version;

    public ModuleConfig() {
    }

    public ModuleConfig(String id, String name, String category, String description,
                        boolean enabled, String version) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.enabled = enabled;
        this.version = version;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
}
