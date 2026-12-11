package com.asdflj.ae2thing.integration.enderio;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.asdflj.ae2thing.api.PrimaryGuiIconRenderer;

import crazypants.enderio.EnderIO;
import crazypants.enderio.machine.soul.SoulBinderRenderer;

public final class EIOHelper implements PrimaryGuiIconRenderer {

    public static final EIOHelper INSTANCE = new EIOHelper();

    private static final RenderBlocks BLOCKS = new RenderBlocks();
    private static final SoulBinderRenderer RENDERER = new SoulBinderRenderer();

    private EIOHelper() {}

    @Override
    public boolean matches(ItemStack stack) {
        return stack != null && EnderIO.blockSoulFuser != null
            && Block.getBlockFromItem(stack.getItem()) == EnderIO.blockSoulFuser;
    }

    @Override
    public void draw(Minecraft minecraft, ItemStack stack, int x, int y) {
        if (EnderIO.blockSoulFuser == null) return;

        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LIGHTING_BIT | GL11.GL_CURRENT_BIT);
        try {
            GL11.glTranslatef(x - 2.0F, y + 3.0F, 100.0F);
            GL11.glScalef(10.0F, 10.0F, 10.0F);
            GL11.glTranslatef(1.0F, 0.5F, 1.0F);
            GL11.glScalef(1.0F, 1.0F, -1.0F);
            GL11.glRotatef(210.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);

            // GuiContainer disables depth testing for buttons, but the model has overlapping 3D parts.
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthFunc(GL11.GL_LEQUAL);
            GL11.glDepthMask(true);
            GL11.glEnable(GL11.GL_LIGHTING);
            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

            RenderHelper.enableGUIStandardItemLighting();
            minecraft.renderEngine.bindTexture(TextureMap.locationBlocksTexture);

            RENDERER.renderInventoryBlock(EnderIO.blockSoulFuser, 0, EnderIO.blockSoulFuser.getRenderType(), BLOCKS);
        } finally {
            GL11.glPopAttrib();
            GL11.glPopMatrix();
        }
    }
}
