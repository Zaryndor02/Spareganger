package com.spareganger.registry;

import com.spareganger.Spareganger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModFluids {
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(BuiltInRegistries.FLUID, Spareganger.MOD_ID);

    public static final DeferredHolder<Fluid, FlowingFluid> BIOLOGICAL_GEL_SOURCE =
            FLUIDS.register("biological_gel", () -> new BaseFlowingFluid.Source(ModFluids.BIOLOGICAL_GEL_PROPERTIES));

    public static final DeferredHolder<Fluid, FlowingFluid> BIOLOGICAL_GEL_FLOWING =
            FLUIDS.register("flowing_biological_gel", () -> new BaseFlowingFluid.Flowing(ModFluids.BIOLOGICAL_GEL_PROPERTIES));

    /** Pas de conversion en source : un lac se vide au fur et à mesure qu'on le récolte. */
    public static final BaseFlowingFluid.Properties BIOLOGICAL_GEL_PROPERTIES = new BaseFlowingFluid.Properties(
            ModFluidTypes.BIOLOGICAL_GEL, BIOLOGICAL_GEL_SOURCE, BIOLOGICAL_GEL_FLOWING)
            .block(ModBlocks.BIOLOGICAL_GEL)
            .bucket(ModItems.BIOLOGICAL_GEL_BUCKET)
            .slopeFindDistance(2)
            .levelDecreasePerBlock(2)
            .tickRate(15);

    private ModFluids() {
    }
}
