package com.brokenkeyboard.usefulspyglass.network;

import com.brokenkeyboard.usefulspyglass.DrawOverlay;
import com.brokenkeyboard.usefulspyglass.EntityFinder;
import com.brokenkeyboard.usefulspyglass.ModRegistry;
import com.brokenkeyboard.usefulspyglass.platform.Services;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class ClientUtil {

    public static void handleSpyglassUseClientTick(Minecraft client) {
        if (client.player instanceof Player player && player.isScoping()) {
            Camera camera = client.gameRenderer.getMainCamera();
            float partialTick = client.getDeltaTracker().getGameTimeDeltaPartialTick(true);
            HitResult hitResult;

            if (Services.PLATFORM.isModLoaded("shouldersurfing")) {
                hitResult = Services.PLATFORM.getShoulderSurfingHitResult(camera, partialTick, player);
            } else {
                Entity cameraEntity = camera.entity();
                hitResult = cameraEntity != null ? EntityFinder.getAimedObject(player.level(), cameraEntity, camera.position(), cameraEntity.getViewVector(partialTick)) : null;
            }

            DrawOverlay.hitResult = hitResult;

            if (!player.getCooldowns().isOnCooldown(Items.SPYGLASS.getDefaultInstance()) && client.options.keyAttack.isDown() &&
                    (CommonUtil.hasSpyglassEnchantment(player, ModRegistry.MARKING) || CommonUtil.hasSpyglassEnchantment(player, ModRegistry.SPOTTER))) {
                Services.PLATFORM.sendUseSpyglassEnchantmentPacket();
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