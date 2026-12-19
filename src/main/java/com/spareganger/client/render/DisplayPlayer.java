package com.spareganger.client.render;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.resources.PlayerSkin;

/**
 * Joueur factice, jamais ajouté au monde : sert uniquement à dessiner un clone dans une cabine
 * avec le moteur de rendu des joueurs (peau, armure, objet en main).
 */
public class DisplayPlayer extends RemotePlayer {
    public DisplayPlayer(ClientLevel level, GameProfile profile) {
        super(level, profile);
    }

    /** Peau du propriétaire de l'ADN, même s'il n'est pas connecté. */
    @Override
    public PlayerSkin getSkin() {
        return Minecraft.getInstance().getSkinManager().getInsecureSkin(getGameProfile());
    }

    /** Un "véhicule" n'affiche pas d'étiquette de nom au-dessus de la tête. */
    @Override
    public boolean isVehicle() {
        return true;
    }

    public void setFacing(float yaw) {
        setYRot(yaw);
        yRotO = yaw;
        yBodyRot = yaw;
        yBodyRotO = yaw;
        yHeadRot = yaw;
        yHeadRotO = yaw;
        setXRot(0.0F);
        xRotO = 0.0F;
    }
}
