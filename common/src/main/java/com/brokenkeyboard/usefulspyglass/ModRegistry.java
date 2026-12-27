package com.brokenkeyboard.usefulspyglass;

import com.brokenkeyboard.usefulspyglass.platform.Services;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

public class ModRegistry {

    public static final Map<ResourceLocation, Enchantment> ENCHANTMENTS = new HashMap<>();
    public static final EnchantmentCategory SPYGLASS = Services.PLATFORM.getSpyglassEnchCategory();

    public static final Enchantment MARKING = addEnchantment(location("marking"), new SpyglassEnchantment(Enchantment.Rarity.COMMON, 1, 10));
    public static final Enchantment PRECISION = addEnchantment(location("precision"), new SpyglassEnchantment(Enchantment.Rarity.COMMON, 10, 20));
    public static final Enchantment SPOTTER = addEnchantment(location("spotter"), new SpyglassEnchantment(Enchantment.Rarity.COMMON, 20, 30));

    public static final EntityType<? extends SpotterEye> SPOTTER_EYE = EntityType.Builder.<SpotterEye>of(SpotterEye::new, MobCategory.MISC)
            .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(4).build("spotter_eye");

    public static Enchantment addEnchantment(ResourceLocation location, Enchantment enchantment) {
        ENCHANTMENTS.put(location, enchantment);
        return enchantment;
    }

    public static void registerEnchantment(BiConsumer<ResourceLocation, Enchantment> consumer) {
        for (Map.Entry<ResourceLocation, Enchantment> entry : ENCHANTMENTS.entrySet()) {
            consumer.accept(entry.getKey(), entry.getValue());
        }
    }

    public static ResourceLocation location(String name) {
        return new ResourceLocation(Constants.MOD_ID, name);
    }
}