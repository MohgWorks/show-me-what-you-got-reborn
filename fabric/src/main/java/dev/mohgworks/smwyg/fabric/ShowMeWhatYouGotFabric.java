package dev.mohgworks.smwyg.fabric;

import dev.mohgworks.smwyg.net.OfferItemPayload;
import dev.mohgworks.smwyg.net.ShareItemPayload;
import dev.mohgworks.smwyg.server.ShareServer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageDecoratorEvent;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class ShowMeWhatYouGotFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(OfferItemPayload.TYPE, OfferItemPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ShareItemPayload.TYPE, ShareItemPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(OfferItemPayload.TYPE,
                (payload, context) -> ShareServer.handleOffer(context.player(), payload));
        ServerPlayNetworking.registerGlobalReceiver(ShareItemPayload.TYPE,
                (payload, context) -> ShareServer.handleShare(context.player(), payload));

        ServerMessageDecoratorEvent.EVENT.register(ServerMessageDecoratorEvent.CONTENT_PHASE, ShareServer::decorate);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> ShareServer.onPlayerLeave(handler.player));
        ServerLifecycleEvents.SERVER_STARTED.register(server -> ShareServer.clear());
    }
}
