package com.spareganger.item;

import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * Outil d'extraction : 15 utilisations, chaque utilisation correspond à un Core récupéré
 * (l'usure est gérée par CoreDropHandler, pas par les coups).
 */
public class CoreExtractorItem extends Item {
    public static final int MAX_USES = 15;

    public CoreExtractorItem(Properties properties) {
        super(properties);
    }

    public static Properties defaultProperties() {
        return new Properties()
                .stacksTo(1)
                .durability(MAX_USES)
                .attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ATTACK_DAMAGE,
                                new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 6.0, AttributeModifier.Operation.ADD_VALUE),
                                EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_SPEED,
                                new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.4, AttributeModifier.Operation.ADD_VALUE),
                                EquipmentSlotGroup.MAINHAND)
                        .build());
    }
}
