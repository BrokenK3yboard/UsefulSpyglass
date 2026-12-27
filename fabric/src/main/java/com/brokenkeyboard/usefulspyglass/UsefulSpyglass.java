package com.brokenkeyboard.usefulspyglass;

import com.brokenkeyboard.usefulspyglass.config.CommonConfig;
import com.brokenkeyboard.usefulspyglass.network.ServerUtil;
import com.brokenkeyboard.usefulspyglass.network.SpyglassEnchPayload;
import com.mojang.serialization.Codec;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.neoforged.fml.config.ModConfig;

@SuppressWarnings("UnstableApiUsage")
public class UsefulSpyglass implements ModInitializer {

    public static final AttachmentType<Double> PRECISION_BONUS = AttachmentRegistry.createPersistent(ModRegistry.location("precision_bonus"), Codec.DOUBLE);

    @Override
    public void onInitialize() {
        ModRegistry.bootstrap();
        NeoForgeConfigRegistry.INSTANCE.register(Constants.MOD_ID, ModConfig.Type.COMMON, CommonConfig.SPEC);
        PayloadTypeRegistry.playC2S().register(SpyglassEnchPayload.TYPE, SpyglassEnchPayload.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(SpyglassEnchPayload.TYPE, (payload, context) -> context.server().execute(() ->
                ServerUtil.handleEnchantments(context.player())));
    }
}