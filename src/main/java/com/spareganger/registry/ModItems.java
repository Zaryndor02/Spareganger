package com.spareganger.registry;

import com.spareganger.Spareganger;
import com.spareganger.item.CoreExtractorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Spareganger.MOD_ID);

    /** Métiers de villageois qui donnent un Core (identifiants vanilla : minecraft:<métier>). */
    public static final List<String> CORE_PROFESSIONS = List.of(
            "armorer", "butcher", "cartographer", "cleric", "farmer", "fisherman", "fletcher",
            "leatherworker", "librarian", "mason", "shepherd", "toolsmith", "weaponsmith");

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

    // --- Gel biologique ---

    public static final DeferredItem<BucketItem> BIOLOGICAL_GEL_BUCKET =
            ITEMS.registerItem("biological_gel_bucket",
                    properties -> new BucketItem(ModFluids.BIOLOGICAL_GEL_SOURCE.get(),
                            properties.craftRemainder(Items.BUCKET).stacksTo(1)),
                    new Item.Properties());

    // --- Extraction de Cores ---

    /** Intermédiaire (nécessite un circuit inconnu) pour fabriquer l'Extracteur de Core. */
    public static final DeferredItem<Item> EXTRACTION_MODULE =
            ITEMS.registerSimpleItem("extraction_module", new Item.Properties().stacksTo(16));

    /** Tuer un villageois avec cet outil donne le Core de son métier (100 %). 15 utilisations. */
    public static final DeferredItem<CoreExtractorItem> CORE_EXTRACTOR =
            ITEMS.registerItem("core_extractor", CoreExtractorItem::new, CoreExtractorItem.defaultProperties());

    /** Un Core par métier : core_armorer, core_butcher, ... */
    public static final Map<String, DeferredItem<Item>> CORES = new LinkedHashMap<>();

    static {
        for (String profession : CORE_PROFESSIONS) {
            CORES.put(profession, ITEMS.registerSimpleItem("core_" + profession, new Item.Properties().stacksTo(16)));
        }
    }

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
