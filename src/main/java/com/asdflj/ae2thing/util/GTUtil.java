package com.asdflj.ae2thing.util;

import static com.asdflj.ae2thing.api.Constants.MessageType.UPDATE_PLAYER_ITEM;
import static com.asdflj.ae2thing.nei.NEI_TH_Config.getConfigValue;

import java.lang.reflect.Method;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import org.jetbrains.annotations.NotNull;

import com.asdflj.ae2thing.AE2Thing;
import com.asdflj.ae2thing.client.localization.Messages;
import com.asdflj.ae2thing.integration.Compat;
import com.asdflj.ae2thing.integration.Mods;
import com.asdflj.ae2thing.nei.ButtonConstants;
import com.asdflj.ae2thing.nei.object.OrderStack;
import com.asdflj.ae2thing.network.SPacketMEItemInvUpdate;
import com.asdflj.ae2thing.util.enhancedsearch.CircuitMask;
import com.asdflj.ae2thing.util.enhancedsearch.InterfaceNonConsumedItemSuffix;

import appeng.api.util.IInterfaceViewable;
import appeng.util.item.AEItemStack;
import codechicken.nei.recipe.IRecipeHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.interfaces.INonConsumedItemDisplay;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.RecipeMapWorkable;
import gregtech.api.metatileentity.BaseMetaTileEntity;
import gregtech.api.metatileentity.CommonBaseMetaTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatch;
import gregtech.api.recipe.RecipeCategory;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTUtility;
import gregtech.common.blocks.ItemMachines;
import gregtech.common.items.ItemIntegratedCircuit;
import gregtech.common.tileentities.machines.MTEHatchInputBusME;
import gregtech.common.tileentities.machines.MTEHatchPatternProvider;
import gregtech.crossmod.ae2.ChatComponentGhostCircuitSuffix;
import gregtech.crossmod.ae2.ChatComponentNonConsumedItemsSuffix;
import gregtech.nei.GTNEIDefaultHandler;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.objects.ObjectImmutableList;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectSet;

public class GTUtil {

    public static final ObjectSet<String> UNIVERSAL_CIRCUIT_BOARDS = ObjectSet.of(
        "CircuitULV",
        "CircuitLV",
        "CircuitMV",
        "CircuitHV",
        "CircuitEV",
        "CircuitIV",
        "CircuitLuV",
        "CircuitZPM",
        "CircuitUV",
        "CircuitUHV",
        "CircuitUEV",
        "CircuitUIV",
        "CircuitUMV",
        "CircuitUXV",
        "CircuitMAX");

    private static final IntSet CIRCUIT_BOARD_ORES = new IntOpenHashSet();
    private static final ClassValue<RecipeMapMethod> RECIPE_MAP_METHODS = new ClassValue<>() {

        @Override
        protected RecipeMapMethod computeValue(@NotNull Class<?> type) {
            try {
                final Method method = type.getMethod("getRecipeMap");
                return new RecipeMapMethod(RecipeMap.class.isAssignableFrom(method.getReturnType()) ? method : null);
            } catch (Throwable ignored) {
                return new RecipeMapMethod(null);
            }
        }
    };

    static {
        for (String name : UNIVERSAL_CIRCUIT_BOARDS) {
            final Item board = GameRegistry.findItem(Mods.CORE_MOD.getID(), name);
            if (board == null) continue;
            for (int id : OreDictionary.getOreIDs(new ItemStack(board))) {
                CIRCUIT_BOARD_ORES.add(id);
            }
        }
    }

    public static RecipeMap<?> getRecipeMap(IMetaTileEntity machine) {
        if (machine == null) return null;
        if (machine instanceof RecipeMapWorkable workable) return workable.getRecipeMap();
        final Method method = RECIPE_MAP_METHODS.get(machine.getClass()).method;
        if (method == null) return null;
        try {
            final Object active = method.invoke(machine);
            return active instanceof RecipeMap<?>map ? map : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static IInterfaceViewable getIInterfaceViewable(TileEntity tile) {
        if (tile instanceof BaseMetaTileEntity bmte && bmte.getMetaTileEntity() instanceof IInterfaceViewable iv) {
            return iv;
        }
        return null;
    }

    public static IInventory getCraftingPatternProviderInventory(TileEntity tile) {
        if (tile instanceof BaseMetaTileEntity bmte
            && bmte.getMetaTileEntity() instanceof MTEHatchPatternProvider provider) {
            return provider;
        }
        return null;
    }

    public static boolean isMEInputBus(Object machine) {
        return machine instanceof MTEHatchInputBusME;
    }

    public static void collectInputBusSuffix(Object machine, IntSet circuits, ObjectList<ItemStack> items) {
        if (!(machine instanceof MTEHatchInputBusME bus)) return;
        final ItemStack manual = bus.getInventoryHandler()
            .getStackInSlot(bus.getManualSlot());
        addInterfaceItem(manual, circuits, items);
        // Stocked circuits are configuration, while ordinary stocked ingredients are not NC items.
        if (!Compat.gtInputBusSlotConfig.isPresent()) return;
        for (int index = 0; index < MTEHatchInputBusME.SLOT_COUNT; index++) {
            final int number = circuitNumber(bus.getSlotConfig(index));
            if (number >= 0) circuits.add(number);
        }
    }

    public static boolean readInterfaceSuffix(IChatComponent component, IntSet circuits, ObjectList<ItemStack> items) {
        if (Compat.gtGhostCircuitSuffix.isPresent() && component instanceof ChatComponentGhostCircuitSuffix ghost) {
            if (ghost.circuitNumbers != null) circuits.addAll(ghost.circuitNumbers);
            return true;
        }
        if (Compat.gtNonConsumedItemsSuffix.isPresent()
            && component instanceof ChatComponentNonConsumedItemsSuffix nc) {
            if (nc.items != null) {
                for (ItemStack stack : nc.items) addInterfaceItem(stack, circuits, items);
            }
            return true;
        }
        return false;
    }

    private static void addInterfaceItem(ItemStack stack, IntSet circuits, ObjectList<ItemStack> items) {
        if (stack == null || stack.getItem() == null) return;
        // Both the manual slot and the provider's NC list may contain a physical programmed circuit.
        final int number = circuitNumber(stack);
        if (number >= 0 && Compat.gtGhostCircuitSuffix.isPresent()) {
            circuits.add(number);
            return;
        }
        for (ItemStack previous : items) {
            if (previous.isItemEqual(stack) && ItemStack.areItemStackTagsEqual(previous, stack)) return;
        }
        items.add(stack.copy());
    }

    private static int circuitNumber(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return -1;
        if (Mods.PROGRAMMABLE_HATCHES.isModLoaded()) stack = PHUtil.unwrapCircuit(stack);
        if (stack == null || !(stack.getItem() instanceof ItemIntegratedCircuit)) return -1;
        // GT stores the comparison mode in the high byte. Zero is a valid physical configuration.
        final int number = stack.getItemDamage() & 0xff;
        return number <= CircuitMask.MAX_CIRCUIT ? number : -1;
    }

    public static IChatComponent createInterfaceSuffix(IntSet circuits, ObjectList<ItemStack> items) {
        final IChatComponent ghost = circuits.isEmpty() ? null
            : new ChatComponentGhostCircuitSuffix(new IntArrayList(circuits));
        if (items.isEmpty()) return ghost;
        final IChatComponent nc = new ChatComponentNonConsumedItemsSuffix(items);
        return ghost == null ? nc : ghost.appendSibling(nc);
    }

    @SideOnly(Side.CLIENT)
    public static boolean isDataStick() {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        ItemStack dataStick = player.inventory.getItemStack();
        return ItemList.Tool_DataStick.isStackEqual(dataStick, false, true);
    }

    @SideOnly(Side.CLIENT)
    public static InterfaceNonConsumedItemSuffix appendRecipeFilters(String name, GTNEIDefaultHandler recipe,
        int recipeIndex, ObjectList<OrderStack<?>> in, boolean poolQuery) {
        if (Mods.PROGRAMMABLE_HATCHES.isModLoaded()
            && getConfigValue(ButtonConstants.DUAL_INTERFACE_TERMINAL_FILL_CIRCUIT)
            && PHUtil.isProgrammingToolkitEnabled()) {
            return new InterfaceNonConsumedItemSuffix(poolQuery ? name + " " + CircuitMask.ANY_TOKEN : name);
        }

        boolean hasZeroSizeInput = false;
        for (OrderStack<?> stack : in) {
            if (stack.getStack() instanceof ItemStack is && is.stackSize == 0) {
                hasZeroSizeInput = true;
                break;
            }
        }

        Set<String> nonConsumedTokens = new ObjectLinkedOpenHashSet<>();
        ObjectImmutableList<ItemStack> required = ObjectImmutableList.of();
        boolean matchNBT = false;
        if (hasZeroSizeInput && Compat.hasGTNonConsumedDisplay()) {
            try {
                required = collectNonConsumedItems(recipe, in);
                for (ItemStack stack : required) {
                    nonConsumedTokens.add(CommonBaseMetaTileEntity.getShortItemDisplayName(stack));
                }
                if (poolQuery && !required.isEmpty()
                    && recipeIndex >= 0
                    && recipeIndex < recipe.arecipes.size()
                    && recipe.arecipes.get(recipeIndex) instanceof GTNEIDefaultHandler.CachedDefaultRecipe cached) {
                    matchNBT = cached.mRecipe.isNBTSensitive;
                }
            } catch (LinkageError ignored) {
                // Some GT versions expose the display interface but lack its helper methods.
                nonConsumedTokens.clear();
                required = ObjectImmutableList.of();
            }
        }

        final boolean appendCircuit = getConfigValue(ButtonConstants.DUAL_INTERFACE_TERMINAL_APPEND_CIRCUIT_DAMAGE);
        final int circuit = appendCircuit ? getRecipeCircuit(in, poolQuery) : 0;
        final StringBuilder suggestion = new StringBuilder(name);
        if (poolQuery) {
            suggestion.append(' ')
                .append(CircuitMask.PREFIX);
            if (!appendCircuit || (circuit == 0 && !nonConsumedTokens.isEmpty())) {
                suggestion.append(CircuitMask.ANY_SUFFIX);
            } else {
                suggestion.append(circuit);
            }
        } else if (appendCircuit && circuit > 0) {
            suggestion.append(' ')
                .append(circuit);
        }

        if (!nonConsumedTokens.isEmpty()
            && getConfigValue(ButtonConstants.DUAL_INTERFACE_TERMINAL_APPEND_NON_CONSUMED_ITEMS)) {
            final String query = suggestion.toString();
            for (String token : nonConsumedTokens) {
                suggestion.append(' ')
                    .append(token);
            }
            if (poolQuery && !required.isEmpty()) {
                return new InterfaceNonConsumedItemSuffix(suggestion.toString(), query, required, matchNBT);
            }
        }

        return new InterfaceNonConsumedItemSuffix(suggestion.toString());
    }

    public static void setDataStick(int x, int y, int z, EntityPlayer player, World w) {
        TileEntity tile = w.getTileEntity(x, y, z);
        if (tile instanceof BaseMetaTileEntity bmte && bmte.getMetaTileEntity() instanceof IInterfaceViewable) {
            ItemStack dataStick = player.inventory.getItemStack();
            if (ItemList.Tool_DataStick.isStackEqual(dataStick, false, true)) {
                NBTTagCompound tag = new NBTTagCompound();
                tag.setString("type", "CraftingInputBuffer");
                tag.setInteger("x", x);
                tag.setInteger("y", y);
                tag.setInteger("z", z);
                dataStick.setTagCompound(tag);
                dataStick
                    .setStackDisplayName("Crafting Input Buffer Link Data Stick (" + x + ", " + y + ", " + z + ")");
                player.addChatMessage(Messages.data_stick_link_saved.toChat());
                SPacketMEItemInvUpdate packet = new SPacketMEItemInvUpdate(UPDATE_PLAYER_ITEM);
                packet.appendItem(AEItemStack.create(dataStick));
                AE2Thing.proxy.netHandler.sendTo(packet, (EntityPlayerMP) player);
            }
        }
    }

    public static boolean isHatchItem(ItemStack item) {
        if (item != null && item.getItem() instanceof ItemMachines) {
            return ItemMachines.getMetaTileEntity(item) instanceof MTEHatch;
        }
        return false;
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean isIntegratedCircuit(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return false;
        if (!Compat.hasGTIntegratedCircuit()) return false;
        return GTUtility.isAnyIntegratedCircuit(stack);
    }

    public static boolean isCircuitBoard(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return false;
        for (int id : OreDictionary.getOreIDs(stack)) {
            if (CIRCUIT_BOARD_ORES.contains(id)) return true;
        }
        return false;
    }

    public static boolean isUniversalCircuitBoard(ItemStack stack) {
        if (!isCircuitBoard(stack)) return false;
        final GameRegistry.UniqueIdentifier id = GameRegistry.findUniqueIdentifierFor(stack.getItem());
        return id != null && Mods.CORE_MOD.getID()
            .equals(id.modId) && UNIVERSAL_CIRCUIT_BOARDS.contains(id.name);
    }

    public static boolean isPlainCircuit(ItemStack stack) {
        return isCircuitBoard(stack) && !isUniversalCircuitBoard(stack);
    }

    public static ItemStack getIngot(String materialName, int amount) {
        final Materials material = Materials.get(materialName);
        if (material == Materials._NULL) return null;
        return material.getIngots(amount);
    }

    public static ItemStack unifyStack(ItemStack stack) {
        try {
            final ItemStack unified = GTOreDictUnificator.setStack(stack);
            if (unified != null) return unified;
        } catch (Throwable ignored) {}
        return stack;
    }

    private static int getRecipeCircuit(ObjectList<OrderStack<?>> in, boolean includeConsumed) {
        int circuit = 0;
        for (OrderStack<?> order : in) {
            if (!(order.getStack() instanceof ItemStack stack) || (!includeConsumed && stack.stackSize != 0)
                || !isIntegratedCircuit(stack)) {
                continue;
            }
            final int damage = stack.getItemDamage();
            if (damage > 0 && damage <= CircuitMask.MAX_CIRCUIT) {
                circuit = Math.max(circuit, damage);
            }
        }
        return circuit;
    }

    private static ObjectImmutableList<ItemStack> collectNonConsumedItems(IRecipeHandler recipe,
        ObjectList<OrderStack<?>> in) {
        RecipeCategory category = RecipeCategory.ALL_RECIPE_CATEGORIES.get(recipe.getOverlayIdentifier());
        RecipeMap<?> map = category != null ? category.recipeMap : null;

        return in.stream()
            .map(OrderStack::getStack)
            .filter(ItemStack.class::isInstance)
            .map(ItemStack.class::cast)
            .filter(
                stack -> stack.stackSize == 0 && !isIntegratedCircuit(stack)
                    && INonConsumedItemDisplay.isDisplayableItem(map, stack))
            .map(ItemStack::copy)
            .collect(ObjectImmutableList.toList());
    }

    private record RecipeMapMethod(Method method) {}
}
