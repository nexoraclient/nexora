package com.nexora.launcher.ui.components;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

/**
 * Custom lightweight vector icon library using crisp SVGPath glyphs.
 */
public final class NexoraIcons {

    public static final String HOME = "M3 10.5L12 3l9 7.5V20a1 1 0 0 1-1 1h-5.5v-6h-5v6H4a1 1 0 0 1-1-1v-9.5z";
    public static final String MODULES = "M4 4h6.5v6.5H4V4zm9.5 0H20v6.5h-6.5V4zM4 13.5h6.5V20H4v-6.5zm9.5 0H20V20h-6.5v-6.5z";
    public static final String HUD = "M3 6a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6zm3 3h5v4H6V9zm7 0h5v2h-5V9zm0 4h5v2h-5v-2z";
    public static final String PROFILES = "M16 19v-1.5a3.5 3.5 0 0 0-3.5-3.5h-5A3.5 3.5 0 0 0 4 17.5V19M10 11a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7zm9.5 8v-1.2a2.8 2.8 0 0 0-2.2-2.7M15.8 4.4a3 3 0 0 1 0 5.7";
    public static final String COSMETICS = "M12 2l2.3 5.9L20 10l-5.7 2.1L12 18l-2.3-5.9L4 10l5.7-2.1L12 2zM19 16l1 2.5L22.5 19.5 20 20.5 19 23l-1-2.5-2.5-1 2.5-1L19 16z";
    public static final String SETTINGS = "M12 15.2a3.2 3.2 0 1 0 0-6.4 3.2 3.2 0 0 0 0 6.4zm7.4-2.1l1.6-1.2-1.6-2.8-1.9.4a6.6 6.6 0 0 0-1.5-.9l-.5-1.9h-3.2l-.5 1.9c-.5.2-1 .5-1.5.9l-1.9-.4-1.6 2.8 1.6 1.2a6.4 6.4 0 0 0 0 1.8l-1.6 1.2 1.6 2.8 1.9-.4c.4.4 1 .7 1.5.9l.5 1.9h3.2l.5-1.9c.5-.2 1.1-.5 1.5-.9l1.9.4 1.6-2.8-1.6-1.2c.1-.6.1-1.2 0-1.8z";
    public static final String UPDATES = "M12 3v11m0 0l-4-4m4 4l4-4M4 17v2a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-2";
    public static final String PLAY = "M7 5v14l11-7L7 5z";
    public static final String MINIMIZE = "M5 12h14";
    public static final String MAXIMIZE = "M6 6h12v12H6V6z";
    public static final String CLOSE = "M6 6l12 12M18 6L6 18";
    public static final String USER = "M12 11a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7zm-6.5 8a6.5 6.5 0 0 1 13 0";
    public static final String SHIELD = "M12 3l7.5 3.2v5.4c0 4.5-3.1 8.4-7.5 9.6-4.4-1.2-7.5-5.1-7.5-9.6V6.2L12 3z";
    public static final String ZAP = "M13 2L4 14h6.5L9.5 22 20 10h-6.5L13 2z";
    public static final String PLUS = "M12 5v14M5 12h14";
    public static final String NEXORA_MARK = "M4 19V5l7 10V5m2 14l7-14M13 5l7 14";

    private NexoraIcons() {
    }

    public static Node create(String pathData, double size, Color color, boolean fill) {
        SVGPath svg = new SVGPath();
        svg.setContent(pathData);
        if (fill) {
            svg.setFill(color);
            svg.setStroke(Color.TRANSPARENT);
        } else {
            svg.setFill(Color.TRANSPARENT);
            svg.setStroke(color);
            svg.setStrokeWidth(1.8);
            svg.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
            svg.setStrokeLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
        }
        double scale = size / 24.0;
        svg.setScaleX(scale);
        svg.setScaleY(scale);
        svg.setPickOnBounds(false);
        return svg;
    }

    public static Node createStroke(String pathData, double size, String hexColor) {
        return create(pathData, size, Color.web(hexColor), false);
    }

    public static Node createFill(String pathData, double size, String hexColor) {
        return create(pathData, size, Color.web(hexColor), true);
    }
}
