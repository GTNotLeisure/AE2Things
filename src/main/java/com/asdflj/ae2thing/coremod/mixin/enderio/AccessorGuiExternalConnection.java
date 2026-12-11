package com.asdflj.ae2thing.coremod.mixin.enderio;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.enderio.core.api.client.gui.ITabPanel;

import crazypants.enderio.conduit.gui.GuiExternalConnection;

@SuppressWarnings("UnusedMixin")
@Mixin(value = GuiExternalConnection.class, remap = false)
public interface AccessorGuiExternalConnection {

    @Accessor("activeTab")
    int ae2t$getActiveTab();

    @Accessor("activeTab")
    void ae2t$setActiveTab(int tab);

    @Accessor("tabs")
    List<ITabPanel> ae2t$getTabs();
}
