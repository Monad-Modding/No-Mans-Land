package com.farcr.nomansland.common.integration.cavernsandchasms;

import com.farcr.nomansland.common.block.torches.*;
import com.farcr.nomansland.common.definitions.BlockDefinition;
import com.farcr.nomansland.common.definitions.BlockProperties;
import com.farcr.nomansland.common.definitions.ItemDefinition;
import com.farcr.nomansland.common.registry.NMLSounds;
import com.farcr.nomansland.common.registry.blocks.NMLBlocks;
import com.farcr.nomansland.common.registry.blocks.NMLExtinguishables;
import com.farcr.nomansland.common.registry.items.NMLItems;
import com.teamabnormals.caverns_and_chasms.core.registry.CCBlocks;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.PushReaction;

public class CCIntegration {
    public static final BlockDefinition<CupricSconceTorchBlock> SCONCE_CUPRIC_TORCH = NMLBlocks.registerNoItem("sconce_cupric_torch",
            () -> new CupricSconceTorchBlock(Properties.ofFullCopy(Blocks.SOUL_TORCH).sound(NMLSounds.SCONCE_TORCH)), BlockProperties.custom(true));
    public static final BlockDefinition<CupricSconceWallTorchBlock> SCONCE_CUPRIC_WALL_TORCH = NMLBlocks.registerNoItem("sconce_cupric_wall_torch",
            () -> new CupricSconceWallTorchBlock(Properties.ofFullCopy(Blocks.SOUL_WALL_TORCH).sound(NMLSounds.SCONCE_TORCH).lootFrom(SCONCE_CUPRIC_TORCH)), BlockProperties.custom(true));
    public static final BlockDefinition<ExtinguishedSconceTorchBlock> EXTINGUISHED_SCONCE_CUPRIC_TORCH = NMLBlocks.registerNoItem("extinguished_sconce_cupric_torch",
            () -> new ExtinguishedSconceTorchBlock(ParticleTypes.SOUL_FIRE_FLAME, extinguished(NMLSounds.SCONCE_TORCH)), BlockProperties.custom(true));
    public static final BlockDefinition<ExtinguishedSconceWallTorchBlock> EXTINGUISHED_SCONCE_CUPRIC_WALL_TORCH = NMLBlocks.registerNoItem("extinguished_sconce_cupric_wall_torch",
            () -> new ExtinguishedSconceWallTorchBlock(ParticleTypes.SOUL_FIRE_FLAME, extinguished(NMLSounds.SCONCE_TORCH)), BlockProperties.custom(true));
    public static final BlockDefinition<ExtinguishedTorchBlock> EXTINGUISHED_CUPRIC_TORCH = NMLBlocks.registerNoItem("extinguished_cupric_torch",
            () -> new ExtinguishedTorchBlock(ParticleTypes.SOUL_FIRE_FLAME, extinguished(SoundType.WOOD)), BlockProperties.custom(true));
    public static final BlockDefinition<ExtinguishedWallTorchBlock> EXTINGUISHED_CUPRIC_WALL_TORCH = NMLBlocks.registerNoItem("extinguished_cupric_wall_torch",
            () -> new ExtinguishedWallTorchBlock(ParticleTypes.SOUL_FIRE_FLAME, extinguished(SoundType.WOOD)), BlockProperties.custom(true));

    public static final ItemDefinition<Item> SCONCE_CUPRIC_TORCH_ITEM = NMLItems.register("sconce_cupric_torch",
            () -> new StandingAndWallBlockItem(SCONCE_CUPRIC_TORCH.get(), SCONCE_CUPRIC_WALL_TORCH.get(), new Item.Properties(), Direction.DOWN));

    public static void register() {
        NMLExtinguishables.EXTINGUISHABLES.register("cupric_torch", () -> new ExtinguishableBlockPairing(CCBlocks.CUPRIC_TORCH.get(), EXTINGUISHED_CUPRIC_TORCH.get()));
        NMLExtinguishables.EXTINGUISHABLES.register("cupric_wall_torch", () -> new ExtinguishableBlockPairing(CCBlocks.CUPRIC_WALL_TORCH.get(), EXTINGUISHED_CUPRIC_WALL_TORCH.get()));
        NMLExtinguishables.EXTINGUISHABLES.register("sconce_cupric_torch", () -> new ExtinguishableBlockPairing(SCONCE_CUPRIC_TORCH.get(), EXTINGUISHED_SCONCE_CUPRIC_TORCH.get()));
        NMLExtinguishables.EXTINGUISHABLES.register("sconce_cupric_wall_torch", () -> new ExtinguishableBlockPairing(SCONCE_CUPRIC_WALL_TORCH.get(), EXTINGUISHED_SCONCE_CUPRIC_WALL_TORCH.get()));
    }

    private static Properties extinguished(SoundType sound) {
        return Properties.of().noCollission().instabreak().sound(sound).pushReaction(PushReaction.DESTROY).noLootTable();
    }
}
