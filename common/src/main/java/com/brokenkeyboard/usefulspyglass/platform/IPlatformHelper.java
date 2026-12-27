package com.brokenkeyboard.usefulspyglass.platform;

import net.minecraft.client.Camera;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;

import java.util.List;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Supplier;

public interface IPlatformHelper {
    <T extends Entity> Holder<EntityType<T>> createEntity(String name, Supplier<EntityType.Builder<T>> entityFactory);
    boolean hasSpyglassEnchant(Player player, ResourceKey<Enchantment> enchant);
    boolean hasPrecision(Player player);
    boolean testPrecisionCompat(Player player);
    HitResult getHitResult(Camera camera, float partialTick, Player player);
    void useSpyglassEnch();
    void setPrecisionBonus(Projectile projectile);
    boolean hasPrecisionBonus(Projectile projectile);
    void livingTooltipCallback(LivingEntity entity, List<ClientTooltipComponent> eventTooltips);
    void blockTooltipCallback(BlockState state, BlockPos pos, List<ClientTooltipComponent> eventTooltips);
    ConcurrentMap<String, String> getModList();
}