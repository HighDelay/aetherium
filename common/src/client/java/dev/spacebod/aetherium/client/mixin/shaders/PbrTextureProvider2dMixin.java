package dev.spacebod.aetherium.client.mixin.shaders;

import dev.spacebod.aetherium.shaders.pbr.PbrTextures;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureProvider2d;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Aetherium Shaders: textures loaded from resources (entities, armour) may have material maps ({@link PbrTextures}). */
@Mixin(TextureProvider2d.class)
abstract class PbrTextureProvider2dMixin {
	@Inject(method = "createTexture(Lnet/minecraft/client/renderer/texture/TextureContents;Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/texture/TextureResources;", at = @At("RETURN"))
	private void aetherium$track(TextureContents contents, Identifier id, CallbackInfoReturnable<TextureResources> cir) {
		PbrTextures.track(cir.getReturnValue().texture(), id);
	}
}
