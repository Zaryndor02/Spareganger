package com.spareganger.registry;

import com.spareganger.Spareganger;
import com.spareganger.shell.DnaOwner;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Spareganger.MOD_ID);

    /** À qui appartient l'ADN d'un échantillon. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DnaOwner>> DNA_OWNER =
            COMPONENTS.register("dna_owner", () -> DataComponentType.<DnaOwner>builder()
                    .persistent(DnaOwner.CODEC)
                    .networkSynchronized(DnaOwner.STREAM_CODEC)
                    .build());

    private ModDataComponents() {
    }
}
