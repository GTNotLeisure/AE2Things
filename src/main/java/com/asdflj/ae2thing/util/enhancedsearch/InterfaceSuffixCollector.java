package com.asdflj.ae2thing.util.enhancedsearch;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IChatComponent;

import com.asdflj.ae2thing.integration.Compat;
import com.asdflj.ae2thing.integration.Mods;
import com.asdflj.ae2thing.util.PHUtil;

import appeng.api.interfaces.IInterfaceNameProvider;
import gregtech.common.items.ItemIntegratedCircuit;
import gregtech.common.tileentities.machines.MTEHatchInputBusME;
import gregtech.crossmod.ae2.ChatComponentGhostCircuitSuffix;
import gregtech.crossmod.ae2.ChatComponentNonConsumedItemsSuffix;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;

public final class InterfaceSuffixCollector {

    private int circuitMask;
    private IntSet extraCircuits;
    private final ObjectList<ItemStack> items = new ObjectArrayList<>();
    private final Object2ObjectMap<String, IChatComponent> other = new Object2ObjectLinkedOpenHashMap<>(2);

    public static IChatComponent forDirectTarget(IInterfaceNameProvider provider, IChatComponent original) {
        if (!(provider instanceof TileEntity tile) || Compat.hasNotGTRecipeMapWorkable() || !supportsBus()) {
            return original;
        }
        final Object machine = GTMachineResolver.machine(tile);
        if (!GT.isMEInputBus(machine)) return original;
        final InterfaceSuffixCollector suffixes = new InterfaceSuffixCollector();
        suffixes.add(original);
        suffixes.addInputBus(machine);
        return suffixes.build();
    }

    private static boolean supportsBus() {
        return Compat.gtGhostCircuitSuffix.isPresent() && Compat.gtNonConsumedItemsSuffix.isPresent()
            && Compat.gtInputBusManualSlot.isPresent();
    }

    private void addCircuit(int number) {
        final int bit = CircuitMask.of(number);
        if (bit != 0) {
            circuitMask |= bit;
            return;
        }
        // Preserve ghost circuit numbers outside the searchable range.
        if (extraCircuits == null) extraCircuits = new IntOpenHashSet(2);
        extraCircuits.add(number);
    }

    private IntArrayList circuitNumbers() {
        if (circuitMask == 0 && extraCircuits == null) return null;
        final int size = Integer.bitCount(circuitMask) + (extraCircuits == null ? 0 : extraCircuits.size());
        final IntArrayList numbers = new IntArrayList(size);
        for (int mask = circuitMask; mask != 0; mask &= mask - 1) {
            numbers.add(Integer.numberOfTrailingZeros(mask));
        }
        if (extraCircuits != null) {
            numbers.addAll(extraCircuits);
            numbers.sort(null);
        }
        return numbers;
    }

    private void addItem(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return;
        // Both the manual slot and the provider's NC list may contain a physical programmed circuit.
        final int number = GT.circuitNumber(stack);
        if (number >= 0 && Compat.gtGhostCircuitSuffix.isPresent()) {
            addCircuit(number);
            return;
        }
        for (ItemStack previous : items) {
            if (previous.isItemEqual(stack) && ItemStack.areItemStackTagsEqual(previous, stack)) return;
        }
        items.add(stack.copy());
    }

    void addInputBus(Object machine) {
        if (supportsBus()) GT.collectInputBus(this, machine);
    }

    void add(IChatComponent component) {
        if (component == null) return;
        final boolean hasGTComponents = Compat.gtGhostCircuitSuffix.isPresent()
            || Compat.gtNonConsumedItemsSuffix.isPresent();
        if (!hasGTComponents || !GT.readSuffix(this, component)) {
            final IChatComponent copy = component.createCopy();
            copy.getSiblings()
                .clear();
            other.putIfAbsent(IChatComponent.Serializer.func_150696_a(copy), copy);
        }
        for (IChatComponent sibling : component.getSiblings()) add(sibling);
    }

    IChatComponent build() {
        final IntArrayList numbers = circuitNumbers();
        IChatComponent result = numbers == null && items.isEmpty() ? null : GT.createSuffix(numbers, items);
        for (IChatComponent component : other.values()) {
            result = result == null ? component : result.appendSibling(component);
        }
        return result;
    }

    private static final class GT {

        private static boolean isMEInputBus(Object machine) {
            return machine instanceof MTEHatchInputBusME;
        }

        private static void collectInputBus(InterfaceSuffixCollector collector, Object machine) {
            if (!(machine instanceof MTEHatchInputBusME bus)) return;
            final ItemStack manual = bus.getInventoryHandler()
                .getStackInSlot(bus.getManualSlot());
            collector.addItem(manual);
            // Stocked circuits are configuration, while ordinary stocked ingredients are not NC items.
            if (!Compat.gtInputBusSlotConfig.isPresent()) return;
            for (int index = 0; index < MTEHatchInputBusME.SLOT_COUNT; index++) {
                final int number = circuitNumber(bus.getSlotConfig(index));
                if (number >= 0) collector.addCircuit(number);
            }
        }

        private static boolean readSuffix(InterfaceSuffixCollector collector, IChatComponent component) {
            if (Compat.gtGhostCircuitSuffix.isPresent() && component instanceof ChatComponentGhostCircuitSuffix ghost) {
                if (ghost.circuitNumbers != null) {
                    for (int number : ghost.circuitNumbers) collector.addCircuit(number);
                }
                return true;
            }
            if (Compat.gtNonConsumedItemsSuffix.isPresent()
                && component instanceof ChatComponentNonConsumedItemsSuffix nc) {
                if (nc.items != null) {
                    for (ItemStack stack : nc.items) collector.addItem(stack);
                }
                return true;
            }
            return false;
        }

        private static int circuitNumber(ItemStack stack) {
            if (stack == null || stack.getItem() == null) return -1;
            if (Mods.PROGRAMMABLE_HATCHES.isModLoaded()) stack = PHUtil.unwrapCircuit(stack);
            if (stack == null || !(stack.getItem() instanceof ItemIntegratedCircuit)) return -1;
            // GT stores the comparison mode in the high byte. Zero is a valid physical configuration.
            final int number = stack.getItemDamage() & 0xff;
            return number <= CircuitMask.MAX_CIRCUIT ? number : -1;
        }

        private static IChatComponent createSuffix(IntArrayList numbers, ObjectList<ItemStack> items) {
            final IChatComponent ghost = numbers == null ? null : new ChatComponentGhostCircuitSuffix(numbers);
            if (items.isEmpty()) return ghost;
            final IChatComponent nc = new ChatComponentNonConsumedItemsSuffix(items);
            return ghost == null ? nc : ghost.appendSibling(nc);
        }
    }
}
