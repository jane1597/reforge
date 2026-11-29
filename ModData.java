package com.reforgedleveling;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Stored on every modified item: modifier id ("none" = no modifier), level, xp, reforge counter. */
public record ModData(String prefix, int level, int xp, int rr) {
    public static final Codec<ModData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.optionalFieldOf("prefix", "none").forGetter(ModData::prefix),
            Codec.INT.optionalFieldOf("level", 0).forGetter(ModData::level),
            Codec.INT.optionalFieldOf("xp", 0).forGetter(ModData::xp),
            Codec.INT.optionalFieldOf("rr", 0).forGetter(ModData::rr)
    ).apply(i, ModData::new));

    public static final StreamCodec<ByteBuf, ModData> STREAM = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ModData::prefix,
            ByteBufCodecs.VAR_INT, ModData::level,
            ByteBufCodecs.VAR_INT, ModData::xp,
            ByteBufCodecs.VAR_INT, ModData::rr,
            ModData::new);

    public ModData withPrefix(String p) { return new ModData(p, level, xp, rr); }
}
