package dev.mohgworks.smwyg.fabric;

import dev.mohgworks.smwyg.client.ClientPlatform;
import dev.mohgworks.smwyg.client.ItemSharing;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class ShowMeWhatYouGotFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlatform.set(new ClientPlatform() {
            @Override
            public boolean canSendToServer(CustomPacketPayload.Type<?> type) {
                return ClientPlayNetworking.canSend(type);
            }

            @Override
            public void sendToServer(CustomPacketPayload payload) {
                ClientPlayNetworking.send(payload);
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ItemSharing.reset());
    }
}
