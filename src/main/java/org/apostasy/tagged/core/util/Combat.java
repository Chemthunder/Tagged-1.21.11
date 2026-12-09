package org.apostasy.tagged.core.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record Combat(String playerUUID, int timer) {
    public static final Codec<Combat> CODEC = RecordCodecBuilder.create(codec -> codec.group(
            Codec.STRING
                    .fieldOf("playerUUID")
                    .forGetter(Combat::playerUUID),
            Codec.INT
                    .fieldOf("timer")
                    .forGetter(Combat::timer)
    ).apply(codec, Combat::new));

    public static final StreamCodec<ByteBuf, Combat> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
}
