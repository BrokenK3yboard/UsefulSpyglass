package com.brokenkeyboard.usefulspyglass.compat;

import com.brokenkeyboard.usefulspyglass.EntityFinder;
import com.brokenkeyboard.usefulspyglass.util.ClientUtil;
import com.github.exopandora.shouldersurfing.api.client.ShoulderSurfing;
import com.github.exopandora.shouldersurfing.api.model.PickContext;
import com.github.exopandora.shouldersurfing.api.model.PickOrigin;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;

public class ShoulderSurfingCompat {

    public static HitResult shoulderSurfingCompat(Camera camera, float partialTick, Player player) {
        if (ShoulderSurfing.getInstance().isShoulderSurfing()) {
            PickContext pickContext = new PickContext.Builder(camera).withEntity(player).withEntityPickOrigin(PickOrigin.CAMERA).withFluidContext(ClipContext.Fluid.NONE).build();
            HitResult hitResult = ShoulderSurfing.getInstance().getObjectPicker().pick(pickContext.toNewApi(), 100, partialTick, Minecraft.getInstance().gameMode);
            return ClientUtil.hitResultFilter(hitResult, player);
        }
        return EntityFinder.getAimedObject(player.level(), camera.getEntity(), camera.getPosition(), camera.getEntity().getViewVector(partialTick));
    }
}
