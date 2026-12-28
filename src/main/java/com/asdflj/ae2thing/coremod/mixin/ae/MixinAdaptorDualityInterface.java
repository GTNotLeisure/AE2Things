package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.inventory.IInventory;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.asdflj.ae2thing.api.IBlockingFilterHost;

import appeng.api.AEApi;
import appeng.api.config.AdvancedBlockingMode;
import appeng.api.config.Settings;
import appeng.api.config.Upgrades;
import appeng.api.storage.IMEMonitor;
import appeng.api.storage.data.AEStackTypeRegistry;
import appeng.api.storage.data.IAEStack;
import appeng.api.storage.data.IAEStackType;
import appeng.helpers.DualityInterface;
import appeng.helpers.IInterfaceHost;
import appeng.util.inv.AdaptorDualityInterface;
import appeng.util.item.AEItemStack;

@SuppressWarnings("UnusedMixin")
@Mixin(AdaptorDualityInterface.class)
public abstract class MixinAdaptorDualityInterface {

    @Shadow(remap = false)
    @Final
    public IInterfaceHost interfaceHost;

    @Inject(method = "containsItems", at = @At("HEAD"), cancellable = true, remap = false)
    private void ae2t$containsItemsWithBlockingFilter(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(this.ae2t$containsItemsFiltered());
    }

    @Unique
    private boolean ae2t$containsItemsFiltered() {
        final DualityInterface dual = this.interfaceHost.getInterfaceDuality();
        if (dual.getInstalledUpgrades(Upgrades.ADVANCED_BLOCKING) > 0) {
            for (IAEStackType<?> type : AEStackTypeRegistry.getAllTypes()) {
                final IMEMonitor<?> monitor = dual.getMEMonitor(type);
                if (monitor == null) continue;
                for (final IAEStack<?> aes : monitor.getStorageList()) {
                    if (!(aes instanceof AEItemStack ais)) return true;
                    if (dual.getConfigManager()
                        .getSetting(Settings.ADVANCED_BLOCKING_MODE) == AdvancedBlockingMode.DEFAULT) {
                        if (!AEApi.instance()
                            .registries()
                            .blockingModeIgnoreItem()
                            .isIgnored(ais.getItemStack())) {
                            return true;
                        }
                    } else if (!((IBlockingFilterHost) dual).ae2t$isInBlockingFilter(ais.getItemStack())) {
                        return true;
                    }
                }
            }
        }
        return this.ae2t$containsAdaptorInventoryItems();
    }

    @Unique
    private boolean ae2t$containsAdaptorInventoryItems() {
        final IInventory inventory = ((AccessorAdaptorIInventory) (Object) this).ae2t$getInventory();
        if (inventory == null) return false;
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            if (inventory.getStackInSlot(slot) != null) return true;
        }
        return false;
    }
}
