package com.farcr.nomansland.common.commands;

import com.farcr.nomansland.common.registry.NMLRegistries;
import com.farcr.nomansland.common.world.orevein.OreVeinSystem;
import com.farcr.nomansland.common.world.orevein.OreVeinType;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.ResourceKeyArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;

public class OreVeinCommand {
    private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.fill.failed"));

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("place")
            .requires(stack -> stack.hasPermission(2))
                .then(Commands.literal("ore_vein")
                    .then(Commands.argument("vein", ResourceKeyArgument.key(NMLRegistries.ORE_VEIN_KEY))
                        .executes(context -> place(context, BlockPos.containing(context.getSource().getPosition())))
                        .then(Commands.argument("pos", BlockPosArgument.blockPos())
                            .executes(context -> place(context, BlockPosArgument.getLoadedBlockPos(context, "pos"))))))
        );
    }

    private static int place(CommandContext<CommandSourceStack> context, BlockPos pos) throws CommandSyntaxException {
        ServerLevel level = context.getSource().getLevel();
        ResourceKey<?> key = context.getArgument("vein", ResourceKey.class);
        Holder<OreVeinType> vein = level.registryAccess().registryOrThrow(NMLRegistries.ORE_VEIN_KEY).getHolder(key.location()).orElseThrow(() -> ResourceArgument.ERROR_UNKNOWN_RESOURCE.create(key.location(), key.registry()));

        int placed = OreVeinSystem.place(level, vein.value(), pos);
        if (placed == 0) throw ERROR_FAILED.create();

        context.getSource().sendSuccess(() -> Component.translatable("commands.fill.success", placed), true);

        return placed;
    }
}
