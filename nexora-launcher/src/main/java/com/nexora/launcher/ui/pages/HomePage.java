package com.nexora.launcher.ui.pages;

import com.nexora.launcher.core.LauncherState;
import com.nexora.launcher.core.NavigationManager;
import com.nexora.launcher.core.PageId;
import com.nexora.launcher.service.MicrosoftAuthService;
import com.nexora.launcher.service.MinecraftLaunchService;
import com.nexora.launcher.ui.components.GlowCard;
import com.nexora.launcher.ui.components.NexoraIcons;
import com.nexora.shared.model.LauncherProfile;
import com.nexora.shared.model.UpdateInfo;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.net.URL;
import java.util.List;
import java.util.function.Consumer;

/**
 * Primary Home page with hero banner, real Stage 2 Minecraft/Fabric launcher trigger,
 * installed version scanner, profile selector, and live status.
 */
public class HomePage extends ScrollPane {

    private final LauncherState state;
    private final MinecraftLaunchService launchService;
    private final MicrosoftAuthService authService;
    private final NavigationManager navigationManager;
    private final Consumer<String> showToast;
    private Label activeModulesVal;

    public HomePage(LauncherState state,
                    MinecraftLaunchService launchService,
                    MicrosoftAuthService authService,
                    NavigationManager navigationManager,
                    Consumer<String> showToast) {
        this.state = state;
        this.launchService = launchService;
        this.authService = authService;
        this.navigationManager = navigationManager;
        this.showToast = showToast;

        List<String> installed = launchService.scanInstalledVersions(state.getGameDirPath());
        if (!installed.isEmpty()) {
            state.getAvailableVersions().setAll(installed);
            if (!installed.contains(state.selectedVersionProperty().get())) {
                String preferred = installed.stream()
                        .filter(v -> v.toLowerCase().contains("fabric") && v.contains("1.21.4"))
                        .findFirst()
                        .orElse(installed.get(0));
                state.selectedVersionProperty().set(preferred);
            }
        }

        setFitToWidth(true);
        setHbarPolicy(ScrollBarPolicy.NEVER);
        getStyleClass().add("nexora-scroll");

        VBox content = new VBox(20);
        content.setPadding(new Insets(26, 28, 28, 28));
        content.getChildren().addAll(
                buildHeroBanner(),
                buildLaunchControlsStrip(),
                buildBottomGrid()
        );
        setContent(content);
    }

    public void refreshModuleCount() {
        if (activeModulesVal != null) {
            activeModulesVal.setText(state.countEnabledModules() + " / " + state.getModules().size());
        }
    }

    private StackPane buildHeroBanner() {
        StackPane banner = new StackPane();
        banner.setMinHeight(248);
        banner.setPrefHeight(248);
        banner.setMaxHeight(248);
        banner.setStyle("-fx-background-radius: 18px; -fx-border-color: rgba(255, 255, 255, 0.10); "
                + "-fx-border-width: 1px; -fx-border-radius: 18px;");

        Rectangle clip = new Rectangle(960, 248);
        clip.setArcWidth(36);
        clip.setArcHeight(36);
        banner.widthProperty().addListener((obs, o, n) -> clip.setWidth(n.doubleValue()));
        banner.heightProperty().addListener((obs, o, n) -> clip.setHeight(n.doubleValue()));
        banner.setClip(clip);

        StackPane mediaLayer = new StackPane();
        URL bannerUrl = getClass().getResource("/com/nexora/launcher/images/hero-banner.jpg");
        if (bannerUrl != null) {
            ImageView heroImg = new ImageView(new Image(bannerUrl.toExternalForm(), true));
            heroImg.setPreserveRatio(false);
            heroImg.setFitWidth(980);
            heroImg.setFitHeight(248);
            banner.widthProperty().addListener((obs, o, n) -> heroImg.setFitWidth(Math.max(600, n.doubleValue())));
            mediaLayer.getChildren().add(heroImg);
        }

        Region scrim = new Region();
        scrim.setStyle("-fx-background-color: linear-gradient(to right, rgba(8,8,12,0.92) 0%, "
                + "rgba(10,9,16,0.72) 48%, rgba(10,9,16,0.18) 100%);");
        mediaLayer.getChildren().add(scrim);

        HBox overlay = new HBox(24);
        overlay.setAlignment(Pos.CENTER_LEFT);
        overlay.setPadding(new Insets(28, 34, 28, 34));

        VBox leftCol = new VBox(10);
        leftCol.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(leftCol, Priority.ALWAYS);

        Label tag = new Label("NEXORA  •  STAGE 2 ENGINE");
        tag.getStyleClass().add("pill-cyan");

        Label logoTitle = new Label("NEXORA");
        logoTitle.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 46px; -fx-font-weight: bold;");
        logoTitle.setEffect(new DropShadow(24, Color.web("#8B5CF6", 0.52)));

        Label desc = new Label("Minimalist Fabric 1.21.4 launcher with JSON configs,\n"
                + "isolated profiles, and official Microsoft OAuth 2.0 login.");
        desc.setStyle("-fx-text-fill: #D4CCF0; -fx-font-size: 13.5px;");
        desc.setWrapText(true);
        desc.setMaxWidth(490);

        HBox badges = new HBox(10);
        badges.setPadding(new Insets(6, 0, 0, 0));
        Label b1 = new Label("Java 21");
        b1.getStyleClass().add("pill-purple");
        Label b2 = new Label("Fabric 1.21.4");
        b2.getStyleClass().add("pill-purple");
        Label b3 = new Label("OAuth 2.0");
        b3.getStyleClass().add("pill-green");
        badges.getChildren().addAll(b1, b2, b3);

        leftCol.getChildren().addAll(tag, logoTitle, desc, badges);

        VBox rightCol = new VBox(12);
        rightCol.setAlignment(Pos.CENTER_RIGHT);

        Button launchBtn = new Button("LAUNCH MINECRAFT");
        launchBtn.setGraphic(NexoraIcons.createFill(NexoraIcons.PLAY, 16, "#FFFFFF"));
        launchBtn.setGraphicTextGap(10);
        launchBtn.getStyleClass().add("btn-launch");

        DropShadow pulseGlow = new DropShadow(20, Color.web("#8B5CF6", 0.5));
        launchBtn.setEffect(pulseGlow);
        Timeline pulse = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(pulseGlow.radiusProperty(), 18),
                        new KeyValue(pulseGlow.colorProperty(), Color.web("#8B5CF6", 0.45))),
                new KeyFrame(Duration.millis(1600), new KeyValue(pulseGlow.radiusProperty(), 28),
                        new KeyValue(pulseGlow.colorProperty(), Color.web("#22D3EE", 0.65)))
        );
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.play();

        launchBtn.setOnAction(e -> {
            if (!authService.isAuthenticated()) {
                showToast.accept("Sign in with your Microsoft account in Settings first.");
                navigationManager.navigateTo(PageId.SETTINGS);
                return;
            }
            launchBtn.setDisable(true);
            state.clientStatusProperty().set("PREPARING...");
            launchService.launchAsync(
                    state.getGameDirPath(),
                    state.activeProfileProperty().get(),
                    state.selectedVersionProperty().get(),
                    state.allocatedRamMbProperty().get(),
                    state.jvmArgsProperty().get(),
                    state.fullscreenProperty().get(),
                    state.resolutionProperty().get(),
                    authService.getActiveSession(),
                    status -> Platform.runLater(() -> state.clientStatusProperty().set(status))
            ).thenAccept(result -> Platform.runLater(() -> {
                launchBtn.setDisable(false);
                state.clientStatusProperty().set(result.started() ? "RUNNING" : "READY TO LAUNCH");
                showToast.accept(result.message());
            }));
        });

        Label subNote = new Label("Official Minecraft Launcher Backend  •  No Stored Passwords");
        subNote.setStyle("-fx-text-fill: rgba(212, 204, 240, 0.62); -fx-font-size: 11px;");

        rightCol.getChildren().addAll(launchBtn, subNote);
        overlay.getChildren().addAll(leftCol, rightCol);
        banner.getChildren().addAll(mediaLayer, overlay);
        return banner;
    }

    private HBox buildLaunchControlsStrip() {
        HBox strip = new HBox(16);

        GlowCard versionCard = new GlowCard(8);
        HBox.setHgrow(versionCard, Priority.ALWAYS);
        Label vLabel = new Label("INSTALLED VERSION");
        vLabel.getStyleClass().add("stat-label");
        ComboBox<String> versionBox = new ComboBox<>(state.getAvailableVersions());
        versionBox.setMaxWidth(Double.MAX_VALUE);
        versionBox.getStyleClass().add("neon-combo");
        versionBox.valueProperty().bindBidirectional(state.selectedVersionProperty());
        versionBox.setOnAction(e -> state.saveSettings());
        versionCard.getChildren().addAll(vLabel, versionBox);

        GlowCard profileCard = new GlowCard(8);
        HBox.setHgrow(profileCard, Priority.ALWAYS);
        Label pLabel = new Label("ACTIVE PROFILE");
        pLabel.getStyleClass().add("stat-label");
        ComboBox<LauncherProfile> profileBox = new ComboBox<>(state.getProfiles());
        profileBox.setMaxWidth(Double.MAX_VALUE);
        profileBox.getStyleClass().add("neon-combo");
        profileBox.setValue(state.activeProfileProperty().get());
        profileBox.setOnAction(e -> {
            LauncherProfile chosen = profileBox.getValue();
            if (chosen != null) {
                state.activateProfile(chosen);
                showToast.accept("Switched active profile to " + chosen.getName());
            }
        });
        state.activeProfileProperty().addListener((obs, oldP, newP) -> {
            if (newP != null && profileBox.getValue() != newP) {
                profileBox.setValue(newP);
            }
        });
        profileCard.getChildren().addAll(pLabel, profileBox);

        GlowCard ramCard = new GlowCard(6);
        ramCard.setMinWidth(180);
        Label rLabel = new Label("ALLOCATED RAM");
        rLabel.getStyleClass().add("stat-label");
        Label rValue = new Label();
        rValue.getStyleClass().add("stat-value");
        rValue.textProperty().bind(state.allocatedRamMbProperty().divide(1024).asString("%d GB"));
        Label rSub = new Label("Saved to ~/.nexora/");
        rSub.getStyleClass().add("card-muted");
        ramCard.getChildren().addAll(rLabel, rValue, rSub);

        strip.getChildren().addAll(versionCard, profileCard, ramCard);
        return strip;
    }

    private HBox buildBottomGrid() {
        HBox row = new HBox(16);

        GlowCard updateCard = new GlowCard(12);
        HBox.setHgrow(updateCard, Priority.ALWAYS);
        UpdateInfo latest = state.getUpdates().get(0);

        HBox updHead = new HBox(10);
        updHead.setAlignment(Pos.CENTER_LEFT);
        Label updTag = new Label("LATEST UPDATE");
        updTag.getStyleClass().add("stat-label");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label verPill = new Label(latest.getVersion());
        verPill.getStyleClass().add("pill-cyan");
        updHead.getChildren().addAll(updTag, sp, verPill);

        Label updTitle = new Label(latest.getTitle());
        updTitle.getStyleClass().add("card-title");

        VBox bullets = new VBox(5);
        for (int i = 0; i < Math.min(3, latest.getChanges().size()); i++) {
            Label line = new Label("•  " + latest.getChanges().get(i));
            line.getStyleClass().add("card-muted");
            line.setWrapText(true);
            bullets.getChildren().add(line);
        }

        Button viewUpdatesBtn = new Button("Open Changelog");
        viewUpdatesBtn.getStyleClass().add("btn-secondary");
        viewUpdatesBtn.setOnAction(e -> navigationManager.navigateTo(PageId.UPDATES));

        updateCard.getChildren().addAll(updHead, updTitle, bullets, viewUpdatesBtn);

        GlowCard statusCard = new GlowCard(12);
        statusCard.setMinWidth(300);
        statusCard.setPrefWidth(320);

        HBox stHead = new HBox(8);
        stHead.setAlignment(Pos.CENTER_LEFT);
        Circle greenDot = new Circle(5, Color.web("#34D399"));
        greenDot.setEffect(new DropShadow(10, Color.web("#34D399", 0.9)));
        Label stTitle = new Label("CLIENT STATUS");
        stTitle.getStyleClass().add("stat-label");
        stHead.getChildren().addAll(greenDot, stTitle);

        Label statusHeadline = new Label();
        statusHeadline.textProperty().bind(state.clientStatusProperty());
        statusHeadline.setStyle("-fx-text-fill: #6EE7B7; -fx-font-size: 17px; -fx-font-weight: bold;");

        activeModulesVal = new Label(state.countEnabledModules() + " / " + state.getModules().size());
        activeModulesVal.setStyle("-fx-text-fill: #EDE9FE; -fx-font-size: 12px; -fx-font-weight: bold;");

        HBox modsRow = new HBox();
        Label modsKey = new Label("Active Modules");
        modsKey.getStyleClass().add("card-muted");
        Region mSp = new Region();
        HBox.setHgrow(mSp, Priority.ALWAYS);
        modsRow.getChildren().addAll(modsKey, mSp, activeModulesVal);

        VBox rows = new VBox(8,
                modsRow,
                buildStatusRow("Config Storage", "~/.nexora/ (JSON)"),
                buildStatusRow("Auth Method", "Microsoft OAuth 2.0"),
                buildStatusRow("IPC Bridge", "127.0.0.1:47291 (Active)")
        );

        Button hudBtn = new Button("Customize HUD Layout");
        hudBtn.getStyleClass().add("btn-secondary");
        hudBtn.setMaxWidth(Double.MAX_VALUE);
        hudBtn.setOnAction(e -> navigationManager.navigateTo(PageId.HUD_EDITOR));

        statusCard.getChildren().addAll(stHead, statusHeadline, rows, hudBtn);
        row.getChildren().addAll(updateCard, statusCard);
        return row;
    }

    private HBox buildStatusRow(String key, String val) {
        HBox r = new HBox();
        Label k = new Label(key);
        k.getStyleClass().add("card-muted");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label v = new Label(val);
        v.setStyle("-fx-text-fill: #EDE9FE; -fx-font-size: 12px; -fx-font-weight: bold;");
        r.getChildren().addAll(k, sp, v);
        return r;
    }
}
