package com.brokenkeyboard.usefulspyglass.util;

import com.brokenkeyboard.usefulspyglass.DrawOverlay;
import com.brokenkeyboard.usefulspyglass.ModRegistry;
import com.brokenkeyboard.usefulspyglass.platform.Services;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpyglassItem;
import org.apache.commons.lang3.mutable.MutableObject;

public class ClientUtil {

    public static void handleClientTick(Minecraft client) {
        Player player = client.player;
        Camera camera = client.gameRenderer.getMainCamera();
        if (player != null && player.isScoping()) {
            DrawOverlay.hitResult = Services.PLATFORM.getHitResult(camera, client.getDeltaFrameTime(), player);
            if (!player.getCooldowns().isOnCooldown(Items.SPYGLASS) && client.options.keyAttack.isDown()
                    && (Services.PLATFORM.hasSpyglassEnchant(player, ModRegistry.MARKING) || Services.PLATFORM.hasSpyglassEnchant(player, ModRegistry.SPOTTER))) {
                Services.PLATFORM.useSpyglassEnch();
            }
        } else {
            DrawOverlay.hitResult = null;
        }
    }

    public static void allowSpyglassUse(InteractionHand hand, Player player, MutableObject<InteractionResult> object, ItemStack stack) {
        if (stack.getItem() instanceof SpyglassItem && Minecraft.getInstance().level != null) {
            InteractionResultHolder<ItemStack> result = stack.use(Minecraft.getInstance().level, player, hand);
            ItemStack stack1 = result.getObject();
            if (stack1 != stack) {
                player.setItemInHand(hand, stack1);
            }
            object.setValue(result.getResult());
        }
    }
}