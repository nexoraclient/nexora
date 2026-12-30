package com.nexora.launcher.ui.pages;

import com.nexora.launcher.core.LauncherState;
import com.nexora.launcher.ui.components.GlowCard;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;

import java.util.List;
import java.util.function.Consumer;

/**
 * Cosmetics & visual themes showcase page with live equip feedback.
 */
public class CosmeticsPage extends ScrollPane {

    private record CosmeticItem(String name, String category, String startHex, String endHex, String desc) {
    }

    private final LauncherState state;
    private final Consumer<String> showToast;
    private final FlowPane grid = new FlowPane(16, 16);
    private final List<CosmeticItem> items;
    private String equippedTheme = "Void Purple";

    public CosmeticsPage(LauncherState state, Consumer<String> showToast) {
        this.state = state;
        this.showToast = showToast;
        this.items = List.of(
                new CosmeticItem("Void Purple", "THEME", "#7C3AED", "#00D4FF",
                        "Signature obsidian base with neon violet and electric cyan rim glow."),
                new CosmeticItem("Cyber Cyan", "THEME", "#0EA5E9", "#22D3EE",
                        "Sharp arctic-cyan energy palette designed for high contrast."),
                new CosmeticItem("Phantom Violet", "CAPE", "#9333EA", "#EC4899",
                        "Animated vertical gradient cape preview synced in Stage 3."),
                new CosmeticItem("Nebula Wings", "ACCESSORY", "#6366F1", "#00E5FF",
                        "Holographic wing silhouette with subtle idle pulse."),
                new CosmeticItem("Pulse Badge", "BADGE", "#A855F7", "#38BDF8",
                        "Minimal neon crest displayed beside your player name."),
                new CosmeticItem("Solar Magenta", "THEME", "#C026D3", "#FB7185",
                        "High-energy magenta-to-coral accent colorway.")
        );

        setFitToWidth(true);
        setHbarPolicy(ScrollBarPolicy.NEVER);
        getStyleClass().add("nexora-scroll");

        VBox content = new VBox(18);
        content.setPadding(new Insets(26, 28, 28, 28));

        VBox header = new VBox(4);
        Label title = new Label("Cosmetics");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Customize launcher accents, animated capes, and glowing visual flair.");
        sub.getStyleClass().add("page-subtitle");
        header.getChildren().addAll(title, sub);

        grid.setPrefWrapLength(920);
        refreshCards();

        content.getChildren().addAll(header, grid);
        setContent(content);
    }

    private void refreshCards() {
        grid.getChildren().clear();
        for (CosmeticItem item : items) {
            GlowCard card = new GlowCard(12);
            card.setPrefWidth(274);

            Rectangle swatch = new Rectangle(236, 74);
            swatch.setArcWidth(14);
            swatch.setArcHeight(14);
            swatch.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web(item.startHex())),
                    new Stop(1, Color.web(item.endHex()))));
            swatch.setEffect(new DropShadow(16, Color.web(item.startHex(), 0.48)));

            HBox meta = new HBox(8);
            meta.setAlignment(Pos.CENTER_LEFT);
            Label name = new Label(item.name());
            name.getStyleClass().add("card-title");
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            Label tag = new Label(item.category());
            tag.getStyleClass().add("pill-purple");
            meta.getChildren().addAll(name, sp, tag);

            Label desc = new Label(item.desc());
            desc.getStyleClass().add("card-muted");
            desc.setWrapText(true);
            desc.setMinHeight(36);

            boolean isEquipped = item.name().equals(equippedTheme);
            card.setActiveStyle(isEquipped);
            Button equipBtn = new Button(isEquipped ? "Equipped" : "Equip Style");
            equipBtn.getStyleClass().add("btn-secondary");
            equipBtn.setMaxWidth(Double.MAX_VALUE);
            equipBtn.setDisable(isEquipped);
            equipBtn.setOnAction(e -> {
                equippedTheme = item.name();
                state.accentThemeProperty().set(item.name());
                state.saveSettings();
                refreshCards();
                showToast.accept("Equipped cosmetic preset: " + item.name());
            });

            card.getChildren().addAll(swatch, meta, desc, equipBtn);
            grid.getChildren().add(card);
        }
    }
}
