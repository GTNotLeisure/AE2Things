package com.asdflj.ae2thing.client.gui;

import java.util.Objects;

import net.minecraft.item.ItemStack;

import com.asdflj.ae2thing.util.enhancedsearch.EnhancedSearch;
import com.asdflj.ae2thing.util.enhancedsearch.ParsedInterfaceSuffix;
import com.asdflj.ae2thing.util.enhancedsearch.RecipeSearchSuggestion;

final class InterfaceSearchData {

    private ParsedInterfaceSuffix displaySuffix = ParsedInterfaceSuffix.EMPTY;
    private ParsedInterfaceSuffix adjacentSuffix = ParsedInterfaceSuffix.EMPTY;
    private String normalizedAdjacentSuffix = "";
    private String rawName;
    private String normalizedName;
    private String activeRecipeMapId;
    private int circuitMask;
    private EnhancedSearch.Query lastQuery;
    private RecipeSearchSuggestion lastSuggestion;
    private EnhancedSearch.Match result;

    void setName(String name, String serializedSuffix) {
        rawName = name;
        normalizedName = null;
        final String value = serializedSuffix == null ? "" : serializedSuffix;
        if (!value.equals(displaySuffix.serialized())) {
            displaySuffix = value.equals(adjacentSuffix.serialized()) ? adjacentSuffix
                : ParsedInterfaceSuffix.parse(value);
        }
        circuitMask = searchSuffix().maskForName(name);
        lastQuery = null;
    }

    private ParsedInterfaceSuffix searchSuffix() {
        return displaySuffix == ParsedInterfaceSuffix.EMPTY ? adjacentSuffix : displaySuffix;
    }

    String displaySuffix() {
        return displaySuffix.text();
    }

    boolean setAdjacentSuffix(String serialized) {
        final String value = serialized == null ? "" : serialized;
        if (value.equals(adjacentSuffix.serialized())) return false;
        adjacentSuffix = value.equals(displaySuffix.serialized()) ? displaySuffix : ParsedInterfaceSuffix.parse(value);
        normalizedAdjacentSuffix = adjacentSuffix.text()
            .toLowerCase();
        if (displaySuffix != ParsedInterfaceSuffix.EMPTY) return false;
        circuitMask = adjacentSuffix.maskForName(rawName);
        lastQuery = null;
        return true;
    }

    boolean setRecipeMap(String id) {
        final String mapId = id == null || id.isEmpty() ? null : id;
        if (Objects.equals(activeRecipeMapId, mapId)) return false;
        activeRecipeMapId = mapId;
        lastQuery = null;
        return true;
    }

    String recipeMapId() {
        return activeRecipeMapId;
    }

    String serializedAdjacentSuffix() {
        return adjacentSuffix == ParsedInterfaceSuffix.EMPTY ? null : adjacentSuffix.serialized();
    }

    String normalizedSearchSuffix() {
        return displaySuffix == ParsedInterfaceSuffix.EMPTY ? normalizedAdjacentSuffix : "";
    }

    int circuitMask() {
        return circuitMask;
    }

    boolean matchesItems(RecipeSearchSuggestion suggestion, boolean allowUnknown) {
        return suggestion == null || suggestion.matchesItems(searchSuffix().nonConsumedItems(), rawName, allowUnknown);
    }

    EnhancedSearch.Match evaluate(EnhancedSearch.Query query, RecipeSearchSuggestion suggestion, ItemStack target,
        String displayName) {
        if (query == lastQuery && suggestion == lastSuggestion) return result;
        if (!query.isActive()) {
            result = EnhancedSearch.Match.MATCH;
        } else if (!matchesItems(suggestion, true)) {
            result = EnhancedSearch.Match.NO_MATCH;
        } else {
            if (normalizedName == null) normalizedName = displayName == null ? "" : displayName.toLowerCase();
            result = query
                .evaluate(target, activeRecipeMapId, normalizedName, normalizedSearchSuffix(), circuitMask, true);
        }
        lastQuery = query;
        lastSuggestion = suggestion;
        return result;
    }

    boolean modeMismatch() {
        return result == EnhancedSearch.Match.MODE_MISMATCH;
    }
}
