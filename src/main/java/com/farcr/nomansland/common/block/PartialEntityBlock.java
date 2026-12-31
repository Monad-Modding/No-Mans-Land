package com.farcr.nomansland.common.block;

import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;

public interface PartialEntityBlock extends EntityBlock {
    boolean hasBlockEntity(BlockState state);
}
