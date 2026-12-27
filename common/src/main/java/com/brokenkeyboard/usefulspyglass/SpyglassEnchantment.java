package com.brokenkeyboard.usefulspyglass;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.NotNull;

public class SpyglassEnchantment extends Enchantment {
    private final int minLevel;
    private final int maxLevel;

    public SpyglassEnchantment(Rarity rarity, int minLevel, int maxLevel) {
        super(rarity, ModRegistry.SPYGLASS, new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND});
        this.minLevel = minLevel;
        this.maxLevel = maxLevel;
    }

    @Override
    public int getMinCost(int level) {
        return minLevel;
    }

    @Override
    public int getMaxCost(int level) {
        return maxLevel;
    }

    @Override
    public boolean checkCompatibility(@NotNull Enchantment ench) {
        return super.checkCompatibility(ench) && !(ench instanceof SpyglassEnchantment);
    }
}
