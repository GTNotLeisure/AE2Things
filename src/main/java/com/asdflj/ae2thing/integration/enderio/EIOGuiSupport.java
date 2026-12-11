package com.asdflj.ae2thing.integration.enderio;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.asdflj.ae2thing.inventory.gui.ExternalGuiSupport;

import crazypants.enderio.EnderIO;
import crazypants.enderio.GuiHandler;
import crazypants.enderio.conduit.gui.ExternalConnectionContainer;
import crazypants.enderio.machine.AbstractMachineBlock;
import crazypants.enderio.machine.ContainerNoInv;
import crazypants.enderio.machine.capbank.ContainerCapBank;
import crazypants.enderio.machine.enchanter.ContainerEnchanter;
import crazypants.enderio.machine.gui.ContainerEnderTileEntity;
import crazypants.enderio.machine.gui.IContainerWithTileEntity;

public final class EIOGuiSupport {

    private EIOGuiSupport() {}

    public static void register() {
        ExternalGuiSupport.register(ExternalConnectionContainer.class, (player, container) -> {
            if (!(container instanceof ExternalConnectionContainer connection)) return null;

            final TileEntity tile = connection.getTileEntity();
            final ForgeDirection side = connection.getDirection();
            if (tile == null || side == null || side == ForgeDirection.UNKNOWN) return null;

            final int guiId = GuiHandler.GUI_ID_EXTERNAL_CONNECTION_BASE + side.ordinal();
            return ExternalGuiSupport.primary(tile, player, mp -> {
                final World world = mp.worldObj;
                final int x = tile.xCoord;
                final int y = tile.yCoord;
                final int z = tile.zCoord;
                if (world == tile.getWorldObj() && world.blockExists(x, y, z) && world.getTileEntity(x, y, z) == tile) {
                    mp.openGui(EnderIO.instance, guiId, world, x, y, z);
                }
            });
        });

        ExternalGuiSupport.register(ContainerEnderTileEntity.class, (player, container) -> {
            if (!(container instanceof IContainerWithTileEntity holder)) return null;

            final TileEntity tile = holder.getTileEntity();
            if (tile == null) return null;

            if (tile.getBlockType() instanceof AbstractMachineBlock<?>block) {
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

            if (container instanceof ContainerEnchanter) {
                return ExternalGuiSupport.primary(
                    tile,
                    player,
                    mp -> mp.openGui(EnderIO.instance, 91, tile.getWorldObj(), tile.xCoord, tile.yCoord, tile.zCoord));
            }

            return null;
        });

        ExternalGuiSupport.register(ContainerNoInv.class, (player, container) -> {
            if (!(container instanceof IContainerWithTileEntity holder)) return null;

            final TileEntity tile = holder.getTileEntity();
            if (tile == null) return null;

            return ExternalGuiSupport.primary(
                tile,
                player,
                mp -> mp.openGui(EnderIO.instance, 98, tile.getWorldObj(), tile.xCoord, tile.yCoord, tile.zCoord));
        });
    }
}
