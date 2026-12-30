package com.nexora.shared.model;

public class HudElementConfig {
    private String id;
    private String label;
    private String previewText;
    private double x;
    private double y;
    private double scale;
    private boolean visible;

    public HudElementConfig() {
    }

    public HudElementConfig(String id, String label, String previewText,
                            double x, double y, double scale, boolean visible) {
        this.id = id;
        this.label = label;
        this.previewText = previewText;
        this.x = x;
        this.y = y;
        this.scale = scale;
        this.visible = visible;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getPreviewText() { return previewText; }
    public void setPreviewText(String previewText) { this.previewText = previewText; }
    public double getX() { return x; }
    public void setX(double x) { this.x = x; }
    public double getY() { return y; }
    public void setY(double y) { this.y = y; }
    public double getScale() { return scale; }
    public void setScale(double scale) { this.scale = scale; }
    public boolean isVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }
}
