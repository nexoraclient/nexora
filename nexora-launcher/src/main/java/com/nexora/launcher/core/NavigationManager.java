package com.nexora.launcher.core;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Manages smooth animated transitions between Launcher pages.
 */
public class NavigationManager {

    private final StackPane contentHost;
    private final LauncherState state;
    private final Map<PageId, Node> pages = new EnumMap<>(PageId.class);
    private PageId currentPage;
    private Consumer<PageId> onNavigateListener;

    public NavigationManager(StackPane contentHost, LauncherState state) {
        this.contentHost = contentHost;
        this.state = state;
    }

    public void registerPage(PageId id, Node view) {
        pages.put(id, view);
    }

    public void setOnNavigateListener(Consumer<PageId> listener) {
        this.onNavigateListener = listener;
    }

    public PageId getCurrentPage() {
        return currentPage;
    }

    public void navigateTo(PageId id) {
        if (id == currentPage && !contentHost.getChildren().isEmpty()) {
            return;
        }
        Node target = pages.get(id);
        if (target == null) {
            return;
        }

        currentPage = id;
        if (onNavigateListener != null) {
            onNavigateListener.accept(id);
        }

        contentHost.getChildren().setAll(target);

        if (state.animationsEnabledProperty().get()) {
            target.setOpacity(0.0);
            target.setTranslateY(14.0);

            FadeTransition fade = new FadeTransition(Duration.millis(240), target);
            fade.setFromValue(0.0);
            fade.setToValue(1.0);
            fade.setInterpolator(Interpolator.EASE_OUT);

            TranslateTransition slide = new TranslateTransition(Duration.millis(260), target);
            slide.setFromY(14.0);
            slide.setToY(0.0);
            slide.setInterpolator(Interpolator.EASE_OUT);

            new ParallelTransition(fade, slide).play();
        } else {
            target.setOpacity(1.0);
            target.setTranslateY(0.0);
        }
    }
}
