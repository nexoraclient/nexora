package com.nexora.launcher.ui.pages;

import com.nexora.launcher.core.LauncherState;
import com.nexora.launcher.ui.components.GlowCard;
import com.nexora.launcher.ui.components.NeonToggleSwitch;
import com.nexora.shared.model.HudElementConfig;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Interactive HUD Editor with drag-and-drop overlay widgets,
 * visibility switches, and live scale slider.
 */
public class HudEditorPage extends ScrollPane {

    private final Map<String, Label> widgetNodes = new HashMap<>();

    public HudEditorPage(LauncherState state, Consumer<String> showToast) {
        setFitToWidth(true);
        setHbarPolicy(ScrollBarPolicy.NEVER);
        getStyleClass().add("nexora-scroll");

        VBox content = new VBox(18);
        content.setPadding(new Insets(26, 28, 28, 28));

        VBox header = new VBox(4);
        Label title = new Label("HUD Editor");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Drag widgets directly on the preview canvas to arrange your in-game overlay.");
        sub.getStyleClass().add("page-subtitle");
        header.getChildren().addAll(title, sub);

        HBox workspace = new HBox(18);

        // Live preview canvas
        Pane previewStage = new Pane();
        previewStage.setMinHeight(380);
        previewStage.setPrefHeight(380);
        previewStage.setPrefWidth(620);
        HBox.setHgrow(previewStage, Priority.ALWAYS);
        previewStage.getStyleClass().add("hud-preview-stage");

        Label hint = new Label("16:9  •  DRAG TO REPOSITION");
        hint.setStyle("-fx-text-fill: rgba(167, 162, 194, 0.35); -fx-font-size: 11px; -fx-font-weight: bold;");
        hint.setLayoutX(230);
        hint.setLayoutY(180);
        previewStage.getChildren().add(hint);

        for (HudElementConfig el : state.getHudElements()) {
            Label widget = new Label(el.getPreviewText());
            widget.getStyleClass().add("hud-widget");
            widget.setLayoutX(el.getX());
            widget.setLayoutY(el.getY());
            widget.setVisible(el.isVisible());
            makeDraggable(widget, el, previewStage);
            widgetNodes.put(el.getId(), widget);
            previewStage.getChildren().add(widget);
        }

        // Right Inspector Panel
        GlowCard inspector = new GlowCard(12);
        inspector.setMinWidth(265);
        inspector.setPrefWidth(275);

        Label insTitle = new Label("OVERLAY WIDGETS");
        insTitle.getStyleClass().add("stat-label");
        inspector.getChildren().add(insTitle);

        for (HudElementConfig el : state.getHudElements()) {
            HBox row = new HBox(8);
            row.setAlignment(Pos.CENTER_LEFT);
            Label lbl = new Label(el.getLabel());
            lbl.setStyle("-fx-text-fill: #EDE9FE; -fx-font-size: 12.5px; -fx-font-weight: bold;");
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            NeonToggleSwitch sw = new NeonToggleSwitch(el.isVisible());
            sw.selectedProperty().addListener((obs, o, n) -> {
                el.setVisible(n);
                Label node = widgetNodes.get(el.getId());
                if (node != null) {
                    node.setVisible(n);
                }
            });
            row.getChildren().addAll(lbl, sp, sw);
            inspector.getChildren().add(row);
        }

        Label scaleLbl = new Label("Global Scale: 1.00x");
        scaleLbl.getStyleClass().add("card-muted");
        Slider scaleSlider = new Slider(0.75, 1.45, state.hudGlobalScaleProperty().get());
        scaleSlider.valueProperty().addListener((obs, o, n) -> {
            double s = n.doubleValue();
            state.hudGlobalScaleProperty().set(s);
            scaleLbl.setText(String.format("Global Scale: %.2fx", s));
            widgetNodes.values().forEach(w -> {
                w.setScaleX(s);
                w.setScaleY(s);
            });
        });

        Button saveBtn = new Button("Save HUD Layout");
        saveBtn.getStyleClass().add("btn-secondary");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setOnAction(e -> showToast.accept("HUD coordinates updated in memory (JSON save added in Stage 2)."));

        inspector.getChildren().addAll(scaleLbl, scaleSlider, saveBtn);

        workspace.getChildren().addAll(previewStage, inspector);
        content.getChildren().addAll(header, workspace);
        setContent(content);
    }

    private void makeDraggable(Label node, HudElementConfig config, Pane bounds) {
        final double[] dragDelta = new double[2];
        node.setOnMousePressed(e -> {
            dragDelta[0] = node.getLayoutX() - e.getSceneX();
            dragDelta[1] = node.getLayoutY() - e.getSceneY();
        });
        node.setOnMouseDragged(e -> {
            double maxX = Math.max(20, bounds.getWidth() - node.getWidth() - 10);
            double maxY = Math.max(20, bounds.getHeight() - node.getHeight() - 10);
            double newX = Math.min(Math.max(10, e.getSceneX() + dragDelta[0]), maxX);
            double newY = Math.min(Math.max(10, e.getSceneY() + dragDelta[1]), maxY);
            node.setLayoutX(newX);
            node.setLayoutY(newY);
            config.setX(newX);
            config.setY(newY);
        });
    }
}
