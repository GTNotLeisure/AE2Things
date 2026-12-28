package com.asdflj.ae2thing.client.gui;

import static com.asdflj.ae2thing.nei.NEI_TH_Config.getConfigValue;

import java.util.List;
import java.util.Objects;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

import org.apache.logging.log4j.Level;

import com.asdflj.ae2thing.client.gui.GuiBaseInterfaceWireless.InterfaceWirelessEntry;
import com.asdflj.ae2thing.client.gui.GuiBaseInterfaceWireless.InterfaceWirelessSection;
import com.asdflj.ae2thing.nei.ButtonConstants;
import com.asdflj.ae2thing.util.AE2TLog;
import com.asdflj.ae2thing.util.enhancedsearch.EnhancedSearch;
import com.asdflj.ae2thing.util.enhancedsearch.InterfacePoolResolver;
import com.asdflj.ae2thing.util.enhancedsearch.RecipeSearchSuggestion;

import appeng.core.localization.ButtonToolTips;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.RecipeCatalysts;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;

final class InterfaceSearchSession {

    private final GuiBaseInterfaceWireless gui;
    private RecipeSearchSuggestion recipeSuggestion = RecipeSearchSuggestion.EMPTY;
    private EnhancedSearch.Query query = EnhancedSearch.Query.inactive();
    private String stats = "";
    private SearchDiagnosticsKey lastSearchDiagnostics;
    private EnhancedSearch.Query feedbackQuery;
    private String feedbackText;
    private String tooltip;
    private boolean feedbackEnabled;
    private boolean feedbackDebug;
    private boolean feedbackError;

    InterfaceSearchSession(GuiBaseInterfaceWireless gui) {
        this.gui = gui;
    }

    void setSuggestion(RecipeSearchSuggestion suggestion) {
        recipeSuggestion = suggestion;
        gui.recipeSearchApplied = false;
        gui.masterList.markDirty();
    }

    private String effectiveQueryText(boolean enabled) {
        return enabled && gui.recipeSearchApplied
            && !recipeSuggestion.requiredItems()
                .isEmpty() ? recipeSuggestion.query() : gui.getSearchQueryText();
    }

    EnhancedSearch.Query currentQuery() {
        final boolean enabled = getConfigValue(ButtonConstants.DUAL_INTERFACE_TERMINAL_ENHANCED_SEARCH);
        return EnhancedSearch.parse(effectiveQueryText(enabled), enabled);
    }

    String beginFilter(String rawText) {
        query = currentQuery();
        if (query.isActive() || query.isInvalid()) return "";
        return rawText == null ? "" : rawText;
    }

    boolean matches(InterfaceWirelessEntry entry) {
        return entry.search
            .evaluate(query, gui.recipeSearchApplied ? recipeSuggestion : null, entry.dispRep, entry.dispName)
            == EnhancedSearch.Match.MATCH;
    }

    boolean allowsUpload(InterfaceWirelessEntry entry, EnhancedSearch.Query activeQuery) {
        if (activeQuery.isInvalid()) return false;
        if (!activeQuery.isActive()) return true;
        final RecipeSearchSuggestion suggestion = gui.recipeSearchApplied ? recipeSuggestion : null;
        return entry.search.evaluate(activeQuery, suggestion, entry.dispRep, entry.dispName)
            == EnhancedSearch.Match.MATCH && entry.search.matchesItems(suggestion, false);
    }

    void finishFilter() {
        String summary = "";
        if (query.isActive()) {
            int visible = 0;
            for (InterfaceWirelessSection section : gui.masterList.getVisibleSections()) {
                visible += section.visibleEntries.size();
            }
            summary = EnhancedSearch.summary(visible, gui.masterList.modeMismatchCount);
            dumpSearchDiagnostics(query);
        } else {
            lastSearchDiagnostics = null;
        }
        if (!summary.equals(stats)) feedbackQuery = null;
        stats = summary;
    }

    void updateFeedback() {
        final String text = gui.getSearchQueryText();
        final boolean enabled = getConfigValue(ButtonConstants.DUAL_INTERFACE_TERMINAL_ENHANCED_SEARCH);
        final boolean debug = getConfigValue(ButtonConstants.DUAL_INTERFACE_TERMINAL_ENHANCED_SEARCH_DEBUG);
        final EnhancedSearch.Query current = EnhancedSearch.parse(effectiveQueryText(enabled), enabled);
        if (current != feedbackQuery || !Objects.equals(text, feedbackText)
            || enabled != feedbackEnabled
            || debug != feedbackDebug) {
            feedbackQuery = current;
            feedbackText = text;
            feedbackEnabled = enabled;
            feedbackDebug = debug;
            feedbackError = current.isInvalid() || !enabled && EnhancedSearch.looksLikeQuery(text);
            final StringBuilder message = new StringBuilder(ButtonToolTips.SearchFieldNames.getLocal());
            if (current.isInvalid() && current.invalidReason() != null) {
                message.append('\n')
                    .append(EnumChatFormatting.RED)
                    .append(current.invalidReason());
            }
            if (!stats.isEmpty()) message.append('\n')
                .append(stats);
            tooltip = message.append(EnhancedSearch.tooltipExtra(current, text, enabled, debug))
                .toString();
        }
        gui.setSearchFieldFeedback(tooltip, feedbackError);
    }

    private void dumpSearchDiagnostics(EnhancedSearch.Query enhanced) {
        if (!AE2TLog.isLogEnabled() || !getConfigValue(ButtonConstants.DUAL_INTERFACE_TERMINAL_ENHANCED_SEARCH_DEBUG)) {
            this.lastSearchDiagnostics = null;
            return;
        }

        final LongSet shown = new LongOpenHashSet();
        for (InterfaceWirelessSection section : gui.masterList.getVisibleSections()) {
            for (InterfaceWirelessEntry entry : section.visibleEntries) {
                shown.add(entry.id);
            }
        }
        final String rawQuery = gui.getSearchQueryText();
        final String effectiveQuery = effectiveQueryText(true);
        final SearchDiagnosticsKey key = new SearchDiagnosticsKey(
            rawQuery,
            effectiveQuery,
            gui.recipeSearchApplied,
            shown);
        if (key.equals(this.lastSearchDiagnostics)) return;
        this.lastSearchDiagnostics = key;

        try {
            AE2TLog.info(
                "[ae2thing] query '%s' effective='%s' resolved=%s circuitFilter=0x%x tokens=%s hints=%s recipeApplied=%b",
                rawQuery,
                effectiveQuery,
                EnhancedSearch.describe(enhanced),
                enhanced.circuitFilter(),
                enhanced.tokens(),
                enhanced.nameHints(),
                gui.recipeSearchApplied);
            for (String id : enhanced.poolIds()) {
                final List<PositionedStack> pool = RecipeCatalysts.getRecipeCatalysts(id);
                AE2TLog.info("[ae2thing] pool '%s' -> %d catalyst entry(ies): %s", id, pool.size(), describePool(pool));
            }
            for (InterfaceWirelessEntry entry : gui.masterList.allEntries()) {
                final boolean queryOk = enhanced.matches(
                    entry.dispRep,
                    entry.search.recipeMapId(),
                    entry.dispName,
                    entry.search.normalizedSearchSuffix(),
                    entry.search.circuitMask());
                final boolean recipeItemsOk = !gui.recipeSearchApplied
                    || entry.search.matchesItems(recipeSuggestion, true);
                AE2TLog.info(
                    "[ae2thing] entry '%s' id=%d rep=%s map=%s pool=%s raw='%s' suffix=%s adjacent=%s circuitMask=0x%x"
                        + " displayOk=%b queryOk=%b recipeItemsOk=%b shown=%b",
                    entry.dispName,
                    entry.id,
                    describeStack(entry.dispRep),
                    entry.search.recipeMapId(),
                    InterfacePoolResolver.classify(entry.dispRep, entry.search.recipeMapId(), enhanced.poolIds()),
                    entry.rawName,
                    entry.rawSuffix,
                    entry.search.serializedAdjacentSuffix(),
                    entry.search.circuitMask(),
                    gui.passesEntryDisplayFilters(entry),
                    queryOk,
                    recipeItemsOk,
                    shown.contains(entry.id));
            }
        } catch (Throwable t) {
            AE2TLog.log(Level.WARN, t, "[ae2thing] search diagnostics failed");
        }
    }

    private static String describePool(List<PositionedStack> pool) {
        final StringBuilder result = new StringBuilder();
        final int limit = Math.min(pool.size(), 16);
        for (int i = 0; i < limit; i++) {
            if (i > 0) result.append(", ");
            result.append(describeStack(pool.get(i).item));
        }
        if (pool.size() > limit) result.append(", ...");
        return result.toString();
    }

    private static String describeStack(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return "null";
        return Item.itemRegistry.getNameForObject(stack.getItem()) + ":" + stack.getItemDamage();
    }

    private record SearchDiagnosticsKey(String rawQuery, String effectiveQuery, boolean recipeApplied, LongSet shown) {}
}
