package com.github.kryvii.lushgrass.client.mixin;

import com.github.kryvii.lushgrass.client.model.GrassBlockTuftModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBlockRenderer.class)
public abstract class ModelBlockRendererMixin {
    @Inject(method = "putQuadData", at = @At("HEAD"))
    private void lushGrass$prepareTuftLight(
            BlockAndTintGetter level,
            BlockState state,
            BlockPos pos,
            VertexConsumer consumer,
            PoseStack.Pose pose,
            BakedQuad quad,
            ModelBlockRenderer.CommonRenderStorage storage,
            int overlay,
            CallbackInfo callback
    ) {
        if (quad.tintIndex() == GrassBlockTuftModel.TUFT_TINT_INDEX) {
            Arrays.fill(storage.lightmap, LevelRenderer.getLightColor(level, pos.above()));
        }
    }

    @ModifyArg(
            method = "putQuadData",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/color/block/BlockColors;getColor(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;I)I"
            ),
            index = 3
    )
    private int lushGrass$normalizeTuftTintIndex(int tintIndex) {
        return tintIndex == GrassBlockTuftModel.TUFT_TINT_INDEX ? 0 : tintIndex;
    }
}
