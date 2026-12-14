package dev.spacebod.aetherium.client.mixin.shaders;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.pipeline.GlslCompiler;
import com.mojang.blaze3d.pipeline.PipelineBuilder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.ShaderSource;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import com.mojang.renderpearl.api.pipeline.SpvModule;
import com.mojang.renderpearl.util.ShaderCompileException;
import dev.spacebod.aetherium.client.gpu.GeometryStages;
import dev.spacebod.aetherium.shaders.engine.StorageBindings;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Include pack geometry in the same reflection and binding pass as the other stages. */
@Mixin(PipelineBuilder.class)
abstract class PipelineBuilderMixin {
	@Shadow @Final private GlslCompiler compiler;
	@Shadow @Final private GpuDevice device;

	@ModifyExpressionValue(method = "generateBackendCreateInfo",
			at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/pipeline/SpvModule$Reflection;descriptors()Ljava/util/List;"))
	private List<SpvModule.Reflection.Descriptor> aetherium$skipStorageSet(List<SpvModule.Reflection.Descriptor> descriptors) {
		for (SpvModule.Reflection.Descriptor d : descriptors) {
			if (d.descriptorSetIndex() == StorageBindings.SET) {
				return descriptors.stream().filter(x -> x.descriptorSetIndex() != StorageBindings.SET).toList();
			}
		}
		return descriptors;
	}

	@ModifyExpressionValue(method = "generateBackendCreateInfo",
			at = @At(value = "INVOKE", target = "Ljava/util/EnumMap;values()Ljava/util/Collection;"))
	private Collection<SpvModule> aetherium$geometry(Collection<SpvModule> stages,
			@Local(argsOnly = true) RenderPipeline pipeline, @Local(argsOnly = true) ShaderSource shaders,
			@Share("geometry") LocalRef<SpvModule> geometry,
			@Share("started") LocalBooleanRef started) throws ShaderCompileException {
		String source = GeometryStages.source(pipeline.getLocation());
		if (source == null) return stages;
		// The first call reflects the stages, the second retains them for backend compilation.
		// On failure the last call closes the modules that were successfully created.
		if (geometry.get() == null) {
			if (started.get() || stages.size() != pipeline.getShaders().size()) return stages;
			started.set(true);
			String name = pipeline.getLocation() + " (geometry)";
			geometry.set(GeometryStages.compileStage(() -> device.createSpvModule(name,
					compiler.compileToSpv(name, source, ShaderType.VERTEX, pipeline.getShaderDefines(), shaders, device.getDeviceInfo()),
					ShaderType.VERTEX, "main")));
		}
		List<SpvModule> all = new ArrayList<>(stages);
		all.add(geometry.get());
		return all;
	}
}
