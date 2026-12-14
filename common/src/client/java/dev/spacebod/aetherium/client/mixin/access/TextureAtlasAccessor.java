package dev.spacebod.aetherium.client.mixin.access;

import java.util.Map;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** An atlas's sprites, size and mip levels (material atlases are laid out exactly like it). */
@Mixin(TextureAtlas.class)
public interface TextureAtlasAccessor {
	@Accessor("texturesByName")
	Map<Identifier, TextureAtlasSprite> aetherium$sprites();

	@Accessor("maxMipLevel")
	int aetherium$maxMipLevel();

	@Accessor("width")
	int aetherium$width();

	@Accessor("height")
	int aetherium$height();
}
