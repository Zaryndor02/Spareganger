package com.spareganger.block.entity;

import com.spareganger.Spareganger;
import com.spareganger.energy.FeStorage;
import com.spareganger.registry.ModBlockEntities;
import com.spareganger.registry.ModBlocks;
import com.spareganger.shell.ShellData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Block entity de la moitié basse d'une cabine : contient le clone (ou le corps) rangé dedans.
 * Commun à l'Incubateur, au Stockage de clones et à la Chambre.
 */
public class PodBlockEntity extends BlockEntity {
    /** Énergie reçue (FE) : l'Incubateur la consommera à l'étape 3c. */
    private final FeStorage energy = new FeStorage(40000, 400);
    @Nullable
    private ShellData shell;

    // --- Incubation (Incubateur uniquement) ---
    public static final int INCUBATION_TICKS = 1200;
    /** 48 000 FE pour un clone : 40 FE x 1200 ticks. */
    public static final int FE_PER_TICK = 40;
    @Nullable
    private ResolvableProfile dna;
    private boolean gel;
    private int progress;

    public PodBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.POD.get(), pos, state);
    }

    public FeStorage getEnergy() {
        return energy;
    }

    @Nullable
    public ResolvableProfile getDna() {
        return dna;
    }

    public boolean hasGel() {
        return gel;
    }

    public int getProgress() {
        return progress;
    }

    /** Vrai tant qu'un clone est en train de se former (ADN + gel présents). */
    public boolean isIncubating() {
        return shell == null && dna != null && gel;
    }

    public void setDna(@Nullable ResolvableProfile dna) {
        this.dna = dna;
        sync();
    }

    public void setGel(boolean gel) {
        this.gel = gel;
        applyGelState();
        sync();
    }

    /** Niveau du réservoir : plein dès le seau versé, puis il baisse au fil de l'impression. */
    private int desiredGelLevel() {
        if (!gel) {
            return 0;
        }
        if (isIncubating()) {
            return Math.max(1, (int) Math.ceil(14.0 * (1.0 - (double) progress / INCUBATION_TICKS)));
        }
        return 14;
    }

    /** Reflète le niveau de gel dans l'état des deux moitiés (le modèle de bloc affiche alors le réservoir). */
    private void applyGelState() {
        if (level == null || level.isClientSide) {
            return;
        }
        int wanted = desiredGelLevel();
        for (BlockPos target : new BlockPos[]{worldPosition, worldPosition.above()}) {
            BlockState current = level.getBlockState(target);
            if (current.hasProperty(com.spareganger.block.PodBlock.GEL_LEVEL)
                    && current.getValue(com.spareganger.block.PodBlock.GEL_LEVEL) != wanted) {
                level.setBlock(target, current.setValue(com.spareganger.block.PodBlock.GEL_LEVEL, wanted),
                        Block.UPDATE_ALL);
            }
        }
    }

    private void sync() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PodBlockEntity pod) {
        if (!state.is(ModBlocks.INCUBATOR.get())) {
            return;
        }
        if (pod.shell != null) {
            // Clone terminé mais resté dans l'incubateur : on réessaie de le ranger de temps en temps.
            if (level.getGameTime() % 20 == 0) {
                pod.tryStore();
            }
            return;
        }
        if (!pod.isIncubating() || pod.energy.getEnergyStored() < FE_PER_TICK) {
            return; // en pause faute d'ingrédients ou d'énergie
        }
        pod.energy.drain(FE_PER_TICK);
        pod.progress++;
        pod.applyGelState();
        if (pod.progress >= INCUBATION_TICKS) {
            pod.shell = ShellData.blank(pod.dna);
            pod.dna = null;
            pod.gel = false;
            pod.applyGelState();
            pod.progress = 0;
            pod.sync();
            if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,
                        pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 30, 0.25, 0.8, 0.25, 0.03);
            }
            pod.tryStore();
        } else if (pod.progress % 20 == 0) {
            pod.sync();
        } else {
            pod.setChanged();
        }
    }

    /** Côté client : étincelles à la hauteur d'impression pendant la formation du clone. */
    public static void clientTick(Level level, BlockPos pos, BlockState state, PodBlockEntity pod) {
        if (!pod.isIncubating() || !state.is(ModBlocks.INCUBATOR.get()) || level.getRandom().nextInt(3) != 0) {
            return;
        }
        var random = level.getRandom();
        float f = (float) pod.progress / INCUBATION_TICKS;
        level.addParticle(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,
                pos.getX() + 0.35 + random.nextDouble() * 0.3, pos.getY() + 0.125 + f * 1.65,
                pos.getZ() + 0.35 + random.nextDouble() * 0.3, 0.0, 0.0, 0.0);
    }

    /** Déplace le clone fini vers un Stockage de clones voisin libre. */
    private void tryStore() {
        if (level == null || shell == null) {
            return;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (level.getBlockEntity(worldPosition.relative(side)) instanceof PodBlockEntity other
                    && other.getBlockState().is(ModBlocks.CLONE_STORAGE.get())
                    && other.getShell() == null) {
                other.setShell(shell);
                setShell(null);
                return;
            }
        }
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
        dna = null;
        gel = false;
        progress = 0;
        applyGelState();
        setShell(null);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        // Toujours écrire quelque chose : NeoForge ignore les paquets de mise à jour à NBT vide,
        // et le client garderait alors l'ancien clone affiché.
        tag.putBoolean("occupied", shell != null);
        tag.putInt("energy", energy.getEnergyStored());
        tag.putBoolean("gel", gel);
        tag.putInt("progress", progress);
        if (dna != null) {
            ResolvableProfile.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), dna)
                    .resultOrPartial(error -> Spareganger.LOGGER.error("Impossible d'enregistrer l'ADN : {}", error))
                    .ifPresent(encoded -> tag.put("dna", encoded));
        }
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
        energy.setEnergy(tag.getInt("energy"));
        gel = tag.getBoolean("gel");
        progress = tag.getInt("progress");
        dna = null;
        if (tag.contains("dna")) {
            ResolvableProfile.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get("dna"))
                    .resultOrPartial(error -> Spareganger.LOGGER.error("Impossible de lire l'ADN : {}", error))
                    .ifPresent(parsed -> dna = parsed);
        }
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
}
