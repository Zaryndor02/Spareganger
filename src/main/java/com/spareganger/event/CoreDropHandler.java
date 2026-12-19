package com.spareganger.event;

import com.spareganger.Spareganger;
import com.spareganger.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Un villageois tué avec l'Extracteur de Core lâche le Core de son métier (100 %).
 * Chaque Core récupéré coûte 1 point de durabilité à l'outil (15 villageois au total).
 */
@EventBusSubscriber(modid = Spareganger.MOD_ID)
public final class CoreDropHandler {

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Villager villager)) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack tool = player.getMainHandItem();
        if (!tool.is(ModItems.CORE_EXTRACTOR.get())) {
            return;
        }

        ResourceLocation professionId = BuiltInRegistries.VILLAGER_PROFESSION.getKey(villager.getVillagerData().getProfession());
        DeferredItem<Item> core = ModItems.CORES.get(professionId.getPath());
        if (core == null) {
            return; // sans emploi, benêt : pas de Core
        }

        event.getDrops().add(new ItemEntity(villager.level(),
                villager.getX(), villager.getY(), villager.getZ(), new ItemStack(core.get())));
        tool.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
    }

    private CoreDropHandler() {
    }
}
