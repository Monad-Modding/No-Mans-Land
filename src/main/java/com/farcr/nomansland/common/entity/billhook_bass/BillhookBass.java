package com.farcr.nomansland.common.entity.billhook_bass;

import com.farcr.nomansland.common.registry.NMLSounds;
import com.farcr.nomansland.common.registry.items.NMLItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class BillhookBass extends AbstractFish implements NeutralMob {
    private static final EntityDataAccessor<Integer> DATA_REMAINING_ANGER_TIME = SynchedEntityData.defineId(BillhookBass.class, EntityDataSerializers.INT);
    private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
    private static final double PREY_REACH_SQR = 4.0;
    private static final double GIVE_UP_DISTANCE_SQR = 25.0;
    private static final int PUFFERFISH_POISON_TICKS = 12000;

    @Nullable
    private UUID persistentAngerTarget;

    public BillhookBass(EntityType<? extends AbstractFish> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 8).add(Attributes.ATTACK_DAMAGE, 4);
    }

    public static void registerBillhookBassRelatedGoals(Mob otherMob) {
        if (otherMob instanceof AbstractFish fish && !(fish instanceof BillhookBass)) {
            fish.goalSelector.addGoal(3, new AvoidEntityGoal<>(fish, BillhookBass.class, 5.0F, 1.4, 1.2));
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_REMAINING_ANGER_TIME, 0);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        this.addPersistentAngerSaveData(compound);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.readPersistentAngerSaveData(this.level(), compound);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.removeAllGoals(goal -> goal instanceof PanicGoal || goal instanceof AvoidEntityGoal<?>);
        this.goalSelector.addGoal(0, new MeleeAttackGoal(this, 1.3, false));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractFish.class, 10, true, true, this::isPrey));
        this.targetSelector.addGoal(5, new ResetUniversalAngerTargetGoal<>(this, true));
    }

    private boolean isPrey(LivingEntity target) {
        return !(target instanceof BillhookBass) && this.distanceToSqr(target) < PREY_REACH_SQR;
    }

    @Override
    protected void customServerAiStep() {
        this.updatePersistentAnger((ServerLevel) this.level(), false);
        LivingEntity target = this.getTarget();
        if (target != null && this.distanceToSqr(target) > GIVE_UP_DISTANCE_SQR) {
            this.stopBeingAngry();
        }
        super.customServerAiStep();
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity entity) {
        if (entity instanceof AbstractFish fish) {
            fish.skipDropExperience();
            entity.nml$skipDroppingDeathLoot();
        }
        if (entity.getType() == EntityType.PUFFERFISH) {
            this.addEffect(new MobEffectInstance(MobEffects.POISON, PUFFERFISH_POISON_TICKS));
        }
        return super.killedEntity(level, entity);
    }

    @Override
    public SoundEvent getFlopSound() {
        return NMLSounds.BASS_FLOP.get();
    }

    @Override
    public SoundEvent getHurtSound(DamageSource damageSource) {
        return NMLSounds.BASS_HURT.get();
    }

    @Override
    public SoundEvent getDeathSound() {
        return NMLSounds.BASS_DEATH.get();
    }

    @Override
    public ItemStack getBucketItemStack() {
        return NMLItems.BILLHOOK_BASS_BUCKET.stack();
    }

    @Override
    public int getRemainingPersistentAngerTime() {
        return this.entityData.get(DATA_REMAINING_ANGER_TIME);
    }

    @Override
    public void setRemainingPersistentAngerTime(int time) {
        this.entityData.set(DATA_REMAINING_ANGER_TIME, time);
    }

    @Override
    @Nullable
    public UUID getPersistentAngerTarget() {
        return this.persistentAngerTarget;
    }

    @Override
    public void setPersistentAngerTarget(@Nullable UUID target) {
        this.persistentAngerTarget = target;
    }

    @Override
    public void startPersistentAngerTimer() {
        this.setRemainingPersistentAngerTime(PERSISTENT_ANGER_TIME.sample(this.random));
    }
}
