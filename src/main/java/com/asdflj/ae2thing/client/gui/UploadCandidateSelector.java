package com.asdflj.ae2thing.client.gui;

import java.util.List;

import com.asdflj.ae2thing.client.gui.GuiBaseInterfaceWireless.InterfaceWirelessEntry;
import com.asdflj.ae2thing.client.gui.GuiBaseInterfaceWireless.InterfaceWirelessEntryWrapper;
import com.asdflj.ae2thing.client.gui.GuiBaseInterfaceWireless.InterfaceWirelessSection;
import com.asdflj.ae2thing.util.enhancedsearch.EnhancedSearch;
import com.asdflj.ae2thing.util.enhancedsearch.InterfacePoolResolver;
import com.asdflj.ae2thing.util.enhancedsearch.UploadTarget;

import codechicken.nei.recipe.IRecipeHandler;
import codechicken.nei.recipe.RecipeCatalysts;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;

final class UploadCandidateSelector {

    private UploadCandidateSelector() {}

    static List<InterfaceWirelessEntryWrapper> select(List<InterfaceWirelessSection> sections,
        InterfaceSearchSession search, IRecipeHandler recipe, boolean craft) {
        final List<InterfaceWirelessEntryWrapper> matched = new ObjectArrayList<>();
        final String pageId;
        try {
            pageId = recipe == null ? null : RecipeCatalysts.getRecipeID(recipe);
        } catch (Throwable ignored) {
            return matched;
        }
        final boolean hasPool = pageId != null && !pageId.trim()
            .isEmpty();
        final String poolId = hasPool ? pageId.trim() : null;
        final List<String> poolIds = hasPool ? ObjectLists.singleton(poolId) : ObjectLists.emptyList();
        final boolean gated = !craft && hasPool && InterfacePoolResolver.hasCatalysts(poolId);
        final String nameHint = EnhancedSearch.recipeTabName(recipe);
        final EnhancedSearch.Query enhanced = search.currentQuery();
        if (enhanced.isInvalid()) {
            return matched;
        }

        final boolean enhancedActive = enhanced.isActive();
        for (InterfaceWirelessSection section : sections) {
            for (InterfaceWirelessEntry entry : section.visibleEntries) {
                if (craft && !entry.isCraftingPatternProvider) continue;
                final int slot = entry.firstEmptySlot();
                if (slot < 0) continue;
                if (enhancedActive) {
                    if (!search.allowsUpload(entry, enhanced)) continue;
                } else if (gated && !UploadTarget.matches(
                    entry.dispRep,
                    entry.search.recipeMapId(),
                    entry.dispName,
                    entry.search.normalizedSearchSuffix(),
                    poolIds,
                    nameHint)) {
                        continue;
                    }
                matched.add(new InterfaceWirelessEntryWrapper(entry, slot));
            }
        }
        return matched;
    }

}
