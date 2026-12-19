package com.spareganger.registry;

import com.spareganger.Spareganger;
import com.spareganger.block.entity.PodBlockEntity;
import com.spareganger.block.entity.SpareGeneratorBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Spareganger.MOD_ID);

    /** Cabine (Incubateur, Stockage de clones, Chambre) : contient un clone. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PodBlockEntity>> POD =
            BLOCK_ENTITIES.register("pod", () -> BlockEntityType.Builder.of(PodBlockEntity::new,
                    ModBlocks.INCUBATOR.get(), ModBlocks.CLONE_STORAGE.get(), ModBlocks.CHAMBER.get()).build(null));

    /** Générateur de secours : brûle des cristaux d'énergie. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SpareGeneratorBlockEntity>> GENERATOR =
            BLOCK_ENTITIES.register("spare_generator", () -> BlockEntityType.Builder.of(
                    SpareGeneratorBlockEntity::new, ModBlocks.SPARE_GENERATOR.get()).build(null));

    private ModBlockEntities() {
    }
}
