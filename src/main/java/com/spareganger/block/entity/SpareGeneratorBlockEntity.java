package com.spareganger.block.entity;

import com.spareganger.energy.FeStorage;
import com.spareganger.registry.ModBlockEntities;
import com.spareganger.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Brûle des cristaux d'énergie et pousse le courant vers les blocs voisins. */
public class SpareGeneratorBlockEntity extends BlockEntity {
    public static final int CAPACITY = 40000;
    public static final int FE_PER_TICK = 120;
    /** Durée d'un cristal : 200 ticks x 120 FE = 24 000 FE. */
    public static final int BURN_TICKS = 200;
    public static final int MAX_CRYSTALS = 64;
    private static final int PUSH_PER_TICK = 400;

    private final FeStorage energy = new FeStorage(CAPACITY, 0);
    private int burnTime;
    private int crystals;

    public SpareGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GENERATOR.get(), pos, state);
    }

    public FeStorage getEnergy() {
        return energy;
    }

    public int getCrystals() {
        return crystals;
    }

    public boolean addCrystal() {
        if (crystals >= MAX_CRYSTALS) {
            return false;
        }
        crystals++;
        setChanged();
        return true;
    }

    public void dropContents() {
        if (level != null && crystals > 0) {
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                    worldPosition.getZ() + 0.5, new ItemStack(ModItems.ENERGY_CRYSTAL.get(), crystals));
            crystals = 0;
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SpareGeneratorBlockEntity gen) {
        boolean changed = false;
        // Allume un nouveau cristal seulement s'il reste de la place pour toute son énergie du tick.
        if (gen.burnTime <= 0 && gen.crystals > 0 && gen.energy.getEnergyStored() + FE_PER_TICK <= CAPACITY) {
            gen.crystals--;
            gen.burnTime = BURN_TICKS;
            changed = true;
        }
        if (gen.burnTime > 0 && gen.energy.getEnergyStored() + FE_PER_TICK <= CAPACITY) {
            gen.burnTime--;
            gen.energy.fill(FE_PER_TICK);
            changed = true;
        }
        if (gen.energy.getEnergyStored() > 0) {
            for (Direction side : Direction.values()) {
                IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK,
                        pos.relative(side), side.getOpposite());
                if (target != null && target.canReceive()) {
                    int offered = Math.min(PUSH_PER_TICK, gen.energy.getEnergyStored());
                    int accepted = target.receiveEnergy(offered, false);
                    if (accepted > 0) {
                        gen.energy.drain(accepted);
                        changed = true;
                    }
                }
            }
        }
        if (changed) {
            gen.setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("energy", energy.getEnergyStored());
        tag.putInt("burn", burnTime);
        tag.putInt("crystals", crystals);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy.setEnergy(tag.getInt("energy"));
        burnTime = tag.getInt("burn");
        crystals = tag.getInt("crystals");
    }
}
