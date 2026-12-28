package com.asdflj.ae2thing.coremod;

import javax.annotation.Nonnull;

import com.asdflj.ae2thing.integration.Compat;
import com.asdflj.ae2thing.integration.Mods;
import com.gtnewhorizon.gtnhmixins.builders.IMixins;
import com.gtnewhorizon.gtnhmixins.builders.MixinBuilder;

public enum Mixins implements IMixins {

    AE(new MixinBuilder()
        .addCommonMixins(
            "ae.AccessorAdaptorIInventory",
            "ae.AccessorContainer",
            "ae.MixinAEBaseContainer",
            "ae.MixinAdaptorDualityInterface",
            "ae.MixinContainerCraftConfirm",
            "ae.MixinContainerInterface",
            "ae.MixinContainerMEMonitorable",
            "ae.MixinContainerPatternTerm",
            "ae.MixinCraftingContext",
            "ae.MixinDualityInterface",
            "ae.MixinPinsHandler",
            "ae.MixinPartPatternTerminal",
            "ae.MixinPatternEncodingHelper",
            "ae.MixinPatternHelper",
            "ae.MixinWirelessPatternTerminalGuiObject",
            "ae.MixinContainerSubGui",
            "ae.MixinCraftingJobV2",
            "ae.MixinGridStorage",
            "ae.MixinGridStorageCache",
            "ae.MixinPacketMonitorableAction",
            "ae.MixinTileChest",
            "ae.MixinTileMolecularAssembler",
            "ae.MixinCraftableItemResolverCraftFromPatternTask",
            "ae.MixinTileDrive",
            "ae.MixinTileIOPort",
            "ae.MixinContainerCraftAmount")
        .addClientMixins(
            "ae.AccessorGuiScrollbar",
            "ae.AccessorAEBaseGuiPins",
            "ae.MixinGuiMEMonitorablePins",
            "ae.MixinGuiImgButtonPins",
            "ae.MixinAEBaseGui",
            "ae.MixinGuiCraftAmount",
            "ae.MixinGuiCraftConfirm",
            "ae.MixinGuiTabButton",
            "ae.MixinGuiMEMonitorableContainerClick",
            "ae.MixinGuiMEMonitorableEntryTooltip",
            "ae.MixinGuiMEMonitorableOutputSelection",
            "ae.MixinGuiContainerAdvancedBlocking",
            "ae.MixinGuiInterface",
            "ae.MixinGuiPatternTerm",
            "ae.MixinItemRepo",
            "ae.MixinVirtualMEMonitorableSlot",
            "ae.MixinVirtualMEPhantomSlot",
            "ae.MixinVirtualMESlot")
        .addRequiredMod(Mods.AE2)
        .setPhase(Phase.LATE)),

    APPBOT_MANA_TOOLTIP(new MixinBuilder().addClientMixins("ae.MixinGuiMEMonitorable")
        .addRequiredMod(Mods.BOTANIA)
        .setPhase(Phase.LATE)),

    AE2_FLUID_CRAFT(new MixinBuilder().addClientMixins("ae2fc.MixinGuiFluidInterface")
        .addRequiredMod(Mods.AE2_FLUID_CRAFT)
        .setPhase(Phase.LATE)),

    ASPECT_RECIPE_INDEX(
        new MixinBuilder().addClientMixins("tc.nei.MixinLoadCraftingRecipes", "tc.nei.MixinTemplateRecipeHandler")
            .addRequiredMod(Mods.ASPECT_RECIPE_INDEX)
            .setPhase(Phase.LATE)),

    BLOCK_RENDERER(new MixinBuilder().addClientMixins("br.MixinBRUtil")
        .addRequiredMod(Mods.BLOCK_RENDERER)
        .setPhase(Phase.LATE)),

    ENDER_IO(new MixinBuilder().addClientMixins("enderio.AccessorGuiExternalConnection")
        .addRequiredMod(Mods.ENDER_IO)
        .setPhase(Phase.LATE)),

    FORESTRY(new MixinBuilder().addCommonMixins("forestry.AccessorContainerTile")
        .addRequiredMod(Mods.FORESTRY)
        .setPhase(Phase.LATE)),

    GREG_TECH(new MixinBuilder()
        .addCommonMixins("gregtech.MixinMTELargeMolecularAssembler", "gregtech.MTELargeMolecularAssemblerInvoker")
        .addRequiredMod(Mods.GREGTECH)
        .setPhase(Phase.LATE)),

    GT_NEVER_RESET(new MixinBuilder().addCommonMixins("gtnr.MixinDireCraftingPatternDetails")
        .addRequiredMod(Mods.GT_NEVER_RESET)
        .setPhase(Phase.LATE)),

    MUI2(new MixinBuilder().addCommonMixins("mui2.MixinGuiManager")
        .addRequiredMod(Mods.MODULAR_UI2)
        .setPhase(Phase.LATE)),

    NEI(new MixinBuilder()
        .addClientMixins(
            "ae.MixinNEICellViewHandler",
            "nei.MixinAbstractSubpanel",
            "nei.MixinBookmarkContainerInfo",
            "nei.MixinGuiContainerManager",
            "nei.MixinGuiOverlayButton",
            "nei.MixinIOverlayHandler",
            "nei.MixinPanelWidget",
            "nei.MixinRecipeInfo",
            "nei.MixinRecipeItemInputHandler")
        .addRequiredMod(Mods.NOT_ENOUGH_ITEMS)
        .setPhase(Phase.LATE)),

    NEI_OUTSIDE_SLOTS(new MixinBuilder().addClientMixins("nei.MixinAEBaseContainerItemsOutsideSlots")
        .addRequiredMod(Mods.NOT_ENOUGH_ITEMS)
        .addRequiredMod(Mods.AE2)
        .setApplyIf(Compat::hasNeiItemsOutsideSlots)
        .setPhase(Phase.LATE)),

    NEI_LEGACY_AUTO_CRAFT(new MixinBuilder().addClientMixins("nei.MixinAutoCraftingManager")
        .addRequiredMod(Mods.NOT_ENOUGH_ITEMS)
        .setApplyIf(() -> !Compat.hasNeiItemsOutsideSlots())
        .setPhase(Phase.LATE)),

    NEOECOAE(
        new MixinBuilder().addCommonMixins("neoecoae.MixinECOCraftingThread", "neoecoae.MixinNativeCraftingPattern")
            .addRequiredMod(Mods.NEOECOAE)
            .setPhase(Phase.LATE)),

    SNL(new MixinBuilder().addCommonMixins("snl.MixinDireCraftingPatternDetails")
        .addRequiredMod(Mods.SNL)
        .setPhase(Phase.LATE)),

    NOT_ENOUGH_ENERGISTICS(
        new MixinBuilder().addCommonMixins("nee.MixinPacketNEIPatternRecipe", "nee.MixinPacketNEIPatternRecipeHandler")
            .addClientMixins("nee.MixinNeeCraftingTerminalHandler", "nee.MixinPacketNEIPatternRecipeClient")
            .addRequiredMod(Mods.NOT_ENOUGH_ENERGISTICS)
            .setPhase(Phase.LATE)),

    THAUMCRAFT(
        new MixinBuilder().addCommonMixins("thaumcraft.MixinTileThaumatorium", "thaumcraft.AccessorArcaneWorkbench")
            .addRequiredMod(Mods.THAUMCRAFT)
            .setPhase(Phase.LATE)),

    THAUMIC_ENERGISTICS(new MixinBuilder()
        .addCommonMixins(
            "thE.AccessorContainerDistillationPatternEncoder",
            "thE.AccessorContainerEssentiaVibrationChamber",
            "thE.AccessorContainerKnowledgeInscriber")
        .addRequiredMod(Mods.THAUMIC_ENERGISTICS)
        .setPhase(Phase.LATE)),

    TINKERS(new MixinBuilder()
        .addCommonMixins(
            "tinkers.AccessorFurnaceContainer",
            "tinkers.AccessorPartCrafterChestContainer",
            "tinkers.AccessorPartCrafterContainer")
        .addRequiredMod(Mods.TINKERS_CONSTRUCT)
        .setPhase(Phase.LATE)),

    TST(new MixinBuilder().addCommonMixins("tst.MixinTST_MegaCraftingCenterActualPattern")
        .addRequiredMod(Mods.TST)
        .setPhase(Phase.LATE)),

    WIRELESS_CRAFTING_TERMINAL(new MixinBuilder().addCommonMixins("wct.MixinRandomUtils")
        .addRequiredMod(Mods.WIRELESS_CRAFTING_TERMINAL)
        .setPhase(Phase.LATE)),

    ;

    private final MixinBuilder builder;

    Mixins(MixinBuilder builder) {
        this.builder = builder;
    }

    @Nonnull
    @Override
    public MixinBuilder getBuilder() {
        return builder;
    }
}
