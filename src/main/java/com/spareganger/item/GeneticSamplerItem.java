package com.spareganger.item;

import com.spareganger.registry.ModDataComponents;
import com.spareganger.registry.ModItems;
import com.spareganger.shell.DnaOwner;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;

/** Clic droit : prélève un échantillon de l'ADN de l'utilisateur (3 usages). */
public class GeneticSamplerItem extends DescribedItem {
    public static final int MAX_USES = 3;
    private static final int COOLDOWN_TICKS = 20;

    public GeneticSamplerItem(Properties properties) {
        super(properties, "genetic_sampler");
    }

    public static Properties defaultProperties() {
        return new Properties().stacksTo(1).durability(MAX_USES);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack tool = player.getItemInHand(hand);
        if (!level.isClientSide) {
            ItemStack sample = new ItemStack(ModItems.DNA_SAMPLE.get());
            sample.set(ModDataComponents.DNA_OWNER.get(),
                    new DnaOwner(new ResolvableProfile(player.getGameProfile())));

            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            tool.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));

            if (!player.getInventory().add(sample)) {
                player.drop(sample, false);
            }
            level.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 0.8F);
            player.displayClientMessage(Component.translatable("message.spareganger.dna_sampled"), true);
        }
        return InteractionResultHolder.sidedSuccess(tool, level.isClientSide);
    }
}
