package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.asdflj.ae2thing.inventory.IRecipeOutputSelectionStorage;
import com.asdflj.ae2thing.nei.object.RecipeOutputSelection;

import appeng.parts.reporting.PartPatternTerminal;

@SuppressWarnings("UnusedMixin")
@Mixin(PartPatternTerminal.class)
public abstract class MixinPartPatternTerminal implements IRecipeOutputSelectionStorage {

    @Unique
    private static final String AE2T_RECIPE_OUTPUT_SELECTION_TAG = "ae2thingRecipeOutputSelection";

    @Unique
    private RecipeOutputSelection ae2t$recipeOutputSelection = RecipeOutputSelection.EMPTY;

    @Override
    public RecipeOutputSelection ae2t$getRecipeOutputSelection() {
        return this.ae2t$recipeOutputSelection;
    }

    @Override
    public void ae2t$setRecipeOutputSelection(RecipeOutputSelection selection) {
        this.ae2t$recipeOutputSelection = selection == null ? RecipeOutputSelection.EMPTY : selection;
    }

    @Inject(method = "readFromNBT", at = @At("RETURN"), remap = false)
    private void ae2t$readRecipeOutputSelection(NBTTagCompound data, CallbackInfo ci) {
        if (data.hasKey(AE2T_RECIPE_OUTPUT_SELECTION_TAG)) {
            this.ae2t$recipeOutputSelection = RecipeOutputSelection
                .readFromNBT(data.getCompoundTag(AE2T_RECIPE_OUTPUT_SELECTION_TAG));
        } else {
            this.ae2t$recipeOutputSelection = RecipeOutputSelection.EMPTY;
        }
    }

    @Inject(method = "writeToNBT", at = @At("RETURN"), remap = false)
    private void ae2t$writeRecipeOutputSelection(NBTTagCompound data, CallbackInfo ci) {
        if (this.ae2t$recipeOutputSelection.isEmpty()) {
            data.removeTag(AE2T_RECIPE_OUTPUT_SELECTION_TAG);
        } else {
            data.setTag(
                AE2T_RECIPE_OUTPUT_SELECTION_TAG,
                RecipeOutputSelection.writeToNBT(this.ae2t$recipeOutputSelection));
        }
    }
}
