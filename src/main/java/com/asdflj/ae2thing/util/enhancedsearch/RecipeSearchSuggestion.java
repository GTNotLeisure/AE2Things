package com.asdflj.ae2thing.util.enhancedsearch;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import it.unimi.dsi.fastutil.objects.ObjectImmutableList;

public record RecipeSearchSuggestion(String text, String query, ObjectImmutableList<ItemStack> requiredItems,
    boolean matchNBT) {

    public static final RecipeSearchSuggestion EMPTY = new RecipeSearchSuggestion("");

    public RecipeSearchSuggestion(String text) {
        this(text, text, ObjectImmutableList.of(), false);
    }

    public boolean matchesItems(List<ItemStack> reported, String name, boolean allowUnknown) {
        if (requiredItems.isEmpty()) return true;
        if (reported.isEmpty()) return allowUnknown || matchesCustomName(name);
        for (ItemStack required : requiredItems) {
            boolean found = false;
            for (ItemStack item : reported) {
                if (required.getItem() == item.getItem()
                    && (required.getItemDamage() == OreDictionary.WILDCARD_VALUE
                        || required.getItemDamage() == item.getItemDamage())
                    && (!matchNBT || ItemStack.areItemStackTagsEqual(required, item))) {
                    found = true;
                    break;
                }
            }
            if (!found) return false;
        }
        return true;
    }

    private boolean matchesCustomName(String name) {
        if (name == null || text == null || query == null || !text.startsWith(query)) return false;
        final String label = text.substring(query.length())
            .trim();
        if (label.isEmpty()) return false;
        return SearchTokens.matchesAll(SearchTokens.split(label.toLowerCase()), name.toLowerCase());
    }
}
