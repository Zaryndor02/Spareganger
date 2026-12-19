package com.spareganger.registry;

import com.spareganger.block.FacingDecorBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Blocs de décoration pour construire un laboratoire de clonage. */
public final class ModDecor {
    /** Tous les objets de blocs de décoration (pour l'onglet créatif). */
    public static final List<DeferredItem<BlockItem>> ITEMS = new ArrayList<>();

    // --- Sols et panneaux ---
    public static final DeferredBlock<Block> LAB_FLOOR = simple("lab_floor", metal());
    public static final DeferredBlock<StairBlock> LAB_FLOOR_STAIRS = register("lab_floor_stairs",
            p -> new StairBlock(LAB_FLOOR.get().defaultBlockState(), p), metal());
    public static final DeferredBlock<SlabBlock> LAB_FLOOR_SLAB = register("lab_floor_slab", SlabBlock::new, metal());

    public static final DeferredBlock<Block> HULL_PANEL = simple("hull_panel", metal());
    public static final DeferredBlock<StairBlock> HULL_PANEL_STAIRS = register("hull_panel_stairs",
            p -> new StairBlock(HULL_PANEL.get().defaultBlockState(), p), metal());
    public static final DeferredBlock<SlabBlock> HULL_PANEL_SLAB = register("hull_panel_slab", SlabBlock::new, metal());

    public static final DeferredBlock<Block> DARK_HULL_PANEL = simple("dark_hull_panel", metal());
    public static final DeferredBlock<Block> HULL_VENT = simple("hull_vent", metal());
    public static final DeferredBlock<Block> HAZARD_STRIPES = simple("hazard_stripes", metal());
    public static final DeferredBlock<RotatedPillarBlock> LAB_PIPE =
            register("lab_pipe", RotatedPillarBlock::new, metal());

    // --- Verre et cuves ---
    public static final DeferredBlock<TransparentBlock> REINFORCED_GLASS = register("reinforced_glass", TransparentBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(1.0F, 6.0F));
    public static final DeferredBlock<IronBarsBlock> REINFORCED_GLASS_PANE = register("reinforced_glass_pane",
            IronBarsBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS_PANE).strength(1.0F, 6.0F));
    public static final DeferredBlock<TransparentBlock> GEL_TANK = register("gel_tank", TransparentBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(1.0F, 6.0F).lightLevel(state -> 5));

    // --- Lumières ---
    public static final DeferredBlock<Block> LAB_LAMP = simple("lab_lamp", metal().lightLevel(state -> 15));
    public static final DeferredBlock<Block> LIGHT_PANEL = simple("light_panel", metal().lightLevel(state -> 13));

    // --- Équipement ---
    public static final DeferredBlock<FacingDecorBlock> LAB_CONSOLE =
            register("lab_console", FacingDecorBlock::new, metal());
    public static final DeferredBlock<FacingDecorBlock> LAB_TERMINAL =
            register("lab_terminal", FacingDecorBlock::new, metal());

    private static BlockBehaviour.Properties metal() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(2.0F, 6.0F)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops();
    }

    private static DeferredBlock<Block> simple(String name, BlockBehaviour.Properties properties) {
        return register(name, Block::new, properties);
    }

    private static <B extends Block> DeferredBlock<B> register(String name,
                                                                Function<BlockBehaviour.Properties, ? extends B> factory,
                                                                BlockBehaviour.Properties properties) {
        DeferredBlock<B> block = ModBlocks.BLOCKS.registerBlock(name, factory, properties);
        ITEMS.add(ModItems.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    /** Force le chargement de la classe (les enregistrements se font dans les champs statiques). */
    public static void init() {
    }

    private ModDecor() {
    }
}
