package com.nexora.launcher.ui.components;

import javafx.scene.effect.DropShadow;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * Reusable Futuristic Neon card container with subtle hover glow.
 */
public class GlowCard extends VBox {

    private final DropShadow hoverShadow = new DropShadow(22, Color.web("#7C3AED", 0.34));

    public GlowCard() {
        this(10);
    }

    public GlowCard(double spacing) {
        super(spacing);
        getStyleClass().add("glow-card");
        hoverProperty().addListener((obs, wasHover, isHover) ->
                setEffect(isHover ? hoverShadow : null));
    }

    public void setActiveStyle(boolean active) {
        if (active) {
            if (!getStyleClass().contains("glow-card-active")) {
                getStyleClass().add("glow-card-active");
            }
        } else {
            getStyleClass().remove("glow-card-active");
        }
    }
}
