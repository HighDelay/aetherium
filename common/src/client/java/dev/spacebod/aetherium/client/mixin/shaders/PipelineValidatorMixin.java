package dev.spacebod.aetherium.client.mixin.shaders;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import com.mojang.renderpearl.api.pipeline.SpvModule;
import com.mojang.renderpearl.frontend.shaders.PipelineValidator;
import com.mojang.renderpearl.util.ShaderCompileException;
import dev.spacebod.aetherium.client.gpu.GeometryStages;
import dev.spacebod.aetherium.client.gpu.PackModules;
import dev.spacebod.aetherium.client.gpu.StorageFeatures;
import dev.spacebod.aetherium.shaders.engine.StorageSet;
import java.util.List;
import java.util.Optional;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Keep RenderPearl's second validation pass consistent with the pack pipeline builder. */
@Mixin(PipelineValidator.class)
abstract class PipelineValidatorMixin {
	/** The Vulkan backend receives the original blend states, already checked by PackRenderPipeline. */
	@ModifyExpressionValue(method = "validatePipelineCreateInfo", at = @At(value = "INVOKE",
			target = "Lcom/mojang/renderpearl/api/pipeline/ColorTargetState;blendFunction()Ljava/util/Optional;"))
	private static Optional<BlendFunction> aetherium$independentBlending(Optional<BlendFunction> blend,
			@Local(argsOnly = true) CompiledRenderPipeline.CreateInfo info) {
		return blend.isPresent() && PackModules.ours(info.name()) && StorageFeatures.has(StorageFeatures.INDEPENDENT_BLEND)
				? Optional.empty() : blend;
	}

	/**
	 * The last VERTEX module is the geometry stage when present. Its outputs feed the fragment stage,
	 * but the vertex buffer layout must still be checked against the original vertex stage's inputs.
	 */
	@ModifyExpressionValue(method = "validatePipelineCreateInfo", at = @At(value = "INVOKE", ordinal = 0,
			target = "Lcom/mojang/renderpearl/api/pipeline/SpvModule$Reflection;inputs()Ljava/util/List;"))
	private static List<SpvModule.Reflection.InterfaceVariable> aetherium$vertexInputs(List<SpvModule.Reflection.InterfaceVariable> inputs,
			@Local(argsOnly = true) CompiledRenderPipeline.CreateInfo info) throws ShaderCompileException {
		if (info.shaders().getLast() instanceof GeometryStages.Module) {
			for (SpvModule stage : info.shaders()) {
				if (stage.type() == ShaderType.VERTEX && !(stage instanceof GeometryStages.Module)) {
					return stage.reflect().inputs();
				}
			}
		}
		return inputs;
	}

	@ModifyExpressionValue(method = "validatePipelineCreateInfo",
			at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/pipeline/SpvModule$Reflection;descriptors()Ljava/util/List;"))
	private static List<SpvModule.Reflection.Descriptor> aetherium$skipStorageSet(List<SpvModule.Reflection.Descriptor> descriptors,
			@Local(argsOnly = true) CompiledRenderPipeline.CreateInfo info) {
		return StorageSet.vanillaDescriptors(info.name(), descriptors);
	}
}
