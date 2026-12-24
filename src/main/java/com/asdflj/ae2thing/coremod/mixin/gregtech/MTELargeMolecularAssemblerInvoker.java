package com.asdflj.ae2thing.coremod.mixin.gregtech;

import java.util.List;
import java.util.function.BiFunction;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import gregtech.common.tileentities.machines.multi.MTELargeMolecularAssembler;

@SuppressWarnings("UnusedMixin")
@Mixin(MTELargeMolecularAssembler.class)
public interface MTELargeMolecularAssemblerInvoker {

    @Invoker(value = "withAeJobs", remap = false)
    boolean ae2t$withAeJobs(BiFunction<ItemStack, List<List<ItemStack>>, Boolean> action);
}
