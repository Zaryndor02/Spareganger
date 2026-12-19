package com.spareganger.energy;

import net.neoforged.neoforge.energy.EnergyStorage;

/** Réserve de FE : les autres blocs peuvent la remplir, seule la machine elle-même la vide. */
public class FeStorage extends EnergyStorage {
    public FeStorage(int capacity, int maxReceive) {
        super(capacity, maxReceive, 0);
    }

    public void setEnergy(int value) {
        this.energy = Math.max(0, Math.min(capacity, value));
    }

    /** Retire jusqu'à {@code amount} FE et renvoie ce qui a vraiment été retiré. */
    public int drain(int amount) {
        int taken = Math.min(energy, Math.max(0, amount));
        energy -= taken;
        return taken;
    }

    /** Ajoute de l'énergie sans limite de débit (production interne). */
    public int fill(int amount) {
        int added = Math.min(capacity - energy, Math.max(0, amount));
        energy += added;
        return added;
    }
}
