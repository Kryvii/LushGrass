package com.github.kryvii.lushgrass.client.model;

import com.github.kryvii.lushgrass.config.ClientConfig;
import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.quad.QuadTransforms;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

@SuppressWarnings("deprecation")
public final class GrassBlockTuftModel extends ConfigurableGrassBlockModel {
    public static final int TUFT_TINT_INDEX = 0x4C47;

    private static final int TUFT_OFFSET_SEED_X = 17;
    private static final int TUFT_OFFSET_SEED_Z = 31;
    private static final float TUFT_HEIGHT_SCALE = 0.4375F;
    private static final BlockState SHORT_GRASS_STATE = Blocks.SHORT_GRASS.defaultBlockState();

    private final BlockStateModel tuftModel;

    public GrassBlockTuftModel(
            BlockStateModel fullCoverageModel,
            BlockStateModel vanillaModel,
            BlockStateModel tuftModel
    ) {
        super(fullCoverageModel, vanillaModel);
        this.tuftModel = tuftModel;
    }

    @Override
    public void collectParts(
            BlockAndTintGetter level,
            BlockPos pos,
            BlockState state,
            RandomSource random,
            List<BlockModelPart> parts
    ) {
        this.activeModel().collectParts(level, pos, state, random, parts);
        if (!shouldRenderTuft(level, state, pos)) {
            return;
        }

        BlockPos tuftPos = pos.above();
        Vec3 offset = SHORT_GRASS_STATE.getOffset(
                tuftPos.offset(TUFT_OFFSET_SEED_X, 0, TUFT_OFFSET_SEED_Z)
        );
        List<BlockModelPart> tuftParts = new ArrayList<>();
        this.tuftModel.collectParts(
                level,
                tuftPos,
                SHORT_GRASS_STATE,
                RandomSource.create(42L),
                tuftParts
        );
        for (BlockModelPart part : tuftParts) {
            parts.add(new TuftBlockModelPart(part, offset));
        }
    }

    @Override
    public @Nullable Object createGeometryKey(
            BlockAndTintGetter level,
            BlockPos pos,
            BlockState state,
            RandomSource random
    ) {
        Object baseKey = super.createGeometryKey(level, pos, state, random);
        if (baseKey == null) {
            return null;
        }
        if (!shouldRenderTuft(level, state, pos)) {
            return new GeometryKey(baseKey, false, Vec3.ZERO);
        }

        BlockPos tuftPos = pos.above();
        Vec3 offset = SHORT_GRASS_STATE.getOffset(
                tuftPos.offset(TUFT_OFFSET_SEED_X, 0, TUFT_OFFSET_SEED_Z)
        );
        return new GeometryKey(baseKey, true, offset);
    }

    private static boolean shouldRenderTuft(BlockAndTintGetter level, BlockState state, BlockPos pos) {
        if (!ClientConfig.RENDER_GRASS_TUFTS.getAsBoolean()
                || !state.is(Blocks.GRASS_BLOCK)
                || state.getValue(SnowyDirtBlock.SNOWY)) {
            return false;
        }

        BlockPos tuftPos = pos.above();
        BlockState aboveState = level.getBlockState(tuftPos);
        return !Block.isShapeFullBlock(aboveState.getCollisionShape(level, tuftPos));
    }

    private static BakedQuad transformTuftQuad(BakedQuad quad, Transformation transformation) {
        BakedQuad transformed = QuadTransforms.applyTransformation(quad, transformation);
        return new BakedQuad(
                transformed.position0(),
                transformed.position1(),
                transformed.position2(),
                transformed.position3(),
                transformed.packedUV0(),
                transformed.packedUV1(),
                transformed.packedUV2(),
                transformed.packedUV3(),
                TUFT_TINT_INDEX,
                transformed.direction(),
                transformed.sprite(),
                transformed.shade(),
                transformed.lightEmission(),
                transformed.bakedNormals(),
                transformed.bakedColors(),
                false
        );
    }

    private record GeometryKey(Object baseKey, boolean tuft, Vec3 offset) {
    }

    private static final class TuftBlockModelPart implements BlockModelPart {
        private final Map<Direction, List<BakedQuad>> culledQuads = new EnumMap<>(Direction.class);
        private final List<BakedQuad> unculledQuads;
        private final TextureAtlasSprite particleIcon;

        private TuftBlockModelPart(BlockModelPart original, Vec3 offset) {
            Transformation transformation = new Transformation(
                    new Vector3f((float) offset.x, (float) (1.0D + offset.y), (float) offset.z),
                    null,
                    new Vector3f(1.0F, TUFT_HEIGHT_SCALE, 1.0F),
                    null
            );
            for (Direction direction : Direction.values()) {
                this.culledQuads.put(
                        direction,
                        transformQuads(original.getQuads(direction), transformation)
                );
            }
            this.unculledQuads = transformQuads(original.getQuads(null), transformation);
            this.particleIcon = original.particleIcon();
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable Direction direction) {
            return direction == null ? this.unculledQuads : this.culledQuads.get(direction);
        }

        @Override
        public boolean useAmbientOcclusion() {
            return false;
        }

        @Override
        public TriState ambientOcclusion() {
            return TriState.FALSE;
        }

        @Override
        public TextureAtlasSprite particleIcon() {
            return this.particleIcon;
        }

        @Override
        public ChunkSectionLayer getRenderType(BlockState state) {
            return ChunkSectionLayer.CUTOUT;
        }

        private static List<BakedQuad> transformQuads(
                List<BakedQuad> quads,
                Transformation transformation
        ) {
            return quads.stream()
                    .map(quad -> transformTuftQuad(quad, transformation))
                    .toList();
        }
    }
}
