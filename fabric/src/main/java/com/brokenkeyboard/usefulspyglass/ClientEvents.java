package com.brokenkeyboard.usefulspyglass;

import com.brokenkeyboard.usefulspyglass.config.ClientConfig;
import com.brokenkeyboard.usefulspyglass.network.ClientUtil;
import fuzs.forgeconfigapiport.fabric.api.v5.ConfigRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.fml.config.ModConfig;

import static com.brokenkeyboard.usefulspyglass.DrawOverlay.hitResult;

public final class ClientEvents implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ConfigRegistry.INSTANCE.register(Constants.MOD_ID, ModConfig.Type.CLIENT, ClientConfig.SPEC);
        ClientTickEvents.END_CLIENT_TICK.register(ClientUtil::handleSpyglassUseClientTick);
        EntityRenderers.register(ModRegistry.SPOTTER_EYE.value(), context -> new ThrownItemRenderer<>(context, 1.0F, true));

        HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS, ModRegistry.identifier("usefulspyglass_overlay"), (graphics, deltaTracker) -> {
            if (!Minecraft.getInstance().options.hideGui && (!FabricLoader.getInstance().isModLoaded("jade") || !ClientConfig.JADE_INTEGRATION.get()) &&
                    ((hitResult instanceof EntityHitResult && ClientConfig.DISPLAY_ENTITIES.get()) || (hitResult instanceof BlockHitResult && ClientConfig.DISPLAY_BLOCKS.get()))) {
                DrawOverlay.drawGUI(graphics);
            }
        });
    }
}