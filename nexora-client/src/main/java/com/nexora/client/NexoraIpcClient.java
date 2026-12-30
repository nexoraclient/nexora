package com.nexora.client;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.nexora.shared.ipc.IpcMessage;
import com.nexora.shared.ipc.NexoraIpcProtocol;
import com.nexora.shared.model.HudElementConfig;
import com.nexora.shared.model.ModuleConfig;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.lang.reflect.Type;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Background IPC client connecting Fabric 1.21.4 to NEXORA Launcher (127.0.0.1:47291).
 */
public class NexoraIpcClient {

    private static final Type MODULE_LIST_TYPE = new TypeToken<List<ModuleConfig>>() {}.getType();
    private static final Type HUD_LIST_TYPE = new TypeToken<List<HudElementConfig>>() {}.getType();

    private final ClientState state;
    private final Gson gson = new Gson();
    private volatile boolean running = true;

    public NexoraIpcClient(ClientState state) {
        this.state = state;
    }

    public void start() {
        Thread worker = new Thread(this::connectionLoop, "nexora-ipc-client");
        worker.setDaemon(true);
        worker.start();
    }

    private void connectionLoop() {
        while (running) {
            try (Socket socket = new Socket(NexoraIpcProtocol.LOCALHOST, NexoraIpcProtocol.DEFAULT_PORT);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                 BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))) {

                state.setLauncherConnected(true);
                NexoraClientMod.LOGGER.info("Connected to NEXORA Launcher IPC on {}:{}",
                        NexoraIpcProtocol.LOCALHOST, NexoraIpcProtocol.DEFAULT_PORT);

                IpcMessage handshake = new IpcMessage(
                        NexoraIpcProtocol.PROTOCOL_VERSION,
                        NexoraIpcProtocol.MessageType.HANDSHAKE,
                        "nexora_client_1.21.4"
                );
                writer.write(gson.toJson(handshake));
                writer.newLine();
                writer.flush();

                String line;
                while (running && (line = reader.readLine()) != null) {
                    handleMessage(line);
                }
            } catch (Exception e) {
                state.setLauncherConnected(false);
                try {
                    Thread.sleep(3000L);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    private void handleMessage(String rawJson) {
        IpcMessage msg = gson.fromJson(rawJson, IpcMessage.class);
        if (msg == null || msg.getType() == null || msg.getPayloadJson() == null) {
            return;
        }
        switch (msg.getType()) {
            case SYNC_MODULES -> {
                List<ModuleConfig> mods = gson.fromJson(msg.getPayloadJson(), MODULE_LIST_TYPE);
                state.updateModules(mods);
            }
            case SYNC_HUD -> {
                List<HudElementConfig> elements = gson.fromJson(msg.getPayloadJson(), HUD_LIST_TYPE);
                state.updateHudElements(elements);
            }
            default -> {
                // PONG / status acknowledged
            }
        }
    }

    public void stop() {
        running = false;
    }
}
