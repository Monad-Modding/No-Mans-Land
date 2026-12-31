package com.farcr.nomansland.common.mixin;

import com.farcr.nomansland.common.block.PartialEntityBlock;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WorldGenRegion.class)
public class WorldGenRegionMixin {
    @WrapOperation(method = "setBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;hasBlockEntity()Z", ordinal = 0))
    private boolean nml$partialBlockEntity(BlockState state, Operation<Boolean> original) {
        if (state.getBlock() instanceof PartialEntityBlock block) return block.hasBlockEntity(state);

        return original.call(state);
    }
}
