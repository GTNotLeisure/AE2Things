package com.asdflj.ae2thing.client.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.entity.player.InventoryPlayer;

import com.asdflj.ae2thing.AE2Thing;
import com.asdflj.ae2thing.api.adapter.terminal.ICraftingModeHolder;
import com.asdflj.ae2thing.network.CPacketCraftRequest;

import appeng.api.config.CraftingMode;
import appeng.api.storage.ITerminalHost;
import appeng.core.AEConfig;

public class GuiCraftAmount extends appeng.client.gui.implementations.GuiCraftAmount {

    public GuiCraftAmount(final InventoryPlayer inventoryPlayer, final ITerminalHost te) {
        super(inventoryPlayer, te);
    }

    @Override
    public void initGui() {
        super.initGui();
        this.amountTextField.setMaxStringLength(20);
    }

    @Override
    protected void actionPerformed(final GuiButton btn) {
        if (btn == this.nextBtn && btn.enabled) {
            // Upstream sends AE2's PacketCraftRequest from here. AE2Things keeps its own packet because its handler
            // opens GuiType.CRAFTING_CONFIRM / CRAFTING_CONFIRM_ITEM and wires up the item and the auto start itself.
            AE2Thing.proxy.netHandler.sendToServer(
                new CPacketCraftRequest(
                    this.getAmountLong(),
                    isShiftKeyDown(),
                    isCtrlKeyDown(),
                    (CraftingMode) ((ICraftingModeHolder) this).ae2thing$getCraftingMode()
                        .getCurrentValue(),
                    AEConfig.instance.getUseLiteCraftingMode()));
            return;
        }
        super.actionPerformed(btn);
    }
}
