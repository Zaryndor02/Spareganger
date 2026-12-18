package com.spareganger.registry;

import com.spareganger.Spareganger;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Spareganger.MOD_ID);

    // --- Objets ---

    /** Noyau de base des machines et des futures coquilles. */
    public static final DeferredItem<Item> SPARE_CORE =
            ITEMS.registerSimpleItem("spare_core", new Item.Properties().stacksTo(16));

    /** Composant électronique : sert de "système nerveux" aux machines et aux noyaux. */
    public static final DeferredItem<Item> NEURAL_CIRCUIT =
            ITEMS.registerSimpleItem("neural_circuit", new Item.Properties());

    /** Cristal qui alimente le générateur de secours. */
    public static final DeferredItem<Item> ENERGY_CRYSTAL =
            ITEMS.registerSimpleItem("energy_crystal", new Item.Properties());

    // --- Objets de blocs ---

    public static final DeferredItem<BlockItem> SHELL_CONSTRUCTOR =
            ITEMS.registerSimpleBlockItem(ModBlocks.SHELL_CONSTRUCTOR);

    public static final DeferredItem<BlockItem> SHELL_STORAGE =
            ITEMS.registerSimpleBlockItem(ModBlocks.SHELL_STORAGE);

    public static final DeferredItem<BlockItem> SPARE_GENERATOR =
            ITEMS.registerSimpleBlockItem(ModBlocks.SPARE_GENERATOR);

    private ModItems() {
    }
}
