package dev.spacebod.aetherium.client.mixin.shaders;

import com.mojang.blaze3d.vertex.VertexFormat;
import dev.spacebod.aetherium.shaders.engine.TerrainVertexFormat;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Aetherium Shaders: the dynamic block pipeline uses the extended block format, so the block geometry vanilla still
 * builds (moving pistons, falling blocks) carries what packs read whenever a pack is switched on. Vanilla's own shaders
 * read their elements from it at the usual offsets.
 */
@Mixin(RenderPipelines.class)
abstract class RenderPipelinesMixin {
	@ModifyArg(method = "lambda$block$0", at = @At(value = "INVOKE",
			target = "Lcom/mojang/blaze3d/pipeline/RenderPipeline$Builder;withVertexBinding(ILcom/mojang/blaze3d/vertex/VertexFormat;)Lcom/mojang/blaze3d/pipeline/RenderPipeline$Builder;",
			ordinal = 0), index = 1)
	private static VertexFormat aetherium$terrainFormat(VertexFormat vanilla) {
		return TerrainVertexFormat.EXTENDED;
	}
}
