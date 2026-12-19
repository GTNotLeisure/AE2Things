package com.asdflj.ae2thing.client.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;

import org.lwjgl.opengl.GL11;

import appeng.api.storage.data.IAEStack;
import appeng.client.gui.widgets.ITooltip;

public final class OutputSelectionButton extends GuiButton implements ITooltip {

    public interface Host {

        IAEStack<?> getSelectedOutputStack();

        String getOutputSelectionTooltip();

        void drawOutputStackOverlay(IAEStack<?> stack, int x, int y);

        void cycleOutputSelection();

        void toggleOutputPicker();
    }

    private final Host host;

    public OutputSelectionButton(Host host) {
        super(0, 0, 0, 16, 16, "");
        this.host = host;
    }

    public void cycle() {
        if (this.enabled) this.host.cycleOutputSelection();
    }

    public boolean mouseRightPressed(int mouseX, int mouseY) {
        if (!this.visible || !this.enabled || !this.isMouseOver(mouseX, mouseY)) return false;
        this.host.toggleOutputPicker();
        return true;
    }

    private boolean isMouseOver(int mouseX, int mouseY) {
        return mouseX >= this.xPosition && mouseY >= this.yPosition
            && mouseX < this.xPosition + this.width
            && mouseY < this.yPosition + this.height;
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY) {
        if (!this.visible) return;
        final boolean hovered = this.enabled && this.isMouseOver(mouseX, mouseY);
        final int x = this.xPosition;
        final int y = this.yPosition;
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        try {
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            Gui.drawRect(x - 1, y - 1, x + 17, y + 17, 0xFF101010);
            Gui.drawRect(x, y, x + 16, y + 16, this.enabled ? (hovered ? 0xFFFFF0A0 : 0xFF5A5A5A) : 0xFF686868);
            Gui.drawRect(x + 1, y + 1, x + 15, y + 15, this.enabled ? (hovered ? 0xFFDADADA : 0xFFB8B8B8) : 0xFF888888);
            final IAEStack<?> stack = this.host.getSelectedOutputStack();
            if (stack != null) {
                GL11.glPushMatrix();
                GL11.glTranslatef(x + 2.0F, y + 2.0F, 0.0F);
                GL11.glScalef(0.75F, 0.75F, 1.0F);
                stack.drawInGui(mc, 0, 0);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                this.host.drawOutputStackOverlay(stack, 0, 0);
                GL11.glPopMatrix();
            }
            if (this.enabled) {
                GL11.glDisable(GL11.GL_LIGHTING);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                final int arrow = 0xFFFFFFFF;
                Gui.drawRect(x + 10, y + 10, x + 15, y + 11, arrow);
                Gui.drawRect(x + 11, y + 11, x + 14, y + 13, arrow);
                Gui.drawRect(x + 12, y + 13, x + 13, y + 15, arrow);
            }
        } finally {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPopAttrib();
        }
    }

    @Override
    public String getMessage() {
        return this.host.getOutputSelectionTooltip();
    }

    @Override
    public int xPos() {
        return this.xPosition;
    }

    @Override
    public int yPos() {
        return this.yPosition;
    }

    @Override
    public int getWidth() {
        return this.width;
    }

    @Override
    public int getHeight() {
        return this.height;
    }

    @Override
    public boolean isVisible() {
        return this.visible;
    }
}
