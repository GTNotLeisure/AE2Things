package com.asdflj.ae2thing.client.gui.widget;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.EnumChatFormatting;

import org.lwjgl.opengl.GL11;

import com.asdflj.ae2thing.AE2Thing;
import com.asdflj.ae2thing.client.gui.container.IRecipeOutputSelectionContainer;
import com.asdflj.ae2thing.client.localization.ButtonTooltips;
import com.asdflj.ae2thing.client.render.PatternSlotOverlay;
import com.asdflj.ae2thing.nei.object.RecipeOutputSelection;
import com.asdflj.ae2thing.network.CPacketTerminalBtns;

import appeng.api.storage.data.IAEStack;
import appeng.client.gui.AEBaseGui;
import appeng.client.render.StackSizeRenderer;
import appeng.core.AEConfig;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public final class RecipeOutputOverlay {

    private static final int CELL_SIZE = 18;
    private static final int PADDING = 4;
    private static final int PICKER_GAP = 2;
    private static final int OUTPUTS_PER_PAGE = 34;
    private static final int BACKGROUND_COLOR = 0xAA000000;
    private static final int HOVER_COLOR = 0xFF00FF00;
    private static final int SELECTED_COLOR = 0xFF4E8F46;
    private static final int TEXT_COLOR = 0xFFFFFFFF;

    private final AEBaseGui parent;
    private final IRecipeOutputSelectionContainer container;
    private final int boundLeft;
    private final int boundTop;
    private final int boundRight;
    private final int boundBottom;

    private boolean pickerOpen;
    private boolean available;
    private boolean primaryOutputVisible;
    private int primaryOutputX;
    private int primaryOutputY;
    private int pickerPage;
    private int pickerX;
    private int pickerY;
    private int pickerWidth;
    private int pickerHeight;
    private int pickerColumns;
    private int pickerRows;
    private int pickerEntryCount;
    private int pickerPageCount;

    public RecipeOutputOverlay(AEBaseGui parent, IRecipeOutputSelectionContainer container) {
        this(parent, container, 0, 0, parent.width, parent.height);
    }

    public RecipeOutputOverlay(AEBaseGui parent, IRecipeOutputSelectionContainer container, int left, int top,
        int right, int bottom) {
        this.parent = parent;
        this.container = container;
        this.boundLeft = left;
        this.boundTop = top;
        this.boundRight = right;
        this.boundBottom = bottom;
    }

    public void setPrimaryOutputPosition(int x, int y) {
        this.primaryOutputX = x;
        this.primaryOutputY = y;
    }

    public void setPrimaryOutputVisible(boolean visible) {
        this.primaryOutputVisible = visible;
    }

    public void updateVisibility() {
        final boolean show = this.primaryOutputVisible && !this.container.isCraftingMode()
            && this.container.getRecipeOutputSelection()
                .hasChoices();
        this.available = show;
        if (!show) this.pickerOpen = false;
    }

    public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 1 && this.isOutputSelectionAt(mouseX, mouseY)) {
            this.toggleOutputPicker();
            return true;
        }
        if (!this.pickerOpen) return false;
        if (!this.layoutPicker()) {
            this.pickerOpen = false;
            return false;
        }
        if (!this.isPickerAt(mouseX, mouseY)) {
            this.pickerOpen = false;
            return true;
        }
        if (mouseButton == 0) {
            final int index = this.getPickerIndexAt(mouseX, mouseY);
            if (index < 0) {
                if (this.isPreviousPageAt(mouseX, mouseY)) {
                    this.pickerPage--;
                    return true;
                }
                if (this.isNextPageAt(mouseX, mouseY)) {
                    this.pickerPage++;
                    return true;
                }
            } else {
                final RecipeOutputSelection selection = this.container.getRecipeOutputSelection();
                if (index != selection.selectedIndex()) {
                    AE2Thing.proxy.netHandler
                        .sendToServer(new CPacketTerminalBtns("PatternTerminal.SelectOutput", index));
                }
                this.pickerOpen = false;
            }
        }
        return true;
    }

    public boolean mouseWheel(int mouseX, int mouseY, int wheel) {
        if (!this.pickerOpen) return false;
        if (!this.layoutPicker()) {
            this.pickerOpen = false;
            return false;
        }
        if (!this.isPickerAt(mouseX, mouseY)) return false;
        if (this.pickerPageCount > 1) {
            final int step = wheel < 0 ? 1 : -1;
            this.pickerPage = Math.floorMod(this.pickerPage + step, this.pickerPageCount);
        }
        return true;
    }

    public boolean closePicker() {
        final boolean wasOpen = this.pickerOpen;
        this.pickerOpen = false;
        return wasOpen;
    }

    public boolean isPickerOpen() {
        return this.pickerOpen;
    }

    public boolean isPickerAt(int mouseX, int mouseY) {
        return this.pickerOpen && mouseX >= this.pickerX
            && mouseX < this.pickerX + this.pickerWidth
            && mouseY >= this.pickerY
            && mouseY < this.pickerY + this.pickerHeight;
    }

    private void toggleOutputPicker() {
        if (this.pickerOpen) {
            this.pickerOpen = false;
            return;
        }
        this.pickerOpen = true;
        this.pickerPage = this.container.getRecipeOutputSelection()
            .selectedIndex() / OUTPUTS_PER_PAGE;
        this.layoutPicker();
    }

    private boolean layoutPicker() {
        final RecipeOutputSelection selection = this.container.getRecipeOutputSelection();
        if (!this.pickerOpen || !selection.hasChoices()) return false;
        final int count = selection.outputs()
            .size();
        this.pickerPageCount = Math.max(1, (count + OUTPUTS_PER_PAGE - 1) / OUTPUTS_PER_PAGE);
        this.pickerPage = Math.clamp(this.pickerPage, 0, this.pickerPageCount - 1);
        final int start = this.pickerPage * OUTPUTS_PER_PAGE;
        final int visibleCount = Math.min(OUTPUTS_PER_PAGE, count - start);
        final int entryCount = visibleCount + (this.pickerPage > 0 ? 1 : 0)
            + (this.pickerPage + 1 < this.pickerPageCount ? 1 : 0);
        this.pickerColumns = (int) Math.ceil(Math.sqrt(entryCount));
        this.pickerRows = (entryCount + this.pickerColumns - 1) / this.pickerColumns;
        this.pickerEntryCount = entryCount;
        this.pickerWidth = this.pickerColumns * CELL_SIZE + PADDING * 2;
        this.pickerHeight = this.pickerRows * CELL_SIZE + PADDING * 2;

        final int primaryCenterX = this.primaryOutputX + CELL_SIZE / 2;
        int preferredX = primaryCenterX < (this.boundLeft + this.boundRight) / 2
            ? this.primaryOutputX + CELL_SIZE + PICKER_GAP
            : this.primaryOutputX - this.pickerWidth - PICKER_GAP;
        this.pickerX = Math
            .clamp(preferredX, this.boundLeft, Math.max(this.boundLeft, this.boundRight - this.pickerWidth));
        this.pickerY = Math
            .clamp(this.primaryOutputY, this.boundTop, Math.max(this.boundTop, this.boundBottom - this.pickerHeight));
        return true;
    }

    public boolean isOutputSelectionAt(int mouseX, int mouseY) {
        return this.available && mouseX >= this.primaryOutputX
            && mouseY >= this.primaryOutputY
            && mouseX < this.primaryOutputX + CELL_SIZE
            && mouseY < this.primaryOutputY + CELL_SIZE;
    }

    private int getPickerEntryCount() {
        return this.pickerEntryCount;
    }

    private int getPickerOutputCount() {
        final int count = this.container.getRecipeOutputSelection()
            .outputs()
            .size();
        return Math.min(OUTPUTS_PER_PAGE, count - this.pickerPage * OUTPUTS_PER_PAGE);
    }

    private int getPickerOutputOffset() {
        return this.pickerPage > 0 ? 1 : 0;
    }

    private int getPickerIndexAt(int mouseX, int mouseY) {
        final int entry = this.getPickerEntryAt(mouseX, mouseY);
        if (entry < 0) return -1;
        final int offset = this.getPickerOutputOffset();
        final int local = entry - offset;
        if (local < 0 || local >= this.getPickerOutputCount()) return -1;
        return this.pickerPage * OUTPUTS_PER_PAGE + local;
    }

    private int getPickerEntryAt(int mouseX, int mouseY) {
        final int relX = mouseX - this.pickerX - PADDING;
        final int relY = mouseY - this.pickerY - PADDING;
        if (relX < 0 || relY < 0) return -1;
        final int column = relX / CELL_SIZE;
        final int row = relY / CELL_SIZE;
        if (column >= this.pickerColumns || row >= this.pickerRows) return -1;
        final int entry = row * this.pickerColumns + column;
        return entry < this.getPickerEntryCount() ? entry : -1;
    }

    private boolean isPreviousPageAt(int mouseX, int mouseY) {
        return this.pickerPage > 0 && this.getPickerEntryAt(mouseX, mouseY) == 0;
    }

    private boolean isNextPageAt(int mouseX, int mouseY) {
        if (this.pickerPage + 1 >= this.pickerPageCount) return false;
        final int lastName = this.getPickerEntryCount() - 1;
        return this.getPickerEntryAt(mouseX, mouseY) == lastName;
    }

    public void drawPicker(int mouseX, int mouseY) {
        if (this.available) this.drawPrimaryOutputPlus();
        if (!this.pickerOpen) return;
        if (!this.layoutPicker()) {
            this.pickerOpen = false;
            return;
        }
        final RecipeOutputSelection selection = this.container.getRecipeOutputSelection();
        final Minecraft mc = Minecraft.getMinecraft();
        final FontRenderer font = mc.fontRenderer;
        final int x = this.pickerX;
        final int y = this.pickerY;

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        try {
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

            Gui.drawRect(x, y, x + this.pickerWidth, y + this.pickerHeight, BACKGROUND_COLOR);
            final int hoveredEntry = this.getPickerEntryAt(mouseX, mouseY);
            final int hoveredOutput = this.getPickerIndexAt(mouseX, mouseY);
            final int outputOffset = this.getPickerOutputOffset();
            for (int entry = 0; entry < this.getPickerEntryCount(); entry++) {
                final int cellX = x + PADDING + entry % this.pickerColumns * CELL_SIZE;
                final int cellY = y + PADDING + entry / this.pickerColumns * CELL_SIZE;
                final int local = entry - outputOffset;
                final boolean outputEntry = local >= 0 && local < this.getPickerOutputCount();
                final boolean selected = outputEntry
                    && this.pickerPage * OUTPUTS_PER_PAGE + local == selection.selectedIndex();
                final boolean hovered = entry == hoveredEntry;
                if (selected) Gui.drawRect(cellX, cellY, cellX + CELL_SIZE, cellY + CELL_SIZE, SELECTED_COLOR);
                if (hovered) Gui.drawRect(cellX, cellY, cellX + CELL_SIZE, cellY + CELL_SIZE, HOVER_COLOR);
            }

            for (int entry = 0; entry < this.getPickerEntryCount(); entry++) {
                final int cellX = x + PADDING + entry % this.pickerColumns * CELL_SIZE;
                final int cellY = y + PADDING + entry / this.pickerColumns * CELL_SIZE;
                final int local = entry - outputOffset;
                if (local >= 0 && local < this.getPickerOutputCount()) {
                    final IAEStack<?> option = selection.getOutput(this.pickerPage * OUTPUTS_PER_PAGE + local);
                    if (option != null) {
                        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                        option.drawInGui(mc, cellX + 1, cellY + 1);
                        PatternSlotOverlay.drawCraftable(this.parent, cellX + 1, cellY + 1, option);
                    }
                } else {
                    final String text = this.getPickerEntryCount() > 1 && this.pickerPage > 0 && entry == 0 ? "<" : ">";
                    final int textX = cellX + (CELL_SIZE - font.getStringWidth(text)) / 2;
                    final int textY = cellY + (CELL_SIZE - font.FONT_HEIGHT) / 2;
                    font.drawStringWithShadow(text, textX, textY, TEXT_COLOR);
                }
            }
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            for (int entry = 0; entry < this.getPickerEntryCount(); entry++) {
                final int local = entry - outputOffset;
                if (local < 0 || local >= this.getPickerOutputCount()) continue;
                final IAEStack<?> option = selection.getOutput(this.pickerPage * OUTPUTS_PER_PAGE + local);
                if (option == null || option.getStackSize() <= 1) continue;
                final String count = StackSizeRenderer
                    .getToBeRenderedStackSize(option.getStackSize(), AEConfig.instance.getTerminalFontSize());
                final int cellX = x + PADDING + entry % this.pickerColumns * CELL_SIZE;
                final int cellY = y + PADDING + entry / this.pickerColumns * CELL_SIZE;
                GL11.glPushMatrix();
                GL11.glTranslatef(cellX + 17.0F, cellY + 13.0F, 0.0F);
                GL11.glScalef(0.5F, 0.5F, 1.0F);
                font.drawStringWithShadow(count, -font.getStringWidth(count), 0, TEXT_COLOR);
                GL11.glPopMatrix();
            }
            if (hoveredOutput >= 0) {
                final IAEStack<?> option = selection.getOutput(hoveredOutput);
                if (option != null) {
                    this.drawPickerTooltip(
                        this.buildOutputTooltip(option, hoveredOutput == selection.selectedIndex()),
                        mouseX,
                        mouseY);
                }
            }
        } finally {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private void drawPrimaryOutputPlus() {
        final int x = this.primaryOutputX;
        final int y = this.primaryOutputY;
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        try {
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            Gui.drawRect(x, y + 2, x + 6, y + 4, 0xFFFFFFFF);
            Gui.drawRect(x + 2, y, x + 4, y + 6, 0xFFFFFFFF);
        } finally {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPopAttrib();
        }
    }

    private List<String> buildOutputTooltip(IAEStack<?> option, boolean selected) {
        final List<String> lines = new ObjectArrayList<>();
        lines.add(option.getDisplayName());
        final long amount = option.getStackSize();
        if (amount > 1) {
            lines.add(EnumChatFormatting.GRAY + ButtonTooltips.output_selector_amount.getLocal(amount));
        }
        if (selected) lines.add(ButtonTooltips.output_selector_current.getLocal());
        lines.add(ButtonTooltips.output_selector_choose.getLocal());
        return lines;
    }

    private void drawPickerTooltip(List<String> lines, int mouseX, int mouseY) {
        final FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int width = 0;
        for (String line : lines) {
            width = Math.max(width, font.getStringWidth(line));
        }
        final int height = lines.size() * font.FONT_HEIGHT;
        int x = mouseX + 12;
        int y = mouseY - 12;
        if (x + width + 6 > this.parent.width) x = mouseX - width - 12;
        if (x < 4) x = 4;
        if (y < 4) y = 4;
        if (y + height + 6 > this.parent.height) y = this.parent.height - height - 6;

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        try {
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            Gui.drawRect(x - 3, y - 3, x + width + 3, y + height + 3, 0xF0100010);
            Gui.drawRect(x - 3, y - 3, x + width + 3, y - 2, 0x505000FF);
            Gui.drawRect(x - 3, y + height + 2, x + width + 3, y + height + 3, 0x5028007F);
            for (int index = 0; index < lines.size(); index++) {
                font.drawStringWithShadow(lines.get(index), x, y + index * font.FONT_HEIGHT, 0xFFFFFF);
            }
        } finally {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPopAttrib();
        }
    }

}
