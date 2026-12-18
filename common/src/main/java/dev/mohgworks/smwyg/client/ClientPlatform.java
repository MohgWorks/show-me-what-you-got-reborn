package dev.mohgworks.smwyg.client;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** The few client things common code needs from the mod loader. */
public interface ClientPlatform {
    ClientPlatform[] HOLDER = new ClientPlatform[1];

    static ClientPlatform get() {
        return HOLDER[0];
    }

    static void set(ClientPlatform platform) {
        HOLDER[0] = platform;
    }

    /** True if the server has the mod and listens on the payload's channel. */
    boolean canSendToServer(CustomPacketPayload.Type<?> type);

    void sendToServer(CustomPacketPayload payload);
}
