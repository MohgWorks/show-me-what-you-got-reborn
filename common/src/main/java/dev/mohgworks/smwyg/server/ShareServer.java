package dev.mohgworks.smwyg.server;

import dev.mohgworks.smwyg.net.OfferItemPayload;
import dev.mohgworks.smwyg.net.ShareItemPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Server side: checks shared items and turns the item's name in a chat message into an item link. */
public final class ShareServer {

    /** How long an item offered from a container stays shareable after the container is closed. */
    private static final long OFFER_LIFETIME_MS = 10 * 60 * 1000L;
    /** A share announcement only applies to a chat message that follows within this time. */
    private static final long SHARE_LIFETIME_MS = 10 * 1000L;
    private static final int MAX_OFFERS = 16;

    private record Offer(ItemStack stack, long time) {
    }

    private record Pending(int start, int end, ItemStack stack, long time) {
    }

    private static final Map<UUID, Deque<Offer>> OFFERS = new ConcurrentHashMap<>();
    private static final Map<UUID, Pending> PENDING = new ConcurrentHashMap<>();

    private ShareServer() {
    }

    public static void handleOffer(ServerPlayer player, OfferItemPayload payload) {
        ItemStack stack = payload.stack();
        if (stack.isEmpty() || !playerCanSee(player, stack)) {
            return;
        }
        Deque<Offer> offers = OFFERS.computeIfAbsent(player.getUUID(), id -> new ArrayDeque<>());
        synchronized (offers) {
            offers.removeIf(o -> ItemStack.isSameItemSameComponents(o.stack(), stack));
            offers.addFirst(new Offer(stack.copy(), System.currentTimeMillis()));
            while (offers.size() > MAX_OFFERS) {
                offers.removeLast();
            }
        }
    }

    public static void handleShare(ServerPlayer player, ShareItemPayload payload) {
        ItemStack stack = payload.stack();
        if (stack.isEmpty() || payload.start() < 0 || payload.end() <= payload.start()) {
            PENDING.remove(player.getUUID());
            return;
        }
        if (!playerCanSee(player, stack) && !wasOffered(player, stack)) {
            PENDING.remove(player.getUUID());
            return;
        }
        PENDING.put(player.getUUID(), new Pending(payload.start(), payload.end(), stack.copy(), System.currentTimeMillis()));
    }

    /** Chat decorator: swaps the item's name in the message for a hoverable item link. */
    public static Component decorate(ServerPlayer player, Component message) {
        if (player == null) {
            return message;
        }
        Pending pending = PENDING.remove(player.getUUID());
        if (pending == null || System.currentTimeMillis() - pending.time() > SHARE_LIFETIME_MS) {
            return message;
        }
        String text = message.getString();
        if (pending.end() > text.length()) {
            return message;
        }
        MutableComponent result = Component.literal(text.substring(0, pending.start()));
        result.append(pending.stack().getDisplayName());
        result.append(Component.literal(text.substring(pending.end())));
        return result;
    }

    public static void onPlayerLeave(ServerPlayer player) {
        OFFERS.remove(player.getUUID());
        PENDING.remove(player.getUUID());
    }

    public static void clear() {
        OFFERS.clear();
        PENDING.clear();
    }

    /** True if the item is in the player's inventory, ender chest or currently open container. */
    private static boolean playerCanSee(ServerPlayer player, ItemStack stack) {
        if (player.isCreative()) {
            return true;
        }
        if (contains(player.getInventory(), stack) || contains(player.getEnderChestInventory(), stack)) {
            return true;
        }
        if (ItemStack.isSameItemSameComponents(player.containerMenu.getCarried(), stack)) {
            return true;
        }
        for (Slot slot : player.containerMenu.slots) {
            if (ItemStack.isSameItemSameComponents(slot.getItem(), stack)) {
                return true;
            }
        }
        return false;
    }

    private static boolean contains(Container container, ItemStack stack) {
        for (int i = 0; i < container.getContainerSize(); i++) {
            if (ItemStack.isSameItemSameComponents(container.getItem(i), stack)) {
                return true;
            }
        }
        return false;
    }

    private static boolean wasOffered(ServerPlayer player, ItemStack stack) {
        Deque<Offer> offers = OFFERS.get(player.getUUID());
        if (offers == null) {
            return false;
        }
        long now = System.currentTimeMillis();
        synchronized (offers) {
            offers.removeIf(o -> now - o.time() > OFFER_LIFETIME_MS);
            for (Offer offer : offers) {
                if (ItemStack.isSameItemSameComponents(offer.stack(), stack)) {
                    return true;
                }
            }
        }
        return false;
    }
}
