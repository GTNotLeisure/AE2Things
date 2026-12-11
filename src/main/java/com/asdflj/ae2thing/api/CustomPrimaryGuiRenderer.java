package com.asdflj.ae2thing.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;

public final class CustomPrimaryGuiRenderer {

    private static final List<PrimaryGuiIconRenderer> BUILDER = new ArrayList<>();
    private static volatile List<PrimaryGuiIconRenderer> renderers = Collections.emptyList();
    private static boolean sealed;

    private CustomPrimaryGuiRenderer() {}

    public static synchronized void register(PrimaryGuiIconRenderer renderer) {
        if (renderer == null) return;
        if (sealed) throw new IllegalStateException("Primary GUI renderers are already sealed");

        BUILDER.add(renderer);
    }

    public static synchronized void seal() {
        if (sealed) return;

        renderers = Collections.unmodifiableList(BUILDER);
        sealed = true;
    }

    private static List<PrimaryGuiIconRenderer> renderers() {
        if (!sealed) seal();
        return renderers;
    }

    public static boolean hasRenderer(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return false;

        for (PrimaryGuiIconRenderer renderer : renderers()) {
            if (renderer.matches(stack)) return true;
        }
        return false;
    }

    public static void draw(Minecraft minecraft, ItemStack stack, int x, int y) {
        if (stack == null || stack.getItem() == null) return;

        for (PrimaryGuiIconRenderer renderer : renderers()) {
            if (renderer.matches(stack)) {
                renderer.draw(minecraft, stack, x, y);
                return;
            }
        }
    }
}
