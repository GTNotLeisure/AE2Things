package com.asdflj.ae2thing.util.enhancedsearch;

import java.util.List;

import net.minecraft.item.ItemStack;

import com.asdflj.ae2thing.client.localization.SearchTooltips;

import codechicken.nei.recipe.IRecipeHandler;
import codechicken.nei.recipe.RecipeCatalysts;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.unimi.dsi.fastutil.objects.ObjectLists;

@SideOnly(Side.CLIENT)
public final class EnhancedSearch {

    private static Query cached;
    private static String cachedText;
    private static boolean cachedEnabled;

    private EnhancedSearch() {}

    public static void invalidate() {
        cached = null;
        cachedText = null;
    }

    public static Query parse(String text, boolean enabled) {
        final String query = text == null ? "" : text;
        if (cached != null && cachedEnabled == enabled && query.equals(cachedText)) return cached;
        final Query parsed = SearchQueryParser.parse(query, enabled);
        cachedEnabled = enabled;
        cachedText = query;
        cached = parsed;
        return cached;
    }

    public static String poolQuery(IRecipeHandler recipe) {
        final String identifier;
        try {
            identifier = RecipeCatalysts.getRecipeID(recipe);
        } catch (Throwable ignored) {
            return null;
        }
        if (identifier == null || identifier.trim()
            .isEmpty()) return null;
        return validatedQuery("@" + identifier.trim());
    }

    public static String validatedQuery(String query) {
        if (query == null || query.trim()
            .isEmpty()) return null;
        try {
            return parse(query, true).isActive() ? query : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean matchesNameHint(String hint, String name, String suffix) {
        if (hint == null) return false;
        final String lowerHint = hint.trim()
            .toLowerCase();
        return SearchTokens.matchesLoose(lowerHint, lower(name)) || SearchTokens.matchesLoose(lowerHint, lower(suffix));
    }

    public static String recipeTabName(IRecipeHandler recipe) {
        if (recipe == null) return null;
        try {
            return recipe.getRecipeTabName();
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static String summary(int visible) {
        return visible == 0 ? SearchTooltips.empty.getLocal() : SearchTooltips.hits.getLocal(visible);
    }

    public static String summary(int visible, int modeMismatched) {
        final String summary = summary(visible);
        if (modeMismatched <= 0) return summary;
        return summary + '\n' + SearchTooltips.mode_mismatch.getLocal(modeMismatched);
    }

    public static boolean looksLikeQuery(String text) {
        if (text == null) return false;
        final String trimmed = text.trim();
        return trimmed.length() > 1 && trimmed.charAt(0) == '@' && !trimmed.startsWith("@@");
    }

    public static String describe(Query query) {
        if (query == null || !query.isActive()
            || query.poolIds()
                .isEmpty())
            return null;
        return "@" + String.join(" | ", query.poolIds());
    }

    public static String tooltipExtra(Query query, String rawText, boolean enabled, boolean debug) {
        final StringBuilder tooltip = new StringBuilder();
        final String text = rawText == null ? "" : rawText.trim();
        if (!text.isEmpty()) {
            tooltip.append('\n')
                .append(SearchTooltips.current.getLocal(text));
        }
        if (!enabled && looksLikeQuery(text)) {
            tooltip.append('\n')
                .append(SearchTooltips.disabled.getLocal());
        }
        final String pool = debug ? describe(query) : null;
        if (pool != null) {
            tooltip.append('\n')
                .append(SearchTooltips.pool.getLocal(pool));
        }
        return tooltip.toString();
    }

    private static String lower(String value) {
        return value == null ? "" : value.toLowerCase();
    }

    public enum Match {
        MATCH,
        MODE_MISMATCH,
        NO_MATCH
    }

    public record Query(boolean active, boolean invalid, String invalidReason, List<String> poolIds,
        List<String> nameHints, List<String> tokens, int circuitFilter) {

        public Query {
            poolIds = poolIds == null ? ObjectLists.emptyList() : poolIds;
            nameHints = nameHints == null ? ObjectLists.emptyList() : nameHints;
            tokens = tokens == null ? ObjectLists.emptyList() : tokens;
        }

        public static Query inactive() {
            return new Query(false, false, null, null, null, null, CircuitMask.ZERO);
        }

        public static Query invalid(String reason) {
            return new Query(false, true, reason, null, null, null, CircuitMask.ZERO);
        }

        public boolean isActive() {
            return this.active;
        }

        public boolean isInvalid() {
            return this.invalid;
        }

        public boolean matches(ItemStack rep, String activeMapId, String name, String suffix, int machineCircuitMask) {
            if (!active) return true;
            if (!CircuitMask.matches(machineCircuitMask, circuitFilter)) return false;
            return matchTextAndPool(rep, activeMapId, lower(name), lower(suffix), false) == Match.MATCH;
        }

        public Match evaluate(ItemStack target, String activeMapId, String normalizedName, String normalizedSuffix,
            int machineCircuitMask, boolean reportModeMismatch) {
            if (!active) return Match.MATCH;
            if (!CircuitMask.matches(machineCircuitMask, circuitFilter)) return Match.NO_MATCH;
            return matchTextAndPool(target, activeMapId, normalizedName, normalizedSuffix, reportModeMismatch);
        }

        private Match matchTextAndPool(ItemStack target, String activeMapId, String normalizedName,
            String normalizedSuffix, boolean reportModeMismatch) {
            if (!tokens.isEmpty() && !SearchTokens.matchesNameAndSuffix(tokens, normalizedName, normalizedSuffix)) {
                return Match.NO_MATCH;
            }
            final var pool = InterfacePoolResolver.classify(target, activeMapId, poolIds);
            if (matchesPool(pool, normalizedName, normalizedSuffix)) return Match.MATCH;
            if (reportModeMismatch && pool == InterfacePoolResolver.PoolState.MODE_REJECTED
                && matchesPool(
                    InterfacePoolResolver.classifyByMachine(target, poolIds),
                    normalizedName,
                    normalizedSuffix)) {
                return Match.MODE_MISMATCH;
            }
            return Match.NO_MATCH;
        }

        private boolean matchesPool(InterfacePoolResolver.PoolState pool, String name, String suffix) {
            return switch (pool) {
                case MATCH -> true;
                case NO_MATCH, MODE_REJECTED -> false;
                case UNKNOWN -> matchesAnyNameHint(nameHints, name, suffix);
            };
        }

        private static boolean matchesAnyNameHint(List<String> hints, String lowerName, String lowerSuffix) {
            for (String hint : hints) {
                if (SearchTokens.matchesLoose(hint, lowerName) || SearchTokens.matchesLoose(hint, lowerSuffix)) {
                    return true;
                }
            }
            return false;
        }
    }
}
