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
                        output.accept(ModItems.SPARE_CORE.get());
                        output.accept(ModItems.NEURAL_CIRCUIT.get());
                        output.accept(ModItems.ENERGY_CRYSTAL.get());
                        output.accept(ModItems.SHELL_CONSTRUCTOR.get());
                        output.accept(ModItems.SHELL_STORAGE.get());
                        output.accept(ModItems.SPARE_GENERATOR.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }
}
