package com.nexora.launcher.ui.pages;

import com.nexora.launcher.core.LauncherState;
import com.nexora.launcher.ui.components.GlowCard;
import com.nexora.launcher.ui.components.NexoraIcons;
import com.nexora.shared.model.LauncherProfile;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/**
 * Profiles management page for switching between Fabric version presets.
 */
public class ProfilesPage extends ScrollPane {

    private final LauncherState state;
    private final Consumer<String> showToast;
    private final FlowPane grid = new FlowPane(16, 16);

    public ProfilesPage(LauncherState state, Consumer<String> showToast) {
        this.state = state;
        this.showToast = showToast;

        setFitToWidth(true);
        setHbarPolicy(ScrollBarPolicy.NEVER);
        getStyleClass().add("nexora-scroll");

        VBox content = new VBox(18);
        content.setPadding(new Insets(26, 28, 28, 28));

        HBox headerRow = new HBox(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(4);
        Label title = new Label("Profiles");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Manage isolated Minecraft + Fabric instances with dedicated RAM and mod sets.");
        sub.getStyleClass().add("page-subtitle");
        titleBox.getChildren().addAll(title, sub);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Button addBtn = new Button("New Profile");
        addBtn.setGraphic(NexoraIcons.createStroke(NexoraIcons.PLUS, 14, "#00E5FF"));
        addBtn.getStyleClass().add("btn-secondary");
        addBtn.setOnAction(e -> {
            int nextNum = state.getProfiles().size() + 1;
            LauncherProfile created = new LauncherProfile(
                    "custom-" + nextNum,
                    "Custom Preset " + nextNum,
                    "1.21.4",
                    "Fabric 0.16.10",
                    4096,
                    0,
                    "User-created profile ready for Stage 2 mod management.",
                    false
            );
            state.addProfile(created);
            refreshCards();
            showToast.accept("Created profile: " + created.getName());
        });

        headerRow.getChildren().addAll(titleBox, sp, addBtn);

        grid.setPrefWrapLength(920);
        refreshCards();
        state.activeProfileProperty().addListener((obs, o, n) -> refreshCards());

        content.getChildren().addAll(headerRow, grid);
        setContent(content);
    }

    private void refreshCards() {
        grid.getChildren().clear();
        LauncherProfile active = state.activeProfileProperty().get();
        for (LauncherProfile profile : state.getProfiles()) {
            boolean isActive = profile == active;
            GlowCard card = new GlowCard(12);
            card.setPrefWidth(274);
            card.setActiveStyle(isActive);

            HBox top = new HBox(8);
            top.setAlignment(Pos.CENTER_LEFT);
            Label verPill = new Label(profile.getMinecraftVersion());
            verPill.getStyleClass().add("pill-cyan");
            Label loaderPill = new Label(profile.getLoaderVersion());
            loaderPill.getStyleClass().add("pill-purple");
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            top.getChildren().addAll(verPill, loaderPill, sp);

            Label name = new Label(profile.getName());
            name.getStyleClass().add("card-title");

            Label desc = new Label(profile.getDescription());
            desc.getStyleClass().add("card-muted");
            desc.setWrapText(true);
            desc.setMinHeight(38);

            HBox meta = new HBox(14);
            Label ram = new Label((profile.getAllocatedRamMb() / 1024) + " GB RAM");
            ram.setStyle("-fx-text-fill: #D8B4FE; -fx-font-size: 11.5px; -fx-font-weight: bold;");
            Label mods = new Label(profile.getModCount() + " mods");
            mods.setStyle("-fx-text-fill: #67E8F9; -fx-font-size: 11.5px; -fx-font-weight: bold;");
            meta.getChildren().addAll(ram, mods);

            Button actBtn = new Button(isActive ? "Active Profile" : "Set Active");
            actBtn.getStyleClass().add("btn-secondary");
            actBtn.setMaxWidth(Double.MAX_VALUE);
            actBtn.setDisable(isActive);
            actBtn.setOnAction(e -> {
                state.activateProfile(profile);
                showToast.accept("Activated profile: " + profile.getName());
            });

            HBox btnRow = new HBox(8);
            HBox.setHgrow(actBtn, Priority.ALWAYS);
            Button delBtn = new Button("Delete");
            delBtn.getStyleClass().add("btn-secondary");
            delBtn.setDisable(state.getProfiles().size() <= 1);
            delBtn.setOnAction(e -> {
                state.deleteProfile(profile);
                refreshCards();
                showToast.accept("Deleted profile: " + profile.getName());
            });
            btnRow.getChildren().addAll(actBtn, delBtn);
            card.getChildren().addAll(top, name, desc, meta, btnRow);
            grid.getChildren().add(card);
        }
    }
}
