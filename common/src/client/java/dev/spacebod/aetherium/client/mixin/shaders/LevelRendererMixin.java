package dev.spacebod.aetherium.client.mixin.shaders;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import dev.spacebod.aetherium.shaders.engine.CrackRouting;
import dev.spacebod.aetherium.shaders.engine.EntityPhases;
import dev.spacebod.aetherium.shaders.engine.ShaderPackEngine;
import dev.spacebod.aetherium.shaders.pathways.HorizonRenderer;
import java.util.Optional;
import java.util.OptionalDouble;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.OptionsRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Aetherium Shaders: the pack's deferred passes run between the opaque world and the translucents. Vanilla's
 * classic-transparency path draws both in one render pass, so while a pack is active the translucent half is deferred
 * until the opaque pass has closed and the engine has taken depthtex1 and run the deferred passes, then replayed in a
 * second render pass on the same targets (the split vanilla's improved-transparency path makes too). The pack's horizon
 * box ({@link HorizonRenderer}) is drawn in the main pass after its clear.
 */
@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
	@Shadow
	@Final
	private LevelTargetBundle targets;

	@Shadow @Final private OptionsRenderState optionsRenderState;

	/** Packs need sky geometry in the main pass, before terrain, instead of a later fog texture blit. */
	@WrapMethod(method = "render")
	private void aetherium$worldSky(GraphicsResourceAllocator resources, boolean outline, CameraRenderState camera,
			GpuBufferSlice fog, boolean consistentDepth, Operation<Void> original) {
		boolean improvedFog = optionsRenderState.improvedFog;
		try {
			if (ShaderPackEngine.get().worldActive()) optionsRenderState.improvedFog = false;
			original.call(resources, outline, camera, fog, consistentDepth);
		} finally {
			optionsRenderState.improvedFog = improvedFog;
		}
	}

	@Shadow
	protected abstract void executeClassicTransparency(ChunkSectionsToRender chunkSectionsToRender, ChunkSectionsToRender.ImprovedFogTextures fog,
			FeatureRenderDispatcher.PreparedFrame featureFrame, RenderPass renderPass, boolean waterMask);

	@Unique
	private @Nullable ChunkSectionsToRender aetherium$shaderSections;
	@Unique private ChunkSectionsToRender.ImprovedFogTextures aetherium$fog;
	@Unique private boolean aetherium$waterMask;
	@Unique
	private FeatureRenderDispatcher.@Nullable PreparedFrame aetherium$shaderFeatures;

	/** The shadow map (then the prepare passes) renders before the world, once this frame's sections are known. */
	@Inject(method = "render", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/LevelRenderer;addMainPass(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;Z)V"))
	private void aetherium$shadows(CallbackInfo ci, @Local FeatureRenderDispatcher.PreparedFrame featureFrame) {
		ShaderPackEngine.get().renderShadows((LevelRenderer) (Object) this, featureFrame);
	}

	/** The main pass now performs its own clear. Draw the horizon immediately after it. */
	@Inject(method = "lambda$addMainPass$0", at = @At(value = "INVOKE",
			target = "Lcom/mojang/blaze3d/systems/RenderSystem;bindDefaultUniforms(Lcom/mojang/renderpearl/api/commands/RenderPass;)V",
			ordinal = 0, shift = At.Shift.AFTER))
	private void aetherium$horizon(CallbackInfo ci, @Local RenderPass pass) {
		HorizonRenderer.draw(pass);
	}

	@WrapOperation(method = "lambda$addMainPass$0", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/LevelRenderer;executeClassicTransparency(Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender$ImprovedFogTextures;Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;Lcom/mojang/renderpearl/api/commands/RenderPass;Z)V"))
	private void aetherium$deferTranslucents(LevelRenderer self, ChunkSectionsToRender sections, ChunkSectionsToRender.ImprovedFogTextures fog,
			FeatureRenderDispatcher.PreparedFrame features, RenderPass renderPass, boolean waterMask, Operation<Void> original) {
		if (!ShaderPackEngine.get().worldActive()) {
			original.call(self, sections, fog, features, renderPass, waterMask);
			return;
		}
		aetherium$shaderSections = sections;
		aetherium$fog = fog;
		aetherium$waterMask = waterMask;
		aetherium$shaderFeatures = features;
	}

	/** The block-breaking cracks go to the breaking overlay, drawn after the deferred passes ({@link CrackRouting}). */
	@WrapMethod(method = "submitBlockDestroyAnimation")
	private void aetherium$cracksAfterDeferred(PoseStack poseStack, SubmitNodeCollector collector, LevelRenderState state, Operation<Void> original) {
		CrackRouting.submitting(true);
		try {
			original.call(poseStack, collector, state);
		} finally {
			CrackRouting.submitting(false);
		}
	}

	/** The translucent entity phases go with the solid entities, before the deferred passes ({@link EntityPhases}). */
	@WrapOperation(method = "executeSolid", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;executeSolid(Lcom/mojang/renderpearl/api/commands/RenderPass;)V"))
	private void aetherium$entitiesTogether(FeatureRenderDispatcher.PreparedFrame features, RenderPass renderPass, Operation<Void> original) {
		original.call(features, renderPass);
		EntityPhases.afterSolid(features, renderPass);
	}

	/** Vanilla's translucent features, without the entity phases already drawn with the solid entities. */
	@WrapOperation(method = "executeClassicTransparency", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;executeTranslucent(Lcom/mojang/renderpearl/api/commands/RenderPass;)V"))
	private void aetherium$translucentRest(FeatureRenderDispatcher.PreparedFrame features, RenderPass renderPass, Operation<Void> original) {
		if (!EntityPhases.executeTranslucentRest(features, renderPass)) {
			original.call(features, renderPass);
		}
	}

	@Inject(method = "lambda$addMainPass$0", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/commands/RenderPass;close()V",
			ordinal = 0, shift = At.Shift.AFTER))
	private void aetherium$afterOpaque(CallbackInfo ci, @Local RenderTarget mainTarget) {
		ChunkSectionsToRender sections = aetherium$shaderSections;
		FeatureRenderDispatcher.PreparedFrame features = aetherium$shaderFeatures;
		if (sections == null || features == null) {
			return;
		}
		aetherium$shaderSections = null;
		aetherium$shaderFeatures = null;
		ShaderPackEngine.get().afterOpaque(mainTarget);
		dev.spacebod.aetherium.client.DevHooks.stageBegin("shaders:translucent");
		try (RenderPass translucent = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Main (translucent, shaders)",
				net.minecraft.client.renderer.RenderPassLayouts.COLOR_DEPTH, mainTarget.getColorTextureView(), Optional.empty(), mainTarget.getDepthTextureView(), OptionalDouble.empty())) {
			RenderSystem.bindDefaultUniforms(translucent);
			translucent.setUniform("WaterMaskSampler", targets.waterMask.get().getColorTextureView(),
					RenderSystem.getSamplerCache().getClampToEdge(com.mojang.renderpearl.api.textures.FilterMode.NEAREST));
			executeClassicTransparency(sections, aetherium$fog, features, translucent, aetherium$waterMask);
		} finally {
			aetherium$fog = null;
			dev.spacebod.aetherium.client.DevHooks.stageEnd();
		}
	}
}
