package dev.mohgworks.smwyg.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;

import java.util.List;

/** Lays tooltip parts out side by side, centered vertically. */
public record RowTooltip(List<ClientTooltipComponent> parts, int gap) implements ClientTooltipComponent {

    @Override
    public int getHeight(Font font) {
        int h = 0;
        for (ClientTooltipComponent part : parts) {
            h = Math.max(h, part.getHeight(font));
        }
        return h;
    }

    @Override
    public int getWidth(Font font) {
        int w = gap * Math.max(0, parts.size() - 1);
        for (ClientTooltipComponent part : parts) {
            w += part.getWidth(font);
        }
        return w;
    }

    private int offsetY(ClientTooltipComponent part, Font font) {
        return (getHeight(font) - part.getHeight(font)) / 2;
    }

    @Override
    public void extractText(GuiGraphicsExtractor graphics, Font font, int x, int y) {
        for (ClientTooltipComponent part : parts) {
            part.extractText(graphics, font, x, y + offsetY(part, font));
            x += part.getWidth(font) + gap;
        }
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        for (ClientTooltipComponent part : parts) {
            part.extractImage(font, x, y + offsetY(part, font), width, height, graphics);
            x += part.getWidth(font) + gap;
        }
    }
}
