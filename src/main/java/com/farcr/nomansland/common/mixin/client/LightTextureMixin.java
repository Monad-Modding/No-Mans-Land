package com.farcr.nomansland.common.mixin.client;

import com.farcr.nomansland.client.renderer.FriendMoonRenderer;
import com.farcr.nomansland.client.renderer.dreams.ClientDreamRenderer;
import com.farcr.nomansland.common.mixin.plugin.annotation.IfModAbsent;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.LightTexture;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


/*
* https://github.com/HaXrDEV/True-Darkness-Refabricated/blob/main/src/client/java/grondag/darkness/Darkness.java#L123
*/
@Mixin(LightTexture.class)
@IfModAbsent("delightmap")
public class LightTextureMixin {
    @Final
    @Shadow
    private NativeImage lightPixels;

    @Inject(method = "updateLightTexture",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/texture/DynamicTexture;upload()V"
            )
    )
    private void nml$trueDarknessUpload(float partialTicks, CallbackInfo ci) {
        if (lightPixels != null) {
            ClientDreamRenderer.getInstance().darkenLightmap(lightPixels);
        }
    }

    @ModifyArg(method = "updateLightTexture",
               at = @At(
                       value = "INVOKE",
                       target = "Lorg/joml/Vector3f;add(Lorg/joml/Vector3fc;)Lorg/joml/Vector3f;"
               ),
               index = 0
    )
    private Vector3fc nml$friendMoonDarkenSkyLight(Vector3fc v, @Local(ordinal = 0) int skyLight, @Local(ordinal = 2) Vector3f skyLightColor) {
        FriendMoonRenderer.getInstance().modifySkyLightColor(skyLightColor, skyLight);
        return skyLightColor;
    }
    @Inject(method = "updateLightTexture",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/joml/Vector3f;set(FFF)Lorg/joml/Vector3f;",
                    shift = At.Shift.AFTER
            )
    )
    private void nml$friendMoonDarkenBlockLight(float partialTicks, CallbackInfo ci, @Local(ordinal = 1) int blockLight, @Local(ordinal = 1) Vector3f blockLightColor) {
        FriendMoonRenderer.getInstance().modifyBlockLightColor(blockLightColor, blockLight);
    }
    @ModifyArg(method = "updateLightTexture",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/joml/Vector3f;lerp(Lorg/joml/Vector3fc;F)Lorg/joml/Vector3f;",
                    ordinal = 2
            ),
            index = 1
    )
    private float nml$friendMoonDarkenAmbientLight(float ambientLight) {
        return FriendMoonRenderer.getInstance().modifyAmbientLightFactor(ambientLight);
    }
}
