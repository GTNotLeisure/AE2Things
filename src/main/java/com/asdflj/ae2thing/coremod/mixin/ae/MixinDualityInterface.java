package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.asdflj.ae2thing.api.IBlockingFilterHost;
import com.asdflj.ae2thing.api.pattern.IFluidSubstitutionPatternDetails;
import com.asdflj.ae2thing.util.FluidSubstitutionHelper;
import com.asdflj.ae2thing.util.Util;
import com.asdflj.ae2thing.util.enhancedsearch.SubnetTargetResolver;

import appeng.api.implementations.tiles.ICraftingMachine;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.helpers.DualityInterface;
import appeng.helpers.ICustomNameObject;
import appeng.helpers.IInterfaceHost;
import appeng.me.helpers.AENetworkProxy;
import appeng.tile.crafting.TileMolecularAssembler;
import appeng.tile.inventory.AppEngInternalInventory;
import appeng.tile.inventory.IAEAppEngInventory;
import appeng.util.Platform;

@SuppressWarnings("UnusedMixin")
@Mixin(DualityInterface.class)
public abstract class MixinDualityInterface implements IBlockingFilterHost {

    @Shadow(remap = false)
    private boolean isFluidInterface;

    @Shadow(remap = false)
    private IInterfaceHost iHost;

    @Inject(method = "getAdjacentNameSuffix", at = @At("RETURN"), cancellable = true, remap = false)
    private void ae2t$appendSubnetNameSuffix(CallbackInfoReturnable<IChatComponent> cir) {
        if (cir.getReturnValue() != null) return;
        if (this.iHost instanceof ICustomNameObject custom && custom.hasCustomName()) return;
        final TileEntity hostTile = this.iHost.getTileEntity();
        if (hostTile == null || hostTile.getWorldObj() == null) return;
        final IGrid grid = Util.gridOf(this.iHost);
        for (ForgeDirection direction : this.iHost.getTargets()) {
            final TileEntity target = hostTile.getWorldObj()
                .getTileEntity(
                    hostTile.xCoord + direction.offsetX,
                    hostTile.yCoord + direction.offsetY,
                    hostTile.zCoord + direction.offsetZ);
            if (!(target instanceof IInterfaceHost other)) continue;
            final IGridNode otherNode = other.getGridNode(ForgeDirection.UNKNOWN);
            if (otherNode != null && otherNode.getGrid() == grid) continue;
            final IChatComponent suffix = SubnetTargetResolver.resolveSuffix(hostTile.getWorldObj(), other, grid);
            if (suffix != null) {
                cir.setReturnValue(suffix);
                return;
            }
        }
    }

    @Unique
    private AppEngInternalInventory ae2t$blockingFilter;

    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void ae2t$initBlockingFilter(AENetworkProxy networkProxy, IInterfaceHost host, CallbackInfo ci) {
        this.ae2t$blockingFilter = new AppEngInternalInventory(
            (IAEAppEngInventory) (Object) this,
            DualityInterface.NUMBER_OF_CONFIG_SLOTS);
    }

    @Inject(method = "writeToNBT", at = @At("RETURN"), remap = false)
    private void ae2t$writeBlockingFilter(NBTTagCompound data, CallbackInfo ci) {
        this.ae2t$blockingFilter.writeToNBT(data, "blockingFilter");
    }

    @Inject(method = "readFromNBT", at = @At("RETURN"), remap = false)
    private void ae2t$readBlockingFilter(NBTTagCompound data, CallbackInfo ci) {
        this.ae2t$blockingFilter.readFromNBT(data, "blockingFilter");
    }

    @Unique
    @Override
    public AppEngInternalInventory ae2t$getBlockingFilter() {
        return this.ae2t$blockingFilter;
    }

    @Unique
    @Override
    public boolean ae2t$isInBlockingFilter(ItemStack stack) {
        for (int i = 0; i < DualityInterface.NUMBER_OF_CONFIG_SLOTS; i++) {
            if (Platform.isSameItem(this.ae2t$blockingFilter.getStackInSlot(i), stack)) return true;
        }
        return false;
    }

    @Redirect(
        method = "pushPattern(Lappeng/api/networking/crafting/ICraftingPatternDetails;Lnet/minecraft/inventory/InventoryCrafting;)Z",
        at = @At(
            value = "INVOKE",
            target = "Lappeng/api/implementations/tiles/ICraftingMachine;pushPattern(Lappeng/api/networking/crafting/ICraftingPatternDetails;Lnet/minecraft/inventory/InventoryCrafting;Lnet/minecraftforge/common/util/ForgeDirection;)Z"),
        remap = false)
    private boolean ae2t$pushFluidSubstitutionToMolecularAssembler(ICraftingMachine machine,
        ICraftingPatternDetails patternDetails, InventoryCrafting table, ForgeDirection side) {
        if (machine instanceof TileMolecularAssembler) {
            if (!this.isFluidInterface && patternDetails instanceof IFluidSubstitutionPatternDetails details
                && details.ae2t$hasFluidSubstitutionInputs()) {
                return false;
            }
            if (this.isFluidInterface) {
                return machine.pushPattern(
                    patternDetails,
                    FluidSubstitutionHelper.normalizeCraftingInput(patternDetails, table),
                    side);
            }
        }
        return machine.pushPattern(patternDetails, table, side);
    }
}
