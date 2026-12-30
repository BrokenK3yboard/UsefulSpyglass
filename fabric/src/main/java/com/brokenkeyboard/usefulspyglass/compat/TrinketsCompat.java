package com.brokenkeyboard.usefulspyglass.compat;

import eu.pb4.trinkets.api.TrinketsApi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

public class TrinketsCompat {

    public static boolean checkTrinkets(Player player, Predicate<ItemStack> predicate) {
        return TrinketsApi.getAttachment(player).isEquipped(predicate);
    }
}