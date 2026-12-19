package com.asdflj.ae2thing.util.enhancedsearch;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.oredict.OreDictionary;

import com.asdflj.ae2thing.integration.Compat;

import gregtech.crossmod.ae2.ChatComponentNonConsumedItemsSuffix;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectImmutableList;

public record InterfaceNonConsumedItemSuffix(String text, String query, ObjectImmutableList<ItemStack> requiredItems,
    boolean matchNBT) {

    public InterfaceNonConsumedItemSuffix(String text) {
        this(text, text, ObjectImmutableList.of(), false);
    }

    public boolean matchesItems(List<ItemStack> reported, boolean allowUnknown) {
        if (requiredItems.isEmpty()) return true;
        if (reported.isEmpty()) return allowUnknown;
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

    public boolean matchesCustomName(String name) {
        if (this.requiredItems.isEmpty()) return true;
        if (name == null || this.text == null || this.query == null || !this.text.startsWith(this.query)) return false;
        final String label = this.text.substring(this.query.length())
            .trim();
        if (label.isEmpty()) return false;
        return SearchTokens.matchesAll(SearchTokens.split(label.toLowerCase()), name.toLowerCase());
    }

    public static List<ItemStack> readReportedItems(String rawSuffix) {
        if (rawSuffix == null || rawSuffix.isEmpty() || !Compat.gtNonConsumedItemsSuffix.isPresent()) return List.of();
        try {
            List<ItemStack> items = new ObjectArrayList<>();
            collect(IChatComponent.Serializer.func_150699_a(rawSuffix), items);
            return items;
        } catch (RuntimeException | LinkageError ignored) {
            return List.of();
        }
    }

    private static void collect(IChatComponent component, List<ItemStack> items) {
        if (component == null) return;
        if (component instanceof ChatComponentNonConsumedItemsSuffix suffix) {
            for (ItemStack item : suffix.items) {
                if (item != null && item.getItem() != null) items.add(item);
            }
        }
        for (IChatComponent sibling : component.getSiblings()) collect(sibling, items);
    }
}
