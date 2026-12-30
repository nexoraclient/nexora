package com.nexora.client;

import com.nexora.shared.ipc.NexoraIpcProtocol;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point for NEXORA Minecraft Client (Fabric 1.21.4).
 * Connects to NEXORA Launcher via localhost IPC and renders synchronized HUD widgets.
 */
public class NexoraClientMod implements ClientModInitializer {

    public static final String MOD_ID = "nexora_client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final ClientState CLIENT_STATE = new ClientState();
    private static NexoraIpcClient ipcClient;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initializing NEXORA Client (IPC v{} on {}:{})",
                NexoraIpcProtocol.PROTOCOL_VERSION,
                NexoraIpcProtocol.LOCALHOST,
                NexoraIpcProtocol.DEFAULT_PORT);

        HudRenderCallback.EVENT.register(new NexoraHudOverlay(CLIENT_STATE));

        ipcClient = new NexoraIpcClient(CLIENT_STATE);
        ipcClient.start();
    }

    public static ClientState getState() {
        return CLIENT_STATE;
    }
}
