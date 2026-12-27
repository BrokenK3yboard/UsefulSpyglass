package com.brokenkeyboard.usefulspyglass;

import com.brokenkeyboard.usefulspyglass.config.CommonConfig;
import com.brokenkeyboard.usefulspyglass.mixin.EntityAccessor;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.*;

public class MarkedEntities {

    private final Map<UUID, Integer> markedEntities = new HashMap<>();
    private final ServerPlayer player;
    private int tickCount;

    public MarkedEntities(ServerPlayer player) {
        this.player = player;
    }

    public void tick() {
        ++this.tickCount;
        if (!this.markedEntities.isEmpty()) {
            Iterator<Map.Entry<UUID, Integer>> iterator = this.markedEntities.entrySet().iterator();
            while(iterator.hasNext()) {
                Map.Entry<UUID, Integer> entry = iterator.next();
                if (entry.getValue() <= this.tickCount) {
                    Entity entity = player.serverLevel().getEntity(entry.getKey());
                    iterator.remove();
                    if (entity != null) {
                        player.connection.send(createPacket(entity, false));
                    }
                }
            }
        }
    }

    public void addMarkedEntity(Entity entity, int ticks) {
        int markingTime = tickCount + ticks;
        markedEntities.put(entity.getUUID(), markingTime);
        player.connection.send(createPacket(entity, true));

        if (CommonConfig.TEAM_MARKING_RANGE.get() > 0 && player.getTeam() != null) {
            List<ServerPlayer> players = player.serverLevel().getPlayers(player1 ->
                    player != player1 && player1.isAlive() && !player1.isSpectator() && player.isAlliedTo(player1) && player.distanceTo(player1) <= CommonConfig.TEAM_MARKING_RANGE.get());
            for (ServerPlayer alliedPlayer : players) {
                ((MarkedEntitiesAccess)alliedPlayer).us$getMarkedEntities().getMarkedEntities().put(entity.getUUID(), markingTime);
                alliedPlayer.connection.send(createPacket(entity, true));
            }
        }
    }

    public ClientboundSetEntityDataPacket createPacket(Entity entity, boolean shouldGlow) {
        byte entityData = entity.getEntityData().get(EntityAccessor.getDATA_SHARED_FLAGS_ID());
        byte isGlowing = (byte) (shouldGlow ? entityData | 1 << EntityAccessor.getFLAG_GLOWING() : entityData & ~(1 << EntityAccessor.getFLAG_GLOWING()));
        List<SynchedEntityData.DataValue<?>> original = entity.getEntityData().getNonDefaultValues();
        List<SynchedEntityData.DataValue<?>> packedItems = original != null ? original : new ArrayList<>();
        packedItems.add(new SynchedEntityData.DataValue<>(EntityAccessor.getDATA_SHARED_FLAGS_ID().hashCode(), EntityAccessor.getDATA_SHARED_FLAGS_ID().getSerializer(), isGlowing));
        return new ClientboundSetEntityDataPacket(entity.getId(), packedItems);
    }

    public Map<UUID, Integer> getMarkedEntities() {
        return markedEntities;
    }
}