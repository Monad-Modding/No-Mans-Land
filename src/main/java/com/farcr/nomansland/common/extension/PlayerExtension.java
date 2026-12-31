package com.farcr.nomansland.common.extension;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.NotImplementedException;
import org.jetbrains.annotations.Nullable;

public interface PlayerExtension {
    @Nullable LivingEntity nml$getBandageTarget();

    void nml$setBandageTarget(@Nullable LivingEntity target);

    default BlockPos nml$getLastSleepPosition() throws NotImplementedException {
        throw new NotImplementedException();
    }
    default ResourceKey<Level> nml$getLastSleepDimension() throws NotImplementedException {
        throw new NotImplementedException();
    }
}