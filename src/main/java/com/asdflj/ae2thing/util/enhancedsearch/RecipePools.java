package com.asdflj.ae2thing.util.enhancedsearch;

import java.util.List;
import java.util.Set;

import net.minecraft.item.ItemStack;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;

@SideOnly(Side.CLIENT)
public interface RecipePools {

    default ObjectSet<Object> availableMaps(ItemStack rep) {
        return ObjectSets.emptySet();
    }

    default boolean hasCategory(ItemStack rep) {
        return false;
    }

    default boolean matchesCategory(Set<Object> maps, String id) {
        return false;
    }

    default boolean matchesTransferRect(Set<Object> maps, String id) {
        return false;
    }

    default Boolean mapVerdict(String activeMapId, Set<Object> machineMaps, List<String> poolIds) {
        return null;
    }
}
