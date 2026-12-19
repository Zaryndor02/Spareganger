package com.spareganger.shell;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.UUID;

/** Identité du joueur dont l'ADN a été prélevé (portée par l'échantillon d'ADN). */
public record DnaOwner(UUID id, String name) {
    public static final Codec<DnaOwner> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("id").forGetter(DnaOwner::id),
            Codec.STRING.fieldOf("name").forGetter(DnaOwner::name)
    ).apply(instance, DnaOwner::new));

    public static final StreamCodec<ByteBuf, DnaOwner> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, DnaOwner::id,
            ByteBufCodecs.STRING_UTF8, DnaOwner::name,
            DnaOwner::new);
}
