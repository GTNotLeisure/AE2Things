package com.asdflj.ae2thing.client;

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
}
