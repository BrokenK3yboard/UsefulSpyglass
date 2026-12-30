package com.brokenkeyboard.usefulspyglass.datagen;

import com.brokenkeyboard.usefulspyglass.Constants;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = Constants.MOD_ID)
public class USDatagen {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        USDatapackProvider provider = new USDatapackProvider(output, event.getLookupProvider());
        CompletableFuture<HolderLookup.Provider> registries = provider.getRegistryProvider();

        if (Boolean.getBoolean("commonData")) {
            generator.addProvider(true, provider);
            generator.addProvider(true, new USItemProvider(output, registries));
            generator.addProvider(true, new USEnchantmentProvider(output, registries));
        }
    }
}
