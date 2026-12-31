package com.farcr.nomansland.common.blockentity.anchor;

import com.farcr.nomansland.NMLConfig;
import com.farcr.nomansland.common.block.MonsterAnchorBlock;
import com.farcr.nomansland.common.registry.NMLBlockEntities;
import com.farcr.nomansland.common.registry.NMLParticleTypes;
import com.farcr.nomansland.common.registry.NMLSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;


import static com.farcr.nomansland.common.blockentity.anchor.AnchorListener.surroundBoundingBox;

public class MonsterAnchorBlockEntity extends BlockEntity implements GameEventListener.Provider<AnchorListener> {

    public final List<CompoundTag> entityQueue;
    private final AnchorListener anchorListener;
    public int timeResurrecting;
    public int timeIdle;
    public int range;

    public MonsterAnchorBlockEntity(BlockPos pos, BlockState state) {
        super(NMLBlockEntities.MONSTER_ANCHOR.get(), pos, state);
        this.anchorListener = new AnchorListener(state, new BlockPositionSource(pos));
        this.entityQueue = new CopyOnWriteArrayList<>();
        this.timeResurrecting = 0;
        this.timeIdle = 0;
        this.range = 7;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, MonsterAnchorBlockEntity monsterAnchor) {
        ServerLevel serverLevel = (ServerLevel) level;
        List<CompoundTag> entityQueue = monsterAnchor.entityQueue;
        boolean empty = entityQueue.isEmpty();
        RandomSource random = level.random;
        int timeBetweenResurrections = NMLConfig.TICKS_BETWEEN_RESURRECTIONS.get();

        if (empty) {
            // Start counting ticks
            monsterAnchor.timeResurrecting = 0;
            monsterAnchor.timeIdle++;

            // Deactivate the spawners after 10 seconds of inactivity
            if (state.getValue(MonsterAnchorBlock.ACTIVE)) {
                level.playSound(null, pos, NMLSounds.MONSTER_ANCHOR_DEACTIVATE.get(), SoundSource.BLOCKS, 1, 0.75F);
                level.setBlockAndUpdate(pos, state.setValue(MonsterAnchorBlock.ACTIVE, false));
                level.gameEvent(GameEvent.BLOCK_DEACTIVATE, pos, GameEvent.Context.of(state));
            } else if (monsterAnchor.timeIdle % 5 == 0) {
                serverLevel.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5 + random.nextInt(0, 3) * 0.01 - random.nextInt(0, 3) * 0.01, pos.getY() + 0.2, pos.getZ() + 0.5 + random.nextInt(0, 3) * 0.01 - random.nextInt(0, 3) * 0.01, 3, 0, 0, 0, 0);
                monsterAnchor.timeIdle = 0;
            }
            return;
        }

        // Code only continues of there is an entity in the queue

        // Start counting ticks
        monsterAnchor.timeIdle = 0;
        monsterAnchor.timeResurrecting++;

        // While it is resurrecting, these particles will always spawn with a particle count proportional to the progress of the current resurrection, thus playing in a loop
        serverLevel.sendParticles((ParticleOptions) NMLParticleTypes.MALEVOLENT_FLAME.get(),
                pos.getX() + random.nextFloat(),
                pos.getY() + random.nextFloat(),
                pos.getZ() + random.nextFloat(),
                monsterAnchor.timeResurrecting, 0, 0, 0, 0.0);

        // Loop through all the entities in the queue
        for (CompoundTag deadEntity : entityQueue) {
            if (random.nextFloat() <= 0.1f) {
                ListTag deathPos = deadEntity.getList("Pos", Tag.TAG_DOUBLE);
                Vec3 spawningPosition = findGround(level, new Vec3(deathPos.getDouble(0), deathPos.getDouble(1), deathPos.getDouble(2)));
                serverLevel.sendParticles((ParticleOptions) NMLParticleTypes.MALEVOLENT_FLAME.get(),
                        spawningPosition.x + random.nextFloat() - random.nextFloat(),
                        spawningPosition.y + random.nextFloat() - random.nextFloat(),
                        spawningPosition.z + random.nextFloat() - random.nextFloat(),
                        3, 0, 0, 0, 0);
            }
        }

        // This sound plays a bit late, so it is played before the mob is resurrected to time it perfectly
        if (monsterAnchor.timeResurrecting == timeBetweenResurrections - 78 && loadMob(level, entityQueue.getFirst()) instanceof LivingEntity nextEntity) {
            surroundWithParticles(serverLevel, nextEntity, NMLParticleTypes.MALEVOLENT_EMBERS.get(), 0.2, 0.1, 0);

            // Turn the block active on mob resurrection
            if (!state.getValue(MonsterAnchorBlock.ACTIVE)) {
                level.playSound(null, pos, NMLSounds.MONSTER_ANCHOR_ACTIVATE.get(), SoundSource.BLOCKS, 1, 1F);
                level.setBlockAndUpdate(pos, state.setValue(MonsterAnchorBlock.ACTIVE, true));
                level.gameEvent(GameEvent.BLOCK_ACTIVATE, pos, GameEvent.Context.of(state));
            }

            level.playSound(null, pos, NMLSounds.MONSTER_ANCHOR_RESURRECTION.get(), SoundSource.BLOCKS, 1, 1F);
        }

        if (monsterAnchor.timeResurrecting < timeBetweenResurrections) return;

        monsterAnchor.timeResurrecting = 0;

        // Resurrect the entity
        if (loadMob(level, entityQueue.removeFirst()) instanceof LivingEntity resurrectedEntity) {
            resurrectedEntity.setHealth(resurrectedEntity.getMaxHealth());
            resurrectedEntity.setDeltaMovement(Vec3.ZERO);
            resurrectedEntity.nml$setBeingResurrected();

            level.addFreshEntity(resurrectedEntity);
            resurrectedEntity.playSound(NMLSounds.MONSTER_ANCHOR_SPAWN.get(), 1, 1F);
            surroundWithParticles(serverLevel, resurrectedEntity, NMLParticleTypes.MALEVOLENT_FLAME.get(), 0.4, 0.5, 0.1);
        }

        monsterAnchor.setChanged();

        for (CompoundTag deadEntity : entityQueue) {
            if (loadMob(level, deadEntity) instanceof LivingEntity waitingEntity) {
                surroundWithParticles(serverLevel, waitingEntity, NMLParticleTypes.MALEVOLENT_EMBERS.get(), 0.2, 0.1, 0);
            }
        }
    }

    @Nullable
    private static Entity loadMob(Level level, CompoundTag tag) {
        Entity entity = EntityType.loadEntityRecursive(tag, level, e -> e);
        if (entity != null) {
            entity.moveTo(findGround(level, entity.position()));
        }

        return entity;
    }

    private static Vec3 findGround(Level level, Vec3 pos) {
        for (int y = 1; y < 5; y++) {
            if (level.getBlockState(BlockPos.containing(pos).below(y)).isSolid()) return pos.subtract(0, y - 1, 0);
        }

        return pos;
    }

    private static void surroundWithParticles(ServerLevel level, LivingEntity entity, SimpleParticleType particle, double step, double height, double speed) {
        for (Vec3 point : surroundBoundingBox(entity.getBoundingBox(), step)) {
            level.sendParticles(particle, point.x, entity.getY() + height, point.z, 1, 0, 0, 0, speed);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("TimeIdle", timeIdle);
        tag.putInt("TimeResurrecting", timeResurrecting);
        tag.putInt("Range", range);
        int i = 0;

        for (CompoundTag entityTag : this.entityQueue) {
            tag.put("Entity" + i, entityTag);
            i++;
        }

        super.saveAdditional(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        timeIdle = tag.getInt("TimeIdle");
        timeResurrecting = tag.getInt("TimeResurrecting");
        range = tag.contains("Range") ? Math.min(tag.getInt("Range"), 16) : 7;
        this.entityQueue.clear();
        int i = 0;
        Tag foundTag = tag.get("Entity0");
        while(foundTag instanceof CompoundTag entityTag) {
            entityQueue.add(entityTag);
            i++;
            foundTag = tag.get("Entity"+i);
        }

        super.loadAdditional(tag, registries);
    }

    public AnchorListener getListener() {
        return this.anchorListener;
    }
}