package com.nexora.shared.ipc;

/**
 * Shared IPC contract between NEXORA Launcher and NEXORA Fabric Client.
 * Used in Stage 3 to synchronize active modules, HUD layout, and cosmetics.
 */
public final class NexoraIpcProtocol {

    public static final int PROTOCOL_VERSION = 1;
    public static final int DEFAULT_PORT = 47291;
    public static final String LOCALHOST = "127.0.0.1";

    public enum MessageType {
        HANDSHAKE,
        SYNC_MODULES,
        SYNC_HUD,
        SYNC_COSMETICS,
        CLIENT_STATUS,
        PING,
        PONG
    }

    private NexoraIpcProtocol() {
    }
}
