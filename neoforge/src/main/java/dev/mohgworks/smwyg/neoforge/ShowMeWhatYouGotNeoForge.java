package dev.mohgworks.smwyg.neoforge;

import dev.mohgworks.smwyg.ShowMeWhatYouGot;
import dev.mohgworks.smwyg.net.OfferItemPayload;
import dev.mohgworks.smwyg.net.ShareItemPayload;
import dev.mohgworks.smwyg.server.ShareServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@Mod(ShowMeWhatYouGot.MOD_ID)
public final class ShowMeWhatYouGotNeoForge {
    public ShowMeWhatYouGotNeoForge(IEventBus modBus) {
        modBus.addListener(ShowMeWhatYouGotNeoForge::registerPayloads);
        NeoForge.EVENT_BUS.addListener((ServerChatEvent event) ->
                event.setMessage(ShareServer.decorate(event.getPlayer(), event.getMessage())));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                ShareServer.onPlayerLeave(player);
            }
        });
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> ShareServer.clear());
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        // optional(): players and servers without the mod can still connect.
        PayloadRegistrar registrar = event.registrar("1").optional();
        registrar.playToServer(OfferItemPayload.TYPE, OfferItemPayload.CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) {
                ShareServer.handleOffer(player, payload);
            }
        });
        registrar.playToServer(ShareItemPayload.TYPE, ShareItemPayload.CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) {
                ShareServer.handleShare(player, payload);
            }
        });
    }
}
