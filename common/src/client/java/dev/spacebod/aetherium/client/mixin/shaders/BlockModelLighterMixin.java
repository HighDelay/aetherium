package dev.spacebod.aetherium.client.mixin.shaders;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.spacebod.aetherium.shaders.shaderpack.materialmap.WorldRenderingSettings;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** 26.4 stores brightness separately until the quad is emitted. Preserve its tint for separate AO. */
@Mixin(VertexConsumer.class)
interface BlockModelLighterMixin {
	@Redirect(method = {"putBakedQuad", "putBakedQuadWithGlint"}, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/util/ARGB;scaleRGB(II)I"))
	private int aetherium$brightnessToAlpha(int tint, int brightness) {
		return WorldRenderingSettings.INSTANCE.shouldUseSeparateAo()
				? (brightness << 24) | (tint & 0xFFFFFF) : ARGB.scaleRGB(tint, brightness);
	}
}
