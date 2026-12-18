package dev.mohgworks.smwyg.client;

import dev.mohgworks.smwyg.net.OfferItemPayload;
import dev.mohgworks.smwyg.net.ShareItemPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Client side of item sharing. Each shared item puts its name, like "[Diamond Sword]", in the chat box.
 * We remember which item each name belongs to, so the link survives chat drafts and chat history:
 * whenever a sent message still contains a remembered name, that item is linked.
 */
public final class ItemSharing {

    private static final int MAX_REMEMBERED = 32;

    /** Item name text in the chat box, mapped to the item. Most recently shared last. */
    private static final LinkedHashMap<String, ItemStack> SHARED = new LinkedHashMap<>();

    private ItemSharing() {
    }

    /** Called when Ctrl + chat key is pressed over a slot that holds an item. */
    public static void shareFromSlot(Minecraft minecraft, ItemStack slotStack) {
        if (minecraft.player == null || slotStack.isEmpty()) {
            return;
        }
        ItemStack stack = slotStack.copy();
        String name = tokenFor(stack);
        SHARED.remove(name);
        SHARED.put(name, stack);
        while (SHARED.size() > MAX_REMEMBERED) {
            Iterator<String> it = SHARED.keySet().iterator();
            it.next();
            it.remove();
        }
        ClientPlatform platform = ClientPlatform.get();
        if (platform != null && platform.canSendToServer(OfferItemPayload.TYPE)) {
            platform.sendToServer(new OfferItemPayload(stack));
        }
        minecraft.player.closeContainer();
        minecraft.gui.setScreen(new ChatScreen(name + " ", false));
    }

    public static String tokenFor(ItemStack stack) {
        return stack.getDisplayName().getString();
    }

    /** Called just before a chat message (not a command) is sent. */
    public static void beforeChatSent(String message) {
        if (message.isEmpty() || message.startsWith("/")) {
            return;
        }
        Match match = findLatest(message);
        if (match == null) {
            return;
        }
        ClientPlatform platform = ClientPlatform.get();
        if (platform != null && platform.canSendToServer(ShareItemPayload.TYPE)) {
            platform.sendToServer(new ShareItemPayload(match.start, match.start + match.name.length(), match.stack));
        }
    }

    /** Chat box formatter: colors remembered item names so the player can see the item is attached. */
    public static FormattedCharSequence format(String visible, int offset, String fullValue) {
        if (SHARED.isEmpty() || fullValue.startsWith("/")) {
            return null;
        }
        Match match = findLatest(fullValue);
        if (match == null) {
            return null;
        }
        int start = match.start - offset;
        int end = start + match.name.length();
        int a = Math.clamp(start, 0, visible.length());
        int b = Math.clamp(end, 0, visible.length());
        if (a >= b) {
            return null;
        }
        Style linkStyle = Style.EMPTY.withColor(ChatFormatting.AQUA);
        List<FormattedCharSequence> parts = new ArrayList<>(3);
        parts.add(FormattedCharSequence.forward(visible.substring(0, a), Style.EMPTY));
        parts.add(FormattedCharSequence.forward(visible.substring(a, b), linkStyle));
        parts.add(FormattedCharSequence.forward(visible.substring(b), Style.EMPTY));
        return FormattedCharSequence.composite(parts);
    }

    private record Match(String name, int start, ItemStack stack) {
    }

    /** The most recently shared item whose name appears in the text. */
    private static Match findLatest(String text) {
        List<Map.Entry<String, ItemStack>> entries = new ArrayList<>(SHARED.entrySet());
        for (int i = entries.size() - 1; i >= 0; i--) {
            Map.Entry<String, ItemStack> entry = entries.get(i);
            int index = text.indexOf(entry.getKey());
            if (index >= 0) {
                return new Match(entry.getKey(), index, entry.getValue());
            }
        }
        return null;
    }

    public static void reset() {
        SHARED.clear();
    }
}
