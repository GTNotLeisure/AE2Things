package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.asdflj.ae2thing.api.IBlockingFilterHost;

import appeng.api.config.AdvancedBlockingMode;
import appeng.api.config.Upgrades;
import appeng.container.implementations.ContainerInterface;
import appeng.container.slot.IOptionalSlotHost;
import appeng.container.slot.OptionalSlotFake;
import appeng.helpers.DualityInterface;
import appeng.helpers.IInterfaceHost;
import appeng.tile.inventory.AppEngInternalInventory;

@SuppressWarnings("UnusedMixin")
@Mixin(ContainerInterface.class)
public abstract class MixinContainerInterface {

    @Shadow(remap = false)
    @Final
    private DualityInterface myDuality;

    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void ae2t$addBlockingFilterSlots(InventoryPlayer inventoryPlayer, IInterfaceHost host, CallbackInfo ci) {
        final AppEngInternalInventory blockingFilter = ((IBlockingFilterHost) this.myDuality).ae2t$getBlockingFilter();
        for (int i = 0; i < DualityInterface.NUMBER_OF_CONFIG_SLOTS; i++) {
            final OptionalSlotFake slot = new OptionalSlotFake(
                blockingFilter,
                (IOptionalSlotHost) this,
                i,
                -78 + 18 * (i % 3),
                81 + 18 * (i / 3),
                4) {

                @Override
                public void putStack(ItemStack is) {
                    if (is != null) {
                        is = is.copy();
                        is.stackSize = 1;
                    }
                    super.putStack(is);
                }
            };
            slot.setRenderDisabled(false);
            final ContainerInterface container = (ContainerInterface) (Object) this;
            slot.slotNumber = container.inventorySlots.size();
            container.inventorySlots.add(slot);
            container.inventoryItemStacks.add(null);
        }
    }

    @Inject(method = "isSlotEnabled", at = @At("HEAD"), cancellable = true, remap = false)
    private void ae2t$blockingFilterSlotEnabled(int idx, CallbackInfoReturnable<Boolean> cir) {
        if (idx == 4) {
            cir.setReturnValue(
                ((ContainerInterface) (Object) this).getAdvancedBlockingMode() == AdvancedBlockingMode.BLOCK_ON_ALL
                    && this.myDuality.getInstalledUpgrades(Upgrades.ADVANCED_BLOCKING) > 0);
        }
    }
}
