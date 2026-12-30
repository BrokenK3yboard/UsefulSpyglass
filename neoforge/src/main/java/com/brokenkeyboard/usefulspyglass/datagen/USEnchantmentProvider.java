package com.brokenkeyboard.usefulspyglass.datagen;

import com.brokenkeyboard.usefulspyglass.Constants;
import com.brokenkeyboard.usefulspyglass.ModRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EnchantmentTagsProvider;
import net.minecraft.tags.EnchantmentTags;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public class USEnchantmentProvider extends EnchantmentTagsProvider {

    public USEnchantmentProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, Constants.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider provider) {
        tag(ModRegistry.SPYGLASS_EXCLUSIVE).add(ModRegistry.MARKING).add(ModRegistry.PRECISION).add(ModRegistry.SPOTTER);
        tag(EnchantmentTags.NON_TREASURE).add(ModRegistry.MARKING).add(ModRegistry.PRECISION).add(ModRegistry.SPOTTER);
    }
}
