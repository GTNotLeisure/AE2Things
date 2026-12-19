package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.asdflj.ae2thing.inventory.IRecipeOutputSelectionStorage;
import com.asdflj.ae2thing.nei.object.RecipeOutputSelection;

import appeng.items.contents.WirelessPatternTerminalGuiObject;

@SuppressWarnings("UnusedMixin")
@Mixin(WirelessPatternTerminalGuiObject.class)
public abstract class MixinWirelessPatternTerminalGuiObject implements IRecipeOutputSelectionStorage {

    @Unique
    private static final String AE2T_RECIPE_OUTPUT_SELECTION_TAG = "ae2thingRecipeOutputSelection";

    @Final
    @Shadow(remap = false)
    private String nbtPrefix;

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

    @Inject(method = "readInventory", at = @At("RETURN"), remap = false)
    private void ae2t$readRecipeOutputSelection(CallbackInfo ci) {
        final NBTTagCompound root = ((WirelessPatternTerminalGuiObject) (Object) this).getItemStack()
            .getTagCompound();
        if (root == null) {
            this.ae2t$recipeOutputSelection = RecipeOutputSelection.EMPTY;
            return;
        }
        final NBTTagCompound tag = root.getCompoundTag(this.nbtPrefix);
        this.ae2t$recipeOutputSelection = RecipeOutputSelection
            .readFromNBT(tag.getCompoundTag(AE2T_RECIPE_OUTPUT_SELECTION_TAG));
    }

    @Inject(method = "writeInventory", at = @At("RETURN"), remap = false)
    private void ae2t$writeRecipeOutputSelection(CallbackInfo ci) {
        final NBTTagCompound root = ((WirelessPatternTerminalGuiObject) (Object) this).getItemStack()
            .getTagCompound();
        if (root == null) return;
        final NBTTagCompound tag = root.getCompoundTag(this.nbtPrefix);
        if (this.ae2t$recipeOutputSelection.isEmpty()) {
            tag.removeTag(AE2T_RECIPE_OUTPUT_SELECTION_TAG);
        } else {
            tag.setTag(
                AE2T_RECIPE_OUTPUT_SELECTION_TAG,
                RecipeOutputSelection.writeToNBT(this.ae2t$recipeOutputSelection));
        }
        root.setTag(this.nbtPrefix, tag);
    }
}
