package com.brokenkeyboard.usefulspyglass.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpyglassItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
public class SPGameModeMixin {

    @Inject(method = "useItem", at = @At(value = "RETURN", ordinal = 1), cancellable = true)
    private void useItem(ServerPlayer player, Level level, ItemStack itemStack, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (itemStack.getItem() instanceof SpyglassItem) {
            InteractionResult result = itemStack.use(level, player, hand);
            if (result instanceof InteractionResult.Success success) {
                ItemStack stack1 = success.heldItemTransformedTo() != null ? success.heldItemTransformedTo() : itemStack;
                if (itemStack != stack1) {
                    player.setItemInHand(hand, stack1);
                }
            }

            if (!player.isUsingItem()) {
                player.inventoryMenu.sendAllDataToRemote();
            }
            cir.setReturnValue(result);
        }
    }
}