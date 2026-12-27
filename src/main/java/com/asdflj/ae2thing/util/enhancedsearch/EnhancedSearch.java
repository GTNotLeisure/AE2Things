package com.asdflj.ae2thing.util.enhancedsearch;

import java.util.List;
import java.util.regex.Pattern;

import net.minecraft.item.ItemStack;

import com.asdflj.ae2thing.client.localization.SearchTooltips;

import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.IRecipeHandler;
import codechicken.nei.recipe.RecipeCatalysts;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;

@SideOnly(Side.CLIENT)
public final class EnhancedSearch {

    private static final Pattern QUERY_WHITESPACE = Pattern.compile("\\s+");
    private static final Pattern JOINED_GT_CIRCUIT = Pattern
        .compile("^(@(?:gt|gregtech)\\.recipe\\.[a-z0-9_.-]+?)(c:[^\\s]*)(?=\\s|$)", Pattern.CASE_INSENSITIVE);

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
        final Query parsed = parseQuery(query, enabled);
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

    private static Query parseQuery(String text, boolean enabled) {
        if (!enabled) return Query.inactive();
        final String stripped = text.strip();
        if (!looksLikeQuery(stripped)) return Query.inactive();

        // Split the circuit before alias resolution, whose prefix fallback would otherwise swallow it.
        final String spaced = QUERY_WHITESPACE.matcher(stripped)
            .replaceAll(" ");
        final String query = JOINED_GT_CIRCUIT.matcher(spaced)
            .replaceFirst("$1 $2");

        int headEnd = query.indexOf(' ', 1);
        if (headEnd < 0) headEnd = query.length();
        final String head = query.substring(1, headEnd)
            .trim();
        if (head.isEmpty()) return Query.inactive();

        final List<String> poolIds = RecipeSearchAlias.resolve(head);
        if (poolIds.isEmpty()) {
            final List<String> suggestions = RecipeSearchAlias.suggestions(head, 5);
            return Query.invalid(
                suggestions.isEmpty() ? SearchTooltips.category_only.getLocal(head)
                    : SearchTooltips.category_hint.getLocal(head, String.join(", ", suggestions)));
        }

        final List<String> hints = new ObjectArrayList<>();
        addHint(hints, head);
        for (String identifier : poolIds) {
            addHint(hints, identifier);
            addHint(hints, RecipeSearchAlias.titleOf(identifier));
            addCatalystHints(hints, identifier);
            final String baseId = GTRecipeUtil.baseMapId(identifier);
            if (baseId != null) {
                addHint(hints, baseId);
                addHint(hints, RecipeSearchAlias.titleOf(baseId));
                addCatalystHints(hints, baseId);
            }
        }

        final List<String> tokens = SearchTokens.split(
            query.substring(headEnd)
                .toLowerCase());
        int circuitFilter = 0;
        boolean circuitSpecified = false;
        for (int i = tokens.size() - 1; i >= 0; i--) {
            final String token = tokens.get(i);
            if (!token.startsWith(CircuitMask.PREFIX)) continue;

            tokens.remove(i);
            final Integer parsed = CircuitMask.parse(token);
            if (parsed == null) {
                return Query.invalid(SearchTooltips.circuit_invalid.getLocal(token));
            }
            circuitFilter |= parsed;
            circuitSpecified = true;
        }

        if (!circuitSpecified) {
            circuitFilter = CircuitMask.NONE_SPECIFIED;
        }

        return new Query(true, false, null, poolIds, hints, tokens, circuitFilter);
    }

    private static void addHint(List<String> hints, String hint) {
        if (hint == null) return;
        final String lower = hint.trim()
            .toLowerCase();
        if (lower.isEmpty() || hints.contains(lower)) return;
        hints.add(lower);
    }

    private static void addCatalystHints(List<String> hints, String poolId) {
        try {
            for (PositionedStack catalyst : RecipeCatalysts.getRecipeCatalysts(poolId)) {
                if (catalyst == null || catalyst.item == null) continue;
                addHint(hints, catalyst.item.getDisplayName());
            }
        } catch (Throwable ignored) {}
    }

    private static String lower(String value) {
        return value == null ? "" : value.toLowerCase();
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

        @Deprecated
        public boolean matches(ItemStack rep, String activeMapId, String name, String suffix) {
            return matches(rep, activeMapId, name, suffix, CircuitMask.ANY);
        }

        @Deprecated
        public boolean matchesIgnoringMode(ItemStack rep, String name, String suffix) {
            return matchesIgnoringMode(rep, name, suffix, CircuitMask.ANY);
        }

        public boolean matches(ItemStack rep, String activeMapId, String name, String suffix, int machineCircuitMask) {
            if (!this.active) return true;
            if (!CircuitMask.matches(machineCircuitMask, this.circuitFilter)) return false;

            final String lowerName = lower(name);
            final String lowerSuffix = lower(suffix);
            if (!this.tokens.isEmpty() && !SearchTokens.matchesAll(this.tokens, lowerName, lowerSuffix)) {
                return false;
            }
            return switch (InterfacePoolResolver.classify(rep, activeMapId, this.poolIds)) {
                case MATCH -> true;
                case NO_MATCH -> false;
                case UNKNOWN -> matchesAnyNameHint(this.nameHints, lowerName, lowerSuffix);
            };
        }

        public boolean matchesIgnoringMode(ItemStack rep, String name, String suffix, int machineCircuitMask) {
            if (!this.active) return true;
            if (!CircuitMask.matches(machineCircuitMask, this.circuitFilter)) return false;

            final String lowerName = lower(name);
            final String lowerSuffix = lower(suffix);
            if (!this.tokens.isEmpty() && !SearchTokens.matchesAll(this.tokens, lowerName, lowerSuffix)) {
                return false;
            }
            return switch (InterfacePoolResolver.classifyByMachine(rep, this.poolIds)) {
                case MATCH -> true;
                case NO_MATCH -> false;
                case UNKNOWN -> matchesAnyNameHint(this.nameHints, lowerName, lowerSuffix);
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
