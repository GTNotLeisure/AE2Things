package com.asdflj.ae2thing.client.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.asdflj.ae2thing.AE2Thing;
import com.asdflj.ae2thing.client.ClientHelper;
import com.asdflj.ae2thing.client.localization.ButtonTooltips;

import appeng.client.gui.ScreenColor;
import appeng.client.gui.widgets.ITooltip;
import appeng.client.texture.ExtraBlockTextures;

public class FluidSubstitutionButton extends GuiButton implements ITooltip {

    private static final ResourceLocation ENABLED = AE2Thing
        .resource("textures/gui/widget/fluid_substitution_enabled.png");
    private static final ResourceLocation DISABLED = AE2Thing
        .resource("textures/gui/widget/fluid_substitution_disabled.png");

    private boolean state;

    public FluidSubstitutionButton(int x, int y) {
        super(0, x, y, 8, 8, "");
    }

    public void setState(boolean state) {
        this.state = state;
    }

    public boolean getState() {
        return this.state;
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY) {
        if (!this.visible) return;
        this.field_146123_n = mouseX >= this.xPosition && mouseY >= this.yPosition
            && mouseX < this.xPosition + this.width
            && mouseY < this.yPosition + this.height;
        if (this.enabled) {
            ScreenColor.setGuiColor();
        } else {
            ScreenColor.setDimmedGuiColor();
        }
        mc.renderEngine.bindTexture(ExtraBlockTextures.GuiTexture("guis/states.png"));
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glTranslatef(this.xPosition, this.yPosition, 0.0F);
        GL11.glScalef(0.5f, 0.5f, 0.5f);
        this.drawTexturedModalRect(0, 0, 256 - 16, 256 - 16, 16, 16);
        GL11.glScalef(2.0F, 2.0F, 2.0F);
        GL11.glTranslatef(-this.xPosition, -this.yPosition, 0.0F);
        ScreenColor.resetGuiColor();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.renderEngine.bindTexture(this.state ? ENABLED : DISABLED);
        ClientHelper.drawIcon(this.xPosition, this.yPosition, 0, 0, 8, 8, this.zLevel);
        GL11.glDisable(GL11.GL_BLEND);
        this.mouseDragged(mc, mouseX, mouseY);
        ScreenColor.resetGuiColor();
    }

    @Override
    public String getMessage() {
        return ButtonTooltips.fluid_substitution.getLocal() + '\n'
            + (this.state ? ButtonTooltips.fluid_substitution_enabled.getLocal()
                : ButtonTooltips.fluid_substitution_disabled.getLocal());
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
