package com.nexora.client;

import com.nexora.shared.model.HudElementConfig;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

/**
 * Minimal obsidian-glass HUD overlay rendered in Minecraft 1.21.4
 * using live widget coordinates synchronized from NEXORA Launcher.
 */
public class NexoraHudOverlay implements HudRenderCallback {

    private static final int BG_COLOR = 0xAA0C0B14;
    private static final int BORDER_COLOR = 0x668B5CF6;
    private static final int TEXT_COLOR = 0xFFF4F4F8;
    private static final int ACCENT_COLOR = 0xFF22D3EE;

    private final ClientState state;

    public NexoraHudOverlay(ClientState state) {
        this.state = state;
    }

    @Override
    public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.options.hudHidden || mc.player == null) {
            return;
        }
        TextRenderer tr = mc.textRenderer;
        for (HudElementConfig el : state.getHudElements()) {
            if (!el.isVisible()) {
                continue;
            }
            String text = resolveLiveText(mc, el);
            if (text == null || text.isEmpty()) {
                continue;
            }
            int x = (int) Math.max(4, el.getX());
            int y = (int) Math.max(4, el.getY());
            int w = tr.getWidth(text) + 12;
            int h = tr.fontHeight + 8;

            context.fill(x, y, x + w, y + h, BG_COLOR);
            context.drawBorder(x, y, w, h, BORDER_COLOR);
            context.drawTextWithShadow(tr, text, x + 6, y + 4,
                    "watermark".equals(el.getId()) ? ACCENT_COLOR : TEXT_COLOR);
        }
    }

    private String resolveLiveText(MinecraftClient mc, HudElementConfig el) {
        String id = el.getId();
        if (id == null) {
            return el.getPreviewText();
        }
        return switch (id) {
            case "watermark" -> state.isLauncherConnected() ? "NEXORA • SYNCED" : "NEXORA • 1.21.4";
            case "fps" -> mc.getCurrentFps() + " FPS";
            case "coords" -> String.format("X %d  Y %d  Z %d",
                    mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ());
            default -> el.getPreviewText();
        };
    }
}
