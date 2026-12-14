package com.farcr.nomansland.common.mixin;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Mob.class)
public interface MobInvoker {
    @Invoker
    void invokeRegisterGoals();

    @Invoker
    float invokeGetEquipmentDropChance(EquipmentSlot slot);
}
