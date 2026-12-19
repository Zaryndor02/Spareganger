package com.spareganger.registry;

import com.spareganger.Spareganger;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModFluidTypes {
    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, Spareganger.MOD_ID);

    /** Liquide épais, sans dégâts, qui ralentit (voir GelSlowdownHandler). */
    public static final DeferredHolder<FluidType, FluidType> BIOLOGICAL_GEL =
            FLUID_TYPES.register("biological_gel", () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("fluid_type.spareganger.biological_gel")
                    .density(1400)
                    .viscosity(3000)
                    .temperature(300)
                    .lightLevel(4)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));

    private ModFluidTypes() {
    }
}
