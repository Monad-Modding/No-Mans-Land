package com.farcr.nomansland.common.mixin;

import com.farcr.nomansland.common.entity.buddy.BuddyChunkAnchor;
import com.farcr.nomansland.common.extension.LevelChunkExtension;
import com.farcr.nomansland.common.worldevent.SunDog;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ServerLevel.class)
public abstract class ServerLevelMixin {

    @Shadow public abstract ServerLevel getLevel();

    @Unique
    private BuddyChunkAnchor nml$buddyAnchor;

    @Inject(method = "tickChunk", at = @At(value = "TAIL"))
    private void nml$tickChunk(LevelChunk chunk, int randomTickSpeed, CallbackInfo ci) {
        LevelChunkExtension extensionChunk = (LevelChunkExtension) chunk;
        if (extensionChunk.nml$shouldIgnoreBuddyAnchor()) return;
        if (this.nml$buddyAnchor == null) {
            this.nml$buddyAnchor = BuddyChunkAnchor.getOrDefault(this.getLevel());
        }
        this.nml$buddyAnchor.tickChunk(chunk);
    }

    @Inject(method = "advanceWeatherCycle",
            at = @At(value = "FIELD",
                    target = "Lnet/minecraft/network/protocol/game/ClientboundGameEventPacket;STOP_RAINING:Lnet/minecraft/network/protocol/game/ClientboundGameEventPacket$Type;",
                    opcode = Opcodes.GETSTATIC
            )
    )
    private void nml$advanceWeatherCycle(CallbackInfo ci) {
        SunDog.getOrDefault((ServerLevel) (Object) this).maybeStartFromStormEnd();
    }
}
