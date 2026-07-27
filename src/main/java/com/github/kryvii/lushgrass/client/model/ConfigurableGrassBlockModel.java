package com.github.kryvii.lushgrass.client.model;

import com.github.kryvii.lushgrass.config.ClientConfig;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class ConfigurableGrassBlockModel implements BlockStateModel {
    private final BlockStateModel fullCoverageModel;
    private final BlockStateModel vanillaModel;

    public ConfigurableGrassBlockModel(BlockStateModel fullCoverageModel, BlockStateModel vanillaModel) {
        this.fullCoverageModel = fullCoverageModel;
        this.vanillaModel = vanillaModel;
    }

    protected final BlockStateModel activeModel() {
        return ClientConfig.fullGrassBlockCoverage() ? this.fullCoverageModel : this.vanillaModel;
    }

    @Override
    public void collectParts(RandomSource random, List<BlockModelPart> parts) {
        this.activeModel().collectParts(random, parts);
    }

    @Override
    public TextureAtlasSprite particleIcon() {
        return this.activeModel().particleIcon();
    }

    @Override
    public void emitQuads(
            QuadEmitter emitter,
            BlockAndTintGetter blockView,
            BlockPos pos,
            BlockState state,
            RandomSource random,
            Predicate<@Nullable Direction> cullTest
    ) {
        this.activeModel().emitQuads(emitter, blockView, pos, state, random, cullTest);
    }

    @Override
    public @Nullable Object createGeometryKey(
            BlockAndTintGetter blockView,
            BlockPos pos,
            BlockState state,
            RandomSource random
    ) {
        boolean fullCoverage = ClientConfig.fullGrassBlockCoverage();
        Object modelKey = (fullCoverage ? this.fullCoverageModel : this.vanillaModel)
                .createGeometryKey(blockView, pos, state, random);
        return modelKey == null ? null : new GeometryKey(fullCoverage, modelKey);
    }

    @Override
    public TextureAtlasSprite particleSprite(BlockAndTintGetter blockView, BlockPos pos, BlockState state) {
        return this.activeModel().particleSprite(blockView, pos, state);
    }

    private record GeometryKey(boolean fullCoverage, Object modelKey) {
    }
}
