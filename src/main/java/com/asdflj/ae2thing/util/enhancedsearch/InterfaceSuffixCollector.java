package com.asdflj.ae2thing.util.enhancedsearch;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IChatComponent;

import com.asdflj.ae2thing.integration.Compat;
import com.asdflj.ae2thing.util.GTUtil;

import appeng.api.interfaces.IInterfaceNameProvider;
import it.unimi.dsi.fastutil.ints.IntLinkedOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;

public final class InterfaceSuffixCollector {

    private final IntSet circuits = new IntLinkedOpenHashSet(2);
    private final ObjectList<ItemStack> items = new ObjectArrayList<>();
    private final Object2ObjectMap<String, IChatComponent> other = new Object2ObjectLinkedOpenHashMap<>(2);

    public static IChatComponent forDirectTarget(IInterfaceNameProvider provider, IChatComponent original) {
        if (!(provider instanceof TileEntity tile) || Compat.hasNotGTRecipeMapWorkable() || !supportsBus()) {
            return original;
        }
        final Object machine = GTMachineResolver.machine(tile);
        if (!GTUtil.isMEInputBus(machine)) return original;
        final InterfaceSuffixCollector suffixes = new InterfaceSuffixCollector();
        suffixes.add(original);
        suffixes.addInputBus(machine);
        return suffixes.build();
    }

    private static boolean supportsBus() {
        return Compat.gtGhostCircuitSuffix.isPresent() && Compat.gtNonConsumedItemsSuffix.isPresent()
            && Compat.gtInputBusManualSlot.isPresent();
    }

    void addInputBus(Object machine) {
        if (supportsBus()) GTUtil.collectInputBusSuffix(machine, circuits, items);
    }

    void add(IChatComponent component) {
        if (component == null) return;
        final boolean hasGTComponents = Compat.gtGhostCircuitSuffix.isPresent()
            || Compat.gtNonConsumedItemsSuffix.isPresent();
        if (!hasGTComponents || !GTUtil.readInterfaceSuffix(component, circuits, items)) {
            final IChatComponent copy = component.createCopy();
            copy.getSiblings()
                .clear();
            other.putIfAbsent(IChatComponent.Serializer.func_150696_a(copy), copy);
        }
        for (IChatComponent sibling : component.getSiblings()) add(sibling);
    }

    IChatComponent build() {
        IChatComponent result = circuits.isEmpty() && items.isEmpty() ? null
            : GTUtil.createInterfaceSuffix(circuits, items);
        for (IChatComponent component : other.values()) {
            result = result == null ? component : result.appendSibling(component);
        }
        return result;
    }
}
