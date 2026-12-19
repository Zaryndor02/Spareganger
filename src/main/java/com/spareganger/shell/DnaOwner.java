package com.spareganger.shell;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.component.ResolvableProfile;

/**
 * Identité du joueur dont l'ADN a été prélevé. Le profil complet (avec les textures de la peau)
 * est conservé pour que le clone ait la bonne apparence, même hors ligne.
 */
public record DnaOwner(ResolvableProfile profile) {
    public static final Codec<DnaOwner> CODEC = ResolvableProfile.CODEC.xmap(DnaOwner::new, DnaOwner::profile);

    public static final StreamCodec<ByteBuf, DnaOwner> STREAM_CODEC =
            ResolvableProfile.STREAM_CODEC.map(DnaOwner::new, DnaOwner::profile);

    public String name() {
        return profile.gameProfile().getName();
    }
}
