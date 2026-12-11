package com.asdflj.ae2thing.integration.thaumicenergistics;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;

import com.asdflj.ae2thing.coremod.mixin.thE.AccessorContainerDistillationPatternEncoder;
import com.asdflj.ae2thing.coremod.mixin.thE.AccessorContainerEssentiaVibrationChamber;
import com.asdflj.ae2thing.coremod.mixin.thE.AccessorContainerKnowledgeInscriber;
import com.asdflj.ae2thing.inventory.gui.ExternalGuiSupport;

import appeng.container.PrimaryGui;
import thaumicenergistics.common.ThEGuiHandler;
import thaumicenergistics.common.container.ContainerArcaneAssembler;
import thaumicenergistics.common.container.ContainerDistillationPatternEncoder;
import thaumicenergistics.common.container.ContainerEssentiaVibrationChamber;
import thaumicenergistics.common.container.ContainerKnowledgeInscriber;

public final class ThaumicEnergisticsGuiSupport {

    public static void register() {
        ExternalGuiSupport.register(ContainerArcaneAssembler.class, (player, container) -> {
            ContainerArcaneAssembler assembler = (ContainerArcaneAssembler) container;
            return primary(assembler.assembler, player, ThEGuiHandler.ARCANE_ASSEMBLER_ID);
        });

        ExternalGuiSupport.register(ContainerKnowledgeInscriber.class, (player, container) -> {
            TileEntity tile = ((AccessorContainerKnowledgeInscriber) container).ae2t$getTile();
            return primary(tile, player, ThEGuiHandler.KNOWLEDGE_INSCRIBER);
        });

        ExternalGuiSupport.register(ContainerEssentiaVibrationChamber.class, (player, container) -> {
            TileEntity tile = ((AccessorContainerEssentiaVibrationChamber) container).ae2t$getTile();
            return primary(tile, player, ThEGuiHandler.ESSENTIA_VIBRATION_CHAMBER);
        });

        ExternalGuiSupport.register(ContainerDistillationPatternEncoder.class, (player, container) -> {
            TileEntity tile = ((AccessorContainerDistillationPatternEncoder) container).ae2t$getTile();
            return primary(tile, player, ThEGuiHandler.DISTILLATION_ENCODER);
        });
    }

    private static PrimaryGui primary(TileEntity tile, EntityPlayerMP player, int guiId) {
        if (tile == null) return null;

        return ExternalGuiSupport.primary(
            tile,
            player,
            mp -> ThEGuiHandler.launchGui(guiId, mp, tile.getWorldObj(), tile.xCoord, tile.yCoord, tile.zCoord));
    }
}
