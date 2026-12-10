package com.asdflj.ae2thing.integration.enderio;

import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

import com.asdflj.ae2thing.inventory.gui.ExternalGuiSupport;

import crazypants.enderio.EnderIO;
import crazypants.enderio.machine.AbstractMachineBlock;
import crazypants.enderio.machine.capbank.ContainerCapBank;
import crazypants.enderio.machine.gui.ContainerEnderTileEntity;
import crazypants.enderio.machine.gui.IContainerWithTileEntity;

public final class EnderIOGuiSupport {

    private EnderIOGuiSupport() {}

    public static void register() {
        ExternalGuiSupport.register(ContainerEnderTileEntity.class, (player, container) -> {
            if (!(container instanceof IContainerWithTileEntity holder)) return null;

            final TileEntity tile = holder.getTileEntity();
            if (tile == null) return null;

            if (tile.getBlockType() instanceof AbstractMachineBlock<?> block) {
                return ExternalGuiSupport.primary(
                    tile,
                    player,
                    mp -> block.openGui(
                        tile.getWorldObj(),
                        tile.xCoord,
                        tile.yCoord,
                        tile.zCoord,
                        mp,
                        ForgeDirection.UNKNOWN.ordinal()));
            }

            if (container instanceof ContainerCapBank) {
                return ExternalGuiSupport.primary(
                    tile,
                    player,
                    mp -> mp.openGui(EnderIO.instance, 142, tile.getWorldObj(), tile.xCoord, tile.yCoord, tile.zCoord));
            }

            return null;
        });
    }
}
