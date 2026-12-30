package com.nexora.shared.ipc;

/**
 * Newline-delimited JSON envelope exchanged over localhost TCP (127.0.0.1:47291)
 * between NEXORA Launcher and NEXORA Fabric Client.
 */
public class IpcMessage {
    private int protocolVersion;
    private NexoraIpcProtocol.MessageType type;
    private String payloadJson;

    public IpcMessage() {
    }

    public IpcMessage(int protocolVersion, NexoraIpcProtocol.MessageType type, String payloadJson) {
        this.protocolVersion = protocolVersion;
        this.type = type;
        this.payloadJson = payloadJson;
    }

    public int getProtocolVersion() { return protocolVersion; }
    public void setProtocolVersion(int protocolVersion) { this.protocolVersion = protocolVersion; }

    public NexoraIpcProtocol.MessageType getType() { return type; }
    public void setType(NexoraIpcProtocol.MessageType type) { this.type = type; }

    public String getPayloadJson() { return payloadJson; }
    public void setPayloadJson(String payloadJson) { this.payloadJson = payloadJson; }
}
