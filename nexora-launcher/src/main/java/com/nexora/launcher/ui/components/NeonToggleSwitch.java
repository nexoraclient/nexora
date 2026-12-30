package com.nexora.launcher.ui.components;

import javafx.animation.FillTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Custom animated pill toggle switch styled for Futuristic Neon UI.
 */
public class NeonToggleSwitch extends StackPane {

    private static final double TRACK_W = 46;
    private static final double TRACK_H = 24;
    private static final Color OFF_COLOR = Color.web("#231A3C");
    private static final Color ON_COLOR = Color.web("#00CFE8");

    private final BooleanProperty selected = new SimpleBooleanProperty(false);
    private final Rectangle track;
    private final Circle knob;
    private final DropShadow glow;

    public NeonToggleSwitch(boolean initialValue) {
        setMinSize(TRACK_W, TRACK_H);
        setMaxSize(TRACK_W, TRACK_H);
        setPrefSize(TRACK_W, TRACK_H);
        setAlignment(Pos.CENTER_LEFT);
        setCursor(Cursor.HAND);

        track = new Rectangle(TRACK_W, TRACK_H);
        track.setArcWidth(TRACK_H);
        track.setArcHeight(TRACK_H);
        track.setFill(initialValue ? ON_COLOR : OFF_COLOR);
        track.setStroke(Color.web("#A855F7", initialValue ? 0.85 : 0.4));
        track.setStrokeWidth(1.2);

        glow = new DropShadow(12, Color.web("#00E5FF", 0.65));

        knob = new Circle(9, Color.WHITE);
        knob.setTranslateX(initialValue ? 24 : 3);
        if (initialValue) {
            track.setEffect(glow);
        }

        getChildren().addAll(track, knob);
        selected.set(initialValue);

        setOnMouseClicked(e -> setSelected(!isSelected()));
        selected.addListener((obs, oldVal, newVal) -> animateState(newVal));
    }

    private void animateState(boolean on) {
        TranslateTransition slide = new TranslateTransition(Duration.millis(170), knob);
        slide.setToX(on ? 24 : 3);
        slide.setInterpolator(Interpolator.EASE_OUT);

        FillTransition fill = new FillTransition(Duration.millis(170), track,
                on ? OFF_COLOR : ON_COLOR,
                on ? ON_COLOR : OFF_COLOR);

        track.setStroke(Color.web("#A855F7", on ? 0.85 : 0.4));
        track.setEffect(on ? glow : null);

        new ParallelTransition(slide, fill).play();
    }

    public boolean isSelected() {
        return selected.get();
    }

    public void setSelected(boolean value) {
        selected.set(value);
    }

    public BooleanProperty selectedProperty() {
        return selected;
    }
}
