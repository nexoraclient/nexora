package com.nexora.launcher.ui.components;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.Random;

/**
 * Lightweight animated ambient neon particle layer for a living next-gen UI feel.
 */
public class AmbientParticles extends Canvas {

    private static final int COUNT = 28;
    private final double[] x = new double[COUNT];
    private final double[] y = new double[COUNT];
    private final double[] vy = new double[COUNT];
    private final double[] r = new double[COUNT];
    private final boolean[] cyan = new boolean[COUNT];
    private final double[] alpha = new double[COUNT];
    private final Random random = new Random(42);
    private AnimationTimer timer;

    public AmbientParticles(double width, double height) {
        super(width, height);
        setMouseTransparent(true);
        for (int i = 0; i < COUNT; i++) {
            x[i] = random.nextDouble() * width;
            y[i] = random.nextDouble() * height;
            vy[i] = 0.14 + random.nextDouble() * 0.28;
            r[i] = 1.2 + random.nextDouble() * 2.2;
            cyan[i] = random.nextBoolean();
            alpha[i] = 0.12 + random.nextDouble() * 0.26;
        }
        startAnimation();
    }

    private void startAnimation() {
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double w = getWidth();
                double h = getHeight();
                if (w <= 0 || h <= 0) {
                    return;
                }
                GraphicsContext gc = getGraphicsContext2D();
                gc.clearRect(0, 0, w, h);
                for (int i = 0; i < COUNT; i++) {
                    y[i] -= vy[i];
                    if (y[i] < -10) {
                        y[i] = h + 10;
                        x[i] = random.nextDouble() * w;
                    }
                    Color base = cyan[i] ? Color.web("#00E5FF", alpha[i]) : Color.web("#A855F7", alpha[i]);
                    gc.setFill(base);
                    gc.fillOval(x[i], y[i], r[i], r[i]);
                }
            }
        };
        timer.start();
    }

    public void setActive(boolean active) {
        setVisible(active);
        if (active) {
            timer.start();
        } else {
            timer.stop();
        }
    }
}
