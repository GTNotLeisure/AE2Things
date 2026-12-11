package com.asdflj.ae2thing.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

public final class HeadModelRenderer {

    private HeadModelRenderer() {}

    static void draw(Minecraft minecraft, ResourceLocation texture, ModelRenderer model) {
        final boolean depthTest = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        final boolean cullFace = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        final boolean rescaleNormal = GL11.glIsEnabled(GL12.GL_RESCALE_NORMAL);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        minecraft.renderEngine.bindTexture(texture);
        RenderHelper.enableGUIStandardItemLighting();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        model.render(0.0625F);
        RenderHelper.disableStandardItemLighting();

        if (!rescaleNormal) GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        if (!cullFace) GL11.glDisable(GL11.GL_CULL_FACE);
        if (depthTest) GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glPopMatrix();
    }
}
