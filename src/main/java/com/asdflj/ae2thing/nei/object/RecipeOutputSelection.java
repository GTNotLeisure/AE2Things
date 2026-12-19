package com.asdflj.ae2thing.nei.object;

import java.util.List;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants.NBT;

import org.jetbrains.annotations.Nullable;

import com.asdflj.ae2thing.util.Util;

import appeng.api.storage.data.IAEStack;
import appeng.container.sync.SyncCodec;
import appeng.container.sync.SyncCodecs;
import cpw.mods.fml.common.network.ByteBufUtils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;

public final class RecipeOutputSelection {

    private static final String TAG_OUTPUTS = "outputs";
    private static final String TAG_SELECTED = "selected";

    public static final RecipeOutputSelection EMPTY = new RecipeOutputSelection(ObjectLists.emptyList(), -1);

    public static final SyncCodec<RecipeOutputSelection> CODEC = SyncCodecs.of(
        "ae2thing:recipeOutputSelection",
        (buf, value) -> ByteBufUtils.writeTag(buf, writeToNBT(value)),
        buf -> readFromNBT(ByteBufUtils.readTag(buf)),
        RecipeOutputSelection::copy,
        RecipeOutputSelection::valuesEqual);

    private final ObjectList<IAEStack<?>> outputs;
    private int selectedIndex;

    private RecipeOutputSelection(ObjectList<IAEStack<?>> outputs, int selectedIndex, boolean freeze) {
        this.outputs = freeze ? ObjectLists.unmodifiable(outputs) : outputs;
        this.selectedIndex = outputs.isEmpty() ? -1 : Math.clamp(selectedIndex, 0, outputs.size() - 1);
    }

    private RecipeOutputSelection(ObjectList<IAEStack<?>> outputs, int selectedIndex) {
        this(outputs, selectedIndex, true);
    }

    public RecipeOutputSelection copy() {
        return this.isEmpty() ? EMPTY : new RecipeOutputSelection(this.outputs, this.selectedIndex, false);
    }

    public static RecipeOutputSelection of(@Nullable List<OrderStack<?>> outputs) {
        if (outputs == null || outputs.isEmpty()) return EMPTY;
        final ObjectList<IAEStack<?>> stacks = new ObjectArrayList<>(outputs.size());
        for (OrderStack<?> output : outputs) {
            if (output == null) return EMPTY;
            final IAEStack<?> stack = Util.toAEStack(output.getStack());
            if (stack == null) return EMPTY;
            stacks.add(stack.copy());
        }
        return new RecipeOutputSelection(stacks, 0);
    }

    public boolean isEmpty() {
        return this.outputs.isEmpty();
    }

    public boolean hasChoices() {
        return this.outputs.size() > 1;
    }

    public List<IAEStack<?>> outputs() {
        return this.outputs;
    }

    public int selectedIndex() {
        return this.selectedIndex;
    }

    public IAEStack<?> getOutput(int index) {
        if (index < 0 || index >= this.outputs.size()) return null;
        return this.outputs.get(index);
    }

    public IAEStack<?> selectedOutput() {
        return this.getOutput(this.selectedIndex);
    }

    public void select(int index) {
        if (index < 0 || index >= this.outputs.size()) return;
        this.selectedIndex = index;
    }

    public static boolean valuesEqual(@Nullable RecipeOutputSelection first, @Nullable RecipeOutputSelection second) {
        if (first == second) return true;
        if (first == null || second == null) return false;
        if (first.selectedIndex != second.selectedIndex) return false;
        if (first.outputs.size() != second.outputs.size()) return false;
        for (int i = 0; i < first.outputs.size(); i++) {
            final IAEStack<?> a = first.outputs.get(i);
            final IAEStack<?> b = second.outputs.get(i);
            if (a == b) continue;
            if (a == null || b == null) return false;
            if (!a.isSameType(b) || a.getStackSize() != b.getStackSize()) return false;
        }
        return true;
    }

    public static NBTTagCompound writeToNBT(@Nullable RecipeOutputSelection selection) {
        final NBTTagCompound tag = new NBTTagCompound();
        final NBTTagList outputs = new NBTTagList();
        final boolean empty = selection == null || selection.isEmpty();
        tag.setInteger(TAG_SELECTED, empty ? -1 : selection.selectedIndex());
        if (!empty) {
            for (IAEStack<?> output : selection.outputs) {
                if (output == null) continue;
                final NBTTagCompound entry = new NBTTagCompound();
                output.writeToNBTGeneric(entry);
                outputs.appendTag(entry);
            }
        }
        tag.setTag(TAG_OUTPUTS, outputs);
        return tag;
    }

    public static RecipeOutputSelection readFromNBT(@Nullable NBTTagCompound tag) {
        if (tag == null || !tag.hasKey(TAG_OUTPUTS, NBT.TAG_LIST)) return EMPTY;
        final NBTTagList entries = tag.getTagList(TAG_OUTPUTS, NBT.TAG_COMPOUND);
        if (entries.tagCount() == 0) return EMPTY;

        final ObjectList<IAEStack<?>> outputs = new ObjectArrayList<>(entries.tagCount());
        for (int index = 0; index < entries.tagCount(); index++) {
            final IAEStack<?> stack = readOutput(entries.getCompoundTagAt(index));
            if (stack != null) outputs.add(stack);
        }
        if (outputs.isEmpty()) return EMPTY;
        return new RecipeOutputSelection(outputs, tag.getInteger(TAG_SELECTED));
    }

    @Nullable
    private static IAEStack<?> readOutput(NBTTagCompound entry) {
        try {
            if (entry.hasKey("StackType")) return IAEStack.fromNBTGeneric(entry);
        } catch (RuntimeException ignored) {}
        return null;
    }
}
