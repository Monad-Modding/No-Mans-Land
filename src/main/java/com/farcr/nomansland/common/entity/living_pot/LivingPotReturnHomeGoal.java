package com.farcr.nomansland.common.entity.living_pot;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class LivingPotReturnHomeGoal extends Goal {

    private static final double ARRIVE_RANGE_SQ = 1.5 * 1.5;
    private static final int SLEEP_DURATION = 25;

    private enum Phase { WALKING, SLEEPING }

    private final LivingPot pot;
    private Phase phase = Phase.WALKING;
    private int sleepTicks = 0;
    private BlockPos targetPos;

    public LivingPotReturnHomeGoal(LivingPot pot) {
        this.pot = pot;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return pot.getReturnTimer() <= 0 && pot.isIdle();
    }

    @Override
    public boolean canContinueToUse() {
        if (!pot.isIdle()) return false;
        if (phase == Phase.SLEEPING) return sleepTicks < SLEEP_DURATION;
        if (this.pot.getReturnTimer() > 0) return false;
        BlockPos home = pot.getHomePos();
        return home == null || pot.distanceToSqr(home.getX() + 0.5, home.getY(), home.getZ() + 0.5) > ARRIVE_RANGE_SQ;
    }

    @Override
    public void start() {
        phase = Phase.WALKING;
        sleepTicks = 0;
        BlockPos home = pot.getHomePos();
        if (home != null) {
            pot.getNavigation().moveTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 1.0);
        }
    }

    @Override
    public void tick() {
        if (phase == Phase.WALKING) {
            BlockPos home = pot.getHomePos();
            if (home == null) home = new BlockPos(pot.getBlockX(), pot.getBlockY(), pot.getBlockZ());

            pot.getNavigation().moveTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 1.0);

            boolean arrived = this.pot.distanceToSqr(home.getX() + 0.5, home.getY(), home.getZ() + 0.5) <= ARRIVE_RANGE_SQ;
            if (arrived || this.pot.getNavigation().isDone()) {
                BlockPos placePos = this.choosePlacePos(arrived ? home : this.pot.blockPosition());
                if (placePos == null) {
                    this.pot.delayReturn();
                    return;
                }

                this.pot.setHomePos(placePos);
                phase = Phase.SLEEPING;
                sleepTicks = 0;
                pot.setPos(placePos.getX() + 0.5, placePos.getY(), placePos.getZ() + 0.5);
                pot.setDeltaMovement(0, 0, 0);
                pot.getNavigation().stop();
                pot.setSleeping(true);
                this.targetPos = placePos;
            }
        } else {
            pot.getNavigation().stop();
            pot.setDeltaMovement(0, pot.getDeltaMovement().y, 0);
            sleepTicks++;
            if (sleepTicks >= SLEEP_DURATION) {
                pot.setSleeping(false);
                if (this.targetPos != null && this.canPlaceAt(this.pot.level(), this.targetPos)) {
                    this.pot.placeAsBlock(this.targetPos);
                } else {
                    this.pot.delayReturn();
                }
            }
        }
    }

    @Override
    public void stop() {
        pot.setSleeping(false);
        phase = Phase.WALKING;
        sleepTicks = 0;
        targetPos = null;
    }

    @Nullable
    private BlockPos choosePlacePos(BlockPos center) {
        Level level = this.pot.level();
        if (this.canPlaceAt(level, center)) return center;

        for (int r = 1; r <= 3; r++) {
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-r, -1, -r), center.offset(r, 1, r))) {
                if (this.canPlaceAt(level, pos)) return pos.immutable();
            }
        }

        return null;
    }

    private boolean canPlaceAt(Level level, BlockPos pos) {
        if (!level.getBlockState(pos.below()).isSolid()) return false;
        if (!this.isFree(level, pos)) return false;

        return !this.pot.isLarge() || this.isFree(level, pos.above());
    }

    private boolean isFree(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        FluidState fluid = state.getFluidState();

        return state.canBeReplaced() && (fluid.isEmpty() || fluid.is(FluidTags.WATER));
    }
}
