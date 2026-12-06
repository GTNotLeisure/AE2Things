package com.asdflj.ae2thing.client.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;

import org.lwjgl.opengl.GL11;

import appeng.api.config.ActionItems;
import appeng.api.config.Settings;
import appeng.client.gui.ScreenColor;
import appeng.client.gui.widgets.GuiImgButton;
import appeng.client.texture.ExtraBlockTextures;

public final class CustomSideBarButton extends GuiImgButton {

    @FunctionalInterface
    public interface MouseBlocker {

        boolean blocksMouseAt(int mouseX, int mouseY);
    }

    private final IIcon iconOn;
    private final IIcon iconOff;
    private final MouseBlocker mouseBlocker;
    private boolean active;
    private String msg;
    private String on;
    private String off;

    public CustomSideBarButton(IIcon iconOn, IIcon iconOff, MouseBlocker mouseBlocker) {
        super(0, 0, Settings.ACTIONS, ActionItems.TOGGLE_SHOW_ONLY_INVALID_PATTERN_OFF);
        this.iconOn = iconOn;
        this.iconOff = iconOff;
        this.mouseBlocker = mouseBlocker;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public void setOn(String on) {
        this.on = on;
    }

    public void setOff(String off) {
        this.off = off;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        return super.mousePressed(mc, mouseX, mouseY) && !this.mouseBlocker.blocksMouseAt(mouseX, mouseY);
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY) {
        if (!this.visible) return;

        this.field_146123_n = mouseX >= this.xPosition && mouseY >= this.yPosition
            && mouseX < this.xPosition + this.width
            && mouseY < this.yPosition + this.height
            && !this.mouseBlocker.blocksMouseAt(mouseX, mouseY);

        if (this.enabled) {
            ScreenColor.setGuiColor();
        } else {
            ScreenColor.setDimmedGuiColor();
        }

        mc.renderEngine.bindTexture(ExtraBlockTextures.GuiTexture("guis/states.png"));
        GL11.glEnable(GL11.GL_BLEND);
        this.drawTexturedModalRect(this.xPosition, this.yPosition, 256 - 16, 256 - 16, 16, 16);

        if (this.iconOn != null && this.active) {
            if (this.enabled) {
                ScreenColor.resetGuiColor();
            }
            mc.renderEngine.bindTexture(TextureMap.locationItemsTexture);
            this.drawTexturedModelRectFromIcon(this.xPosition, this.yPosition, this.iconOn, 16, 16);
        } else if (this.iconOff != null && !this.active) {
            if (this.enabled) {
                ScreenColor.resetGuiColor();
            }
            mc.renderEngine.bindTexture(TextureMap.locationItemsTexture);
            this.drawTexturedModelRectFromIcon(this.xPosition, this.yPosition, this.iconOff, 16, 16);
        }

        this.mouseDragged(mc, mouseX, mouseY);
        ScreenColor.resetGuiColor();
    }

    @Override
    public String getMessage() {
        return this.msg + '\n' + (this.active ? this.on : this.off);
    }
}
