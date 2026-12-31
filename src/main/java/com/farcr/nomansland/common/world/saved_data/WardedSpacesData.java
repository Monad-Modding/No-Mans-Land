package com.farcr.nomansland.common.world.saved_data;

import dev.ryanhcode.sable.companion.SableCompanion;
import it.unimi.dsi.fastutil.Pair;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.Arrays;

public class WardedSpacesData extends SavedData {
    public static final String NAME = "warded_spaces";

    private static final String MAP_KEY = "warded_spaces";
    protected static final String DATA_VERSION_KEY = "data_version";
    protected static final int DATA_VERSION = 1;

    private final Long2IntMap wardedSpaces = new Long2IntOpenHashMap();

    private volatile @Nullable Snapshot snapshot;
    private volatile @Nullable EffigyGrid movingGrid;

    public WardedSpacesData() {
        this.wardedSpaces.defaultReturnValue(Integer.MAX_VALUE);
    }

    public static WardedSpacesData load(final CompoundTag tag, final HolderLookup.Provider lookupProvider) {
        final int dataVersion = tag.contains(DATA_VERSION_KEY) ? tag.getInt(DATA_VERSION_KEY) : 0;
        final WardedSpacesData data = new WardedSpacesData();

        if (dataVersion == 0) {
            // Load legacy WardedSpacesData
            final ArrayList<BlockPos> positions = new ArrayList<>();
            Arrays.stream(tag.getLongArray("positions")).forEachOrdered(pos -> positions.add(BlockPos.of(pos)));

            final ArrayList<Integer> ranges = new ArrayList<>();
            Arrays.stream(tag.getIntArray("ranges")).forEachOrdered(ranges::add);

            assert positions.size() == ranges.size();
            for (int i = 0; i < positions.size(); i++) {
                data.wardedSpaces.put(positions.get(i).asLong(), (int) ranges.get(i));
            }

            return data;
        }

        final CompoundTag mapTag = tag.getCompound(MAP_KEY);

        for (final String key : mapTag.getAllKeys()) {
            final long longKey = Long.parseLong(key);
            data.wardedSpaces.put(longKey, mapTag.getInt(key));
        }

        return data;
    }

    private static final SavedData.Factory<WardedSpacesData> FACTORY =
            new SavedData.Factory<>(WardedSpacesData::new, WardedSpacesData::load);

    public static WardedSpacesData get(final ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, WardedSpacesData.NAME);
    }

    @Override
    public synchronized CompoundTag save(final CompoundTag tag, final HolderLookup.Provider registries) {
        tag.putInt(DATA_VERSION_KEY, DATA_VERSION);

        final CompoundTag mapTag = new CompoundTag();

        for (final Long2IntMap.Entry entry : this.wardedSpaces.long2IntEntrySet()) {
            mapTag.putInt(String.valueOf(entry.getLongKey()), entry.getIntValue());
        }

        tag.put(MAP_KEY, mapTag);

        return tag;
    }

    public synchronized void addEffigy(BlockPos pos, int range) {
        long key = pos.asLong();
        if (this.wardedSpaces.containsKey(key) && this.wardedSpaces.get(key) == range) return;

        this.wardedSpaces.put(key, range);
        this.snapshot = null;
        this.movingGrid = null;
        this.setDirty();
    }

    public synchronized void removeEffigy(BlockPos pos) {
        if (!this.wardedSpaces.containsKey(pos.asLong())) return;

        this.wardedSpaces.remove(pos.asLong());
        this.snapshot = null;
        this.movingGrid = null;
        this.setDirty();
    }

    private Snapshot getSnapshot(Level level) {
        Snapshot snapshot = this.snapshot;
        if (snapshot != null) return snapshot;

        synchronized (this) {
            if (this.snapshot == null) {
                Long2IntMap standing = new Long2IntOpenHashMap();
                Long2IntMap moving = new Long2IntOpenHashMap();

                for (Long2IntMap.Entry entry : this.wardedSpaces.long2IntEntrySet()) {
                    int chunkX = BlockPos.getX(entry.getLongKey()) >> 4;
                    int chunkZ = BlockPos.getZ(entry.getLongKey()) >> 4;
                    Long2IntMap spaces = SableCompanion.INSTANCE.isInPlotGrid(level, chunkX, chunkZ) ? moving : standing;
                    spaces.put(entry.getLongKey(), entry.getIntValue());
                }

                this.snapshot = new Snapshot(new EffigyGrid(level, standing), moving);
            }

            return this.snapshot;
        }
    }

    private EffigyGrid getMovingGrid(Level level, Snapshot snapshot) {
        EffigyGrid grid = this.movingGrid;
        if (grid != null && grid.getTick() == level.getGameTime()) return grid;

        synchronized (this) {
            if (this.movingGrid == null || this.movingGrid.getTick() != level.getGameTime()) {
                this.movingGrid = new EffigyGrid(level, snapshot.moving());
            }

            return this.movingGrid;
        }
    }

    public boolean isWarded(Level level, BlockPos pos) {
        return this.getAffectingEffigyAt(level, pos) != null;
    }

    public @Nullable Pair<BlockPos, Integer> getAffectingEffigyAt(Level level, BlockPos pos) {
        Snapshot snapshot = this.getSnapshot(level);
        Vector3d center = EffigyGrid.project(level, pos);
        EffigyGrid.Effigy closest = snapshot.standing().getClosest(center);

        if (!snapshot.moving().isEmpty()) {
            EffigyGrid.Effigy moving = this.getMovingGrid(level, snapshot).getClosest(center);

            if (moving != null && (closest == null || center.distanceSquared(moving.center()) < center.distanceSquared(closest.center()))) {
                closest = moving;
            }
        }

        return closest == null ? null : Pair.of(closest.pos(), closest.range());
    }

    public record Snapshot(EffigyGrid standing, Long2IntMap moving) {
    }
}
