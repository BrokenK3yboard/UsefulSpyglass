package com.brokenkeyboard.usefulspyglass;

import com.brokenkeyboard.usefulspyglass.platform.Services;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;

public class ModRegistry {

    public static final TagKey<Item> SPYGLASS_ENCHANTABLE = TagKey.create(Registries.ITEM, identifier("enchantable/spyglass"));
    public static final TagKey<Enchantment> SPYGLASS_EXCLUSIVE = TagKey.create(Registries.ENCHANTMENT, identifier("exclusive_set/spyglass"));
    public static final ResourceKey<Enchantment> MARKING = ResourceKey.create(Registries.ENCHANTMENT, identifier("marking"));
    public static final ResourceKey<Enchantment> PRECISION = ResourceKey.create(Registries.ENCHANTMENT, identifier("precision"));
    public static final ResourceKey<Enchantment> SPOTTER = ResourceKey.create(Registries.ENCHANTMENT, identifier("spotter"));

    public static final Holder<EntityType<SpotterEye>> SPOTTER_EYE = Services.PLATFORM.createEntity("spotter_eye", () -> EntityType.Builder.<SpotterEye>of(SpotterEye::new, MobCategory.MISC)
            .noLootTable().sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(4));

    public static Identifier identifier(String name) {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
    }

    @SuppressWarnings("EmptyMethod")
    public static void bootstrap() {}
}