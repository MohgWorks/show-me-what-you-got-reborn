package dev.mohgworks.smwyg.mixin;

import dev.mohgworks.smwyg.net.ShareItemPayload;
import dev.mohgworks.smwyg.server.ShareServer;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Chat messages are decorated on the network thread, before payloads queued for the server thread run.
 * So the "next message links this item" payload is handled right here on the network thread, which keeps
 * it ahead of the chat message that follows it.
 */
@Mixin(value = ServerGamePacketListenerImpl.class, priority = 900)
public abstract class ServerGamePacketListenerImplMixin {

    @Shadow
    public ServerPlayer player;

    @Inject(method = "handleCustomPayload", at = @At("HEAD"), cancellable = true)
    private void smwyg$handleShareImmediately(ServerboundCustomPayloadPacket packet, CallbackInfo ci) {
        if (packet.payload() instanceof ShareItemPayload payload) {
            ShareServer.handleShare(this.player, payload);
            ci.cancel();
        }
    }
}
