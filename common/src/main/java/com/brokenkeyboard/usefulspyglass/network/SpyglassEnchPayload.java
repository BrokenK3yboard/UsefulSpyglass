package com.brokenkeyboard.usefulspyglass.network;


import com.brokenkeyboard.usefulspyglass.ModRegistry;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record SpyglassEnchPayload() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SpyglassEnchPayload> TYPE = new CustomPacketPayload.Type<>(ModRegistry.identifier("spyglass_ench"));
    public static final StreamCodec<ByteBuf, SpyglassEnchPayload> STREAM_CODEC = StreamCodec.unit(new SpyglassEnchPayload());

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}