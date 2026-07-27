package com.github.kryvii.lushgrass.client.model;

import com.github.kryvii.lushgrass.config.ClientConfig;
import java.util.List;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

@SuppressWarnings("deprecation")
public class ConfigurableGrassBlockModel implements BlockStateModel {
    private final BlockStateModel fullCoverageModel;
    private final BlockStateModel vanillaModel;

    public ConfigurableGrassBlockModel(BlockStateModel fullCoverageModel, BlockStateModel vanillaModel) {
        this.fullCoverageModel = fullCoverageModel;
        this.vanillaModel = vanillaModel;
    }

    protected final BlockStateModel activeModel() {
        return ClientConfig.FULL_GRASS_BLOCK_COVERAGE.getAsBoolean()
                ? this.fullCoverageModel
                : this.vanillaModel;
    }

    @Override
    public void collectParts(RandomSource random, List<BlockModelPart> parts) {
        this.activeModel().collectParts(random, parts);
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
    }

    @Override
    public @Nullable Object createGeometryKey(
            BlockAndTintGetter level,
            BlockPos pos,
            BlockState state,
            RandomSource random
    ) {
        boolean fullCoverage = ClientConfig.FULL_GRASS_BLOCK_COVERAGE.getAsBoolean();
        Object modelKey = (fullCoverage ? this.fullCoverageModel : this.vanillaModel)
                .createGeometryKey(level, pos, state, random);
        return modelKey == null ? null : new GeometryKey(fullCoverage, modelKey);
    }

    @Override
    public TextureAtlasSprite particleIcon() {
        return this.activeModel().particleIcon();
    }

    @Override
    public TextureAtlasSprite particleIcon(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return this.activeModel().particleIcon(level, pos, state);
    }

    private record GeometryKey(boolean fullCoverage, Object modelKey) {
    }
}
