package dev.mohgworks.smwyg.mixin;

import dev.mohgworks.smwyg.client.ItemSharing;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {

    @Shadow
    protected EditBox input;

    @Shadow
    public abstract String normalizeChatMessage(String message);

    /** Colors a linked item's name in the chat box. */
    @Inject(method = "init", at = @At("TAIL"))
    private void smwyg$addItemFormatter(CallbackInfo ci) {
        EditBox box = this.input;
        box.addFormatter((visible, offset) -> ItemSharing.format(visible, offset, box.getValue()));
    }

    /** Tells the server which part of the message is the item, just before the message goes out. */
    @Inject(method = "handleChatInput", at = @At("HEAD"))
    private void smwyg$announceSharedItem(String message, boolean addToRecentChat, CallbackInfo ci) {
        ItemSharing.beforeChatSent(normalizeChatMessage(message));
    }
}
