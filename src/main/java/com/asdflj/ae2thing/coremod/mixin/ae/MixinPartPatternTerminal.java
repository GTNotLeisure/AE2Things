package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.asdflj.ae2thing.inventory.IFluidSubstitutionPatternTerminal;
import com.asdflj.ae2thing.inventory.IRecipeOutputSelectionStorage;
import com.asdflj.ae2thing.nei.object.RecipeOutputSelection;
import com.asdflj.ae2thing.util.FluidSubstitutionHelper;

import appeng.api.parts.IPatternTerminal;
import appeng.items.misc.ItemEncodedPattern;
import appeng.parts.reporting.PartPatternTerminal;
import appeng.tile.inventory.AppEngInternalInventory;
import appeng.tile.inventory.IAEStackInventory;
import appeng.tile.inventory.InvOperation;

@SuppressWarnings("UnusedMixin")
@Mixin(PartPatternTerminal.class)
public abstract class MixinPartPatternTerminal
    implements IRecipeOutputSelectionStorage, IFluidSubstitutionPatternTerminal {

    @Unique
    private static final String AE2T_RECIPE_OUTPUT_SELECTION_TAG = "ae2thingRecipeOutputSelection";

    @Shadow(remap = false)
    @Final
    private AppEngInternalInventory pattern;

    @Shadow(remap = false)
    @Final
    private IAEStackInventory crafting;

    @Unique
    private RecipeOutputSelection ae2t$recipeOutputSelection = RecipeOutputSelection.EMPTY;

    @Unique
    private boolean ae2t$fluidSubstitution = true;

    @Override
    public RecipeOutputSelection ae2t$getRecipeOutputSelection() {
        return this.ae2t$recipeOutputSelection;
    }

    @Override
    public void ae2t$setRecipeOutputSelection(RecipeOutputSelection selection) {
        this.ae2t$recipeOutputSelection = selection == null ? RecipeOutputSelection.EMPTY : selection;
    }

    @Override
    public boolean ae2t$isFluidSubstitution() {
        return this.ae2t$fluidSubstitution;
    }

    @Override
    public void ae2t$setFluidSubstitution(boolean enabled) {
        this.ae2t$fluidSubstitution = enabled;
    }

    @Inject(method = "onChangeInventory", at = @At("TAIL"), remap = false)
    private void ae2t$loadFluidSubstitution(IInventory inv, int slot, InvOperation mc, ItemStack removedStack,
        ItemStack newStack, CallbackInfo ci) {
        if (inv == this.pattern && slot == 1) {
            final ItemStack stack = this.pattern.getStackInSlot(1);
            if (stack != null && stack.getItem() instanceof ItemEncodedPattern
                && FluidSubstitutionHelper.isCraftingPattern(stack.getTagCompound())) {
                this.ae2t$fluidSubstitution = FluidSubstitutionHelper.isEnabled(stack.getTagCompound());
            }
            FluidSubstitutionHelper.restoreOriginalContainers((IPatternTerminal) this, this.crafting);
            ((PartPatternTerminal) (Object) this).saveAEStackInv();
        }
    }

    @Inject(method = "readFromNBT", at = @At("RETURN"), remap = false)
    private void ae2t$readRecipeOutputSelection(NBTTagCompound data, CallbackInfo ci) {
        this.ae2t$fluidSubstitution = FluidSubstitutionHelper.readEnabled(data, true);
        if (data.hasKey(AE2T_RECIPE_OUTPUT_SELECTION_TAG)) {
            this.ae2t$recipeOutputSelection = RecipeOutputSelection
                .readFromNBT(data.getCompoundTag(AE2T_RECIPE_OUTPUT_SELECTION_TAG));
        } else {
            this.ae2t$recipeOutputSelection = RecipeOutputSelection.EMPTY;
        }
    }

    @Inject(method = "writeToNBT", at = @At("RETURN"), remap = false)
    private void ae2t$writeRecipeOutputSelection(NBTTagCompound data, CallbackInfo ci) {
        data.setBoolean(FluidSubstitutionHelper.NBT_KEY, this.ae2t$fluidSubstitution);
        if (this.ae2t$recipeOutputSelection.isEmpty()) {
            data.removeTag(AE2T_RECIPE_OUTPUT_SELECTION_TAG);
        } else {
            data.setTag(
                AE2T_RECIPE_OUTPUT_SELECTION_TAG,
                RecipeOutputSelection.writeToNBT(this.ae2t$recipeOutputSelection));
        }
    }
}
