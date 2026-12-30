package com.brokenkeyboard.usefulspyglass.network;

import com.brokenkeyboard.usefulspyglass.EntityFinder;
import com.brokenkeyboard.usefulspyglass.MarkedEntitiesAccess;
import com.brokenkeyboard.usefulspyglass.ModRegistry;
import com.brokenkeyboard.usefulspyglass.SpotterEye;
import com.brokenkeyboard.usefulspyglass.config.CommonConfig;
import com.brokenkeyboard.usefulspyglass.mixin.EntityAccessor;
import com.brokenkeyboard.usefulspyglass.platform.Services;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.function.Predicate;

public class CommonUtil {

    private static final Predicate<LivingEntity> BOW = (entity -> entity.getUseItem().getItem() instanceof BowItem && (BowItem.getPowerForTime(entity.getTicksUsingItem()) >= 1.0F));
    private static final Predicate<LivingEntity> CROSSBOW = (entity -> {
        ItemStack stack = entity.getItemInHand(InteractionHand.MAIN_HAND);
        return stack.getItem() instanceof CrossbowItem && CrossbowItem.isCharged(stack);
    });

    public static void handleEnchantments(ServerPlayer player) {
        if (player.getCooldowns().isOnCooldown(Items.SPYGLASS.getDefaultInstance()) || usingPrecision(player)) return;
        Level level = player.level();
        HitResult result = EntityFinder.getAimedObject(level, player, player.getEyePosition(1.0F), player.getViewVector(1.0F).normalize());

        if (hasSpyglassEnchantment(player, ModRegistry.MARKING) && result instanceof EntityHitResult entity) {
            ((MarkedEntitiesAccess) player).us$getMarkedEntities().addMarkedEntity(entity.getEntity(), CommonConfig.MARKING_DURATION.get());
            player.getCooldowns().addCooldown(Items.SPYGLASS.getDefaultInstance(), (int) (CommonConfig.MARKING_DURATION.get() * 0.8));
        } else if (hasSpyglassEnchantment(player, ModRegistry.SPOTTER)) {
            SpotterEye eye = new SpotterEye(level, player.getX(), player.getY(0.5), player.getZ(), player);
            eye.signalTo(new Vec3((int) result.getLocation().x(), (int) result.getLocation().y() + 3, (int) result.getLocation().z()));
            level.gameEvent(GameEvent.PROJECTILE_SHOOT, eye.position(), GameEvent.Context.of(player));
            level.addFreshEntity(eye);
            player.getCooldowns().addCooldown(Items.SPYGLASS.getDefaultInstance(), (int) (CommonConfig.SPOTTER_DURATION.get() * 1.4));
        }
    }

    public static boolean hasSpyglassEnchantment(Player player, ResourceKey<Enchantment> enchantmentKey) {
        Optional<Holder.Reference<Enchantment>> enchantment = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(enchantmentKey);
        return enchantment.filter(enchantmentReference ->
                EnchantmentHelper.getItemEnchantmentLevel(enchantmentReference, player.getUseItem()) > 0 || (Services.PLATFORM.hasSpyglassAsAccessory(player, stack1 ->
                        stack1.is(Items.SPYGLASS) && EnchantmentHelper.getItemEnchantmentLevel(enchantmentReference, stack1) > 0))).isPresent();
    }

    public static boolean usingPrecision(Player player) {
        return !player.getCooldowns().isOnCooldown(Items.SPYGLASS.getDefaultInstance()) && hasPrecisionSpyglass(player) && player.isCrouching() && (BOW.test(player) || CROSSBOW.test(player) || Services.PLATFORM.testPrecisionCompat(player));
    }

    public static float handlePrecision(Entity entity, Projectile projectile, float deviation) {
        if (entity instanceof Player player && !player.getCooldowns().isOnCooldown(Items.SPYGLASS.getDefaultInstance()) && player.isCrouching() && hasPrecisionSpyglass(player)) {
            projectile.setNoGravity(true);
            Services.PLATFORM.setPrecisionBonus(projectile);
            player.getCooldowns().addCooldown(Items.SPYGLASS.getDefaultInstance(), CommonConfig.PRECISION_COOLDOWN.get());
            return 0.0F;
        }
        return deviation;
    }

    private static boolean hasPrecisionSpyglass(Player player) {
        RegistryAccess registryAccess = player.level().registryAccess();
        Optional<Holder.Reference<Enchantment>> enchantment = registryAccess.lookupOrThrow(Registries.ENCHANTMENT).get(ModRegistry.PRECISION);
        return enchantment.filter(enchantmentReference ->
                EnchantmentHelper.getItemEnchantmentLevel(enchantmentReference, player.getItemInHand(InteractionHand.OFF_HAND)) > 0 || (Services.PLATFORM.hasSpyglassAsAccessory(player, stack1 ->
                        stack1.is(Items.SPYGLASS) && EnchantmentHelper.getItemEnchantmentLevel(enchantmentReference, stack1) > 0))).isPresent();
    }

    public static void modifyClientboundEntityPacket(Packet<? super ClientGamePacketListener> packet, ServerPlayer player, Entity entity) {
        if (packet instanceof ClientboundSetEntityDataPacket entityPacket) {
            if (((MarkedEntitiesAccess) player).us$getMarkedEntities().getMarkedEntities().containsKey(entity.getUUID())) {
                byte entityData = entity.getEntityData().get(EntityAccessor.getDATA_SHARED_FLAGS_ID());
                entityPacket.packedItems().add(new SynchedEntityData.DataValue<>(EntityAccessor.getDATA_SHARED_FLAGS_ID().id(),
                        EntityAccessor.getDATA_SHARED_FLAGS_ID().serializer(), (byte) (entityData | 1 << EntityAccessor.getFLAG_GLOWING())));
            }
        }
    }
}