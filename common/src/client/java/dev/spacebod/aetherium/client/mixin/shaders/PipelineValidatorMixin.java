package dev.spacebod.aetherium.client.mixin.shaders;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.SpvModule;
import com.mojang.renderpearl.frontend.shaders.PipelineValidator;
import dev.spacebod.aetherium.shaders.engine.StorageSet;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Validate the same descriptors that PipelineBuilder assigned to vanilla's bind group. */
@Mixin(PipelineValidator.class)
abstract class PipelineValidatorMixin {
	@ModifyExpressionValue(method = "validatePipelineCreateInfo",
			at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/pipeline/SpvModule$Reflection;descriptors()Ljava/util/List;"))
	private static List<SpvModule.Reflection.Descriptor> aetherium$skipStorageSet(List<SpvModule.Reflection.Descriptor> descriptors,
			@Local(argsOnly = true) CompiledRenderPipeline.CreateInfo info) {
		return StorageSet.vanillaDescriptors(info.name(), descriptors);
	}
}
