package com.asdflj.ae2thing.common.block;

import static net.minecraft.client.gui.GuiScreen.isShiftKeyDown;

import java.util.List;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.asdflj.ae2thing.client.localization.Tooltips;
import com.asdflj.ae2thing.common.item.BaseItemBlock;
import com.asdflj.ae2thing.common.tabs.AE2ThingTabs;
import com.asdflj.ae2thing.common.tile.TileGlobalFluidPacketDecoder;
import com.asdflj.ae2thing.inventory.InventoryHandler;
import com.asdflj.ae2thing.inventory.gui.GuiType;
import com.asdflj.ae2thing.loader.IRegister;
import com.asdflj.ae2thing.util.BlockPos;
import com.asdflj.ae2thing.util.NameConst;
import com.glodblock.github.util.RenderUtil;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockGlobalFluidPacketDecoder extends BaseTileBlock implements IRegister<BlockGlobalFluidPacketDecoder> {

    public BlockGlobalFluidPacketDecoder() {
        super(Material.iron);
        this.setBlockName(NameConst.BLOCK_GLOBAL_FLUID_PACKET_DECODER);
        this.setBlockTextureName("ae2fc:fluid_packet_decoder");
        setFullBlock(true);
        setOpaque(true);
        setTileEntity(TileGlobalFluidPacketDecoder.class);
    }

    public void setOpaque(boolean opaque) {
        this.isOpaque = opaque;
    }

    public void setFullBlock(boolean full) {
        this.isFullSize = full;
    }

    @Override
    public BlockGlobalFluidPacketDecoder register() {
        GameRegistry.registerBlock(this, BaseItemBlock.class, NameConst.BLOCK_GLOBAL_FLUID_PACKET_DECODER);
        GameRegistry
            .registerTileEntity(TileGlobalFluidPacketDecoder.class, NameConst.BLOCK_GLOBAL_FLUID_PACKET_DECODER);
        setCreativeTab(AE2ThingTabs.INSTANCE);
        return this;
    }

    @Override
    public boolean onActivated(World world, int x, int y, int z, EntityPlayer player, int facing, float hitX,
        float hitY, float hitZ) {
        if (player.isSneaking()) {
            return false;
        }
        final TileGlobalFluidPacketDecoder tile = getTileEntity(world, x, y, z);
        if (tile != null) {
            if (!world.isRemote) {
                InventoryHandler.openGui(
                    player,
                    world,
                    new BlockPos(x, y, z),
                    ForgeDirection.getOrientation(facing),
                    GuiType.GLOBAL_FLUID_PACKET_DECODER);
            }
            return true;
        }
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack itemStack, EntityPlayer player, List<String> toolTip,
        boolean advancedToolTips) {
        if (isShiftKeyDown()) {
            toolTip.addAll(RenderUtil.listFormattedStringToWidth(Tooltips.global_fluid_packet_decoder_desc.getLocal()));
        } else {
            toolTip.add(Tooltips.shift_for_more.getLocal());
        }
    }
}
