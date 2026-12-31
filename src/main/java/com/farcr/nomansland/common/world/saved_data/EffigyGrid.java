package com.farcr.nomansland.common.world.saved_data;

import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.List;

public class EffigyGrid {
    private final Long2ObjectMap<List<Effigy>> cells = new Long2ObjectOpenHashMap<>();
    private final long tick;
    private final int shift;

    public EffigyGrid(Level level, Long2IntMap wardedSpaces) {
        this.tick = level.getGameTime();
        int maxRange = 16;

        for (int range : wardedSpaces.values()) {
            maxRange = Math.max(maxRange, Math.min(range, 1 << 29));
        }

        this.shift = Mth.ceillog2(maxRange * 2);

        for (Long2IntMap.Entry entry : wardedSpaces.long2IntEntrySet()) {
            BlockPos pos = BlockPos.of(entry.getLongKey());
            int range = Math.clamp(entry.getIntValue(), 0, 1 << 29);
            Effigy effigy = new Effigy(pos, range, project(level, pos));
            int blockX = Mth.floor(effigy.center().x);
            int blockZ = Mth.floor(effigy.center().z);

            for (int x = (blockX - range) >> this.shift; x <= (blockX + range + 1) >> this.shift; x++) {
                for (int z = (blockZ - range) >> this.shift; z <= (blockZ + range + 1) >> this.shift; z++) {
                    this.cells.computeIfAbsent(ChunkPos.asLong(x, z), ignored -> new ArrayList<>()).add(effigy);
                }
            }
        }
    }

    public static Vector3d project(Level level, BlockPos pos) {
        Vector3d center = new Vector3d();
        JOMLConversion.atBottomCenterOf(pos, center);
        return SableCompanion.INSTANCE.projectOutOfSubLevel(level, center, new Vector3d());
    }

    public long getTick() {
        return this.tick;
    }

    public @Nullable Effigy getClosest(Vector3d center) {
        List<Effigy> effigies = this.cells.get(ChunkPos.asLong(Mth.floor(center.x) >> this.shift, Mth.floor(center.z) >> this.shift));
        if (effigies == null) return null;

        Effigy closest = null;
        double closestDistance = Double.MAX_VALUE;

        for (Effigy effigy : effigies) {
            double distance = center.distanceSquared(effigy.center());

            if (distance < closestDistance && distance <= Mth.square((double) effigy.range())) {
                closest = effigy;
                closestDistance = distance;
            }
        }

        return closest;
    }

    public record Effigy(BlockPos pos, int range, Vector3d center) {
    }
}
