package dev.spacebod.aetherium.client.mixin.shaders;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.renderpearl.frontend.shaders.SPIRVModule;
import dev.spacebod.aetherium.client.gpu.GeometryStages;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The RenderPearl API represents pack geometry as a vertex module until it reaches Vulkan. */
@Mixin(SPIRVModule.class)
abstract class SpirvModuleMixin {
	@ModifyExpressionValue(method = "doReflection", at = @At(value = "INVOKE",
			target = "Lcom/mojang/renderpearl/frontend/shaders/SpvUtil;executionModel(Lcom/mojang/renderpearl/api/pipeline/ShaderType;)I"))
	private int aetherium$executionModel(int model) {
		return GeometryStages.compilingStage() ? 3 /* SpvExecutionModelGeometry */ : model;
	}
}
