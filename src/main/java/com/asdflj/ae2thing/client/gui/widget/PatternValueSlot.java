package com.asdflj.ae2thing.client.gui.widget;

import static appeng.client.gui.implementations.GuiMEMonitorable.keyBindPickBlockAction;

import javax.annotation.Nullable;

import net.minecraft.item.ItemStack;

import com.asdflj.ae2thing.inventory.InventoryHandler;
import com.asdflj.ae2thing.inventory.gui.GuiType;
import com.asdflj.ae2thing.proxy.ClientProxy;

import appeng.api.storage.data.IAEStack;
import appeng.client.gui.slots.VirtualMEPatternSlot;
import appeng.container.sync.handlers.AEStackInventorySyncHandler;
import appeng.core.sync.network.NetworkHandler;
import appeng.core.sync.packets.PacketPatternValueSet;

public class PatternValueSlot extends VirtualMEPatternSlot {

    private final boolean quantityless;

    public PatternValueSlot(int x, int y, AEStackInventorySyncHandler syncHandler, int slotIndex,
        TypeAcceptPredicate acceptType) {
        this(x, y, syncHandler, slotIndex, acceptType, false);
    }

    public PatternValueSlot(int x, int y, AEStackInventorySyncHandler syncHandler, int slotIndex,
        TypeAcceptPredicate acceptType, boolean quantityless) {
        super(x, y, syncHandler, slotIndex, acceptType);
        this.quantityless = quantityless;
    }

    @Override
    public void handleMouseClicked(@Nullable ItemStack itemStack, boolean isExtraAction, int mouseButton) {
        if (mouseButton == keyBindPickBlockAction) {
            if (this.quantityless) return;
            final IAEStack<?> stack = this.getAEStack();
            if (stack != null) {
                ClientProxy.preserveInterfaceHighlightForSubGui();
                InventoryHandler
                    .switchGui(isExtraAction ? GuiType.PATTERN_NAME_SET_ITEM : GuiType.PATTERN_VALUE_SET_ITEM);
                NetworkHandler.instance
                    .sendToServer(new PacketPatternValueSet(stack, this.getStorageName(), this.getSlotIndex(), true));
            }
            return;
        }
        super.handleMouseClicked(itemStack, isExtraAction, mouseButton);
    }
}
