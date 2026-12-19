package com.spareganger.worldgen;

import com.spareganger.Spareganger;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, Spareganger.MOD_ID);

    public static final DeferredHolder<Feature<?>, DiamondCompanionFeature> DIAMOND_COMPANION =
            FEATURES.register("diamond_companion",
                    () -> new DiamondCompanionFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, GelLakeFeature> GEL_LAKE =
            FEATURES.register("gel_lake",
                    () -> new GelLakeFeature(NoneFeatureConfiguration.CODEC));

    private ModFeatures() {
    }
}
