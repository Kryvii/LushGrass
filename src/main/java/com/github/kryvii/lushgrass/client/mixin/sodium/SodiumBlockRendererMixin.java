package com.github.kryvii.lushgrass.client.mixin.sodium;

import com.github.kryvii.lushgrass.LushGrass;
import com.github.kryvii.lushgrass.client.compat.iris.IrisMaterialBridge;
import com.github.kryvii.lushgrass.client.compat.sodium.QuadTintIndexAccess;
import com.github.kryvii.lushgrass.client.compat.sodium.SodiumQuadBridge;
import com.github.kryvii.lushgrass.client.model.GrassBlockTuftModel;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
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
    private static final AtomicBoolean lushGrass$quadFailureLogged = new AtomicBoolean();

    @Unique
    private static volatile IrisMaterialBridge lushGrass$materialBridge;

    @Unique
    private static volatile SodiumQuadBridge lushGrass$quadBridge;

    @Unique
    private int lushGrass$shortGrassMaterialId = -1;

    @Unique
    private boolean lushGrass$renderingGrassBlock;

    @Unique
    private boolean lushGrass$materialOverridden;

    @Unique
    private BlockAndTintGetter lushGrass$level;

    @Unique
    private int lushGrass$tuftPackedLight;

    @Inject(method = "prepare", at = @At("HEAD"), require = 0)
    private void lushGrass$prepareMaterials(
            @Coerce Object buffers,
            @Coerce Object level,
            @Coerce Object collector,
            CallbackInfo callback
    ) {
        this.lushGrass$level = level instanceof BlockAndTintGetter getter ? getter : null;
        this.lushGrass$shortGrassMaterialId = -1;
        if (!IrisMaterialBridge.isAvailable()) {
            return;
        }

        try {
            this.lushGrass$shortGrassMaterialId =
                    lushGrass$getMaterialBridge(this.getClass()).shortGrassMaterialId();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
            lushGrass$logFailure(exception);
        }
    }

    @Inject(method = "renderModel", at = @At("HEAD"), require = 0)
    private void lushGrass$beginModel(
            BlockStateModel model,
            BlockState state,
            BlockPos pos,
            BlockPos origin,
            CallbackInfo callback
    ) {
        this.lushGrass$restoreMaterial();
        this.lushGrass$renderingGrassBlock = state.is(Blocks.GRASS_BLOCK);
        this.lushGrass$tuftPackedLight = this.lushGrass$renderingGrassBlock && this.lushGrass$level != null
                ? LightCoordsUtil.getLightCoords(this.lushGrass$level, pos.above())
                : 0;
    }

    @Inject(method = "processQuad", at = @At("HEAD"), require = 0)
    private void lushGrass$beginQuad(@Coerce Object quad, CallbackInfo callback) {
        if (!this.lushGrass$renderingGrassBlock
                || !(quad instanceof QuadTintIndexAccess access)
                || access.lushGrass$getTintIndex() != GrassBlockTuftModel.TUFT_TINT_INDEX) {
            return;
        }

        try {
            lushGrass$getQuadBridge(quad.getClass()).prepareTuft(quad, this.lushGrass$tuftPackedLight);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
            lushGrass$logQuadFailure(exception);
            return;
        }

        if (this.lushGrass$shortGrassMaterialId < 0 || this.lushGrass$materialOverridden) {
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

    @Inject(method = "renderModel", at = @At("TAIL"), require = 0)
    private void lushGrass$endModel(
            BlockStateModel model,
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
    private static SodiumQuadBridge lushGrass$getQuadBridge(Class<?> quadClass)
            throws ReflectiveOperationException {
        SodiumQuadBridge bridge = lushGrass$quadBridge;
        if (bridge != null && bridge.supports(quadClass)) {
            return bridge;
        }

        bridge = SodiumQuadBridge.create(quadClass);
        lushGrass$quadBridge = bridge;
        return bridge;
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
    private static void lushGrass$logQuadFailure(Throwable exception) {
        if (lushGrass$quadFailureLogged.compareAndSet(false, true)) {
            LushGrass.LOGGER.warn(
                    "Could not apply Lush Grass tuft colors and lighting in Sodium.",
                    exception
            );
        }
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
