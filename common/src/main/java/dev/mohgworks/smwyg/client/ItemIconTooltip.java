package dev.mohgworks.smwyg.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;

/** A tooltip part that shows the item's picture. */
public record ItemIconTooltip(ItemStack stack) implements ClientTooltipComponent {

    @Override
    public int getWidth(Font font) {
        return 16;
    }

    @Override
    public int getHeight(Font font) {
        return 16;
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        graphics.item(stack, x, y);
        graphics.itemDecorations(font, stack, x, y);
    }
}
