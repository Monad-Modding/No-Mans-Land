package com.farcr.nomansland.common.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record MaskPunches(int count, long lastPunch) {
    public static final Codec<MaskPunches> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("count").forGetter(MaskPunches::count),
            Codec.LONG.fieldOf("last_punch").forGetter(MaskPunches::lastPunch)
    ).apply(instance, MaskPunches::new));
}
