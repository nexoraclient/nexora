package com.nexora.launcher.core;

public enum PageId {
    HOME("Home", "Overview & Launch"),
    MODULES("Modules", "Client Enhancements"),
    HUD_EDITOR("HUD Editor", "Live Overlay Layout"),
    PROFILES("Profiles", "Version Presets"),
    COSMETICS("Cosmetics", "Visual Themes & Flair"),
    SETTINGS("Settings", "System & Auth"),
    UPDATES("Updates", "Release Notes");

    private final String title;
    private final String subtitle;

    PageId(String title, String subtitle) {
        this.title = title;
        this.subtitle = subtitle;
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }
}
