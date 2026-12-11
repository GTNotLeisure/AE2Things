package com.asdflj.ae2thing.api;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;

public interface PrimaryGuiIconRenderer {

    boolean matches(ItemStack stack);

    void draw(Minecraft minecraft, ItemStack stack, int x, int y);
}
