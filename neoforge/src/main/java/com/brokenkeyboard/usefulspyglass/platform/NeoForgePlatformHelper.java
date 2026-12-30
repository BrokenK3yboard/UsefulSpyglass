package com.brokenkeyboard.usefulspyglass.platform;

import com.brokenkeyboard.usefulspyglass.EntityFinder;
import com.brokenkeyboard.usefulspyglass.ModRegistry;
import com.brokenkeyboard.usefulspyglass.UsefulSpyglass;
import com.brokenkeyboard.usefulspyglass.api.event.BlockTooltipEvent;
import com.brokenkeyboard.usefulspyglass.api.event.LivingTooltipEvent;
import com.brokenkeyboard.usefulspyglass.compat.CuriosCompat;
import com.brokenkeyboard.usefulspyglass.compat.ShoulderSurfingCompat;
import com.brokenkeyboard.usefulspyglass.network.SpyglassEnchPayload;
import com.google.common.collect.Maps;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforgespi.language.IModInfo;

import java.util.List;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class NeoForgePlatformHelper implements IPlatformHelper {

    @Override
    public boolean isModLoaded(String modid) {
        return FMLLoader.getCurrent().getLoadingModList().getModFileById(modid) != null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends Entity> Holder<EntityType<T>> createEntity(String name, Supplier<EntityType.Builder<T>> entityFactory) {
        return (Holder<EntityType<T>>) (Holder<?>) UsefulSpyglass.ENTITIES.register(name, () -> entityFactory.get().build(ResourceKey.create(Registries.ENTITY_TYPE, ModRegistry.identifier(name))));
    }

    @Override
    public boolean hasSpyglassAsAccessory(Player player, Predicate<ItemStack> enchantedPredicate) {
        return ModList.get().isLoaded("curios") && CuriosCompat.checkCurios(player, enchantedPredicate);
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean testPrecisionCompat(Player player) {
        for (Predicate<?> predicate : UsefulSpyglass.PRECISION_COMPATIBLE) {
            try {
                if (((Predicate<LivingEntity>) predicate).test(player)) return true;
            } catch (ClassCastException exception) {
                return false;
            }
        }
        return false;
    }

    @Override
    public void sendUseSpyglassEnchantmentPacket() {
        ClientPacketDistributor.sendToServer(new SpyglassEnchPayload());
    }

    @Override
    public void setPrecisionBonus(Projectile projectile) {
        projectile.setData(UsefulSpyglass.PRECISION_BONUS, 1.2D);
    }

    @Override
    public boolean hasPrecisionBonus(Projectile projectile) {
        return projectile.hasData(UsefulSpyglass.PRECISION_BONUS);
    }

    @Override
    public void livingTooltipCallback(LivingEntity entity, List<ClientTooltipComponent> eventTooltips) {
        LivingTooltipEvent event = new LivingTooltipEvent(entity, eventTooltips);
        NeoForge.EVENT_BUS.post(event);
    }

    @Override
    public void blockTooltipCallback(BlockState state, BlockPos pos, List<ClientTooltipComponent> tooltipInfoList) {
        BlockTooltipEvent event = new BlockTooltipEvent(state, pos, tooltipInfoList);
        NeoForge.EVENT_BUS.post(event);
    }

    @Override
    public ConcurrentMap<String, String> getModList() {
        ConcurrentMap<String, String> map = Maps.newConcurrentMap();
        List<IModInfo> list = ModList.get().getMods();
        for (IModInfo mod : list) {
            String modid = mod.getModId();
            String name = mod.getDisplayName() != null ? mod.getDisplayName() : modid;
            map.put(modid, name);
        }
        return map;
    }

    @Override
    public HitResult getShoulderSurfingHitResult(Camera camera, float partialTick, Player player) {
        return ShoulderSurfingCompat.shoulderSurfingCompat(camera, partialTick, player);
    }
}