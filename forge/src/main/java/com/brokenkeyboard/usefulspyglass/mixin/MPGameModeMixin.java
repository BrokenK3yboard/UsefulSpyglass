package com.brokenkeyboard.usefulspyglass.mixin;

import com.brokenkeyboard.usefulspyglass.util.ClientUtil;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.mutable.MutableObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@SuppressWarnings("UnresolvedMixinReference")
@Mixin(MultiPlayerGameMode.class)
public class MPGameModeMixin {

    @Inject(method = {"lambda$useItem$5", "m_233716_"}, at = @At(value = "INVOKE", target = "Lorg/apache/commons/lang3/mutable/MutableObject;setValue(Ljava/lang/Object;)V",
            shift = At.Shift.AFTER, ordinal = 0))
    private void allowSpyglassUse(InteractionHand hand, Player player, MutableObject<InteractionResult> mutableobject, int p_233720_, CallbackInfoReturnable<ServerboundUseItemPacket> cir, @Local(ordinal = 0) ItemStack itemstack) {
        ClientUtil.allowSpyglassUse(hand, player, mutableobject, itemstack);
    }
}