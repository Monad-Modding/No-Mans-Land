package com.farcr.nomansland.common.registry.items;

import com.farcr.nomansland.NoMansLand;
import com.farcr.nomansland.common.definitions.ItemDefinition;
import com.farcr.nomansland.common.definitions.PotionDefinition;
import com.farcr.nomansland.common.registry.entities.NMLEffects;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public class NMLPotions {
    public static List<PotionDefinition> POTION_DEFINITIONS = new ArrayList<>();
    public static final DeferredRegister<Potion> POTION_REGISTRY
        = DeferredRegister.create(Registries.POTION, NoMansLand.MODID);

    public static PotionDefinition register(String identifier, Supplier<MobEffectInstance> effectSupplier) {
        DeferredHolder<Potion, Potion> potionHolder = POTION_REGISTRY.register(
            identifier, () -> new Potion(effectSupplier.get()));
        PotionDefinition definition = PotionDefinition.fromHolder(potionHolder);
        POTION_DEFINITIONS.add(definition);
        return definition;
    }

    public static final PotionDefinition STASIS = register("stasis",
        () -> new MobEffectInstance(NMLEffects.STASIS, 100, 0));

    public static boolean isUpgraded(Holder<Potion> potion) {
        String path = potion.unwrapKey().orElseThrow().location().getPath();
        return path.startsWith("strong_") || path.startsWith("long_");
    }

    public static Optional<Holder<Potion>> getBase(Holder<Potion> potion) {
        if (!isUpgraded(potion)) return Optional.empty();

        ResourceLocation location = potion.unwrapKey().orElseThrow().location();
        ResourceLocation base = location.withPath(path -> path.substring(path.indexOf('_') + 1));
        Optional<Holder.Reference<Potion>> holder = BuiltInRegistries.POTION.getHolder(base);

        if (holder.isEmpty()) {
            holder = BuiltInRegistries.POTION.getHolder(ResourceLocation.withDefaultNamespace(base.getPath()));
        }

        return holder.map(reference -> reference);
    }
}
