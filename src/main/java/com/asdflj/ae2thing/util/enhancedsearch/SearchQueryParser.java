package com.asdflj.ae2thing.util.enhancedsearch;

import java.util.List;
import java.util.regex.Pattern;

import com.asdflj.ae2thing.client.localization.SearchTooltips;
import com.asdflj.ae2thing.util.enhancedsearch.EnhancedSearch.Query;

import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.RecipeCatalysts;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;

@SideOnly(Side.CLIENT)
final class SearchQueryParser {

    private SearchQueryParser() {}

    private static final Pattern QUERY_WHITESPACE = Pattern.compile("\\s+");
    private static final Pattern JOINED_GT_CIRCUIT = Pattern
        .compile("^(@(?:gt|gregtech)\\.recipe\\.[a-z0-9_.-]+?)(c:[^\\s]*)(?=\\s|$)", Pattern.CASE_INSENSITIVE);

    static Query parse(String text, boolean enabled) {
        if (!enabled) return Query.inactive();
        final String stripped = text.strip();
        if (!EnhancedSearch.looksLikeQuery(stripped)) return Query.inactive();

        final String spaced = QUERY_WHITESPACE.matcher(stripped)
            .replaceAll(" ");
        final String query = JOINED_GT_CIRCUIT.matcher(spaced)
            .replaceFirst("$1 $2");

        int headEnd = query.indexOf(' ', 1);
        if (headEnd < 0) headEnd = query.length();
        final String head = query.substring(1, headEnd)
            .trim();
        if (head.isEmpty()) return Query.inactive();

        final List<String> poolIds = RecipeAliasRegistry.resolve(head);
        if (poolIds.isEmpty()) {
            final List<String> suggestions = RecipeAliasRegistry.suggestions(head, 5);
            return Query.invalid(
                suggestions.isEmpty() ? SearchTooltips.category_only.getLocal(head)
                    : SearchTooltips.category_hint.getLocal(head, String.join(", ", suggestions)));
        }

        final List<String> hints = new ObjectArrayList<>();
        addHint(hints, head);
        for (String identifier : poolIds) {
            addHint(hints, identifier);
            addHint(hints, RecipeAliasRegistry.titleOf(identifier));
            addCatalystHints(hints, identifier);
            final String baseId = GTRecipeUtil.baseMapId(identifier);
            if (baseId != null) {
                addHint(hints, baseId);
                addHint(hints, RecipeAliasRegistry.titleOf(baseId));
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

}
