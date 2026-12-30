package com.nexora.launcher.ui.pages;

import com.nexora.launcher.core.LauncherState;
import com.nexora.launcher.ui.components.GlowCard;
import com.nexora.shared.model.UpdateInfo;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/**
 * Updates & Release Notes timeline page.
 */
public class UpdatesPage extends ScrollPane {

    public UpdatesPage(LauncherState state, Consumer<String> showToast) {
        setFitToWidth(true);
        setHbarPolicy(ScrollBarPolicy.NEVER);
        getStyleClass().add("nexora-scroll");

        VBox content = new VBox(18);
        content.setPadding(new Insets(26, 28, 28, 28));

        HBox headerRow = new HBox(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(4);
        Label title = new Label("Updates");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Release notes, upcoming milestones, and client build channel status.");
        sub.getStyleClass().add("page-subtitle");
        titleBox.getChildren().addAll(title, sub);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Button checkBtn = new Button("Check for Updates");
        checkBtn.getStyleClass().add("btn-secondary");
        checkBtn.setOnAction(e -> showToast.accept("You are on the latest Stage 1 build (v1.0.0-alpha)."));

        headerRow.getChildren().addAll(titleBox, sp, checkBtn);

        VBox timeline = new VBox(14);
        for (UpdateInfo upd : state.getUpdates()) {
            GlowCard card = new GlowCard(10);

            HBox top = new HBox(10);
            top.setAlignment(Pos.CENTER_LEFT);
            Label ver = new Label(upd.getVersion());
            ver.getStyleClass().add("pill-cyan");
            Label tag = new Label(upd.getTag());
            tag.getStyleClass().add("pill-purple");
            Region tsp = new Region();
            HBox.setHgrow(tsp, Priority.ALWAYS);
            Label date = new Label(upd.getDate());
            date.getStyleClass().add("card-muted");
            top.getChildren().addAll(ver, tag, tsp, date);

            Label updTitle = new Label(upd.getTitle());
            updTitle.getStyleClass().add("card-title");

            VBox changes = new VBox(4);
            for (String lineText : upd.getChanges()) {
                Label l = new Label("•  " + lineText);
                l.getStyleClass().add("card-muted");
                l.setWrapText(true);
                changes.getChildren().add(l);
            }

            card.getChildren().addAll(top, updTitle, changes);
            timeline.getChildren().add(card);
        }

        content.getChildren().addAll(headerRow, timeline);
        setContent(content);
    }
}
