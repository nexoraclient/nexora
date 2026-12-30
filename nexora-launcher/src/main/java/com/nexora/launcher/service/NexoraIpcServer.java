package com.nexora.launcher.service;

import com.google.gson.Gson;
import com.nexora.shared.ipc.IpcMessage;
import com.nexora.shared.ipc.NexoraIpcProtocol;
import com.nexora.shared.model.HudElementConfig;
import com.nexora.shared.model.ModuleConfig;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Localhost-only IPC server (127.0.0.1:47291) that pushes live module & HUD
 * snapshots from NEXORA Launcher to connected NEXORA Fabric Client instances.
 */
public class NexoraIpcServer {

    private final Gson gson = new Gson();
    private final List<BufferedWriter> clients = new CopyOnWriteArrayList<>();
    private final Supplier<List<ModuleConfig>> modulesSupplier;
    private final Supplier<List<HudElementConfig>> hudSupplier;
    private final Consumer<Boolean> onConnectionChanged;

    private volatile boolean running = false;
    private ServerSocket serverSocket;

    public NexoraIpcServer(Supplier<List<ModuleConfig>> modulesSupplier,
                           Supplier<List<HudElementConfig>> hudSupplier,
                           Consumer<Boolean> onConnectionChanged) {
        this.modulesSupplier = modulesSupplier;
        this.hudSupplier = hudSupplier;
        this.onConnectionChanged = onConnectionChanged;
    }

    public void start() {
        if (running) {
            return;
        }
        running = true;
        Thread acceptThread = new Thread(this::runAcceptLoop, "nexora-ipc-server");
        acceptThread.setDaemon(true);
        acceptThread.start();
    }

    private void runAcceptLoop() {
        try {
            InetAddress loopback = InetAddress.getByName(NexoraIpcProtocol.LOCALHOST);
            serverSocket = new ServerSocket(NexoraIpcProtocol.DEFAULT_PORT, 4, loopback);
            while (running) {
                Socket socket = serverSocket.accept();
                Thread clientThread = new Thread(() -> handleClient(socket), "nexora-ipc-client");
                clientThread.setDaemon(true);
                clientThread.start();
            }
        } catch (IOException ignored) {
            // Normal shutdown or port already bound
        }
    }

    private void handleClient(Socket socket) {
        BufferedWriter writer = null;
        try (Socket s = socket;
             BufferedReader reader = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter w = new BufferedWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8))) {
            writer = w;
            clients.add(writer);
            notifyConnectionState();

            // Send initial sync snapshots right away
            sendEnvelope(writer, NexoraIpcProtocol.MessageType.SYNC_MODULES, gson.toJson(modulesSupplier.get()));
            sendEnvelope(writer, NexoraIpcProtocol.MessageType.SYNC_HUD, gson.toJson(hudSupplier.get()));

            String line;
            while (running && (line = reader.readLine()) != null) {
                IpcMessage msg = gson.fromJson(line, IpcMessage.class);
                if (msg == null || msg.getType() == null) {
                    continue;
                }
                if (msg.getType() == NexoraIpcProtocol.MessageType.PING) {
                    sendEnvelope(writer, NexoraIpcProtocol.MessageType.PONG, "ok");
                } else if (msg.getType() == NexoraIpcProtocol.MessageType.HANDSHAKE) {
                    sendEnvelope(writer, NexoraIpcProtocol.MessageType.SYNC_MODULES, gson.toJson(modulesSupplier.get()));
                    sendEnvelope(writer, NexoraIpcProtocol.MessageType.SYNC_HUD, gson.toJson(hudSupplier.get()));
                }
            }
        } catch (IOException ignored) {
        } finally {
            if (writer != null) {
                clients.remove(writer);
            }
            notifyConnectionState();
        }
    }

    public void broadcastModules(List<ModuleConfig> modules) {
        broadcast(NexoraIpcProtocol.MessageType.SYNC_MODULES, gson.toJson(modules));
    }

    public void broadcastHud(List<HudElementConfig> elements) {
        broadcast(NexoraIpcProtocol.MessageType.SYNC_HUD, gson.toJson(elements));
    }

    private void broadcast(NexoraIpcProtocol.MessageType type, String payloadJson) {
        for (BufferedWriter writer : clients) {
            try {
                sendEnvelope(writer, type, payloadJson);
            } catch (IOException e) {
                clients.remove(writer);
                notifyConnectionState();
            }
        }
    }

    private synchronized void sendEnvelope(BufferedWriter writer,
                                           NexoraIpcProtocol.MessageType type,
                                           String payloadJson) throws IOException {
        IpcMessage env = new IpcMessage(NexoraIpcProtocol.PROTOCOL_VERSION, type, payloadJson);
        writer.write(gson.toJson(env));
        writer.newLine();
        writer.flush();
    }

    private void notifyConnectionState() {
        if (onConnectionChanged != null) {
            onConnectionChanged.accept(!clients.isEmpty());
        }
    }

    public void stop() {
        running = false;
        clients.clear();
        if (serverSocket != null) {
            try {
                serverSocket.close();
            } catch (IOException ignored) {
            }
        }
    }
}
