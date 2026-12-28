package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.block.Block;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Final;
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
import com.asdflj.ae2thing.util.enhancedsearch.InterfaceSuffixCollector;
import com.asdflj.ae2thing.util.enhancedsearch.SubnetTargetResolver;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import appeng.api.implementations.tiles.ICraftingMachine;
import appeng.api.interfaces.IInterfaceNameProvider;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.parts.IPart;
import appeng.api.parts.PartItemStack;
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

    @Final
    @Shadow(remap = false)
    private IInterfaceHost iHost;

    @WrapOperation(
        method = "getAdjacentNameSuffix",
        at = @At(
            value = "INVOKE",
            target = "Lappeng/api/interfaces/IInterfaceNameProvider;getInterfaceNameSuffix()Lnet/minecraft/util/IChatComponent;"),
        remap = false)
    private IChatComponent ae2t$inputBusSuffix(IInterfaceNameProvider provider, Operation<IChatComponent> original) {
        return InterfaceSuffixCollector.forDirectTarget(provider, original.call(provider));
    }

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
            final IInterfaceHost other = Util.adjacentInterface(target, direction);
            if (other == null) continue;
            final IGridNode otherNode = other.getGridNode(ForgeDirection.UNKNOWN);
            if (otherNode != null && otherNode.getGrid() == grid) continue;
            final IChatComponent suffix = SubnetTargetResolver.resolveSuffix(hostTile.getWorldObj(), other, grid);
            if (suffix != null) {
                cir.setReturnValue(suffix);
                return;
            }
        }
    }

    @Inject(method = "getCrafterIcon", at = @At("RETURN"), cancellable = true, remap = false)
    private void ae2t$resolveSubnetCrafterIcon(CallbackInfoReturnable<ItemStack> cir) {
        final TileEntity hostTile = this.iHost.getTileEntity();
        if (hostTile == null || hostTile.getWorldObj() == null) return;
        final ItemStack original = cir.getReturnValue();
        final IGrid grid = Util.gridOf(this.iHost);
        for (ForgeDirection direction : this.iHost.getTargets()) {
            final TileEntity target = hostTile.getWorldObj()
                .getTileEntity(
                    hostTile.xCoord + direction.offsetX,
                    hostTile.yCoord + direction.offsetY,
                    hostTile.zCoord + direction.offsetZ);
            if (target == null) continue;
            final IInterfaceHost other = Util.adjacentInterface(target, direction);
            if (other == null || original != null && !ae2t$isInterfacePick(original, target, other)) continue;
            final IGridNode otherNode = other.getGridNode(ForgeDirection.UNKNOWN);
            if (otherNode != null && otherNode.getGrid() == grid) continue;
            final ItemStack icon = SubnetTargetResolver.resolveIcon(hostTile.getWorldObj(), other, grid);
            if (icon == null) {
                if (original != null) return;
                continue;
            }
            ae2t$setCustomName(icon);
            cir.setReturnValue(icon);
            return;
        }
    }

    @Unique
    private void ae2t$setCustomName(ItemStack icon) {
        if (this.iHost instanceof ICustomNameObject custom && custom.hasCustomName()) {
            icon.setStackDisplayName(custom.getCustomName());
        }
    }

    @Unique
    private static boolean ae2t$isInterfacePick(ItemStack icon, TileEntity target, IInterfaceHost other) {
        if (other instanceof IPart part && Platform.isSameItem(icon, part.getItemStack(PartItemStack.Pick))) {
            return true;
        }
        if (icon == null || icon.getItem() == null || target == null || target.getWorldObj() == null) return false;
        final Block block = target.getWorldObj()
            .getBlock(target.xCoord, target.yCoord, target.zCoord);
        if (block == null) return false;
        final Item blockItem = Item.getItemFromBlock(block);
        return blockItem != null && icon.getItem() == blockItem
            && icon.getItemDamage()
                == block.getDamageValue(target.getWorldObj(), target.xCoord, target.yCoord, target.zCoord);
    }

    @Unique
    private AppEngInternalInventory ae2t$blockingFilter;

    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void ae2t$initBlockingFilter(AENetworkProxy networkProxy, IInterfaceHost ih, CallbackInfo ci) {
        this.ae2t$blockingFilter = new AppEngInternalInventory(
            (IAEAppEngInventory) this,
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
