package com.asdflj.ae2thing.client.gui.container;

import com.asdflj.ae2thing.nei.object.OrderStack;
import com.asdflj.ae2thing.nei.object.RecipeOutputSelection;

import it.unimi.dsi.fastutil.objects.ObjectList;

public interface IRecipeOutputSelectionContainer {

    RecipeOutputSelection getRecipeOutputSelection();

    boolean isCraftingMode();

    ObjectList<OrderStack<?>> applyRecipeOutputFilter(ObjectList<OrderStack<?>> outputs, boolean filter);

    void cycleRecipeOutput(int direction);

    void selectRecipeOutput(int index);

    void clearRecipeOutputSelection();

    default void applyRecipeOutputFilterToCurrentOutputs() {}
}
