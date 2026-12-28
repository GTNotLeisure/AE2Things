package com.asdflj.ae2thing.util.enhancedsearch;

import java.util.List;

import net.minecraft.item.ItemStack;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class UploadTarget {

    private UploadTarget() {}

    public static boolean matches(ItemStack rep, String activeMapId, String name, String suffix, List<String> poolIds,
        String nameHint) {
        return switch (InterfacePoolResolver.classify(rep, activeMapId, poolIds)) {
            case MATCH -> true;
            case NO_MATCH, MODE_REJECTED -> false;
            case UNKNOWN -> EnhancedSearch.matchesNameHint(nameHint, name, suffix);
        };
    }
}
