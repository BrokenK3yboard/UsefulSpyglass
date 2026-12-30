package com.brokenkeyboard.usefulspyglass.datagen;

import com.brokenkeyboard.usefulspyglass.Constants;
import com.brokenkeyboard.usefulspyglass.ModRegistry;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;

import java.util.Collections;
import java.util.concurrent.CompletableFuture;

public class USDatapackProvider extends DatapackBuiltinEntriesProvider {

    public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.ENCHANTMENT, USDatapackProvider::enchantments);

    public USDatapackProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, BUILDER, Collections.singleton(Constants.MOD_ID));
    }

    protected static void enchantments(BootstrapContext<Enchantment> context) {
        HolderSet.Named<Item> itemHolder = context.lookup(Registries.ITEM).getOrThrow(ModRegistry.SPYGLASS_ENCHANTABLE);
        HolderGetter<Enchantment> enchHolder = context.lookup(Registries.ENCHANTMENT);

        context.register(ModRegistry.MARKING, Enchantment.enchantment(Enchantment.definition(itemHolder, 10, 1, Enchantment.constantCost(1), Enchantment.constantCost(10), 1, EquipmentSlotGroup.MAINHAND))
                .exclusiveWith(enchHolder.getOrThrow(ModRegistry.SPYGLASS_EXCLUSIVE)).build(ModRegistry.identifier("marking")));

        context.register(ModRegistry.PRECISION, Enchantment.enchantment(Enchantment.definition(itemHolder, 10, 1,Enchantment.constantCost(11), Enchantment.constantCost(20), 1, EquipmentSlotGroup.MAINHAND))
                .exclusiveWith(enchHolder.getOrThrow(ModRegistry.SPYGLASS_EXCLUSIVE)).build(ModRegistry.identifier("precision")));

        context.register(ModRegistry.SPOTTER, Enchantment.enchantment(Enchantment.definition(itemHolder, 10, 1, Enchantment.constantCost(21), Enchantment.constantCost(50), 1, EquipmentSlotGroup.MAINHAND))
                .exclusiveWith(enchHolder.getOrThrow(ModRegistry.SPYGLASS_EXCLUSIVE)).build(ModRegistry.identifier("spotter")));
    }
}
