package com.spareganger.event;

import com.spareganger.Spareganger;
import com.spareganger.registry.ModBlocks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tiers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Le minerai de doppelganger ne se mine qu'à la pioche en or (voir les tags incorrect_for_*_tool),
 * et cette pioche ne perd aucune durabilité sur lui.
 *
 * Principe : juste avant la casse, on note la durabilité de l'outil et on l'éloigne du seuil de casse
 * pour qu'il ne puisse pas se briser pendant ce coup ; à la fin du tick serveur, on remet l'usure d'origine.
 */
@EventBusSubscriber(modid = Spareganger.MOD_ID)
public final class DoppelgangerOreHandler {
    private record Pending(ItemStack stack, int originalDamage) {
    }

    private static final List<Pending> PENDING = new ArrayList<>();

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!event.getState().is(ModBlocks.DEEPSLATE_DOPPELGANGER_ORE.get())) {
            return;
        }
        if (!(event.getPlayer() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack tool = player.getMainHandItem();
        if (!(tool.getItem() instanceof PickaxeItem pickaxe)
                || pickaxe.getTier() != Tiers.GOLD
                || !tool.isDamageableItem()) {
            return;
        }

        int original = tool.getDamageValue();
        PENDING.add(new Pending(tool, original));
        tool.setDamageValue(Math.min(original, tool.getMaxDamage() - 2));
    }

    @SubscribeEvent
    public static void onServerTickPost(ServerTickEvent.Post event) {
        if (PENDING.isEmpty()) {
            return;
        }
        for (Pending pending : PENDING) {
            pending.stack().setDamageValue(pending.originalDamage());
        }
        PENDING.clear();
    }

    private DoppelgangerOreHandler() {
    }
}
