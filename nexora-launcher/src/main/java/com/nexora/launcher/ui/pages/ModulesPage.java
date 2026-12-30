package com.nexora.launcher.ui.pages;

import com.nexora.launcher.core.LauncherState;
import com.nexora.launcher.ui.components.GlowCard;
import com.nexora.launcher.ui.components.NeonToggleSwitch;
import com.nexora.shared.model.ModuleConfig;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Locale;

/**
 * Modules management page with search bar, category filters, and animated toggles.
 */
public class ModulesPage extends ScrollPane {

    private final LauncherState state;
    private final FlowPane grid = new FlowPane(16, 16);
    private String selectedCategory = "All";
    private String searchQuery = "";

    public ModulesPage(LauncherState state) {
        this.state = state;

        setFitToWidth(true);
        setHbarPolicy(ScrollBarPolicy.NEVER);
        getStyleClass().add("nexora-scroll");

        VBox content = new VBox(18);
        content.setPadding(new Insets(26, 28, 28, 28));

        VBox header = new VBox(4);
        Label title = new Label("Modules");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Toggle client enhancements and visual modules. Syncs with Fabric Client in Stage 3.");
        sub.getStyleClass().add("page-subtitle");
        header.getChildren().addAll(title, sub);

        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        TextField searchField = new TextField();
        searchField.setPromptText("Search modules...");
        searchField.setPrefWidth(260);
        searchField.getStyleClass().add("neon-field");
        searchField.textProperty().addListener((obs, o, n) -> {
            searchQuery = n == null ? "" : n.trim().toLowerCase(Locale.ROOT);
            refreshCards();
        });

        HBox filters = new HBox(8);
        List<String> categories = List.of("All", "HUD", "Visual", "Performance", "Utility");
        for (String cat : categories) {
            Button pill = new Button(cat);
            pill.getStyleClass().add("filter-pill");
            if (cat.equals(selectedCategory)) {
                pill.getStyleClass().add("filter-pill-active");
            }
            pill.setOnAction(e -> {
                selectedCategory = cat;
                filters.getChildren().forEach(n -> n.getStyleClass().remove("filter-pill-active"));
                pill.getStyleClass().add("filter-pill-active");
                refreshCards();
            });
            filters.getChildren().add(pill);
        }

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        toolbar.getChildren().addAll(searchField, sp, filters);

        grid.setPrefWrapLength(920);
        refreshCards();

        content.getChildren().addAll(header, toolbar, grid);
        setContent(content);
    }

    private void refreshCards() {
        grid.getChildren().clear();
        for (ModuleConfig module : state.getModules()) {
            boolean matchesCat = selectedCategory.equals("All")
                    || module.getCategory().equalsIgnoreCase(selectedCategory);
            boolean matchesSearch = searchQuery.isEmpty()
                    || module.getName().toLowerCase(Locale.ROOT).contains(searchQuery)
                    || module.getDescription().toLowerCase(Locale.ROOT).contains(searchQuery);
            if (matchesCat && matchesSearch) {
                grid.getChildren().add(buildModuleCard(module));
            }
        }
    }

    private GlowCard buildModuleCard(ModuleConfig module) {
        GlowCard card = new GlowCard(12);
        card.setPrefWidth(274);
        card.setMinWidth(250);
        card.setActiveStyle(module.isEnabled());

        HBox topRow = new HBox(8);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label catPill = new Label(module.getCategory().toUpperCase(Locale.ROOT));
        catPill.getStyleClass().add(module.isEnabled() ? "pill-cyan" : "pill-purple");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        NeonToggleSwitch toggle = new NeonToggleSwitch(module.isEnabled());
        toggle.selectedProperty().addListener((obs, o, n) -> {
            module.setEnabled(n);
            state.saveModules();
            card.setActiveStyle(n);
            catPill.getStyleClass().setAll(n ? "pill-cyan" : "pill-purple");
        });
        topRow.getChildren().addAll(catPill, sp, toggle);

        Label name = new Label(module.getName());
        name.getStyleClass().add("card-title");

        Label desc = new Label(module.getDescription());
        desc.getStyleClass().add("card-muted");
        desc.setWrapText(true);
        desc.setMinHeight(40);

        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER_LEFT);
        Label ver = new Label(module.getVersion());
        ver.setStyle("-fx-text-fill: #7B73A0; -fx-font-size: 11px; -fx-font-weight: bold;");
        Region fSp = new Region();
        HBox.setHgrow(fSp, Priority.ALWAYS);
        Label stateLabel = new Label(module.isEnabled() ? "ENABLED" : "DISABLED");
        stateLabel.setStyle(module.isEnabled()
                ? "-fx-text-fill: #67E8F9; -fx-font-size: 10.5px; -fx-font-weight: bold;"
                : "-fx-text-fill: #8E86B0; -fx-font-size: 10.5px; -fx-font-weight: bold;");
        toggle.selectedProperty().addListener((obs, o, n) -> {
            stateLabel.setText(n ? "ENABLED" : "DISABLED");
            stateLabel.setStyle(n
                    ? "-fx-text-fill: #67E8F9; -fx-font-size: 10.5px; -fx-font-weight: bold;"
                    : "-fx-text-fill: #8E86B0; -fx-font-size: 10.5px; -fx-font-weight: bold;");
        });
        footer.getChildren().addAll(ver, fSp, stateLabel);

        card.getChildren().addAll(topRow, name, desc, footer);
        return card;
    }
}
