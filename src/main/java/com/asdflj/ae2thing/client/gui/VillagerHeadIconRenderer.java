package com.asdflj.ae2thing.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelVillager;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.asdflj.ae2thing.api.PrimaryGuiIconRenderer;

public final class VillagerHeadIconRenderer implements PrimaryGuiIconRenderer {

    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/villager/villager.png");
    private static final ModelVillager MODEL = new ModelVillager(0.0F);

    @Override
    public boolean matches(ItemStack stack) {
        if (stack == null || stack.getItem() != Items.skull || stack.getItemDamage() != 3) return false;

        final NBTTagCompound tag = stack.getTagCompound();
        return tag != null && tag.getBoolean("ae2thing:villager_head");
    }

    @Override
    public void draw(Minecraft minecraft, ItemStack stack, int x, int y) {
        GL11.glPushMatrix();
        GL11.glTranslatef(x + 8.0F, y + 8.0F, 200.0F);
        GL11.glScalef(16.0F, 16.0F, 16.0F);
        GL11.glRotatef(30.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(0.0F, 0.3125F, 0.0F);

        HeadModelRenderer.draw(minecraft, TEXTURE, MODEL.villagerHead);
    }
}
