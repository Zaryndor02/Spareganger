package com.spareganger.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Objet simple dont l'infobulle explique le rôle (clé de traduction tooltip.spareganger.<clé>). */
public class DescribedItem extends Item {
    private final String tooltipKey;

    public DescribedItem(Properties properties, String tooltipKey) {
        super(properties);
        this.tooltipKey = tooltipKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.spareganger." + tooltipKey).withStyle(ChatFormatting.GRAY));
    }
}
