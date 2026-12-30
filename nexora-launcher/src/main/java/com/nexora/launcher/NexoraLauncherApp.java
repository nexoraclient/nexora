package com.nexora.launcher;

import com.nexora.launcher.core.LauncherState;
import com.nexora.launcher.core.NavigationManager;
import com.nexora.launcher.core.PageId;
import com.nexora.launcher.service.ConfigManager;
import com.nexora.launcher.service.MicrosoftAuthService;
import com.nexora.launcher.service.MinecraftLaunchService;
import com.nexora.launcher.service.NexoraIpcServer;
import com.nexora.launcher.ui.components.AmbientParticles;
import com.nexora.launcher.ui.components.Sidebar;
import com.nexora.launcher.ui.components.TitleBar;
import com.nexora.launcher.ui.pages.CosmeticsPage;
import com.nexora.launcher.ui.pages.HomePage;
import com.nexora.launcher.ui.pages.HudEditorPage;
import com.nexora.launcher.ui.pages.ModulesPage;
import com.nexora.launcher.ui.pages.ProfilesPage;
import com.nexora.launcher.ui.pages.SettingsPage;
import com.nexora.launcher.ui.pages.UpdatesPage;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.net.URL;

/**
 * Entry point for NEXORA Launcher (Java 21 + JavaFX 21).
 * Stage 1 delivers the full Futuristic Neon UI shell and working navigation across all 7 pages.
 */
public class NexoraLauncherApp extends Application {

    private static final double DEFAULT_WIDTH = 1220;
    private static final double DEFAULT_HEIGHT = 760;

    private StackPane rootOverlay;
    private HBox toastBanner;
    private Label toastLabel;
    private PauseTransition toastTimer;

    @Override
    public void start(Stage primaryStage) {
        ConfigManager configManager = new ConfigManager();
        LauncherState state = new LauncherState(configManager);
        MicrosoftAuthService authService = new MicrosoftAuthService();
        MinecraftLaunchService launchService = new MinecraftLaunchService();
        NexoraIpcServer ipcServer = new NexoraIpcServer(
                () -> new java.util.ArrayList<>(state.getModules()),
                () -> new java.util.ArrayList<>(state.getHudElements()),
                connected -> Platform.runLater(() ->
                        state.clientStatusProperty().set(connected ? "CLIENT CONNECTED" : "READY TO LAUNCH"))
        );
        state.setIpcServer(ipcServer);
        ipcServer.start();

        StackPane contentHost = new StackPane();
        NavigationManager navigationManager = new NavigationManager(contentHost, state);

        // Register all 7 Launcher pages
        navigationManager.registerPage(PageId.HOME,
                new HomePage(state, launchService, authService, navigationManager, this::showToast));
        navigationManager.registerPage(PageId.MODULES,
                new ModulesPage(state));
        navigationManager.registerPage(PageId.HUD_EDITOR,
                new HudEditorPage(state, this::showToast));
        navigationManager.registerPage(PageId.PROFILES,
                new ProfilesPage(state, this::showToast));
        navigationManager.registerPage(PageId.COSMETICS,
                new CosmeticsPage(state, this::showToast));
        navigationManager.registerPage(PageId.SETTINGS,
                new SettingsPage(state, authService, this::showToast));
        navigationManager.registerPage(PageId.UPDATES,
                new UpdatesPage(state, this::showToast));

        Sidebar sidebar = new Sidebar(navigationManager, state);
        TitleBar titleBar = new TitleBar(primaryStage, state, () -> {
            navigationManager.navigateTo(PageId.SETTINGS);
            showToast(authService.getStatusMessage());
        });

        BorderPane shell = new BorderPane();
        shell.getStyleClass().add("app-shell");
        shell.setTop(titleBar);
        shell.setLeft(sidebar);
        AmbientParticles particles = new AmbientParticles(980, 700);
        particles.widthProperty().bind(contentHost.widthProperty());
        particles.heightProperty().bind(contentHost.heightProperty());
        state.animationsEnabledProperty().addListener((obs, o, n) -> particles.setActive(n));
        StackPane centerLayer = new StackPane(particles, contentHost);
        shell.setCenter(centerLayer);

        rootOverlay = new StackPane(shell);
        rootOverlay.setPadding(new Insets(10));
        rootOverlay.setStyle("-fx-background-color: transparent;");

        buildToast();
        rootOverlay.getChildren().add(toastBanner);
        StackPane.setAlignment(toastBanner, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(toastBanner, new Insets(0, 28, 26, 0));

        Scene scene = new Scene(rootOverlay, DEFAULT_WIDTH, DEFAULT_HEIGHT);
        scene.setFill(Color.TRANSPARENT);

        URL cssUrl = getClass().getResource("/com/nexora/launcher/styles/nexora-theme.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.initStyle(StageStyle.TRANSPARENT);
        primaryStage.setTitle("NEXORA Launcher");
        primaryStage.setMinWidth(1040);
        primaryStage.setMinHeight(680);
        primaryStage.setScene(scene);

        navigationManager.navigateTo(PageId.HOME);
        primaryStage.setOnCloseRequest(e -> ipcServer.stop());
        primaryStage.show();
    }

    private void buildToast() {
        toastLabel = new Label();
        toastLabel.getStyleClass().add("toast-text");
        toastBanner = new HBox(toastLabel);
        toastBanner.getStyleClass().add("toast-banner");
        toastBanner.setMaxWidth(440);
        toastBanner.setVisible(false);
        toastBanner.setManaged(false);
        toastBanner.setOpacity(0.0);

        toastTimer = new PauseTransition(Duration.seconds(3.2));
        toastTimer.setOnFinished(e -> {
            FadeTransition hide = new FadeTransition(Duration.millis(220), toastBanner);
            hide.setFromValue(1.0);
            hide.setToValue(0.0);
            hide.setOnFinished(ev -> {
                toastBanner.setVisible(false);
                toastBanner.setManaged(false);
            });
            hide.play();
        });
    }

    private void showToast(String message) {
        toastLabel.setText(message);
        toastBanner.setVisible(true);
        toastBanner.setManaged(true);
        toastTimer.stop();

        FadeTransition show = new FadeTransition(Duration.millis(180), toastBanner);
        show.setFromValue(toastBanner.getOpacity());
        show.setToValue(1.0);
        show.play();
        toastTimer.playFromStart();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
