package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.entity.player.InventoryPlayer;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.asdflj.ae2thing.api.IBlockingFilterHost;
import com.asdflj.ae2thing.client.gui.container.slot.SlotBlockingFilter;

import appeng.api.config.AdvancedBlockingMode;
import appeng.api.config.Upgrades;
import appeng.container.implementations.ContainerInterface;
import appeng.container.implementations.ContainerUpgradeable;
import appeng.helpers.DualityInterface;
import appeng.helpers.IInterfaceHost;
import appeng.tile.inventory.AppEngInternalInventory;

@SuppressWarnings("UnusedMixin")
@Mixin(ContainerInterface.class)
public abstract class MixinContainerInterface extends ContainerUpgradeable {

    protected MixinContainerInterface(InventoryPlayer inventoryPlayer, IInterfaceHost host) {
        super(inventoryPlayer, host);
    }

    @Shadow(remap = false)
    @Final
    private DualityInterface myDuality;

    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void ae2t$addBlockingFilterSlots(InventoryPlayer ip, IInterfaceHost te, CallbackInfo ci) {
        final AppEngInternalInventory blockingFilter = ((IBlockingFilterHost) this.myDuality).ae2t$getBlockingFilter();
        for (int i = 0; i < DualityInterface.NUMBER_OF_CONFIG_SLOTS; i++) {
            this.addSlotToContainer(new SlotBlockingFilter(blockingFilter, this, i));
        }
    }

    @Inject(method = "isSlotEnabled", at = @At("HEAD"), cancellable = true, remap = false)
    private void ae2t$blockingFilterSlotEnabled(int idx, CallbackInfoReturnable<Boolean> cir) {
        if (idx == SlotBlockingFilter.GROUP) {
            cir.setReturnValue(
                ((ContainerInterface) (Object) this).getAdvancedBlockingMode() == AdvancedBlockingMode.BLOCK_ON_ALL
                    && this.myDuality.getInstalledUpgrades(Upgrades.ADVANCED_BLOCKING) > 0);
        }
    }
}
