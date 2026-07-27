package com.github.kryvii.lushgrass.client.model;

import com.github.kryvii.lushgrass.config.ClientConfig;
import java.util.List;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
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
    public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
        this.activeModel().collectParts(random, parts);
    }

    @Override
    public void collectParts(
            BlockAndTintGetter level,
            BlockPos pos,
            BlockState state,
            RandomSource random,
            List<BlockStateModelPart> parts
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
    public Material.Baked particleMaterial() {
        return this.activeModel().particleMaterial();
    }

    @Override
    public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return this.activeModel().particleMaterial(level, pos, state);
    }

    @Override
    @BakedQuad.MaterialFlags
    public int materialFlags() {
        return this.fullCoverageModel.materialFlags() | this.vanillaModel.materialFlags();
    }

    @Override
    @BakedQuad.MaterialFlags
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return this.activeModel().materialFlags(level, pos, state);
    }

    private record GeometryKey(boolean fullCoverage, Object modelKey) {
    }
}
