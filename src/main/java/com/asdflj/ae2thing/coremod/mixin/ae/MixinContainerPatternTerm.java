package com.asdflj.ae2thing.coremod.mixin.ae;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.asdflj.ae2thing.client.gui.container.IRecipeOutputSelectionContainer;
import com.asdflj.ae2thing.inventory.IRecipeOutputSelectionStorage;
import com.asdflj.ae2thing.nei.object.OrderStack;
import com.asdflj.ae2thing.nei.object.RecipeOutputSelection;

import appeng.api.parts.IPatternTerminal;
import appeng.api.storage.ITerminalHost;
import appeng.api.storage.StorageName;
import appeng.api.storage.data.IAEStack;
import appeng.container.AEBaseContainer;
import appeng.container.implementations.ContainerPatternTerm;
import appeng.container.slot.SlotRestrictedInput;
import appeng.container.sync.handlers.ObjectSyncHandler;
import appeng.tile.inventory.IAEStackInventory;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;

@SuppressWarnings("UnusedMixin")
@Mixin(ContainerPatternTerm.class)
public abstract class MixinContainerPatternTerm extends AEBaseContainer implements IRecipeOutputSelectionContainer {

    @Shadow(remap = false)
    @Final
    private SlotRestrictedInput patternSlotOUT;

    @Unique
    private ObjectSyncHandler<RecipeOutputSelection> ae2t$recipeOutputSelectionSync;

    @Unique
    private RecipeOutputSelection ae2t$recipeOutputSelection = RecipeOutputSelection.EMPTY;

    protected MixinContainerPatternTerm(InventoryPlayer player, Object anchor) {
        super(player, anchor);
    }

    @Inject(
        method = "<init>(Lnet/minecraft/entity/player/InventoryPlayer;Lappeng/api/storage/ITerminalHost;Z)V",
        at = @At("RETURN"),
        remap = false)
    private void ae2t$initRecipeOutputSelection(InventoryPlayer ip, ITerminalHost monitorable, boolean craftingModeSupport,
                                                CallbackInfo ci) {
        RecipeOutputSelection initial = RecipeOutputSelection.EMPTY;
        final IPatternTerminal terminal = ((ContainerPatternTerm) (Object) this).getPatternTerminal();
        if (terminal instanceof IRecipeOutputSelectionStorage storage) {
            final RecipeOutputSelection stored = storage.ae2t$getRecipeOutputSelection();
            if (stored != null && !stored.isEmpty() && this.ae2t$matchesSelectedOutput(stored)) initial = stored;
        }
        this.ae2t$recipeOutputSelection = initial;
        this.ae2t$recipeOutputSelectionSync = syncRegistrar()
            .objectS2C("recipeOutputSelection", RecipeOutputSelection.CODEC, initial)
            .onClientChange(
                (_, newValue) -> this.ae2t$recipeOutputSelection = newValue == null ? RecipeOutputSelection.EMPTY
                    : newValue);
    }

    @Unique
    private boolean ae2t$matchesSelectedOutput(RecipeOutputSelection selection) {
        final IAEStackInventory inventory = ((ContainerPatternTerm) (Object) this).outputsSync.get();
        if (inventory == null) return false;
        IAEStack<?> stored = null;
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            final IAEStack<?> stack = inventory.getAEStackInSlot(slot);
            if (stack == null) continue;
            if (stored != null) return false;
            stored = stack;
        }
        if (stored == null) return false;
        final IAEStack<?> expected = selection.selectedOutput();
        return expected != null && stored.isSameType(expected) && stored.getStackSize() == expected.getStackSize();
    }

    @Unique
    private void ae2t$publishRecipeOutputSelection() {
        if (this.ae2t$recipeOutputSelectionSync != null) {
            this.ae2t$recipeOutputSelectionSync.set(this.ae2t$recipeOutputSelection);
        }
        final IPatternTerminal terminal = ((ContainerPatternTerm) (Object) this).getPatternTerminal();
        if (terminal instanceof IRecipeOutputSelectionStorage storage) {
            storage.ae2t$setRecipeOutputSelection(this.ae2t$recipeOutputSelection);
            terminal.saveAEStackInv();
        }
    }

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public RecipeOutputSelection getRecipeOutputSelection() {
        return this.ae2t$recipeOutputSelection;
    }

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public void clearRecipeOutputSelection() {
        if (this.ae2t$recipeOutputSelection.isEmpty()) return;
        this.ae2t$recipeOutputSelection = RecipeOutputSelection.EMPTY;
        this.ae2t$publishRecipeOutputSelection();
    }

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public ObjectList<OrderStack<?>> applyRecipeOutputFilter(ObjectList<OrderStack<?>> outputs, boolean filter) {
        if (!filter || outputs == null || outputs.size() <= 1) {
            this.clearRecipeOutputSelection();
            return outputs;
        }
        final RecipeOutputSelection selection = RecipeOutputSelection.of(outputs);
        if (!selection.hasChoices()) {
            this.clearRecipeOutputSelection();
            return outputs;
        }
        this.ae2t$recipeOutputSelection = selection;
        this.ae2t$publishRecipeOutputSelection();
        final ObjectList<OrderStack<?>> filtered = new ObjectArrayList<>(1);
        filtered.add(outputs.getFirst());
        return filtered;
    }

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public void cycleRecipeOutput(int direction) {
        final RecipeOutputSelection selection = this.ae2t$recipeOutputSelection;
        if (!selection.hasChoices()) return;
        this.selectRecipeOutput(
            Math.floorMod(
                selection.selectedIndex() + (direction < 0 ? -1 : 1),
                selection.outputs()
                    .size()));
    }

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public void selectRecipeOutput(int index) {
        final RecipeOutputSelection selection = this.ae2t$recipeOutputSelection;
        if (index < 0 || index >= selection.outputs()
            .size()) return;
        final IAEStack<?> selected = selection.getOutput(index);
        if (selected == null) return;
        final IAEStackInventory outputs = ((ContainerPatternTerm) (Object) this).outputsSync.get();
        if (outputs == null || outputs.getSizeInventory() == 0) return;
        for (int slot = 0; slot < outputs.getSizeInventory(); slot++) {
            outputs.putAEStackInSlot(slot, null);
        }
        outputs.putAEStackInSlot(0, selected.copy());
        //noinspection DataFlowIssue
        ((ContainerPatternTerm) (Object) this).outputsSync.markDirty();
        selection.select(index);
        this.ae2t$publishRecipeOutputSelection();
    }

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public void applyRecipeOutputFilterToCurrentOutputs() {
        final IAEStackInventory inventory = ((ContainerPatternTerm) (Object) this).outputsSync.get();
        if (inventory == null) return;
        final ObjectList<OrderStack<?>> outputs = new ObjectArrayList<>();
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            final IAEStack<?> stack = inventory.getAEStackInSlot(slot);
            if (stack != null) outputs.add(new OrderStack<>(stack.copy(), slot));
        }
        final ObjectList<OrderStack<?>> filtered = this.applyRecipeOutputFilter(outputs, true);
        if (filtered == outputs) return;
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            inventory.putAEStackInSlot(slot, null);
        }
        for (OrderStack<?> stack : filtered) {
            if (stack == null || !(stack.getStack() instanceof IAEStack<?>ae)) continue;
            final int index = stack.getIndex();
            if (index >= 0 && index < inventory.getSizeInventory()) {
                inventory.putAEStackInSlot(index, ae.copy());
            }
        }
        //noinspection DataFlowIssue
        ((ContainerPatternTerm) (Object) this).outputsSync.markDirty();
    }

    @Inject(method = "setCraftingMode", at = @At("HEAD"), remap = false)
    private void ae2t$clearSelectionForCrafting(boolean craftingMode, CallbackInfo ci) {
        if (craftingMode) this.clearRecipeOutputSelection();
    }

    @Inject(method = "clear", at = @At("TAIL"), remap = false)
    private void ae2t$clearSelection(CallbackInfo ci) {
        this.clearRecipeOutputSelection();
    }

    @Inject(method = "onSlotChange", at = @At("TAIL"), remap = false)
    private void ae2t$clearSelectionOnPatternSlotChange(Slot s, CallbackInfo ci) {
        if (s == this.patternSlotOUT) this.clearRecipeOutputSelection();
    }

    @Inject(method = "updateVirtualSlot", at = @At("TAIL"), remap = false)
    private void ae2t$clearSelectionOnOutputEdit(StorageName invName, int slotId, IAEStack<?> aes, CallbackInfo ci) {
        if (invName == StorageName.CRAFTING_OUTPUT) this.clearRecipeOutputSelection();
    }
}
