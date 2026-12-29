package com.brokenkeyboard.usefulspyglass.network;

import com.brokenkeyboard.usefulspyglass.DrawOverlay;
import com.brokenkeyboard.usefulspyglass.ModRegistry;
import com.brokenkeyboard.usefulspyglass.platform.Services;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class ClientUtil {

    public static void handleClientTick(Minecraft client) {
        if (client.player instanceof Player player && client.gameRenderer.getMainCamera() instanceof Camera camera && player.isScoping()) {
            DrawOverlay.hitResult = Services.PLATFORM.getHitResult(camera, client.getTimer().getGameTimeDeltaPartialTick(true), player);
            if (!player.getCooldowns().isOnCooldown(Items.SPYGLASS) && client.options.keyAttack.isDown()
                    && (Services.PLATFORM.hasSpyglassEnchant(player, ModRegistry.MARKING) || Services.PLATFORM.hasSpyglassEnchant(player, ModRegistry.SPOTTER))) {
                    Services.PLATFORM.useSpyglassEnch();
            }
        } else {
            DrawOverlay.hitResult = null;
        }
    }

    // Shoulder surfing reloaded does not filter out Hitresult.MISS, air, or fluids by default
    public static HitResult hitResultFilter(HitResult hitResult, Player player) {
        if (hitResult == null || hitResult.getType() == HitResult.Type.MISS) {
            return null;
        } else if (hitResult instanceof BlockHitResult blockHit) {
            BlockState state = player.level().getBlockState(blockHit.getBlockPos());
            if (state.isAir() || !state.getFluidState().isEmpty()) {
                return null;
            }
        }
        return hitResult;
    }
}