package com.farcr.nomansland.common.mixin;

import com.farcr.nomansland.common.block.FrostedGrassBlock;
import com.farcr.nomansland.common.mixin.plugin.annotation.IfModAbsent;
import com.farcr.nomansland.common.registry.blocks.NMLBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModAbsent("snowrealmagic")
@Mixin(ServerLevel.class)
public abstract class SnowyServerLevelMixin {
    @Shadow
    public abstract ServerLevel getLevel();

    @Inject(method = "tickPrecipitation", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z", ordinal = 2, shift = At.Shift.BEFORE), cancellable = true)
    private void nml$tickPrecipitation(BlockPos pos, CallbackInfo ci) {
        ServerLevel level = this.getLevel();
        pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos);
        BlockState state = level.getBlockState(pos);

        if (state.is(Blocks.SHORT_GRASS) || state.is(NMLBlocks.FROSTED_GRASS.get())) {
            level.setBlockAndUpdate(pos, NMLBlocks.FROSTED_GRASS.get().defaultBlockState().setValue(FrostedGrassBlock.SNOWLOGGED, true));
            BlockPos posBelow = pos.below();
            BlockState stateUnder = level.getBlockState(posBelow);
            
            if (stateUnder.getBlock() instanceof SnowyDirtBlock) {
                level.setBlockAndUpdate(posBelow, stateUnder.setValue(SnowyDirtBlock.SNOWY, true));
            }

            ci.cancel();
        }
    }
}
