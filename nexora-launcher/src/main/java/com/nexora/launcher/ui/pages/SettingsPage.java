package com.nexora.launcher.ui.pages;

import com.nexora.launcher.core.LauncherState;
import com.nexora.launcher.service.MicrosoftAuthService;
import com.nexora.launcher.ui.components.GlowCard;
import com.nexora.launcher.ui.components.NeonToggleSwitch;
import com.nexora.launcher.ui.components.NexoraIcons;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/**
 * Stage 2 Settings page with persistent JSON saving, Minecraft directory configuration,
 * and live official Microsoft OAuth 2.0 Device Code flow UI.
 */
public class SettingsPage extends ScrollPane {

    public SettingsPage(LauncherState state,
                        MicrosoftAuthService authService,
                        Consumer<String> showToast) {
        setFitToWidth(true);
        setHbarPolicy(ScrollBarPolicy.NEVER);
        getStyleClass().add("nexora-scroll");

        VBox content = new VBox(18);
        content.setPadding(new Insets(26, 28, 28, 28));

        HBox headerRow = new HBox(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        VBox header = new VBox(4);
        Label title = new Label("Settings");
        title.getStyleClass().add("page-title");
        Label sub = new Label("All settings persist automatically to ~/.nexora/launcher-settings.json.");
        sub.getStyleClass().add("page-subtitle");
        header.getChildren().addAll(title, sub);
        Region hSp = new Region();
        HBox.setHgrow(hSp, Priority.ALWAYS);
        Button saveAllBtn = new Button("Save Config");
        saveAllBtn.getStyleClass().add("btn-secondary");
        saveAllBtn.setOnAction(e -> {
            state.saveSettings();
            showToast.accept("Settings saved to ~/.nexora/launcher-settings.json");
        });
        headerRow.getChildren().addAll(header, hSp, saveAllBtn);

        // Memory & Paths Card
        GlowCard jvmCard = new GlowCard(12);
        Label jvmTitle = new Label("GAME, MEMORY & PATHS");
        jvmTitle.getStyleClass().add("stat-label");

        HBox ramRow = new HBox(12);
        ramRow.setAlignment(Pos.CENTER_LEFT);
        Label ramLbl = new Label("Allocated RAM");
        ramLbl.getStyleClass().add("card-title");
        Region rSp = new Region();
        HBox.setHgrow(rSp, Priority.ALWAYS);
        Label ramVal = new Label((state.allocatedRamMbProperty().get() / 1024) + " GB ("
                + state.allocatedRamMbProperty().get() + " MB)");
        ramVal.getStyleClass().add("pill-cyan");
        ramRow.getChildren().addAll(ramLbl, rSp, ramVal);

        Slider ramSlider = new Slider(2, 16, state.allocatedRamMbProperty().get() / 1024.0);
        ramSlider.setMajorTickUnit(2);
        ramSlider.setMinorTickCount(0);
        ramSlider.setSnapToTicks(true);
        ramSlider.valueProperty().addListener((obs, o, n) -> {
            int gb = n.intValue();
            state.allocatedRamMbProperty().set(gb * 1024);
            ramVal.setText(gb + " GB (" + (gb * 1024) + " MB)");
            state.saveSettings();
        });

        Label dirLbl = new Label("Minecraft Directory (.minecraft)");
        dirLbl.getStyleClass().add("card-muted");
        TextField dirField = new TextField();
        dirField.textProperty().bindBidirectional(state.gameDirectoryProperty());
        dirField.getStyleClass().add("neon-field");

        Label argsLbl = new Label("JVM Arguments");
        argsLbl.getStyleClass().add("card-muted");
        TextField argsField = new TextField();
        argsField.textProperty().bindBidirectional(state.jvmArgsProperty());
        argsField.getStyleClass().add("neon-field");

        jvmCard.getChildren().addAll(jvmTitle, ramRow, ramSlider, dirLbl, dirField, argsLbl, argsField);

        // Display & Behavior Card
        GlowCard behaviorCard = new GlowCard(12);
        Label behTitle = new Label("DISPLAY & LAUNCHER BEHAVIOR");
        behTitle.getStyleClass().add("stat-label");

        HBox resRow = new HBox(12);
        resRow.setAlignment(Pos.CENTER_LEFT);
        Label resLbl = new Label("Default Resolution");
        resLbl.setStyle("-fx-text-fill: #EDE9FE; -fx-font-weight: bold;");
        Region resSp = new Region();
        HBox.setHgrow(resSp, Priority.ALWAYS);
        ComboBox<String> resBox = new ComboBox<>();
        resBox.getItems().addAll("1920 x 1080", "2560 x 1440", "1280 x 720", "1600 x 900");
        resBox.valueProperty().bindBidirectional(state.resolutionProperty());
        resBox.getStyleClass().add("neon-combo");
        resBox.setOnAction(e -> state.saveSettings());
        resRow.getChildren().addAll(resLbl, resSp, resBox);

        behaviorCard.getChildren().addAll(
                behTitle,
                resRow,
                buildToggleRow("Start in Fullscreen", "Launch Minecraft window fullscreen.",
                        state.fullscreenProperty().get(), v -> {
                            state.fullscreenProperty().set(v);
                            state.saveSettings();
                        }),
                buildToggleRow("Close Launcher on Launch", "Minimize resource usage while playing.",
                        state.closeOnLaunchProperty().get(), v -> {
                            state.closeOnLaunchProperty().set(v);
                            state.saveSettings();
                        }),
                buildToggleRow("Smooth UI Animations", "Enable page transitions and ambient particles.",
                        state.animationsEnabledProperty().get(), v -> {
                            state.animationsEnabledProperty().set(v);
                            state.saveSettings();
                        }),
                buildToggleRow("Hardware Acceleration", "Use GPU rendering pipeline where supported.",
                        state.hardwareAccelerationProperty().get(), v -> {
                            state.hardwareAccelerationProperty().set(v);
                            state.saveSettings();
                        })
        );

        // Official Microsoft OAuth 2.0 Card
        GlowCard authCard = new GlowCard(12);
        HBox authHead = new HBox(10);
        authHead.setAlignment(Pos.CENTER_LEFT);
        Label authTitleLabel = new Label("OFFICIAL MICROSOFT OAUTH 2.0 LOGIN");
        authTitleLabel.getStyleClass().add("stat-label");
        authHead.getChildren().addAll(
                NexoraIcons.createStroke(NexoraIcons.SHIELD, 18, "#34D399"),
                authTitleLabel
        );

        Label authNote = new Label("NEXORA uses Microsoft's official Device Code flow (XBL -> XSTS -> Minecraft Services). "
                + "No passwords or tokens are ever stored on disk.");
        authNote.getStyleClass().add("card-muted");
        authNote.setWrapText(true);

        Label clientIdLbl = new Label("Azure Public App Client ID (or set env NEXORA_MS_CLIENT_ID)");
        clientIdLbl.getStyleClass().add("card-muted");
        TextField clientIdField = new TextField();
        clientIdField.setPromptText("xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx");
        clientIdField.textProperty().bindBidirectional(state.microsoftClientIdProperty());
        clientIdField.getStyleClass().add("neon-field");

        Label deviceStatus = new Label("Status: Not signed in");
        deviceStatus.setStyle("-fx-text-fill: #C4B5FD; -fx-font-size: 12px; -fx-font-weight: bold;");
        deviceStatus.setWrapText(true);

        HBox authActions = new HBox(10);
        Button signInBtn = new Button("Sign in with Microsoft");
        signInBtn.getStyleClass().add("btn-secondary");
        Button signOutBtn = new Button("Sign Out");
        signOutBtn.getStyleClass().add("btn-secondary");
        signOutBtn.setDisable(!authService.isAuthenticated());

        signInBtn.setOnAction(e -> {
            state.saveSettings();
            String clientId = authService.resolveClientId(state.microsoftClientIdProperty().get());
            if (clientId.isBlank()) {
                showToast.accept("Enter your Azure App Client ID first (or set NEXORA_MS_CLIENT_ID).");
                return;
            }
            signInBtn.setDisable(true);
            deviceStatus.setText("Requesting device code from Microsoft...");
            authService.startDeviceCodeFlow(clientId).thenAccept(prompt -> Platform.runLater(() -> {
                ClipboardContent cc = new ClipboardContent();
                cc.putString(prompt.userCode());
                Clipboard.getSystemClipboard().setContent(cc);
                deviceStatus.setText("Open " + prompt.verificationUri() + " and enter code: "
                        + prompt.userCode() + " (copied to clipboard!)");
                showToast.accept("Code " + prompt.userCode() + " copied! Sign in at " + prompt.verificationUri());

                authService.completeDeviceCodeFlow(clientId, prompt,
                        msg -> Platform.runLater(() -> deviceStatus.setText(msg))
                ).thenAccept(session -> Platform.runLater(() -> {
                    state.accountLabelProperty().set(session.username());
                    deviceStatus.setText("Signed in as " + session.username() + " (session in memory only).");
                    signInBtn.setDisable(false);
                    signOutBtn.setDisable(false);
                    showToast.accept("Welcome, " + session.username() + "!");
                })).exceptionally(ex -> {
                    Platform.runLater(() -> {
                        deviceStatus.setText("Login failed: " + ex.getMessage());
                        signInBtn.setDisable(false);
                        showToast.accept("Microsoft login failed.");
                    });
                    return null;
                });
            })).exceptionally(ex -> {
                Platform.runLater(() -> {
                    deviceStatus.setText("Error: " + ex.getMessage());
                    signInBtn.setDisable(false);
                });
                return null;
            });
        });

        signOutBtn.setOnAction(e -> {
            authService.signOut();
            state.accountLabelProperty().set("Sign in (Microsoft)");
            deviceStatus.setText("Status: Signed out.");
            signOutBtn.setDisable(true);
            showToast.accept("Signed out from Microsoft session.");
        });

        authActions.getChildren().addAll(signInBtn, signOutBtn);
        authCard.getChildren().addAll(authHead, authNote, clientIdLbl, clientIdField, deviceStatus, authActions);

        content.getChildren().addAll(headerRow, jvmCard, behaviorCard, authCard);
        setContent(content);
    }

    private HBox buildToggleRow(String title, String subtitle, boolean initial, Consumer<Boolean> onChange) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        VBox text = new VBox(2);
        Label t = new Label(title);
        t.setStyle("-fx-text-fill: #EDE9FE; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label s = new Label(subtitle);
        s.getStyleClass().add("card-muted");
        text.getChildren().addAll(t, s);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        NeonToggleSwitch sw = new NeonToggleSwitch(initial);
        sw.selectedProperty().addListener((obs, o, n) -> onChange.accept(n));
        row.getChildren().addAll(text, sp, sw);
        return row;
    }
}
