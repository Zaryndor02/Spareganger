package com.spareganger.registry;

import com.spareganger.Spareganger;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Spareganger.MOD_ID);

    /** Machine de fabrication : fabriquera les coquilles. */
    public static final DeferredBlock<Block> SHELL_CONSTRUCTOR =
            BLOCKS.registerSimpleBlock("shell_constructor", machine());

    /** Machine de stockage : conservera les coquilles inactives. */
    public static final DeferredBlock<Block> SHELL_STORAGE =
            BLOCKS.registerSimpleBlock("shell_storage", machine());

    /** Source d'énergie : alimentera les machines. */
    public static final DeferredBlock<Block> SPARE_GENERATOR =
            BLOCKS.registerSimpleBlock("spare_generator", machine().lightLevel(state -> 7));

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
