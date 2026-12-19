package com.spareganger.item;

import com.spareganger.registry.ModDataComponents;
import com.spareganger.shell.DnaOwner;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Échantillon d'ADN : non empilable, consommé à chaque clonage (étape 3). */
public class DnaSampleItem extends Item {
    public DnaSampleItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        DnaOwner owner = stack.get(ModDataComponents.DNA_OWNER.get());
        if (owner != null) {
            tooltip.add(Component.translatable("tooltip.spareganger.dna_sample.owner", owner.name())
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
