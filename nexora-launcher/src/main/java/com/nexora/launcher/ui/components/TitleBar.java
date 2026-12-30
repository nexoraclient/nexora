package com.nexora.launcher.ui.components;

import com.nexora.launcher.core.LauncherState;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

/**
 * Custom frameless window title bar with drag movement and neon controls.
 */
public class TitleBar extends HBox {

    private double dragOffsetX;
    private double dragOffsetY;

    public TitleBar(Stage stage, LauncherState state, Runnable onAccountClick) {
        setMinHeight(46);
        setPrefHeight(46);
        setMaxHeight(46);
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(10);
        getStyleClass().add("title-bar");

        Circle dot = new Circle(4, Color.web("#00E5FF"));
        Label brand = new Label("NEXORA LAUNCHER");
        brand.getStyleClass().add("title-brand-text");

        Label stagePill = new Label("STAGE 1  •  UI PREVIEW");
        stagePill.getStyleClass().add("title-stage-pill");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Account button (Official Microsoft OAuth 2.0 placeholder for Stage 2)
        HBox accountPill = new HBox(8);
        accountPill.setAlignment(Pos.CENTER);
        accountPill.getStyleClass().add("account-pill");
        Label accountLabel = new Label();
        accountLabel.textProperty().bind(state.accountLabelProperty());
        accountLabel.getStyleClass().add("account-pill-label");
        accountPill.getChildren().addAll(
                NexoraIcons.createStroke(NexoraIcons.USER, 14, "#00E5FF"),
                accountLabel
        );
        accountPill.setOnMouseClicked(e -> {
            if (onAccountClick != null) {
                onAccountClick.run();
            }
        });

        Button minBtn = createWindowButton(NexoraIcons.MINIMIZE, "#C4B5FD", false);
        minBtn.setOnAction(e -> stage.setIconified(true));

        Button maxBtn = createWindowButton(NexoraIcons.MAXIMIZE, "#C4B5FD", false);
        maxBtn.setOnAction(e -> stage.setMaximized(!stage.isMaximized()));

        Button closeBtn = createWindowButton(NexoraIcons.CLOSE, "#F5F3FF", true);
        closeBtn.setOnAction(e -> stage.close());

        getChildren().addAll(dot, brand, stagePill, spacer, accountPill, minBtn, maxBtn, closeBtn);

        // Window dragging
        setOnMousePressed(e -> {
            if (!stage.isMaximized()) {
                dragOffsetX = e.getSceneX();
                dragOffsetY = e.getSceneY();
            }
        });
        setOnMouseDragged(e -> {
            if (!stage.isMaximized()) {
                stage.setX(e.getScreenX() - dragOffsetX);
                stage.setY(e.getScreenY() - dragOffsetY);
            }
        });
        setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                stage.setMaximized(!stage.isMaximized());
            }
        });
    }

    private Button createWindowButton(String iconPath, String color, boolean closeStyle) {
        Button btn = new Button();
        StackPane iconWrap = new StackPane(NexoraIcons.createStroke(iconPath, 13, color));
        btn.setGraphic(iconWrap);
        btn.getStyleClass().add("win-btn");
        if (closeStyle) {
            btn.getStyleClass().add("win-btn-close");
        }
        return btn;
    }
}
