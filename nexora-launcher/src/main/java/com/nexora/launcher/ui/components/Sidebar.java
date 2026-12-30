package com.nexora.launcher.ui.components;

import com.nexora.launcher.core.LauncherState;
import com.nexora.launcher.core.NavigationManager;
import com.nexora.launcher.core.PageId;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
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

import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

/**
 * Sleek left navigation sidebar with custom NX monogram logo and animated active pill.
 */
public class Sidebar extends VBox {

    private final Map<PageId, HBox> navItems = new EnumMap<>(PageId.class);
    private final Map<PageId, Rectangle> indicators = new EnumMap<>(PageId.class);
    private final NavigationManager navigationManager;

    public Sidebar(NavigationManager navigationManager, LauncherState state) {
        this.navigationManager = navigationManager;
        setMinWidth(240);
        setPrefWidth(240);
        setMaxWidth(240);
        setSpacing(6);
        getStyleClass().add("sidebar");

        getChildren().add(buildLogoHeader());

        Label mainLabel = new Label("WORKSPACE");
        mainLabel.getStyleClass().add("sidebar-section-label");
        getChildren().add(mainLabel);

        addNavItem(PageId.HOME, NexoraIcons.HOME);
        addNavItem(PageId.MODULES, NexoraIcons.MODULES);
        addNavItem(PageId.HUD_EDITOR, NexoraIcons.HUD);
        addNavItem(PageId.PROFILES, NexoraIcons.PROFILES);
        addNavItem(PageId.COSMETICS, NexoraIcons.COSMETICS);

        Label sysLabel = new Label("SYSTEM");
        sysLabel.getStyleClass().add("sidebar-section-label");
        getChildren().add(sysLabel);

        addNavItem(PageId.SETTINGS, NexoraIcons.SETTINGS);
        addNavItem(PageId.UPDATES, NexoraIcons.UPDATES);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        getChildren().addAll(spacer, buildBottomStatus());

        navigationManager.setOnNavigateListener(this::updateActiveState);
    }

    private HBox buildLogoHeader() {
        StackPane badge = new StackPane();
        badge.setMinSize(48, 48);
        badge.setMaxSize(48, 48);
        badge.setStyle("-fx-background-color: #06060B; -fx-background-radius: 13px; "
                + "-fx-border-color: rgba(0, 229, 255, 0.52); -fx-border-width: 1.2px; -fx-border-radius: 13px;");
        badge.setEffect(new DropShadow(18, Color.web("#A855F7", 0.65)));

        URL logoUrl = getClass().getResource("/com/nexora/launcher/images/nx-logo.jpg");
        if (logoUrl != null) {
            ImageView iv = new ImageView(new Image(logoUrl.toExternalForm(), 46, 46, true, true));
            Rectangle clip = new Rectangle(46, 46);
            clip.setArcWidth(12);
            clip.setArcHeight(12);
            iv.setClip(clip);
            badge.getChildren().add(iv);
        } else {
            Label fallback = new Label("NX");
            fallback.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 18px; -fx-font-weight: bold;");
            badge.getChildren().add(fallback);
        }

        VBox textCol = new VBox(1);
        textCol.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("NEXORA");
        title.getStyleClass().add("sidebar-logo-title");
        Label sub = new Label("CLIENT  •  1.21.4");
        sub.getStyleClass().add("sidebar-logo-sub");
        textCol.getChildren().addAll(title, sub);

        HBox row = new HBox(12, badge, textCol);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 0 4px 18px 4px;");
        return row;
    }

    private void addNavItem(PageId pageId, String iconPath) {
        HBox item = new HBox(11);
        item.setAlignment(Pos.CENTER_LEFT);
        item.getStyleClass().add("nav-item");

        Rectangle indicator = new Rectangle(3.5, 18, Color.web("#00E5FF"));
        indicator.setArcWidth(4);
        indicator.setArcHeight(4);
        indicator.setVisible(false);
        indicator.setEffect(new DropShadow(10, Color.web("#00E5FF", 0.9)));

        StackPane iconWrap = new StackPane(NexoraIcons.createStroke(iconPath, 16, "#C4B5FD"));
        iconWrap.setMinWidth(20);

        Label label = new Label(pageId.getTitle());
        label.getStyleClass().add("nav-item-label");

        item.getChildren().addAll(indicator, iconWrap, label);
        item.setOnMouseClicked(e -> navigationManager.navigateTo(pageId));

        navItems.put(pageId, item);
        indicators.put(pageId, indicator);
        getChildren().add(item);
    }

    private VBox buildBottomStatus() {
        VBox box = new VBox(6);
        box.getStyleClass().add("sidebar-status-box");

        HBox topRow = new HBox(7);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Circle pulseDot = new Circle(4, Color.web("#34D399"));
        pulseDot.setEffect(new DropShadow(8, Color.web("#34D399", 0.9)));
        Label statusTitle = new Label("NX Engine Online");
        statusTitle.setStyle("-fx-text-fill: #F5F3FF; -fx-font-size: 12px; -fx-font-weight: bold;");
        topRow.getChildren().addAll(pulseDot, statusTitle);

        Label versionNote = new Label("v1.0.0-alpha  •  Java 21");
        versionNote.setStyle("-fx-text-fill: #8E86B0; -fx-font-size: 11px;");

        box.getChildren().addAll(topRow, versionNote);
        return box;
    }

    public void updateActiveState(PageId activeId) {
        for (Map.Entry<PageId, HBox> entry : navItems.entrySet()) {
            boolean active = entry.getKey() == activeId;
            HBox node = entry.getValue();
            if (active) {
                if (!node.getStyleClass().contains("nav-item-active")) {
                    node.getStyleClass().add("nav-item-active");
                }
            } else {
                node.getStyleClass().remove("nav-item-active");
            }
            Rectangle indicator = indicators.get(entry.getKey());
            if (indicator != null) {
                indicator.setVisible(active);
            }
        }
    }
}
