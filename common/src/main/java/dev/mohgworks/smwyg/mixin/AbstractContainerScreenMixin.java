package dev.mohgworks.smwyg.mixin;

import dev.mohgworks.smwyg.client.ItemSharing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ctrl + chat key (Ctrl+T by default) over an item opens chat with that item linked. */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

    @Shadow
    protected abstract SlotWidget getHoveredSlot();

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void smwyg$shareHoveredItem(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!event.hasControlDown() || minecraft.player == null || !minecraft.options.keyChat.matches(event)) {
            return;
        }
        SlotWidget hovered = getHoveredSlot();
        if (hovered == null || !hovered.slot().hasItem() || !minecraft.player.containerMenu.getCarried().isEmpty()) {
            return;
        }
        ItemSharing.shareFromSlot(minecraft, hovered.slot().getItem());
        cir.setReturnValue(true);
    }
}
