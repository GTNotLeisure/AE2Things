package com.asdflj.ae2thing.util.enhancedsearch;

import java.lang.reflect.Field;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

import com.asdflj.ae2thing.util.GTUtil;
import com.asdflj.ae2thing.util.target.LoadedTiles;

import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatch;
import gregtech.api.recipe.RecipeMap;

final class GTInterfaceTarget {

    private static Field ownerField;

    private GTInterfaceTarget() {}

    static TileEntity baseTile(Object machine) {
        if (machine instanceof IMetaTileEntity meta && meta.getBaseMetaTileEntity() instanceof TileEntity tile) {
            return tile;
        }
        return null;
    }

    static Object machine(TileEntity tile) {
        if (tile instanceof IGregTechTileEntity gt) {
            final IMetaTileEntity machine = gt.getMetaTileEntity();
            if (machine != null) return machine;
        }
        return tile;
    }

    static ResolvedTarget resolveTarget(TileEntity tile) {
        if (!(tile instanceof IGregTechTileEntity gregTechTile)) return null;
        final World world = tile.getWorldObj();
        if (world == null || world.provider == null) return null;

        final IMetaTileEntity machine = gregTechTile.getMetaTileEntity();
        final String directMapId = mapIdOf(machine);
        if (directMapId != null) {
            return new ResolvedTarget(world.provider.dimensionId, tile.xCoord, tile.yCoord, tile.zCoord, directMapId);
        }

        if (!(machine instanceof MTEHatch hatch)) return null;

        final ChunkCoordinates owner;
        try {
            Field field = ownerField;
            if (field == null) {
                field = MTEHatch.class.getDeclaredField("ae2CraftingIconOwner");
                field.setAccessible(true);
                ownerField = field;
            }
            owner = (ChunkCoordinates) field.get(hatch);
        } catch (Throwable ignored) {
            return null;
        }
        if (owner == null) return null;

        final TileEntity controllerTile = LoadedTiles.getLoadedTileEntity(world, owner.posX, owner.posY, owner.posZ);
        if (!(controllerTile instanceof IGregTechTileEntity gregTechController)) return null;

        final String ownerMapId = mapIdOf(gregTechController.getMetaTileEntity());
        if (ownerMapId == null) return null;
        return new ResolvedTarget(world.provider.dimensionId, owner.posX, owner.posY, owner.posZ, ownerMapId);
    }

    private static String mapIdOf(IMetaTileEntity machine) {
        final RecipeMap<?> active = GTUtil.getRecipeMap(machine);
        return active == null || active.unlocalizedName.isEmpty() ? null : active.unlocalizedName;
    }
}
