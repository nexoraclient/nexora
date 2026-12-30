package com.nexora.shared.model;

import java.util.List;

public class UpdateInfo {
    private String version;
    private String date;
    private String title;
    private String tag;
    private List<String> changes;

    public UpdateInfo() {
    }

    public UpdateInfo(String version, String date, String title, String tag, List<String> changes) {
        this.version = version;
        this.date = date;
        this.title = title;
        this.tag = tag;
        this.changes = changes;
    }

    public String getVersion() { return version; }
    public String getDate() { return date; }
    public String getTitle() { return title; }
    public String getTag() { return tag; }
    public List<String> getChanges() { return changes; }
}
