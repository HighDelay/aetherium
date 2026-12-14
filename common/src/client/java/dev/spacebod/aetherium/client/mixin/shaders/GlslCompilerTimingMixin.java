package dev.spacebod.aetherium.client.mixin.shaders;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.pipeline.GlslCompiler;
import com.mojang.blaze3d.pipeline.ShaderSource;
import com.mojang.renderpearl.api.device.DeviceInfo;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import dev.spacebod.aetherium.shaders.engine.LoadTimings;
import java.nio.ByteBuffer;
import net.minecraft.client.renderer.ShaderDefines;
import org.spongepowered.asm.mixin.Mixin;

/** Aetherium Shaders' load timing ({@link LoadTimings}): time spent compiling each shader stage to SPIR-V. */
@Mixin(GlslCompiler.class)
abstract class GlslCompilerTimingMixin {
	@WrapMethod(method = "compileToSpv")
	private ByteBuffer aetherium$time(String name, String source, ShaderType type, ShaderDefines defines, ShaderSource shaderSource, DeviceInfo deviceInfo,
			Operation<ByteBuffer> original) {
		long start = System.nanoTime();
		try {
			return original.call(name, source, type, defines, shaderSource, deviceInfo);
		} finally {
			LoadTimings.add(LoadTimings.Kind.SHADERC, System.nanoTime() - start);
		}
	}
}
