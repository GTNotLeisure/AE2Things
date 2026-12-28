package com.asdflj.ae2thing.util.enhancedsearch;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import codechicken.nei.recipe.GuiCraftingRecipe;
import codechicken.nei.recipe.GuiUsageRecipe;
import codechicken.nei.recipe.IRecipeHandler;
import codechicken.nei.recipe.RecipeCatalysts;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectLists;

@SideOnly(Side.CLIENT)
public final class RecipeAliasRegistry {

    private RecipeAliasRegistry() {}

    private static final int PREFIX_LIMIT = 32;
    private static final String[] ID_PREFIXES = { "gt.recipe.category.", "gt.recipe.", "gregtech.recipe.category.",
        "gregtech.recipe." };

    private static final String[][] VARIANT_WORDS = { { "recycling", "回收", "回收利用" }, { "recycle", "回收" },
        { "recycler", "回收" }, { "recycle_recipe", "回收" } };

    private static final Object2ObjectOpenHashMap<String, List<String>> userAliases = new Object2ObjectOpenHashMap<>();
    private static final Object2ObjectOpenHashMap<String, List<String>> index = new Object2ObjectOpenHashMap<>();
    private static final Object2ObjectOpenHashMap<String, String> indexTitles = new Object2ObjectOpenHashMap<>();

    private static boolean indexReady;

    public static List<String> resolve(String head) {
        if (head == null) return ObjectLists.emptyList();
        final String key = normalize(head);
        if (key.isEmpty()) return ObjectLists.emptyList();
        loadAliases();
        final List<String> user = userAliases.get(key);
        if (user != null && !user.isEmpty()) return copyDistinct(user);
        ensureIndex();
        final List<String> exact = index.get(key);
        if (exact != null && !exact.isEmpty()) return copyDistinct(exact);
        if (InterfacePoolResolver.hasCatalysts(head.trim())) return ObjectLists.singleton(head.trim());
        final List<String> family = familyByPrefix(key);
        if (!family.isEmpty()) return family;
        return contains(key);
    }

    public static String titleOf(String id) {
        if (id == null) return null;
        ensureIndex();
        return indexTitles.get(id);
    }

    public static List<String> suggestions(String head, int limit) {
        final List<String> result = new ObjectArrayList<>();
        final String key = normalize(head);
        if (key.isEmpty()) return result;
        loadAliases();
        ensureIndex();
        for (String candidate : userAliases.keySet()) {
            if (result.size() >= limit) return result;
            addSuggestion(result, candidate, key);
        }
        for (String candidate : index.keySet()) {
            if (result.size() >= limit) return result;
            addSuggestion(result, candidate, key);
        }
        return result;
    }

    public static void loadAliases() {
        RecipeAliasFiles.loadAliases(userAliases);
    }

    public static void loadCache() {
        if (RecipeAliasFiles.loadCache(index, indexTitles)) indexReady = true;
    }

    private static void ensureIndex() {
        if (indexReady) return;
        index.clear();
        indexTitles.clear();
        final int scanned = scanHandlers();
        if (scanned <= 0) return;
        indexReady = true;
        RecipeAliasFiles.saveCache(index, indexTitles);
    }

    private static int scanHandlers() {
        final ObjectLinkedOpenHashSet<IRecipeHandler> handlers = new ObjectLinkedOpenHashSet<>();
        try {
            handlers.addAll(GuiCraftingRecipe.craftinghandlers);
        } catch (Throwable ignored) {}
        try {
            handlers.addAll(GuiCraftingRecipe.serialCraftingHandlers);
        } catch (Throwable ignored) {}
        try {
            handlers.addAll(GuiUsageRecipe.usagehandlers);
        } catch (Throwable ignored) {}
        try {
            handlers.addAll(GuiUsageRecipe.serialUsageHandlers);
        } catch (Throwable ignored) {}

        final ObjectLinkedOpenHashSet<String> identifiers = new ObjectLinkedOpenHashSet<>();
        final Object2ObjectOpenHashMap<String, String> titles = new Object2ObjectOpenHashMap<>();
        for (IRecipeHandler handler : handlers) {
            try {
                final String identifier = RecipeCatalysts.getRecipeID(handler);
                if (identifier == null || identifier.trim()
                    .isEmpty()) continue;
                final String trimmedId = identifier.trim();
                if (!identifiers.add(trimmedId)) continue;
                final String title = handler.getRecipeTabName();
                if (title != null && !title.trim()
                    .isEmpty()) {
                    titles.put(trimmedId, title.trim());
                }
            } catch (Throwable ignored) {}
        }

        for (String identifier : identifiers) {
            indexIdentifier(identifier, titles.get(identifier), titles);
        }
        indexTitles.putAll(titles);
        return identifiers.size();
    }

    private static void indexIdentifier(String id, String title, Map<String, String> titles) {
        addValue(index, normalize(id), id);
        for (String variant : idVariants(id)) {
            addValue(index, variant, id);
        }
        if (title != null) {
            addValue(index, normalize(title), id);
        }
        final String baseId = GTRecipeUtil.baseMapId(id);
        String baseTitle = null;
        if (baseId != null) {
            addValue(index, normalize(baseId), id);
            baseTitle = titles.get(baseId);
            if (baseTitle != null) {
                addValue(index, normalize(baseTitle), id);
                indexDerivedWord(id, baseTitle, title);
            }
        }
        indexSuffixWords(id, baseTitle);
    }

    private static void indexDerivedWord(String id, String baseTitle, String title) {
        if (title == null || !title.startsWith(baseTitle) || title.length() <= baseTitle.length()) return;
        final String word = title.substring(baseTitle.length())
            .trim();
        if (!word.isEmpty()) addValue(index, normalize(word), id);
    }

    private static void indexSuffixWords(String id, String baseTitle) {
        final String suffix = lastSegment(id);
        if (suffix == null) return;
        for (String[] entry : VARIANT_WORDS) {
            if (!entry[0].equalsIgnoreCase(suffix)) continue;
            for (String word : Arrays.asList(entry)
                .subList(1, entry.length)) {
                addValue(index, normalize(word), id);
                if (baseTitle != null) addValue(index, normalize(baseTitle + word), id);
            }
        }
    }

    private static List<String> idVariants(String id) {
        final List<String> result = new ObjectArrayList<>();
        for (String prefix : ID_PREFIXES) {
            if (!id.startsWith(prefix)) continue;
            final String stripped = id.substring(prefix.length());
            addVariant(result, stripped);
            addVariant(result, stripped.replace('_', ' '));
        }
        addVariant(result, id.replace('_', ' '));
        return result;
    }

    private static void addVariant(List<String> result, String value) {
        final String normalized = normalize(value);
        if (!normalized.isEmpty() && !result.contains(normalized)) result.add(normalized);
    }

    private static String lastSegment(String id) {
        final int dot = id.lastIndexOf('.');
        final String tail = dot < 0 ? id : id.substring(dot + 1);
        if (tail.isEmpty()) return null;
        final int underscore = tail.lastIndexOf('_');
        return underscore < 0 ? tail : tail.substring(underscore + 1);
    }

    private static List<String> familyByPrefix(String key) {
        String best = null;
        for (String candidate : index.keySet()) {
            if (candidate.length() >= key.length()) continue;
            if (!key.startsWith(candidate)) continue;
            if (best == null || candidate.length() > best.length()) best = candidate;
        }
        if (best == null) return ObjectLists.emptyList();
        final List<String> values = index.get(best);
        return values == null ? ObjectLists.emptyList() : copyDistinct(values);
    }

    private static List<String> contains(String key) {
        final List<String> result = new ObjectArrayList<>();
        for (Map.Entry<String, List<String>> entry : index.entrySet()) {
            if (!entry.getKey()
                .contains(key)) continue;
            for (String identifier : entry.getValue()) {
                if (!result.contains(identifier)) result.add(identifier);
            }
            if (result.size() >= PREFIX_LIMIT) break;
        }
        return result;
    }

    private static List<String> copyDistinct(List<String> values) {
        final List<String> result = new ObjectArrayList<>(values.size());
        for (String value : values) {
            if (value != null && !value.isEmpty() && !result.contains(value)) result.add(value);
        }
        return result;
    }

    private static void addSuggestion(List<String> result, String candidate, String key) {
        if (candidate.contains(key) && !result.contains(candidate)) result.add(candidate);
    }

    static void addValue(Map<String, List<String>> target, String key, String value) {
        List<String> values = target.computeIfAbsent(key, _ -> new ObjectArrayList<>());
        if (!values.contains(value)) values.add(value);
    }

    static String normalize(String value) {
        return value == null ? ""
            : value.trim()
                .toLowerCase(Locale.ROOT);
    }

}
