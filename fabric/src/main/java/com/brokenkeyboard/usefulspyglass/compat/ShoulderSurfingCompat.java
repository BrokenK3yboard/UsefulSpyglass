package com.brokenkeyboard.usefulspyglass.compat;

import com.brokenkeyboard.usefulspyglass.EntityFinder;
import com.brokenkeyboard.usefulspyglass.network.ClientUtil;
import com.github.exopandora.shouldersurfing.api.client.ShoulderSurfing;
import com.github.exopandora.shouldersurfing.api.model.PickContext;
import com.github.exopandora.shouldersurfing.api.model.PickOrigin;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;

public class ShoulderSurfingCompat {

    public static HitResult shoulderSurfingCompat(Camera camera, float partialTick, Player player) {
        if (ShoulderSurfing.getInstance().isShoulderSurfing()) {
            PickContext pickContext = new PickContext.Builder(camera).withEntityPickOrigin(PickOrigin.CAMERA).withFluidContext(ClipContext.Fluid.NONE).build();
            HitResult hitResult = ShoulderSurfing.getInstance().getObjectPicker().pick(pickContext.toNewApi(), 100, partialTick, player);
            return ClientUtil.hitResultFilter(hitResult, player);
        } else {
            Entity cameraEntity = camera.entity();
            return cameraEntity != null ? EntityFinder.getAimedObject(player.level(), cameraEntity, camera.position(), cameraEntity.getViewVector(partialTick)) : null;
        }
    }
}
