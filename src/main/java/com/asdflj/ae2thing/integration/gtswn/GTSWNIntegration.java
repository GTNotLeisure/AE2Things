package com.asdflj.ae2thing.integration.gtswn;

import net.minecraft.item.ItemStack;

import com.asdflj.ae2thing.integration.Mods;
import com.miaokatze.gtswn.common.assembly.MatrixAssemblyMember;

import cpw.mods.fml.common.Optional;
import gregtech.common.blocks.ItemMachines;

public final class GTSWNIntegration {

    private static final String MODID = "gtswn";

    private GTSWNIntegration() {}

    public static boolean isSharedMatrixAlias(ItemStack rep, boolean terminalVisible) {
        return !terminalVisible && Mods.GTSWN.isModLoaded() && isMatrixAssemblyPort(rep);
    }

    @Optional.Method(modid = MODID)
    private static boolean isMatrixAssemblyPort(ItemStack rep) {
        return rep != null && rep.getItem() instanceof ItemMachines
            && ItemMachines.getMetaTileEntity(rep) instanceof MatrixAssemblyMember;
    }
}
