package dev.mohgworks.smwyg.net;

import dev.mohgworks.smwyg.ShowMeWhatYouGot;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

/**
 * Client to server, sent right before a chat message: characters {@code start} to {@code end} of the
 * next message are the item's name and should become a hoverable item link.
 */
public record ShareItemPayload(int start, int end, ItemStack stack) implements CustomPacketPayload {

    public static final Type<ShareItemPayload> TYPE = new Type<>(ShowMeWhatYouGot.id("share_item"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ShareItemPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ShareItemPayload::start,
            ByteBufCodecs.VAR_INT, ShareItemPayload::end,
            ItemStack.validatedStreamCodec(ItemStack.OPTIONAL_UNTRUSTED_STREAM_CODEC), ShareItemPayload::stack,
            ShareItemPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
