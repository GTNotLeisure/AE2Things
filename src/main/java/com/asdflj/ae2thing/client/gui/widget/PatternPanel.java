package com.asdflj.ae2thing.client.gui.widget;

import static com.asdflj.ae2thing.api.Constants.MODE_CRAFTING;
import static com.asdflj.ae2thing.api.Constants.MODE_PROCESSING;
import static net.minecraft.client.gui.GuiScreen.isCtrlKeyDown;
import static net.minecraft.client.gui.GuiScreen.isShiftKeyDown;

import java.util.List;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.common.MinecraftForge;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import com.asdflj.ae2thing.AE2Thing;
import com.asdflj.ae2thing.client.event.EncodeEvent;
import com.asdflj.ae2thing.client.gui.GuiWirelessDualInterfaceTerminal;
import com.asdflj.ae2thing.client.gui.IWidgetGui;
import com.asdflj.ae2thing.client.gui.container.ContainerWirelessDualInterfaceTerminal;
import com.asdflj.ae2thing.client.gui.container.slot.SlotPatternFake;
import com.asdflj.ae2thing.client.localization.ButtonTooltips;
import com.asdflj.ae2thing.client.render.PatternSlotOverlay;
import com.asdflj.ae2thing.nei.ButtonConstants;
import com.asdflj.ae2thing.nei.NEI_TH_Config;
import com.asdflj.ae2thing.nei.object.RecipeOutputSelection;
import com.asdflj.ae2thing.network.CPacketTerminalBtns;
import com.asdflj.ae2thing.util.Ae2ReflectClient;
import com.asdflj.ae2thing.util.ModAndClassUtil;
import com.glodblock.github.client.gui.GuiFCImgButton;

import appeng.api.config.ActionItems;
import appeng.api.config.ItemSubstitution;
import appeng.api.config.PatternBeSubstitution;
import appeng.api.config.PatternSlotConfig;
import appeng.api.config.Settings;
import appeng.api.storage.data.IAEStack;
import appeng.client.gui.AEBaseGui;
import appeng.client.gui.widgets.GuiImgButton;
import appeng.client.gui.widgets.GuiScrollbar;
import appeng.client.gui.widgets.GuiTabButton;
import appeng.container.slot.AppEngSlot;
import appeng.container.slot.SlotFake;
import appeng.container.slot.SlotFakeCraftingMatrix;
import appeng.container.slot.SlotPatternTerm;
import appeng.container.slot.SlotRestrictedInput;
import appeng.core.localization.GuiText;
import appeng.core.sync.network.NetworkHandler;
import appeng.core.sync.packets.PacketInventoryAction;
import appeng.helpers.InventoryAction;
import codechicken.nei.NEIClientUtils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public class PatternPanel implements IAEBasePanel, OutputSelectionButton.Host {

    private final AEBaseGui parent;
    private final IWidgetGui gui;
    private final ContainerWirelessDualInterfaceTerminal container;
    protected GuiImgButton encodeBtn;
    protected GuiImgButton substitutionsEnabledBtn;
    protected GuiImgButton substitutionsDisabledBtn;
    protected GuiFCImgButton fluidPrioritizedEnabledBtn;
    protected GuiFCImgButton fluidPrioritizedDisabledBtn;
    protected GuiImgButton invertBtn;
    protected GuiImgButton clearBtn;
    protected GuiImgButton doubleBtn;
    protected GuiImgButton beSubstitutionsEnabledBtn;
    protected GuiImgButton beSubstitutionsDisabledBtn;
    protected GuiFCImgButton combineEnableBtn;
    protected GuiFCImgButton combineDisableBtn;
    protected OutputSelectionButton outputChoiceBtn;
    protected GuiTabButton tabProcessButton;
    protected GuiTabButton tabCraftButton;
    protected final GuiScrollbar processingScrollBar = new GuiScrollbar();
    protected final Set<Slot> drag_click;
    private static final int PANEL_X = 209;
    private static final int PANEL_Y = 0;
    private static final int PANEL_WIDTH = 133;
    private static final int PANEL_HEIGHT = 202;
    private static final int GRID_WIDTH = 4;
    private static final int GRID_HEIGHT = 4;
    private static final int INPUT_X = 224;
    private static final int INPUT_Y = -59;
    private static final int OUTPUT_X = 224 + 97;
    private int slotRebaseY;
    private DualPatternSlot[] virtualInputSlots;
    private DualPatternSlot[] virtualOutputSlots;
    private static final int MODE_TAB_X = 39;
    private static final int MODE_TAB_Y = 93;
    private static final int MODE_TAB_SIZE = 22;
    private static final int OUTPUT_BUTTON_X = 91;
    private static final int OUTPUT_BUTTON_Y = 33;
    private static final int PICKER_COLUMNS = 9;
    private static final int PICKER_MAX_ROWS = 5;
    private static final int PICKER_CELL = 18;
    private static final int PICKER_PADDING = 5;
    private static final int PICKER_HEADER = 22;
    private final List<PanelSection> sections = new ObjectArrayList<>();
    private final List<SlotLayout> slotLayouts = new ObjectArrayList<>();
    private int absX;
    private int absY;
    private int lastPageCount = -1;
    private boolean initialized;
    private boolean outputPickerOpen;
    private int outputPickerPage;
    private int outputPickerX;
    private int outputPickerY;
    private int outputPickerWidth;
    private int outputPickerHeight;
    private int outputPickerColumns;
    private int outputPickerRows;
    private int outputPickerCapacity;
    private int outputPickerPageCount;

    public PatternPanel(IWidgetGui gui, ContainerWirelessDualInterfaceTerminal container) {
        this.gui = gui;
        this.container = container;
        this.parent = gui.getGui();
        this.drag_click = Ae2ReflectClient.getDragClick(this.parent);
        this.sections.add(new PanelSection(0, 0, 133, 93, 0, 0));
        this.sections.add(new PanelSection(0, 93, 40, 77, 133, 0));
        this.sections.add(new PanelSection(0, 170, 32, 32, 173, 0));
        processingScrollBar.setHeight(70)
            .setWidth(7)
            .setLeft(6)
            .setRange(0, 1, 1);
        processingScrollBar.setTexture(AE2Thing.MODID, getBackground(), 242, 0);
    }

    @Override
    public String getBackground() {
        if (this.container.isCraftingMode()) {
            return "gui/widget/pattern3.png";
        } else {
            return "gui/widget/pattern.png";
        }
    }

    public List<IDraggable.Rectangle> getVisualRegions() {
        List<IDraggable.Rectangle> regions = new ObjectArrayList<>(this.sections.size() + 1);
        for (PanelSection section : this.sections) {
            regions.add(new IDraggable.Rectangle(section.x, section.y, section.width, section.height));
        }
        regions.add(new IDraggable.Rectangle(MODE_TAB_X, MODE_TAB_Y, MODE_TAB_SIZE, MODE_TAB_SIZE));
        return regions;
    }

    @Override
    public void drawFG(int offsetX, int offsetY, int mouseX, int mouseY) {
        updateButton(this.substitutionsEnabledBtn, this.container.substitute);
        updateButton(this.substitutionsDisabledBtn, !this.container.substitute);
        updateButton(this.combineEnableBtn, this.container.combine);
        updateButton(this.combineDisableBtn, !this.container.combine);
        updateButton(this.beSubstitutionsEnabledBtn, this.container.beSubstitute);
        updateButton(this.beSubstitutionsDisabledBtn, !this.container.beSubstitute);
        updateButton(this.fluidPrioritizedEnabledBtn, this.container.prioritize);
        updateButton(this.fluidPrioritizedDisabledBtn, !this.container.prioritize);
        updateButton(this.tabCraftButton, this.container.isCraftingMode());
        updateButton(this.tabProcessButton, !this.container.isCraftingMode());
        this.processingScrollBar.setVisible(!this.container.isCraftingMode());
        this.processingScrollBar.draw(this.parent);
    }

    @Override
    public void drawBG(int offsetX, int offsetY, int mouseX, int mouseY) {
        this.bindTextureBack(getBackground());
        int patternTextureY = this.container.isCraftingMode() || this.container.inverted ? 0 : 93;
        for (PanelSection section : this.sections) {
            this.parent.drawTexturedModalRect(
                this.absX + section.x,
                this.absY + section.y,
                section.textureX,
                section.textureY + (section.y == 0 ? patternTextureY : 0),
                section.width,
                section.height);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float btn) {
        this.updateOutputChoiceButton();
        this.updateFixedButtonPositions();
        final int pages = this.pageCount();
        if (pages != this.lastPageCount) {
            this.lastPageCount = pages;
            this.processingScrollBar.setRange(0, pages - 1, 1);
        }
        if (this.container.isCraftingMode()) {
            substitutionsEnabledBtn.xPosition = this.absX + 82;
            substitutionsEnabledBtn.yPosition = this.absY + 14;

            substitutionsDisabledBtn.xPosition = this.absX + 82;
            substitutionsDisabledBtn.yPosition = this.absY + 14;

            if (beSubstitutionsEnabledBtn != null) {
                beSubstitutionsEnabledBtn.xPosition = this.absX + 82;
                beSubstitutionsEnabledBtn.yPosition = this.absY + 24;
                beSubstitutionsDisabledBtn.xPosition = this.absX + 82;
                beSubstitutionsDisabledBtn.yPosition = this.absY + 24;
            }

            fluidPrioritizedEnabledBtn.xPosition = -9000;
            fluidPrioritizedEnabledBtn.yPosition = -9000;

            fluidPrioritizedDisabledBtn.xPosition = -9000;
            fluidPrioritizedDisabledBtn.yPosition = -9000;

            if (doubleBtn != null) {
                doubleBtn.xPosition = -9000;
                doubleBtn.yPosition = -9000;
            }

            clearBtn.xPosition = this.absX + 72;
            clearBtn.yPosition = this.absY + 14;

            invertBtn.xPosition = -9000;
            invertBtn.yPosition = -9000;

            combineEnableBtn.xPosition = -9000;
            combineEnableBtn.yPosition = -9000;

            combineDisableBtn.xPosition = -9000;
            combineDisableBtn.yPosition = -9000;

        } else {
            final int offset = container.inverted ? 18 * -3 : 0;
            substitutionsEnabledBtn.xPosition = this.absX + 97 + offset;
            substitutionsEnabledBtn.yPosition = this.absY + 10;

            substitutionsDisabledBtn.xPosition = this.absX + 97 + offset;
            substitutionsDisabledBtn.yPosition = this.absY + 10;

            if (beSubstitutionsEnabledBtn != null) {
                beSubstitutionsEnabledBtn.xPosition = this.absX + 97 + offset;
                beSubstitutionsEnabledBtn.yPosition = this.absY + 69;
                beSubstitutionsDisabledBtn.xPosition = this.absX + 97 + offset;
                beSubstitutionsDisabledBtn.yPosition = this.absY + 69;
            }

            fluidPrioritizedEnabledBtn.xPosition = this.absX + 97 + offset;
            fluidPrioritizedEnabledBtn.yPosition = this.absY + 59;

            fluidPrioritizedDisabledBtn.xPosition = this.absX + 97 + offset;
            fluidPrioritizedDisabledBtn.yPosition = this.absY + 59;

            if (doubleBtn != null) {
                doubleBtn.xPosition = this.absX + 97 + offset;
                doubleBtn.yPosition = this.absY + 20;
            }

            clearBtn.xPosition = this.absX + 87 + offset;
            clearBtn.yPosition = this.absY + 10;

            invertBtn.xPosition = this.absX + 87 + offset;
            invertBtn.yPosition = this.absY + 20;

            combineEnableBtn.xPosition = this.absX + 87 + offset;
            combineEnableBtn.yPosition = this.absY + 59;

            combineDisableBtn.xPosition = this.absX + 87 + offset;
            combineDisableBtn.yPosition = this.absY + 59;
            processingScrollBar.setCurrentScroll(container.activePage);
        }
    }

    @Override
    public void initGui() {
        if (!this.initialized) {
            this.absX = this.parent.getGuiLeft() + PANEL_X;
            this.absY = this.parent.getGuiTop() + PANEL_Y;
            this.initialized = true;
        }
        this.captureSlotLayout();
        this.gui.getButtonList()
            .add(this.encodeBtn = new EncodeButton(this.absX + 11, this.absY + 118));
        this.gui.getButtonList()
            .add(this.outputChoiceBtn = new OutputSelectionButton(this));
        this.gui.getButtonList()
            .add(
                this.tabProcessButton = new GuiTabButton(
                    this.absX + MODE_TAB_X,
                    this.absY + MODE_TAB_Y,
                    new ItemStack(Blocks.furnace),
                    GuiText.ProcessingPattern.getLocal(),
                    this.gui.getRenderItem()));
        this.gui.getButtonList()
            .add(
                this.tabCraftButton = new GuiTabButton(
                    this.absX + MODE_TAB_X,
                    this.absY + MODE_TAB_Y,
                    new ItemStack(Blocks.crafting_table),
                    GuiText.CraftingPattern.getLocal(),
                    this.gui.getRenderItem()));
        this.substitutionsEnabledBtn = new GuiImgButton(
            this.absX + 97,
            this.absY + 10,
            Settings.ACTIONS,
            ItemSubstitution.ENABLED);
        this.substitutionsEnabledBtn.setHalfSize(true);
        this.gui.getButtonList()
            .add(this.substitutionsEnabledBtn);

        this.substitutionsDisabledBtn = new GuiImgButton(
            this.absX + 97,
            this.absY + 10,
            Settings.ACTIONS,
            ItemSubstitution.DISABLED);
        this.substitutionsDisabledBtn.setHalfSize(true);
        this.gui.getButtonList()
            .add(this.substitutionsDisabledBtn);

        this.fluidPrioritizedEnabledBtn = new GuiFCImgButton(this.absX + 97, this.absY + 59, "FORCE_PRIO", "DO_PRIO");
        this.fluidPrioritizedEnabledBtn.setHalfSize(true);
        this.gui.getButtonList()
            .add(this.fluidPrioritizedEnabledBtn);

        this.fluidPrioritizedDisabledBtn = new GuiFCImgButton(this.absX + 97, this.absY + 59, "NOT_PRIO", "DONT_PRIO");
        this.fluidPrioritizedDisabledBtn.setHalfSize(true);
        this.gui.getButtonList()
            .add(this.fluidPrioritizedDisabledBtn);

        this.invertBtn = new GuiImgButton(
            this.absX + 87,
            this.absY + 20,
            Settings.ACTIONS,
            container.inverted ? PatternSlotConfig.C_4_16 : PatternSlotConfig.C_16_4);
        this.invertBtn.setHalfSize(true);
        this.gui.getButtonList()
            .add(this.invertBtn);

        this.clearBtn = new GuiImgButton(this.absX + 87, this.absY + 10, Settings.ACTIONS, ActionItems.CLOSE);
        this.clearBtn.setHalfSize(true);
        this.gui.getButtonList()
            .add(this.clearBtn);

        if (ModAndClassUtil.isDoubleButton) {
            this.doubleBtn = new GuiImgButton(this.absX + 97, this.absY + 20, Settings.ACTIONS, ActionItems.DOUBLE);
            this.doubleBtn.setHalfSize(true);
            this.gui.getButtonList()
                .add(this.doubleBtn);
        }

        this.combineEnableBtn = new GuiFCImgButton(this.absX + 87, this.absY + 59, "FORCE_COMBINE", "DO_COMBINE");
        this.combineEnableBtn.setHalfSize(true);
        this.gui.getButtonList()
            .add(this.combineEnableBtn);

        this.combineDisableBtn = new GuiFCImgButton(this.absX + 87, this.absY + 59, "NOT_COMBINE", "DONT_COMBINE");
        this.combineDisableBtn.setHalfSize(true);
        this.gui.getButtonList()
            .add(this.combineDisableBtn);
        if (ModAndClassUtil.isBeSubstitutionsButton) {
            this.beSubstitutionsEnabledBtn = new GuiImgButton(
                this.absX + 97,
                this.absY + 69,
                Settings.ACTIONS,
                PatternBeSubstitution.ENABLED);
            this.beSubstitutionsEnabledBtn.setHalfSize(true);
            this.gui.getButtonList()
                .add(this.beSubstitutionsEnabledBtn);

            this.beSubstitutionsDisabledBtn = new GuiImgButton(
                this.absX + 97,
                this.absY + 69,
                Settings.ACTIONS,
                PatternBeSubstitution.DISABLED);
            this.beSubstitutionsDisabledBtn.setHalfSize(true);
            this.gui.getButtonList()
                .add(this.beSubstitutionsDisabledBtn);
        }
        this.updateScrollBarPosition();
        this.updateFixedButtonPositions();
        this.updateOutputChoiceButton();
    }

    private void updateFixedButtonPositions() {
        if (this.encodeBtn != null) {
            this.encodeBtn.xPosition = this.absX + 11;
            this.encodeBtn.yPosition = this.absY + 118;
        }
        if (this.tabProcessButton != null) {
            this.tabProcessButton.xPosition = this.absX + MODE_TAB_X;
            this.tabProcessButton.yPosition = this.absY + MODE_TAB_Y;
        }
        if (this.tabCraftButton != null) {
            this.tabCraftButton.xPosition = this.absX + MODE_TAB_X;
            this.tabCraftButton.yPosition = this.absY + MODE_TAB_Y;
        }
        this.updateOutputChoiceButton();
    }

    protected void updateButton(GuiButton button, boolean vis) {
        if (button != null) {
            button.visible = vis;
        }
    }

    public boolean ownsButton(GuiButton button) {
        return button == this.encodeBtn || button == this.substitutionsEnabledBtn
            || button == this.substitutionsDisabledBtn
            || button == this.fluidPrioritizedEnabledBtn
            || button == this.fluidPrioritizedDisabledBtn
            || button == this.invertBtn
            || button == this.clearBtn
            || button == this.doubleBtn
            || button == this.beSubstitutionsEnabledBtn
            || button == this.beSubstitutionsDisabledBtn
            || button == this.combineEnableBtn
            || button == this.combineDisableBtn
            || button == this.outputChoiceBtn
            || button == this.tabProcessButton
            || button == this.tabCraftButton;
    }

    public boolean isMouseOverEncodeButton() {
        return this.encodeBtn.getMouseIn();
    }

    @Override
    public boolean hideItemPanelSlot(int tx, int ty, int tw, int th) {
        if (tw <= 0 || th <= 0) {
            return false;
        }
        for (PanelSection section : this.sections) {
            if (tx < this.absX + section.x + section.width && tx + tw > this.absX + section.x
                && ty < this.absY + section.y + section.height
                && ty + th > this.absY + section.y) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void mouseClicked(int xCoord, int yCoord, int btn) {
        if (this.container.isCraftingMode()) return;
        final int currentScroll = this.processingScrollBar.getCurrentScroll();
        this.processingScrollBar
            .click(this.parent, xCoord - this.parent.getGuiLeft(), yCoord - this.parent.getGuiTop());
        if (currentScroll != this.processingScrollBar.getCurrentScroll()) {
            changeActivePage();
        }
    }

    protected void changeActivePage() {
        AE2Thing.proxy.netHandler.sendToServer(
            new CPacketTerminalBtns("PatternTerminal.ActivePage", this.processingScrollBar.getCurrentScroll()));
    }

    @Override
    public boolean handleMouseClick(Slot slot, int slotIdx, int ctrlDown, int mouseButton) {
        if (!((slot instanceof SlotPatternFake) || (slot instanceof SlotFakeCraftingMatrix)
            || (slot instanceof SlotPatternTerm))) {
            return false;
        }

        InventoryAction action = ctrlDown == 1 ? InventoryAction.SPLIT_OR_PLACE_SINGLE
            : InventoryAction.PICKUP_OR_SET_DOWN;
        if (Keyboard.isKeyDown(Keyboard.KEY_LMENU) || Keyboard.isKeyDown(Keyboard.KEY_RMENU)) {
            if (action == InventoryAction.SPLIT_OR_PLACE_SINGLE) {
                action = InventoryAction.MOVE_REGION;
            } else {
                action = InventoryAction.SPLIT_OR_PLACE_SINGLE;
            }
        }
        if (Ae2ReflectClient.getDragClick(this.parent)
            .size() > 1) {
            return false;
        }
        final PacketInventoryAction p = new PacketInventoryAction(action, slotIdx, -1);
        NetworkHandler.instance.sendToServer(p);
        return true;
    }

    @Override
    public boolean actionPerformed(GuiButton btn) {
        if (this.tabCraftButton == btn || this.tabProcessButton == btn) {
            AE2Thing.proxy.netHandler.sendToServer(
                new CPacketTerminalBtns(
                    "PatternTerminal.CraftMode",
                    this.tabProcessButton == btn ? MODE_CRAFTING : MODE_PROCESSING));
            return true;
        } else if (this.encodeBtn == btn) {
            int value = (isCtrlKeyDown() ? 1 : 0) << 1 | (isShiftKeyDown() ? 1 : 0);
            AE2Thing.proxy.netHandler.sendToServer(new CPacketTerminalBtns("PatternTerminal.Encode", value));
            if (value == 0 && NEIClientUtils.altKey()) {
                MinecraftForge.EVENT_BUS.post(new EncodeEvent(true));
            }
            return true;
        } else if (this.clearBtn == btn) {
            AE2Thing.proxy.netHandler.sendToServer(new CPacketTerminalBtns("PatternTerminal.Clear", 1));
            return true;
        } else if (this.substitutionsEnabledBtn == btn || this.substitutionsDisabledBtn == btn) {
            AE2Thing.proxy.netHandler.sendToServer(
                new CPacketTerminalBtns("PatternTerminal.Substitute", this.substitutionsEnabledBtn == btn ? 0 : 1));
            return true;
        } else if (this.fluidPrioritizedEnabledBtn == btn || this.fluidPrioritizedDisabledBtn == btn) {
            AE2Thing.proxy.netHandler.sendToServer(
                new CPacketTerminalBtns(
                    "PatternTerminal.Prioritize",
                    isShiftKeyDown() ? 2 : (container.prioritize ? 0 : 1)));
            return true;
        } else if (this.invertBtn == btn) {
            AE2Thing.proxy.netHandler
                .sendToServer(new CPacketTerminalBtns("PatternTerminal.Invert", container.inverted ? 0 : 1));
            return true;
        } else if (this.combineDisableBtn == btn || this.combineEnableBtn == btn) {
            AE2Thing.proxy.netHandler.sendToServer(
                new CPacketTerminalBtns("PatternTerminal.Combine", this.combineDisableBtn == btn ? 1 : 0));
            return true;
        } else if (ModAndClassUtil.isDoubleButton && doubleBtn == btn) {
            final boolean backwards = Mouse.isButtonDown(1);
            int val = Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) ? 1 : 0;
            if (backwards) val |= 0b10;
            AE2Thing.proxy.netHandler.sendToServer(new CPacketTerminalBtns("PatternTerminal.Double", val));
            return true;
        } else if (ModAndClassUtil.isBeSubstitutionsButton && beSubstitutionsDisabledBtn == btn) {
            AE2Thing.proxy.netHandler.sendToServer(new CPacketTerminalBtns("PatternTerminal.beSubstitute", 1));
            return true;
        } else if (ModAndClassUtil.isBeSubstitutionsButton && beSubstitutionsEnabledBtn == btn) {
            AE2Thing.proxy.netHandler.sendToServer(new CPacketTerminalBtns("PatternTerminal.beSubstitute", 0));
            return true;
        } else if (this.outputChoiceBtn == btn) {
            this.outputChoiceBtn.cycle();
            return true;
        }
        return false;
    }

    @Override
    public void mouseClickMove(int x, int y, int c, long d) {
        final Slot slot = this.gui.getSlot(x, y);
        final ItemStack itemstack = this.parent.mc.thePlayer.inventory.getItemStack();

        if (slot instanceof SlotFake && itemstack != null) {
            this.drag_click.add(slot);
            if (this.drag_click.size() > 1) {
                for (final Slot dr : this.drag_click) {
                    final PacketInventoryAction p = new PacketInventoryAction(
                        c == 0 ? InventoryAction.PICKUP_OR_SET_DOWN : InventoryAction.PLACE_SINGLE,
                        dr.slotNumber,
                        -1);
                    NetworkHandler.instance.sendToServer(p);
                }
            }
        }
        if (this.container.isCraftingMode()) return;
        final int currentScroll = this.processingScrollBar.getCurrentScroll();
        this.processingScrollBar.click(this.parent, x - this.parent.getGuiLeft(), y - this.parent.getGuiTop());
        if (currentScroll != this.processingScrollBar.getCurrentScroll()) {
            changeActivePage();
        }
    }

    @Override
    public boolean mouseWheelEvent(int mouseX, int mouseY, int wheel) {
        if (this.container.isCraftingMode()) return false;
        if (this.processingScrollBar.contains(mouseX - this.parent.getGuiLeft(), mouseY - this.parent.getGuiTop())) {
            final int currentScroll = this.processingScrollBar.getCurrentScroll();
            this.processingScrollBar.wheel(wheel);
            if (currentScroll != this.processingScrollBar.getCurrentScroll()) {
                changeActivePage();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean keyTyped(char character, int key) {
        return false;
    }

    @Override
    public boolean draggable() {
        return true;
    }

    @Override
    public Rectangle getRectangle() {
        return new Rectangle(this.absX, this.absY, PANEL_WIDTH, PANEL_HEIGHT);
    }

    @Override
    public void setRectangle(int x, int y) {
        this.absX = x;
        this.absY = y;
        this.updateScrollBarPosition();
        this.updateFixedButtonPositions();
        this.updateSlotPositions();
    }

    private void updateScrollBarPosition() {
        this.processingScrollBar.setTop(this.absY - this.parent.getGuiTop() + 9)
            .setLeft(this.absX - this.parent.getGuiLeft() + 6);
    }

    public void updateSlotPositions() {
        int panelX = this.absX - this.parent.getGuiLeft();
        int panelY = this.absY - this.parent.getGuiTop();
        for (SlotLayout layout : this.slotLayouts) {
            AppEngSlot slot = layout.slot;
            slot.yDisplayPosition = panelY + layout.y;
            if (!this.container.isCraftingMode()
                && (slot instanceof SlotFakeCraftingMatrix || slot instanceof SlotPatternTerm)) {
                slot.xDisplayPosition = -9000;
                continue;
            }
            int hiddenOffset = slot instanceof SlotPatternFake fake ? fake.getDisplayPositionOffset() : 0;
            slot.xDisplayPosition = panelX + layout.x + hiddenOffset;
        }
        this.updateVirtualSlotPositions(panelX, panelY);
    }

    public void setVirtualSlots(DualPatternSlot[] inputs, DualPatternSlot[] outputs) {
        this.virtualInputSlots = inputs;
        this.virtualOutputSlots = outputs;
        this.updateVirtualSlotPositions(this.absX - this.parent.getGuiLeft(), this.absY - this.parent.getGuiTop());
    }

    private int pageCount() {
        if (this.container.inputsSync == null) return 2;
        final int size = this.container.inputsSync.get()
            .getSizeInventory();
        return Math.max(2, size / 16);
    }

    private int inputColumns() {
        return this.container.inverted ? 1 : GRID_WIDTH;
    }

    private int outputColumns() {
        return this.container.inverted ? GRID_WIDTH : 1;
    }

    private int inputPageSize() {
        return this.inputColumns() * GRID_HEIGHT;
    }

    private int outputPageSize() {
        return this.outputColumns() * GRID_HEIGHT;
    }

    private void updateVirtualSlotPositions(int panelX, int panelY) {
        if (this.virtualInputSlots == null || this.virtualOutputSlots == null) return;
        final int originX = panelX - PANEL_X;
        final int originY = panelY + this.slotRebaseY - PANEL_Y;
        final boolean crafting = this.container.isCraftingMode();
        final int page = Math.clamp(this.container.activePage, 0, this.pageCount() - 1);

        final int inputColumns = this.inputColumns();
        final int inputPageSize = this.inputPageSize();
        for (int index = 0; index < this.virtualInputSlots.length; index++) {
            final int local = index % inputPageSize;
            final int x = local % inputColumns;
            final int y = local / inputColumns;
            final DualPatternSlot slot = this.virtualInputSlots[index];
            slot.setX(originX + INPUT_X + x * 18);
            slot.setY(originY + INPUT_Y + y * 18);
            slot.setHidden(crafting || index / inputPageSize != page);
        }

        final int outputPageSize = this.outputPageSize();
        for (int index = 0; index < this.virtualOutputSlots.length; index++) {
            final int local = index % outputPageSize;
            final int x = local / GRID_HEIGHT;
            final int y = local % GRID_HEIGHT;
            final DualPatternSlot slot = this.virtualOutputSlots[index];
            slot.setX(originX + OUTPUT_X - x * 18);
            slot.setY(originY + INPUT_Y + y * 18);
            slot.setHidden(crafting || index / outputPageSize != page);
        }
    }

    public void setSlotRebaseY(int rebaseY) {
        this.slotRebaseY = rebaseY;
    }

    private void captureSlotLayout() {
        this.slotLayouts.clear();
        for (Object object : this.container.inventorySlots) {
            if (!(object instanceof AppEngSlot slot) || !this.ownsSlot(slot)) continue;
            int localX = slot.getX() - PANEL_X;
            int localY = slot.yDisplayPosition - PANEL_Y;
            this.slotLayouts.add(new SlotLayout(slot, localX, localY));
        }
    }

    private boolean ownsSlot(Slot slot) {
        return slot instanceof SlotPatternFake || slot instanceof SlotFakeCraftingMatrix
            || slot instanceof SlotPatternTerm
            || slot instanceof SlotRestrictedInput;
    }

    private void updateOutputChoiceButton() {
        if (this.outputChoiceBtn == null) return;
        final int offset = this.container.inverted ? 18 * -3 : 0;
        this.outputChoiceBtn.xPosition = this.absX + OUTPUT_BUTTON_X + offset;
        this.outputChoiceBtn.yPosition = this.absY + OUTPUT_BUTTON_Y;
        final boolean showButton = !this.container.isCraftingMode() && this.container.getRecipeOutputSelection()
            .hasChoices();
        this.outputChoiceBtn.visible = showButton;
        this.outputChoiceBtn.enabled = showButton;
        if (!showButton) this.outputPickerOpen = false;
    }

    @Override
    public void cycleOutputSelection() {
        if (this.container.isCraftingMode() || !this.container.getRecipeOutputSelection()
            .hasChoices()) return;
        AE2Thing.proxy.netHandler
            .sendToServer(new CPacketTerminalBtns("PatternTerminal.CycleOutput", isShiftKeyDown() ? -1 : 1));
    }

    @Override
    public void toggleOutputPicker() {
        if (this.outputPickerOpen) {
            this.outputPickerOpen = false;
            return;
        }
        this.outputPickerOpen = true;
        if (this.layoutOutputPicker()) {
            this.outputPickerPage = this.container.getRecipeOutputSelection()
                .selectedIndex() / this.outputPickerCapacity;
            this.layoutOutputPicker();
        }
    }

    public boolean closeOutputPicker() {
        final boolean wasOpen = this.outputPickerOpen;
        this.outputPickerOpen = false;
        return wasOpen;
    }

    public boolean isOutputPickerOpen() {
        return this.outputPickerOpen;
    }

    public boolean handleOutputPickerClick(int mouseX, int mouseY, int button) {
        this.updateOutputChoiceButton();
        if (button == 1 && this.outputChoiceBtn != null && this.outputChoiceBtn.mouseRightPressed(mouseX, mouseY))
            return true;
        if (!this.outputPickerOpen) return false;
        if (!this.layoutOutputPicker()) {
            this.outputPickerOpen = false;
            return false;
        }
        if (!this.isOutputPickerAt(mouseX, mouseY)) {
            this.outputPickerOpen = false;
            return true;
        }
        if (button == 0) {
            final int index = this.getOutputPickerIndexAt(mouseX, mouseY);
            if (index >= 0) {
                final RecipeOutputSelection selection = this.container.getRecipeOutputSelection();
                if (index != selection.selectedIndex()) {
                    AE2Thing.proxy.netHandler
                        .sendToServer(new CPacketTerminalBtns("PatternTerminal.SelectOutput", index));
                }
                this.outputPickerOpen = false;
            }
        }
        return true;
    }

    public boolean handleOutputPickerWheel(int mouseX, int mouseY, int wheel) {
        if (!this.outputPickerOpen) return false;
        if (!this.layoutOutputPicker()) {
            this.outputPickerOpen = false;
            return false;
        }
        if (!this.isOutputPickerAt(mouseX, mouseY)) return false;
        if (this.outputPickerPageCount > 1) {
            final int step = wheel < 0 ? 1 : -1;
            this.outputPickerPage = Math.floorMod(this.outputPickerPage + step, this.outputPickerPageCount);
        }
        return true;
    }

    public boolean isOutputPickerAt(int mouseX, int mouseY) {
        return this.outputPickerOpen && mouseX >= this.outputPickerX
            && mouseX < this.outputPickerX + this.outputPickerWidth
            && mouseY >= this.outputPickerY
            && mouseY < this.outputPickerY + this.outputPickerHeight;
    }

    private boolean layoutOutputPicker() {
        final RecipeOutputSelection selection = this.container.getRecipeOutputSelection();
        if (!this.outputPickerOpen || !selection.hasChoices()) return false;
        final int count = selection.outputs()
            .size();
        this.outputPickerColumns = Math.min(PICKER_COLUMNS, count);
        this.outputPickerRows = Math
            .clamp((count + this.outputPickerColumns - 1) / this.outputPickerColumns, 1, PICKER_MAX_ROWS);
        this.outputPickerCapacity = this.outputPickerColumns * this.outputPickerRows;
        this.outputPickerPageCount = (count + this.outputPickerCapacity - 1) / this.outputPickerCapacity;
        this.outputPickerPage = Math.clamp(this.outputPickerPage, 0, this.outputPickerPageCount - 1);
        final FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int headerWidth = Math.max(
            font == null ? 0 : font.getStringWidth(ButtonTooltips.output_selector_picker_title.getLocal()),
            font == null ? 0 : font.getStringWidth(ButtonTooltips.output_selector_picker_hint.getLocal()));
        if (font != null && this.outputPickerPageCount > 1) {
            final String page = ButtonTooltips.output_selector_picker_page
                .getLocal(this.outputPickerPageCount, this.outputPickerPageCount);
            headerWidth = Math.max(headerWidth, font.getStringWidth(page) * 2 + 8);
        }
        this.outputPickerWidth = Math
            .max(this.outputPickerColumns * PICKER_CELL + PICKER_PADDING * 2, headerWidth + PICKER_PADDING * 2);
        this.outputPickerHeight = PICKER_HEADER + this.outputPickerRows * PICKER_CELL + PICKER_PADDING;

        int preferredX = this.absX - this.outputPickerWidth - 5;
        if (preferredX < 4) preferredX = this.absX + PANEL_WIDTH + 5;
        final int maxX = Math.max(4, this.parent.width - this.outputPickerWidth - 4);
        this.outputPickerX = Math.max(4, Math.min(preferredX, maxX));
        final int maxY = Math.max(4, this.parent.height - this.outputPickerHeight - 4);
        this.outputPickerY = Math.max(4, Math.min(this.absY + 2, maxY));
        return true;
    }

    private int getOutputPickerIndexAt(int mouseX, int mouseY) {
        final int relX = mouseX - this.outputPickerX - PICKER_PADDING;
        final int relY = mouseY - this.outputPickerY - PICKER_HEADER;
        if (relX < 0 || relY < 0) return -1;
        final int column = relX / PICKER_CELL;
        final int row = relY / PICKER_CELL;
        if (column >= this.outputPickerColumns || row >= this.outputPickerRows) return -1;
        final int index = this.outputPickerPage * this.outputPickerCapacity + row * this.outputPickerColumns + column;
        return index < this.container.getRecipeOutputSelection()
            .outputs()
            .size() ? index : -1;
    }

    public void drawOutputPicker(int mouseX, int mouseY) {
        if (!this.outputPickerOpen) return;
        if (!this.layoutOutputPicker()) {
            this.outputPickerOpen = false;
            return;
        }
        final RecipeOutputSelection selection = this.container.getRecipeOutputSelection();
        final int hovered = this.getOutputPickerIndexAt(mouseX, mouseY);
        final Minecraft mc = Minecraft.getMinecraft();
        final FontRenderer font = mc.fontRenderer;
        final int x = this.outputPickerX;
        final int y = this.outputPickerY;
        final int width = this.outputPickerWidth;
        final int height = this.outputPickerHeight;

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        try {
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

            Gui.drawRect(x - 1, y - 1, x + width + 1, y + height + 1, 0xFF000000);
            Gui.drawRect(x, y, x + width, y + height, 0xFFC6C6C6);
            Gui.drawRect(x, y, x + width, y + 1, 0xFFFFFFFF);
            Gui.drawRect(x, y, x + 1, y + height, 0xFFFFFFFF);
            Gui.drawRect(x + width - 1, y + 1, x + width, y + height, 0xFF555555);
            Gui.drawRect(x + 1, y + height - 1, x + width - 1, y + height, 0xFF555555);
            font.drawString(
                ButtonTooltips.output_selector_picker_title.getLocal(),
                x + PICKER_PADDING,
                y + 3,
                0x404040);
            font.drawString(
                ButtonTooltips.output_selector_picker_hint.getLocal(),
                x + PICKER_PADDING,
                y + 12,
                0x5A5A5A);
            if (this.outputPickerPageCount > 1) {
                final String page = ButtonTooltips.output_selector_picker_page
                    .getLocal(this.outputPickerPage + 1, this.outputPickerPageCount);
                font.drawString(page, x + width - PICKER_PADDING - font.getStringWidth(page), y + 3, 0x404040);
            }

            final int start = this.outputPickerPage * this.outputPickerCapacity;
            final int end = Math.min(
                selection.outputs()
                    .size(),
                start + this.outputPickerCapacity);
            for (int index = start; index < end; index++) {
                final int local = index - start;
                final int cellX = x + PICKER_PADDING + (local % this.outputPickerColumns) * PICKER_CELL;
                final int cellY = y + PICKER_HEADER + (local / this.outputPickerColumns) * PICKER_CELL;
                final boolean selected = index == selection.selectedIndex();
                final boolean cellHovered = index == hovered;
                Gui.drawRect(cellX, cellY, cellX + 18, cellY + 18, cellHovered ? 0xFFFFFFFF : 0xFF373737);
                Gui.drawRect(cellX + 1, cellY + 1, cellX + 17, cellY + 17, cellHovered ? 0xFFB7C6D4 : 0xFF8B8B8B);
                if (selected) {
                    final int color = 0xFF55FF55;
                    Gui.drawRect(cellX + 1, cellY + 1, cellX + 17, cellY + 2, color);
                    Gui.drawRect(cellX + 1, cellY + 16, cellX + 17, cellY + 17, color);
                    Gui.drawRect(cellX + 1, cellY + 2, cellX + 2, cellY + 16, color);
                    Gui.drawRect(cellX + 16, cellY + 2, cellX + 17, cellY + 16, color);
                }
            }

            for (int index = start; index < end; index++) {
                final int local = index - start;
                final int cellX = x + PICKER_PADDING + (local % this.outputPickerColumns) * PICKER_CELL;
                final int cellY = y + PICKER_HEADER + (local / this.outputPickerColumns) * PICKER_CELL;
                final IAEStack<?> option = selection.getOutput(index);
                if (option != null) {
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    option.drawInGui(mc, cellX + 1, cellY + 1);
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    PatternSlotOverlay.drawCraftable(this.parent, cellX + 1, cellY + 1, option);
                }
            }
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

            for (int index = start; index < end; index++) {
                final IAEStack<?> option = selection.getOutput(index);
                if (option == null || option.getStackSize() <= 1) continue;
                final long amount = option.getStackSize();
                final String count = formatPickerCount(amount);
                final int local = index - start;
                final int cellX = x + PICKER_PADDING + (local % this.outputPickerColumns) * PICKER_CELL;
                final int cellY = y + PICKER_HEADER + (local / this.outputPickerColumns) * PICKER_CELL;
                GL11.glPushMatrix();
                GL11.glTranslatef(cellX + 17.0F, cellY + 13.0F, 0.0F);
                GL11.glScalef(0.5F, 0.5F, 1.0F);
                font.drawStringWithShadow(count, -font.getStringWidth(count), 0, 0xFFFFFF);
                GL11.glPopMatrix();
            }

            if (hovered >= 0) {
                final IAEStack<?> option = selection.getOutput(hovered);
                if (option != null) {
                    this.showOutputTooltip(
                        this.buildOutputTooltip(option, hovered == selection.selectedIndex()),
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

    private void showOutputTooltip(List<String> lines, int mouseX, int mouseY) {
        if (this.parent instanceof GuiWirelessDualInterfaceTerminal dualInterfaceTerm) {
            dualInterfaceTerm.showRecipeOutputTooltip(lines, mouseX + 12, mouseY - 12);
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

    @Override
    public String getOutputSelectionTooltip() {
        final String title = ButtonTooltips.output_selector.getLocal();
        final RecipeOutputSelection selection = this.container.getRecipeOutputSelection();
        final IAEStack<?> selected = selection.selectedOutput();
        final String name = selected == null ? "?" : selected.getDisplayName();
        return title + "\n"
            + ButtonTooltips.output_selector_ready.getLocal(
                name,
                selection.selectedIndex() + 1,
                selection.outputs()
                    .size());
    }

    @Override
    public IAEStack<?> getSelectedOutputStack() {
        final RecipeOutputSelection selection = this.container.getRecipeOutputSelection();
        final IAEStack<?> selected = selection.selectedOutput();
        if (selected != null) return selected;
        if (this.container.outputsSync != null) {
            return this.container.outputsSync.get()
                .getAEStackInSlot(0);
        }
        return null;
    }

    @Override
    public void drawOutputStackOverlay(IAEStack<?> stack, int x, int y) {
        PatternSlotOverlay.drawCraftable(this.parent, x, y, stack);
    }

    private static String formatPickerCount(long amount) {
        return amount > 9999 ? "9999+" : Long.toString(amount);
    }

    @Override
    public void onGuiClosed() {
        this.outputPickerOpen = false;
    }

    private record PanelSection(int x, int y, int width, int height, int textureX, int textureY) {

    }

    private record SlotLayout(AppEngSlot slot, int x, int y) {

    }

    private static class EncodeButton extends GuiImgButton {

        EncodeButton(int x, int y) {
            super(x, y, Settings.ACTIONS, ActionItems.ENCODE);
        }

        @Override
        public String getMessage() {
            if (NEI_TH_Config.getConfigValue(ButtonConstants.HIDE_ENCODE_BUTTON_TOOLTIP)) return null;
            String base = super.getMessage();
            FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
            List<String> lines = fontRenderer.listFormattedStringToWidth(
                ButtonTooltips.encode_auto_upload_title.getLocal() + "\n"
                    + ButtonTooltips.encode_auto_upload_desc.getLocal(),
                250);
            String extra = String.join("\n", lines);
            return base == null || base.isEmpty() ? extra : base + "\n" + extra;
        }
    }
}
