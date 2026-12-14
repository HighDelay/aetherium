package dev.spacebod.aetherium.client.mixin.shaders;

import dev.spacebod.aetherium.shaders.pbr.PbrTextures;
import net.minecraft.client.renderer.texture.TextureResources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Aetherium Shaders: a texture's GPU texture goes away, and with it the material maps loaded for it ({@link PbrTextures}). */
@Mixin(TextureResources.class)
abstract class PbrTextureResourcesMixin {
	@Inject(method = "close", at = @At("HEAD"))
	private void aetherium$forgetMaps(CallbackInfo ci) {
		PbrTextures.forget(((TextureResources) (Object) this).texture());
	}
}
