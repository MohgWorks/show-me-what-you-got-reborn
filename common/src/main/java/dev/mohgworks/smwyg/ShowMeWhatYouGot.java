package dev.mohgworks.smwyg;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class ShowMeWhatYouGot {
    public static final String MOD_ID = "smwyg";

    /**
     * Put {@code "smwyg:hide_stack": true} in an item's custom data to keep the item picture out of its
     * chat tooltip (same key as the original mod, so existing data packs keep working).
     */
    public static final String HIDE_STACK_KEY = MOD_ID + ":hide_stack";

    private ShowMeWhatYouGot() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static boolean hidesStack(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().getBooleanOr(HIDE_STACK_KEY, false);
    }
}
