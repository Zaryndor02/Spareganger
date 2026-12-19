package com.spareganger.block.entity;

import com.spareganger.Spareganger;
import com.spareganger.registry.ModBlockEntities;
import com.spareganger.shell.ShellData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * Block entity de la moitié basse d'une cabine : contient le clone (ou le corps) rangé dedans.
 * Commun à l'Incubateur, au Stockage de clones et à la Chambre.
 */
public class PodBlockEntity extends BlockEntity {
    @Nullable
    private ShellData shell;

    public PodBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.POD.get(), pos, state);
    }

    @Nullable
    public ShellData getShell() {
        return shell;
    }

    public void setShell(@Nullable ShellData shell) {
        this.shell = shell;
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    /** Fait tomber tout ce que porte le clone (le clone disparaît), sans synchroniser. */
    public void dropContents() {
        if (shell == null || level == null) {
            return;
        }
        for (ItemStack stack : shell.items()) {
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                        worldPosition.getZ() + 0.5, stack.copy());
            }
        }
        shell = null;
    }

    /** Vide la cabine : tout tombe au sol et le clone disparaît. */
    public void clearShell() {
        dropContents();
        setShell(null);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (shell != null) {
            ShellData.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), shell)
                    .resultOrPartial(error -> Spareganger.LOGGER.error("Impossible d'enregistrer la coquille : {}", error))
                    .ifPresent(encoded -> tag.put("shell", encoded));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        shell = null;
        if (tag.contains("shell")) {
            Tag encoded = tag.get("shell");
            ShellData.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), encoded)
                    .resultOrPartial(error -> Spareganger.LOGGER.error("Impossible de lire la coquille : {}", error))
                    .ifPresent(parsed -> shell = parsed);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** La cabine fait 2 blocs de haut : le clone dépasse du bloc de la moitié basse. */
    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                worldPosition.getX() + 1, worldPosition.getY() + 2, worldPosition.getZ() + 1);
    }

    public static void unused(Level level) {
        // Réservé pour le tick de l'Incubateur (étape 3c).
    }
}
