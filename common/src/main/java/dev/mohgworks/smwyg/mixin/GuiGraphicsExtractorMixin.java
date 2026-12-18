package dev.mohgworks.smwyg.mixin;

import dev.mohgworks.smwyg.ShowMeWhatYouGot;
import dev.mohgworks.smwyg.client.ItemIconTooltip;
import dev.mohgworks.smwyg.client.RowTooltip;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/** Adds the item's picture to the tooltip of an item link in chat (or any other hoverable text). */
@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin {

    @Unique
    private ItemStack smwyg$hoveredLinkStack;

    @Inject(method = "componentHoverEffect", at = @At("HEAD"))
    private void smwyg$rememberLinkStack(Font font, Style style, int x, int y, CallbackInfo ci) {
        smwyg$hoveredLinkStack = null;
        if (style.getHoverEvent() instanceof HoverEvent.ShowItem showItem) {
            ItemStack stack = showItem.item().create();
            if (!stack.isEmpty() && !ShowMeWhatYouGot.hidesStack(stack)) {
                smwyg$hoveredLinkStack = stack;
            }
        }
    }

    @Inject(method = "componentHoverEffect", at = @At("RETURN"))
    private void smwyg$forgetLinkStack(Font font, Style style, int x, int y, CallbackInfo ci) {
        smwyg$hoveredLinkStack = null;
    }

    @ModifyArg(
            method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;setTooltipForNextFrameInternal(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/Identifier;ZI)V"),
            index = 1)
    private List<ClientTooltipComponent> smwyg$addItemPicture(List<ClientTooltipComponent> lines) {
        ItemStack stack = smwyg$hoveredLinkStack;
        if (stack == null || lines.isEmpty()) {
            return lines;
        }
        List<ClientTooltipComponent> result = new ArrayList<>(lines);
        ClientTooltipComponent icon = new ItemIconTooltip(stack);
        ClientTooltipComponent first = result.get(0);
        boolean rtl = net.minecraft.locale.Language.getInstance().isDefaultRightToLeft();
        result.set(0, new RowTooltip(rtl ? List.of(first, icon) : List.of(icon, first), 3));
        return result;
    }
}
