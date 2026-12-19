package com.spareganger.shell;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.GameType;

import java.util.List;
import java.util.UUID;

/**
 * Tout ce qui définit une coquille : son propriétaire (peau), son inventaire, son XP, sa santé,
 * sa faim et son mode de jeu. C'est cet objet qui sera échangé avec le joueur lors du transfert d'esprit.
 *
 * Disposition de {@code items} (comme l'inventaire du joueur) :
 * 0-35 inventaire (0-8 barre rapide), 36 bottes, 37 jambières, 38 plastron, 39 casque, 40 seconde main.
 */
public record ShellData(UUID id, ResolvableProfile owner, List<ItemStack> items, int selectedSlot,
                        int experienceLevel, float experienceProgress, float health, int foodLevel,
                        GameType gameMode) {
    public static final int INVENTORY_SIZE = 41;
    public static final int BOOTS = 36;
    public static final int LEGGINGS = 37;
    public static final int CHESTPLATE = 38;
    public static final int HELMET = 39;
    public static final int OFFHAND = 40;

    public static final Codec<ShellData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("id").forGetter(ShellData::id),
            ResolvableProfile.CODEC.fieldOf("owner").forGetter(ShellData::owner),
            ItemStack.OPTIONAL_CODEC.listOf().fieldOf("items").forGetter(ShellData::items),
            Codec.INT.fieldOf("selected_slot").forGetter(ShellData::selectedSlot),
            Codec.INT.fieldOf("xp_level").forGetter(ShellData::experienceLevel),
            Codec.FLOAT.fieldOf("xp_progress").forGetter(ShellData::experienceProgress),
            Codec.FLOAT.fieldOf("health").forGetter(ShellData::health),
            Codec.INT.fieldOf("food").forGetter(ShellData::foodLevel),
            GameType.CODEC.fieldOf("game_mode").forGetter(ShellData::gameMode)
    ).apply(instance, ShellData::new));

    /** Clone vierge : inventaire vide, pleine santé, survie. */
    public static ShellData blank(ResolvableProfile owner) {
        List<ItemStack> empty = NonNullList.withSize(INVENTORY_SIZE, ItemStack.EMPTY);
        return new ShellData(UUID.randomUUID(), owner, empty, 0, 0, 0.0F, 20.0F, 20, GameType.SURVIVAL);
    }

    /** Objet à l'index donné, ou vide si l'index est hors limites. */
    public ItemStack stackAt(int index) {
        return index >= 0 && index < items.size() ? items.get(index) : ItemStack.EMPTY;
    }

    public int itemCount() {
        int count = 0;
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                count++;
            }
        }
        return count;
    }
}
