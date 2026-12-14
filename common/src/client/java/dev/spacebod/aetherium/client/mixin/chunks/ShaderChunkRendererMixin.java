package dev.spacebod.aetherium.client.mixin.chunks;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.spacebod.aetherium.shaders.chunks.ChunkPipelines;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ShaderCompilationParameters;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.SodiumTerrainPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Sodium now includes the vertex type in its terrain pipeline cache key. */
@Mixin(value = SodiumTerrainPipelines.class, remap = false)
abstract class ShaderChunkRendererMixin {
	@Inject(method = "compileProgram", at = @At("RETURN"))
	private static void aetherium$created(ShaderCompilationParameters params, CallbackInfoReturnable<RenderPipeline> cir) {
		if (params.stage() == null && cir.getReturnValue() != null) {
			ChunkPipelines.created(params.pass(), cir.getReturnValue());
		}
	}
}
