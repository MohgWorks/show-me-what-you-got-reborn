package dev.mohgworks.smwyg.net;

import dev.mohgworks.smwyg.ShowMeWhatYouGot;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

/**
 * Client to server, sent the moment the player presses Ctrl + chat over a slot, while the container is
 * still open. The server checks the player really has the item and remembers it for a while, so it can
 * be linked in chat even after the chest is closed.
 */
public record OfferItemPayload(ItemStack stack) implements CustomPacketPayload {

    public static final Type<OfferItemPayload> TYPE = new Type<>(ShowMeWhatYouGot.id("offer_item"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OfferItemPayload> CODEC = StreamCodec.composite(
            ItemStack.validatedStreamCodec(ItemStack.OPTIONAL_UNTRUSTED_STREAM_CODEC), OfferItemPayload::stack,
            OfferItemPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
