package com.brokenkeyboard.usefulspyglass.mixin;

import com.brokenkeyboard.usefulspyglass.network.CommonUtil;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Predicate;

@Mixin(ChunkMap.TrackedEntity.class)
public class TrackedEntityMixin {

    @Shadow @Final
    private Entity entity;

    @Inject(method = "sendToTrackingPlayers", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerPlayerConnection;send(Lnet/minecraft/network/protocol/Packet;)V"))
    private void modifyPacketToTrackingPlayers(Packet<? super ClientGamePacketListener> packet, CallbackInfo ci, @Local(name = "connection") ServerPlayerConnection connection) {
        CommonUtil.modifyClientboundEntityPacket(packet, connection.getPlayer(), entity);
    }

    @Inject(method = "sendToTrackingPlayersAndSelf", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;send(Lnet/minecraft/network/protocol/Packet;)V"))
    private void modifyPacketToTrackingPlayersAndSelf(Packet<? super ClientGamePacketListener> packet, CallbackInfo ci, @Local(name = "player") ServerPlayer player) {
        CommonUtil.modifyClientboundEntityPacket(packet, player, entity);
    }

    @Inject(method = "sendToTrackingPlayersFiltered", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerPlayerConnection;send(Lnet/minecraft/network/protocol/Packet;)V"))
    private void modifyPacketToTrackingPlayersFiltered(Packet<? super ClientGamePacketListener> packet, Predicate<ServerPlayer> targetPredicate, CallbackInfo ci, @Local(name = "connection") ServerPlayerConnection connection) {
        CommonUtil.modifyClientboundEntityPacket(packet, connection.getPlayer(), entity);
    }
}