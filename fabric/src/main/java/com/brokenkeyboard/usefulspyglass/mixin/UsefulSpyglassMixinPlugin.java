package com.brokenkeyboard.usefulspyglass.mixin;

import com.google.common.collect.ImmutableMap;
import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class UsefulSpyglassMixinPlugin implements IMixinConfigPlugin {

    private static final Map<String, Supplier<Boolean>> CONDITIONS = ImmutableMap.of(
            "com.brokenkeyboard.usefulspyglass.mixin.RayTracingMixin", () -> FabricLoader.getInstance().isModLoaded("jade"),
            "com.brokenkeyboard.usefulspyglass.mixin.WailaTickHandlerMixin", () -> FabricLoader.getInstance().isModLoaded("jade"),
            "com.brokenkeyboard.usefulspyglass.mixin.AbstractClientPlayerMixin", () -> !FabricLoader.getInstance().isModLoaded("spyglass_improvements")
    );

    @Override
    public String getRefMapperConfig() {
        return "";
    }

    @Override
    public boolean shouldApplyMixin(String targetClass, String mixinClass) {
        return CONDITIONS.getOrDefault(mixinClass, () -> true).get();
    }

    @Override
    public List<String> getMixins() {
        return List.of();
    }
}
