package com.spareganger.registry;

import com.spareganger.Spareganger;
import com.spareganger.block.PodBlock;
import com.spareganger.block.SpareGeneratorBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Spareganger.MOD_ID);

    // --- Machines ---

    /** Machine de fabrication : le clone y est créé. */
    public static final DeferredBlock<PodBlock> INCUBATOR =
            BLOCKS.registerBlock("incubator", PodBlock::new, machine().noOcclusion());

    /** Machine de stockage : conserve les clones inactifs. */
    public static final DeferredBlock<PodBlock> CLONE_STORAGE =
            BLOCKS.registerBlock("clone_storage", PodBlock::new, machine().noOcclusion());

    /** Chambre : l'endroit où le joueur laisse son véritable corps. */
    public static final DeferredBlock<PodBlock> CHAMBER =
            BLOCKS.registerBlock("chamber", PodBlock::new, machine().noOcclusion());

    /** Source d'énergie : alimente les machines. */
    public static final DeferredBlock<SpareGeneratorBlock> SPARE_GENERATOR =
            BLOCKS.registerBlock("spare_generator", SpareGeneratorBlock::new, machine().lightLevel(state -> 7));

    // --- Doppelganger ---

    public static final DeferredBlock<DropExperienceBlock> DEEPSLATE_DOPPELGANGER_ORE =
            BLOCKS.registerBlock("deepslate_doppelganger_ore",
                    properties -> new DropExperienceBlock(UniformInt.of(3, 7), properties),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_DIAMOND_ORE));

    public static final DeferredBlock<Block> DOPPELGANGER_BLOCK =
            BLOCKS.registerSimpleBlock("doppelganger_block", BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops());

    // --- Liquide ---

    public static final DeferredBlock<LiquidBlock> BIOLOGICAL_GEL =
            BLOCKS.registerBlock("biological_gel",
                    properties -> new LiquidBlock(ModFluids.BIOLOGICAL_GEL_SOURCE.get(), properties),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                            .mapColor(MapColor.COLOR_LIGHT_GREEN)
                            .lightLevel(state -> 4));

    private static BlockBehaviour.Properties machine() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(3.5F, 6.0F)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops();
    }

    private ModBlocks() {
    }
}
