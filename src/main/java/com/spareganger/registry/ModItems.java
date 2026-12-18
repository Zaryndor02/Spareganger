package com.spareganger.registry;

import com.spareganger.Spareganger;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Spareganger.MOD_ID);

    /** Objet de test de l'étape 1 : base des futures machines et coquilles. */
    public static final DeferredItem<Item> SPARE_CORE =
            ITEMS.registerSimpleItem("spare_core", new Item.Properties().stacksTo(16));

    private ModItems() {
    }
}
