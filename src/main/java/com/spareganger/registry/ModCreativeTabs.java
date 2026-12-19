package com.spareganger.registry;

import com.spareganger.Spareganger;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Spareganger.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + Spareganger.MOD_ID + ".main"))
                    .icon(() -> ModItems.SPARE_CORE.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        // Matériaux
                        output.accept(ModItems.DEEPSLATE_DOPPELGANGER_ORE.get());
                        output.accept(ModItems.RAW_DOPPELGANGER.get());
                        output.accept(ModItems.DOPPELGANGER_INGOT.get());
                        output.accept(ModItems.DOPPELGANGER_BLOCK.get());
                        output.accept(ModItems.BIOLOGICAL_GEL_BUCKET.get());
                        // Composants
                        output.accept(ModItems.UNKNOWN_CIRCUIT.get());
                        output.accept(ModItems.NEURAL_CIRCUIT.get());
                        output.accept(ModItems.ENERGY_CRYSTAL.get());
                        output.accept(ModItems.SPARE_CORE.get());
                        // Extraction de Cores
                        output.accept(ModItems.EXTRACTION_MODULE.get());
                        output.accept(ModItems.CORE_EXTRACTOR.get());
                        ModItems.CORES.values().forEach(core -> output.accept(core.get()));
                        // Outils de conception
                        output.accept(ModItems.GENETIC_SAMPLER.get());
                        output.accept(ModItems.SHELL_REMOTE.get());
                        output.accept(ModItems.SPIRIT_KEY.get());
                        // Décoration de laboratoire
                        ModDecor.ITEMS.forEach(item -> output.accept(item.get()));
                        // Machines
                        output.accept(ModItems.INCUBATOR.get());
                        output.accept(ModItems.CLONE_STORAGE.get());
                        output.accept(ModItems.CHAMBER.get());
                        output.accept(ModItems.SPARE_GENERATOR.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }
}
