package com.github.kryvii.lushgrass.client.mixin.sodium;

import com.github.kryvii.lushgrass.LushGrass;
import com.github.kryvii.lushgrass.client.compat.iris.IrisMaterialBridge;
import com.github.kryvii.lushgrass.client.compat.sodium.QuadTintIndexAccess;
import com.github.kryvii.lushgrass.client.model.GrassBlockTuftModel;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer", remap = false)
public abstract class SodiumBlockRendererMixin {
    @Unique
    private static final AtomicBoolean lushGrass$enabledLogged = new AtomicBoolean();

    @Unique
    private static final AtomicBoolean lushGrass$failureLogged = new AtomicBoolean();

    @Unique
    private static volatile IrisMaterialBridge lushGrass$materialBridge;

    @Unique
    private int lushGrass$shortGrassMaterialId = -1;

    @Unique
    private boolean lushGrass$renderingGrassBlock;

    @Unique
    private boolean lushGrass$materialOverridden;

    @Inject(method = "prepare", at = @At("HEAD"), require = 0)
    private void lushGrass$prepareMaterials(
            @Coerce Object buffers,
            @Coerce Object level,
            @Coerce Object collector,
            CallbackInfo callback
    ) {
        this.lushGrass$shortGrassMaterialId = -1;
        try {
            this.lushGrass$shortGrassMaterialId =
                    lushGrass$getMaterialBridge(this.getClass()).shortGrassMaterialId();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
            lushGrass$logFailure(exception);
        }
    }

    @Inject(method = "renderModel", at = @At("HEAD"), require = 0)
    private void lushGrass$beginModel(
            BakedModel model,
            BlockState state,
            BlockPos pos,
            BlockPos origin,
            CallbackInfo callback
    ) {
        this.lushGrass$renderingGrassBlock = state.is(Blocks.GRASS_BLOCK);
        this.lushGrass$materialOverridden = false;
    }

    @Inject(method = "processQuad", at = @At("HEAD"), require = 0)
    private void lushGrass$beginQuad(@Coerce Object quad, CallbackInfo callback) {
        this.lushGrass$materialOverridden = false;
        if (!this.lushGrass$renderingGrassBlock
                || this.lushGrass$shortGrassMaterialId < 0
                || !(quad instanceof QuadTintIndexAccess access)
                || access.lushGrass$getTintIndex() != GrassBlockTuftModel.TUFT_TINT_INDEX) {
            return;
        }

        try {
            lushGrass$getMaterialBridge(this.getClass()).override(this, this.lushGrass$shortGrassMaterialId);
            this.lushGrass$materialOverridden = true;
            if (lushGrass$enabledLogged.compareAndSet(false, true)) {
                LushGrass.LOGGER.info("Enabled Iris short-grass materials for Lush Grass tufts.");
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
            lushGrass$logFailure(exception);
        }
    }

    @Inject(method = "processQuad", at = @At("TAIL"), require = 0)
    private void lushGrass$endQuad(@Coerce Object quad, CallbackInfo callback) {
        this.lushGrass$restoreMaterial();
    }

    @Inject(method = "renderModel", at = @At("TAIL"), require = 0)
    private void lushGrass$endModel(
            BakedModel model,
            BlockState state,
            BlockPos pos,
            BlockPos origin,
            CallbackInfo callback
    ) {
        this.lushGrass$restoreMaterial();
        this.lushGrass$renderingGrassBlock = false;
    }

    @Unique
    private void lushGrass$restoreMaterial() {
        if (!this.lushGrass$materialOverridden) {
            return;
        }

        try {
            lushGrass$getMaterialBridge(this.getClass()).restore(this);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
            lushGrass$logFailure(exception);
        } finally {
            this.lushGrass$materialOverridden = false;
        }
    }

    @Unique
    private static IrisMaterialBridge lushGrass$getMaterialBridge(Class<?> rendererClass)
            throws ReflectiveOperationException {
        IrisMaterialBridge bridge = lushGrass$materialBridge;
        if (bridge != null && bridge.supports(rendererClass)) {
            return bridge;
        }

        bridge = IrisMaterialBridge.create(rendererClass);
        lushGrass$materialBridge = bridge;
        return bridge;
    }

    @Unique
    private static void lushGrass$logFailure(Throwable exception) {
        if (lushGrass$failureLogged.compareAndSet(false, true)) {
            LushGrass.LOGGER.warn(
                    "Could not apply the Iris short-grass material; grass tufts will use the grass-block material.",
                    exception
            );
        }
    }
}
