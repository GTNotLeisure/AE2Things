package com.asdflj.ae2thing.client;

import net.minecraft.client.renderer.Tessellator;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;

import com.asdflj.ae2thing.api.CustomPrimaryGuiRenderer;
import com.asdflj.ae2thing.client.gui.PlayerHeadIconRenderer;
import com.asdflj.ae2thing.client.gui.VillagerHeadIconRenderer;
import com.asdflj.ae2thing.client.textures.BlockTexture;
import com.asdflj.ae2thing.client.textures.ItemTexture;
import com.asdflj.ae2thing.integration.Mods;
import com.asdflj.ae2thing.integration.enderio.EIOConduitTabRestore;
import com.asdflj.ae2thing.integration.enderio.EIOHelper;
import com.asdflj.ae2thing.nei.WirelessQuickOrder;
import com.asdflj.ae2thing.util.NameConst;

import appeng.api.util.AEColor;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class ClientHelper {

    @SubscribeEvent
    public void updateTextureSheet(final TextureStitchEvent.Pre ev) {
        if (ev.map.getTextureType() == 0) {
            for (int i = 0; i < AEColor.values().length; i++) {
                BlockTexture.registerIcon(
                    ev.map,
                    NameConst.BLOCK_WIRELESS_DISTRIBUTOR,
                    NameConst.RES_KEY + "wireless_distributor/side_on" + i);
                BlockTexture.registerIcon(
                    ev.map,
                    NameConst.BLOCK_WIRELESS_DISTRIBUTOR,
                    NameConst.RES_KEY + "wireless_distributor/side_off" + i,
                    false);
            }

            for (final BlockTexture cb : BlockTexture.values()) {
                cb.registerIcon(ev.map);
            }
        }
        if (ev.map.getTextureType() == 1) {
            for (final ItemTexture cb : ItemTexture.values()) {
                cb.registerIcon(ev.map);
            }
        }
    }

    public static void register() {
        ClientHelper handler = new ClientHelper();
        MinecraftForge.EVENT_BUS.register(handler);
        FMLCommonHandler.instance()
            .bus()
            .register(handler);

        CustomPrimaryGuiRenderer.register(new VillagerHeadIconRenderer());
        CustomPrimaryGuiRenderer.register(new PlayerHeadIconRenderer());

        if (Mods.ENDER_IO.isModLoaded()) {
            CustomPrimaryGuiRenderer.register(EIOHelper.INSTANCE);
            MinecraftForge.EVENT_BUS.register(new EIOConduitTabRestore());
        }

        if (Mods.NOT_ENOUGH_ITEMS.isModLoaded()) {
            MinecraftForge.EVENT_BUS.register(new WirelessQuickOrder());
        }

        CustomPrimaryGuiRenderer.seal();
    }

    @SuppressWarnings("SameParameterValue")
    public static void drawIcon(int x, int y, int u, int v, int width, int height, float zLevel) {
        final float scale = 1.0F / 8.0F;
        final Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(x, y + height, zLevel, u * scale, (v + height) * scale);
        tessellator.addVertexWithUV(x + width, y + height, zLevel, (u + width) * scale, (v + height) * scale);
        tessellator.addVertexWithUV(x + width, y, zLevel, (u + width) * scale, v * scale);
        tessellator.addVertexWithUV(x, y, zLevel, u * scale, v * scale);
        tessellator.draw();
    }
}
