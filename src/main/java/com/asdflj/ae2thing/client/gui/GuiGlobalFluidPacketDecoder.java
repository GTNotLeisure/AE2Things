package com.asdflj.ae2thing.client.gui;

import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

import com.asdflj.ae2thing.AE2Thing;
import com.asdflj.ae2thing.client.gui.container.ContainerGlobalFluidPacketDecoder;
import com.asdflj.ae2thing.client.localization.GuiTexts;
import com.asdflj.ae2thing.common.tile.TileGlobalFluidPacketDecoder;
import com.asdflj.ae2thing.network.CPacketValueConfig;
import com.glodblock.github.FluidCraft;

import appeng.api.config.ActionItems;
import appeng.api.config.Settings;
import appeng.client.gui.AEBaseGui;
import appeng.client.gui.widgets.GuiImgButton;
import appeng.core.localization.GuiText;

public class GuiGlobalFluidPacketDecoder extends AEBaseGui {

    private static final ResourceLocation TEX_BG = FluidCraft.resource("textures/gui/fluid_packet_decoder.png");
    private final ContainerGlobalFluidPacketDecoder cvb;
    private GuiImgButton switchButton;

    public GuiGlobalFluidPacketDecoder(InventoryPlayer ip, TileGlobalFluidPacketDecoder tile) {
        super(new ContainerGlobalFluidPacketDecoder(ip, tile));
        this.cvb = (ContainerGlobalFluidPacketDecoder) this.inventorySlots;
        this.xSize = 176;
        this.ySize = 166;
    }

    @Override
    public void initGui() {
        super.initGui();
        this.switchButton = new GuiImgButton(
            this.guiLeft + (this.xSize - 16) / 2,
            this.guiTop + 35,
            Settings.ACTIONS,
            ActionItems.TOGGLE_SHOW_FULL_INTERFACES_ON) {

            @Override
            public String getMessage() {
                return GuiGlobalFluidPacketDecoder.this.getSwitchTooltip();
            }
        };
        this.buttonList.add(this.switchButton);
    }

    @Override
    public void drawBG(int offsetX, int offsetY, int mouseX, int mouseY) {
        this.mc.getTextureManager()
            .bindTexture(TEX_BG);
        this.drawTexturedModalRect(offsetX, offsetY, 0, 0, this.xSize, this.ySize);
    }

    @Override
    public void drawFG(int offsetX, int offsetY, int mouseX, int mouseY) {
        this.fontRendererObj
            .drawString(this.getGuiDisplayName(GuiTexts.fluid_packet_global_decoder.getLocal()), 8, 6, 4210752);
        this.fontRendererObj.drawString(GuiText.inventory.getLocal(), 8, this.ySize - 94, 4210752);
        if (this.switchButton != null) {
            this.switchButton.set(
                this.cvb.isDecoderEnabled() ? ActionItems.TOGGLE_SHOW_FULL_INTERFACES_ON
                    : ActionItems.TOGGLE_SHOW_FULL_INTERFACES_OFF);
        }
        final String status = this.getStatusText();
        final int color = this.getStatusColor();
        final List<String> lines = this.fontRendererObj.listFormattedStringToWidth(status, 160);
        int y = 55;
        for (String line : lines) {
            this.drawCenteredString(this.fontRendererObj, line, this.xSize / 2, y, color);
            y += 9;
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button == this.switchButton) {
            AE2Thing.proxy.netHandler.sendToServer(new CPacketValueConfig(this.cvb.isDecoderEnabled() ? 0 : 1, 1));
            return;
        }
        super.actionPerformed(button);
    }

    private String getSwitchTooltip() {
        final String state = this.cvb.isDecoderEnabled() ? GuiTexts.on.getLocal() : GuiTexts.off.getLocal();
        return GuiTexts.fluid_packet_global_decoder.getLocal() + "\n" + state;
    }

    private String getStatusText() {
        final TileGlobalFluidPacketDecoder.Status[] values = TileGlobalFluidPacketDecoder.Status.values();
        final int ordinal = this.cvb.getDecoderStatus();
        final TileGlobalFluidPacketDecoder.Status status = ordinal >= 0 && ordinal < values.length ? values[ordinal]
            : TileGlobalFluidPacketDecoder.Status.DISABLED;
        return switch (status) {
            case DISABLED -> GuiTexts.disabled.getLocal();
            case NO_NETWORK -> GuiTexts.no_network.getLocal();
            case NO_POWER -> GuiTexts.no_power.getLocal();
            case NO_PACKET -> GuiTexts.no_packet.getLocal();
            case ACTIVE -> GuiTexts.active.getLocal();
            case STORAGE_FULL -> GuiTexts.storage_full.getLocal();
            case INVALID_PACKET -> GuiTexts.invalid_packet.getLocal();
        };
    }

    private int getStatusColor() {
        final TileGlobalFluidPacketDecoder.Status[] values = TileGlobalFluidPacketDecoder.Status.values();
        final int ordinal = this.cvb.getDecoderStatus();
        final TileGlobalFluidPacketDecoder.Status status = ordinal >= 0 && ordinal < values.length ? values[ordinal]
            : TileGlobalFluidPacketDecoder.Status.DISABLED;
        return switch (status) {
            case DISABLED -> 0x777777;
            case NO_NETWORK -> 0xAA0000;
            case NO_POWER -> 0xFF6600;
            case NO_PACKET -> 0xAA8800;
            case ACTIVE -> 0x008800;
            case STORAGE_FULL -> 0xCC0000;
            case INVALID_PACKET -> 0xAA00AA;
        };
    }
}
