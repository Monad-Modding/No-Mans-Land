package com.farcr.nomansland.common.mixin.client.integration;

import com.farcr.nomansland.client.renderer.FriendMoonRenderer;
import com.farcr.nomansland.client.renderer.dreams.ClientDreamRenderer;
import com.farcr.nomansland.common.mixin.plugin.annotation.IfModPresent;
import com.mojang.blaze3d.platform.NativeImage;
import net.mehvahdjukaar.polytone.content.lightmap.Lightmap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@IfModPresent("polytone")
@Mixin(Lightmap.class)
public abstract class PolytoneLightmapMixin {

    @Inject(method = "applyToLightTexture", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/DynamicTexture;upload()V"), remap = false)
    private void nml$darkenPolytoneLightmap(LightTexture lightTexture, NativeImage pixels, DynamicTexture texture, Minecraft minecraft, ClientLevel level, float partialTicks, float flicker, CallbackInfo ci) {
        FriendMoonRenderer.getInstance().darkenLightmap(pixels);
        ClientDreamRenderer.getInstance().darkenLightmap(pixels);
    }
}
