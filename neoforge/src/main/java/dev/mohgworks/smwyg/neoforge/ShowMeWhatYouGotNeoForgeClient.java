package dev.mohgworks.smwyg.neoforge;

import dev.mohgworks.smwyg.ShowMeWhatYouGot;
import dev.mohgworks.smwyg.client.ClientPlatform;
import dev.mohgworks.smwyg.client.ItemSharing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = ShowMeWhatYouGot.MOD_ID, dist = Dist.CLIENT)
public final class ShowMeWhatYouGotNeoForgeClient {
    public ShowMeWhatYouGotNeoForgeClient(IEventBus modBus) {
        ClientPlatform.set(new ClientPlatform() {
            @Override
            public boolean canSendToServer(CustomPacketPayload.Type<?> type) {
                ClientPacketListener connection = Minecraft.getInstance().getConnection();
                return connection != null && connection.hasChannel(type);
            }

            @Override
            public void sendToServer(CustomPacketPayload payload) {
                ClientPacketDistributor.sendToServer(payload);
            }
        });
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> ItemSharing.reset());
    }
}
