package com.brokenkeyboard.usefulspyglass.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpyglassItem;
import org.apache.commons.lang3.mutable.MutableObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public class MPGameModeMixin {

    @Inject(method = "lambda$useItem$0", at = @At(value = "INVOKE", target = "Lorg/apache/commons/lang3/mutable/MutableObject;setValue(Ljava/lang/Object;)V",
            shift = At.Shift.AFTER, ordinal = 0))
    private void allowSpyglassUse(InteractionHand hand, Player player, MutableObject<InteractionResult> interactionResult, int sequence, CallbackInfoReturnable<ServerboundUseItemPacket> cir, @Local(name = "itemStack") ItemStack stack) {
        if (stack.getItem() instanceof SpyglassItem && Minecraft.getInstance().level != null) {
            InteractionResult result = stack.use(Minecraft.getInstance().level, player, hand);
            if (result instanceof InteractionResult.Success success) {
                ItemStack stack1 = success.heldItemTransformedTo() != null ? success.heldItemTransformedTo() : stack;
                if (stack != stack1) {
                    player.setItemInHand(hand, stack1);
                }
            }
            interactionResult.setValue(result);
        }
    }
}