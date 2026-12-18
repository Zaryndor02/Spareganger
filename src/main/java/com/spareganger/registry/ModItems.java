package com.spareganger.registry;

import com.spareganger.Spareganger;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Spareganger.MOD_ID);

    // --- Composants ---

    /** Noyau de base des machines et des futures coquilles. */
    public static final DeferredItem<Item> SPARE_CORE =
            ITEMS.registerSimpleItem("spare_core", new Item.Properties().stacksTo(16));

    /** Craftable : 4 circuits inconnus. Sert notamment à fabriquer la chambre. */
    public static final DeferredItem<Item> NEURAL_CIRCUIT =
            ITEMS.registerSimpleItem("neural_circuit", new Item.Properties());

    /** Butin rare des coffres de l'Overworld (non craftable). */
    public static final DeferredItem<Item> UNKNOWN_CIRCUIT =
            ITEMS.registerSimpleItem("unknown_circuit", new Item.Properties());

    /** Cristal qui alimente le générateur de secours. */
    public static final DeferredItem<Item> ENERGY_CRYSTAL =
            ITEMS.registerSimpleItem("energy_crystal", new Item.Properties());

    // --- Doppelganger ---

    public static final DeferredItem<Item> RAW_DOPPELGANGER =
            ITEMS.registerSimpleItem("raw_doppelganger", new Item.Properties());

    public static final DeferredItem<Item> DOPPELGANGER_INGOT =
            ITEMS.registerSimpleItem("doppelganger_ingot", new Item.Properties());

    // --- Objets de blocs ---

    public static final DeferredItem<BlockItem> INCUBATOR =
            ITEMS.registerSimpleBlockItem(ModBlocks.INCUBATOR);

    public static final DeferredItem<BlockItem> CLONE_STORAGE =
            ITEMS.registerSimpleBlockItem(ModBlocks.CLONE_STORAGE);

    public static final DeferredItem<BlockItem> CHAMBER =
            ITEMS.registerSimpleBlockItem(ModBlocks.CHAMBER);

    public static final DeferredItem<BlockItem> SPARE_GENERATOR =
            ITEMS.registerSimpleBlockItem(ModBlocks.SPARE_GENERATOR);

    public static final DeferredItem<BlockItem> DEEPSLATE_DOPPELGANGER_ORE =
            ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_DOPPELGANGER_ORE);

    public static final DeferredItem<BlockItem> DOPPELGANGER_BLOCK =
            ITEMS.registerSimpleBlockItem(ModBlocks.DOPPELGANGER_BLOCK);

    private ModItems() {
    }
}
