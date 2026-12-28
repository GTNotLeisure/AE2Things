package com.asdflj.ae2thing.util.enhancedsearch;

import java.util.List;
import java.util.Set;

import net.minecraft.item.ItemStack;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class GTRecipeUtil {

    private static final RecipePages PAGES;
    private static final RecipePools POOLS;

    static {
        RecipePages pages;
        RecipePools pools;
        try {
            final GTRecipePoolResolver resolver = new GTRecipePoolResolver();
            pages = resolver;
            pools = resolver;
        } catch (LinkageError missingGT) {
            pages = new RecipePages() {};
            pools = new RecipePools() {};
        }
        PAGES = pages;
        POOLS = pools;
    }

    private GTRecipeUtil() {}

    public static void invalidate() {
        try {
            GTRecipePoolResolver.invalidateCache();
        } catch (Throwable ignored) {}
    }

    public static String baseMapId(String pageId) {
        return PAGES.baseMapId(pageId);
    }

    public static Set<Object> availableMaps(ItemStack rep) {
        return POOLS.availableMaps(rep);
    }

    public static boolean hasCategory(ItemStack rep) {
        return POOLS.hasCategory(rep);
    }

    public static boolean matchesCategory(Set<Object> maps, String id) {
        return POOLS.matchesCategory(maps, id);
    }

    public static boolean matchesTransferRect(Set<Object> maps, String id) {
        return POOLS.matchesTransferRect(maps, id);
    }

    public static Boolean mapVerdict(String activeMapId, Set<Object> machineMaps, List<String> poolIds) {
        return POOLS.mapVerdict(activeMapId, machineMaps, poolIds);
    }

}
