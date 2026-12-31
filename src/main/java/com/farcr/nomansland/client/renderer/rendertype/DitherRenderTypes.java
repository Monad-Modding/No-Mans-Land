package com.farcr.nomansland.client.renderer.rendertype;

import com.farcr.nomansland.NoMansLand;
import com.farcr.nomansland.common.integration.Mods;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

public class DitherRenderTypes implements ResourceManagerReloadListener {
    public static final DitherRenderTypes INSTANCE = new DitherRenderTypes();
    public static final RenderStateShard.ShaderStateShard SHADER_STATE = new RenderStateShard.ShaderStateShard(() -> DitherRenderTypes.shader);
    private static final int[] BAYER = {1, 9, 3, 11, 13, 5, 15, 7, 4, 12, 2, 10, 16, 8, 14, 6};
    private static final Function<ResourceLocation, RenderType> ENTITY = Util.memoize(texture -> create("nomansland:entity_dither", texture, RenderStateShard.NO_LAYERING));
    private static final Function<ResourceLocation, RenderType> ARMOR = Util.memoize(texture -> create("nomansland:armor_dither", texture, RenderStateShard.VIEW_OFFSET_Z_LAYERING));

    @Nullable
    private static ShaderInstance shader;

    private final Map<ResourceLocation, ResourceLocation[]> textures = new HashMap<>();

    public static void setShader(ShaderInstance shader) {
        DitherRenderTypes.shader = shader;
    }

    public static RenderType entity(ResourceLocation texture, float alpha) {
        if (useShader()) return ENTITY.apply(texture);
        return RenderType.entityCutoutNoCull(INSTANCE.getTexture(texture, alpha));
    }

    public static RenderType armor(ResourceLocation texture, float alpha) {
        if (useShader()) return ARMOR.apply(texture);
        return RenderType.armorCutoutNoCull(INSTANCE.getTexture(texture, alpha));
    }

    private static boolean useShader() {
        if (shader == null) return false;

        return !Mods.IRIS.isLoaded() || !IrisApi.getInstance().isShaderPackInUse();
    }

    private static RenderType create(String name, ResourceLocation texture, RenderStateShard.LayeringStateShard layering) {
        RenderType.CompositeState state = RenderType.CompositeState.builder()
                .setShaderState(SHADER_STATE)
                .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                .setTransparencyState(RenderStateShard.NO_TRANSPARENCY)
                .setCullState(RenderStateShard.NO_CULL)
                .setLightmapState(RenderStateShard.LIGHTMAP)
                .setOverlayState(RenderStateShard.OVERLAY)
                .setLayeringState(layering)
                .createCompositeState(true);

        return RenderType.create(name, DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, false, state);
    }

    private ResourceLocation getTexture(ResourceLocation texture, float alpha) {
        int level = Mth.clamp(Math.round(alpha * 16), 0, 16);
        ResourceLocation[] levels = this.textures.computeIfAbsent(texture, key -> new ResourceLocation[17]);
        if (levels[level] == null) {
            levels[level] = this.bake(texture, level);
        }

        return levels[level];
    }

    private ResourceLocation bake(ResourceLocation texture, int level) {
        Minecraft minecraft = Minecraft.getInstance();
        Optional<Resource> resource = minecraft.getResourceManager().getResource(texture);
        if (resource.isEmpty()) return texture;

        try (InputStream stream = resource.get().open()) {
            NativeImage image = NativeImage.read(stream);
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int pixel = image.getPixelRGBA(x, y);
                    boolean kept = (pixel >>> 24) * level >= BAYER[(y & 3) * 4 + (x & 3)] * 255;
                    image.setPixelRGBA(x, y, kept ? pixel | 0xFF000000 : 0);
                }
            }

            ResourceLocation id = NoMansLand.location("dither/" + texture.getNamespace() + "/" + texture.getPath() + "/" + level);
            minecraft.getTextureManager().register(id, new DynamicTexture(image));

            return id;
        } catch (IOException e) {
            NoMansLand.LOGGER.warn("Could not read {} to dither it", texture, e);
            return texture;
        }
    }

    @Override
    public void onResourceManagerReload(ResourceManager manager) {
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        for (Map.Entry<ResourceLocation, ResourceLocation[]> entry : this.textures.entrySet()) {
            for (ResourceLocation id : entry.getValue()) {
                if (id != null && !id.equals(entry.getKey())) {
                    textureManager.release(id);
                }
            }
        }

        this.textures.clear();
    }
}
