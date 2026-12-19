package com.spareganger;

import com.mojang.logging.LogUtils;
import com.spareganger.registry.ModBlocks;
import com.spareganger.registry.ModBlockEntities;
import com.spareganger.registry.ModCreativeTabs;
import com.spareganger.registry.ModDataComponents;
import com.spareganger.registry.ModDecor;
import com.spareganger.registry.ModFluidTypes;
import com.spareganger.registry.ModFluids;
import com.spareganger.registry.ModItems;
import com.spareganger.worldgen.ModFeatures;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(Spareganger.MOD_ID)
public class Spareganger {
    public static final String MOD_ID = "spareganger";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Spareganger(IEventBus modEventBus) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModFluidTypes.FLUID_TYPES.register(modEventBus);
        ModFluids.FLUIDS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        modEventBus.addListener(com.spareganger.energy.ModCapabilities::register);
        ModDataComponents.COMPONENTS.register(modEventBus);
        ModDecor.init();
        ModCreativeTabs.TABS.register(modEventBus);
        ModFeatures.FEATURES.register(modEventBus);

        LOGGER.info("Spareganger chargé : votre vie de secours est prête.");
    }
}
