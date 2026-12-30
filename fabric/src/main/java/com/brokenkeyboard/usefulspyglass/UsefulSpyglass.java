package com.brokenkeyboard.usefulspyglass;

import com.brokenkeyboard.usefulspyglass.config.CommonConfig;
import com.brokenkeyboard.usefulspyglass.network.CommonUtil;
import com.brokenkeyboard.usefulspyglass.network.SpyglassEnchPayload;
import com.mojang.serialization.Codec;
import fuzs.forgeconfigapiport.fabric.api.v5.ConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantable;
import net.neoforged.fml.config.ModConfig;

public class UsefulSpyglass implements ModInitializer {

    public static final AttachmentType<Double> PRECISION_BONUS = AttachmentRegistry.createPersistent(ModRegistry.identifier("precision_bonus"), Codec.DOUBLE);

    @Override
    public void onInitialize() {
        ModRegistry.bootstrap();
        ConfigRegistry.INSTANCE.register(Constants.MOD_ID, ModConfig.Type.COMMON, CommonConfig.SPEC);
        PayloadTypeRegistry.serverboundPlay().register(SpyglassEnchPayload.TYPE, SpyglassEnchPayload.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(SpyglassEnchPayload.TYPE, (payload, context) -> context.server().execute(() ->
                CommonUtil.handleEnchantments(context.player())));

        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(Items.SPYGLASS, builder ->
                builder.set(DataComponents.ENCHANTABLE, new Enchantable(1))));
    }
}