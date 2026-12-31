package com.farcr.nomansland.client.model;

import com.farcr.nomansland.common.block.FrostedGrassBlock;
import com.mojang.math.Transformation;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IQuadTransformer;
import net.neoforged.neoforge.client.model.QuadTransformers;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.common.util.TriState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class FrostedGrassModel extends BakedModelWrapper<BakedModel> {
    private static final BlockState SNOW = Blocks.SNOW.defaultBlockState();
    private static final ModelProperty<Placement> PLACEMENT = new ModelProperty<>();

    private final BakedModel snow;

    public FrostedGrassModel(BakedModel grass, BakedModel snow) {
        super(grass);
        this.snow = snow;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
        Set<Direction> snowSides = EnumSet.noneOf(Direction.class);

        for (Direction side : Direction.values()) {
            if (Block.shouldRenderFace(SNOW, level, pos, side, pos.relative(side))) {
                snowSides.add(side);
            }
        }

        Placement placement = new Placement(FrostedGrassBlock.getGrassOffset(state, level, pos), snowSides);
        return super.getModelData(level, pos, state, modelData).derive().with(PLACEMENT, placement).build();
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        return ChunkRenderTypeSet.union(super.getRenderTypes(state, rand, data), this.getSnowRenderTypes(rand));
    }

    @Override
    public TriState useAmbientOcclusion(BlockState state, ModelData data, @Nullable RenderType renderType) {
        if (renderType != null && this.getSnowRenderTypes(RandomSource.create()).contains(renderType)) return TriState.TRUE;
        return super.useAmbientOcclusion(state, data, renderType);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData data, @Nullable RenderType renderType) {
        List<BakedQuad> quads = new ArrayList<>();
        Placement placement = data.get(PLACEMENT);

        if (renderType == null || super.getRenderTypes(state, rand, data).contains(renderType)) {
            Vec3 offset = placement == null ? Vec3.ZERO : placement.grassOffset();
            IQuadTransformer transformer = QuadTransformers.applying(new Transformation(offset.toVector3f(), null, null, null));

            for (BakedQuad quad : super.getQuads(state, side, rand, data, renderType)) {
                quads.add(transformer.process(quad));
            }
        }

        boolean sideVisible = side == null || placement == null || placement.snowSides().contains(side);

        if (sideVisible && (renderType == null || this.getSnowRenderTypes(rand).contains(renderType))) {
            quads.addAll(this.snow.getQuads(SNOW, side, rand, ModelData.EMPTY, renderType));
        }

        return quads;
    }

    private ChunkRenderTypeSet getSnowRenderTypes(RandomSource rand) {
        return this.snow.getRenderTypes(SNOW, rand, ModelData.EMPTY);
    }

    public record Placement(Vec3 grassOffset, Set<Direction> snowSides) {
    }
}
