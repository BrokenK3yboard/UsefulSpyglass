package com.brokenkeyboard.usefulspyglass.platform;

import com.brokenkeyboard.usefulspyglass.*;
import com.brokenkeyboard.usefulspyglass.api.event.BlockTooltipCallback;
import com.brokenkeyboard.usefulspyglass.api.event.LivingTooltipCallback;
import com.brokenkeyboard.usefulspyglass.compat.ShoulderSurfingCompat;
import com.brokenkeyboard.usefulspyglass.compat.TrinketsCompat;
import com.brokenkeyboard.usefulspyglass.network.SpyglassEnchPayload;
import com.google.common.collect.Maps;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;

import java.util.List;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class FabricPlatformHelper implements IPlatformHelper {

    @Override
    public boolean isModLoaded(String name) {
        return FabricLoader.getInstance().isModLoaded("jade");
    }

    @Override
    public <T extends Entity> Holder<EntityType<T>> createEntity(String name, Supplier<EntityType.Builder<T>> entityFactory) {
        return Registry.registerForHolder(BuiltInRegistries.ENTITY_TYPE, ModRegistry.identifier(name), entityFactory.get().build(ResourceKey.create(Registries.ENTITY_TYPE, ModRegistry.identifier(name))));
    }

    @Override
    public boolean hasSpyglassAsAccessory(Player player, Predicate<ItemStack> enchantedPredicate) {
        return FabricLoader.getInstance().isModLoaded("trinkets") && TrinketsCompat.checkTrinkets(player, enchantedPredicate);
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean testPrecisionCompat(Player player) {
        ItemStack stack = player.isUsingItem() ? player.getUseItem() : player.getItemInHand(InteractionHand.MAIN_HAND);
        if (!(stack.getItem() instanceof ProjectileWeaponItem)) return false;

        if (FabricLoader.getInstance().getObjectShare().get(Constants.MOD_ID + ":" + stack.getItem()) instanceof Predicate<?> predicate) {
            try {
                return ((Predicate<LivingEntity>) predicate).test(player);
            } catch (ClassCastException exception) {
                return false;
            }
        }
        return false;
    }

    @Override
    public void sendUseSpyglassEnchantmentPacket() {
        ClientPlayNetworking.send(new SpyglassEnchPayload());
    }

    @Override
    public void setPrecisionBonus(Projectile projectile) {
        projectile.setAttached(UsefulSpyglass.PRECISION_BONUS, 1.2D);
    }

    @Override
    public boolean hasPrecisionBonus(Projectile projectile) {
        return projectile.hasAttached(UsefulSpyglass.PRECISION_BONUS);
    }

    @Override
    public void livingTooltipCallback(LivingEntity entity, List<ClientTooltipComponent> eventTooltips) {
        LivingTooltipCallback.EVENT.invoker().livingTooltipCallback(entity, eventTooltips);
    }

    @Override
    public void blockTooltipCallback(BlockState state, BlockPos pos, List<ClientTooltipComponent> eventTooltips) {
        BlockTooltipCallback.EVENT.invoker().blockTooltipEvent(state, pos, eventTooltips);
    }

    @Override
    public ConcurrentMap<String, String> getModList() {
        ConcurrentMap<String, String> map = Maps.newConcurrentMap();
        FabricLoader.getInstance().getAllMods().forEach(modContainer ->
                map.put(modContainer.getMetadata().getId(), modContainer.getMetadata().getName()));
        return map;
    }

    @Override
    public HitResult getShoulderSurfingHitResult(Camera camera, float partialTick, Player player) {
        return ShoulderSurfingCompat.shoulderSurfingCompat(camera, partialTick, player);
    }
}