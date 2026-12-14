package dev.spacebod.aetherium.shaders.pipeline;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.*;

/** Canonical non-OIT variants for shader routing and precompilation. */
public final class WorldPipelines {
	private WorldPipelines() {
	}

	public static final RenderPipeline ARMOR_CUTOUT_NO_CULL = RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.ARMOR_CUTOUT_NO_CULL, null));
	public static final RenderPipeline ARMOR_CUTOUT_NO_CULL_GLINT = RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.ARMOR_CUTOUT_NO_CULL_GLINT, null));
	public static final RenderPipeline ARMOR_DECAL_CUTOUT_NO_CULL = RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.ARMOR_DECAL_CUTOUT_NO_CULL, null));
	public static final RenderPipeline BANNER_PATTERN = RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.BANNER_PATTERN, null));
	public static final RenderPipeline BEACON_BEAM_OPAQUE = RenderPipelines.beaconBeam(new RenderPipelines.BeaconBeamParameters(false, null));
	public static final RenderPipeline BEACON_BEAM_TRANSLUCENT = RenderPipelines.beaconBeam(new RenderPipelines.BeaconBeamParameters(true, null));
	public static final RenderPipeline BREEZE_WIND = RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.BREEZE_WIND, null));
	public static final RenderPipeline CELESTIAL = RenderPipelines.sky(new RenderPipelines.SkyParameters(SkyRenderer.SkyElement.CELESTIAL));
	public static final RenderPipeline CLOUDS = RenderPipelines.clouds(new RenderPipelines.CloudParameters(true));
	public static final RenderPipeline CRUMBLING = RenderPipelines.crumbling(null);
	public static final RenderPipeline CUTOUT_BLOCK = RenderPipelines.block(new RenderPipelines.BlockParameters(BlockRenderPipelineVariant.CUTOUT, null));
	public static final RenderPipeline CUTOUT_TERRAIN = RenderPipelines.terrain(new RenderPipelines.TerrainParameters(TerrainRenderPipelineVariant.CUTOUT, false, false, false, false, null, false));
	public static final RenderPipeline CUTOUT_TERRAIN_MULTIDRAW = RenderPipelines.terrain(new RenderPipelines.TerrainParameters(TerrainRenderPipelineVariant.CUTOUT, false, false, true, false, null, false));
	public static final RenderPipeline DRAGON_RAYS = RenderPipelines.additiveVisualEffect(new RenderPipelines.AdditiveVisualEffectParameters(PrimitiveTopology.TRIANGLES, null));
	public static final RenderPipeline END_CRYSTAL_BEAM = RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.END_CRYSTAL_BEAM, null));
	public static final RenderPipeline END_GATEWAY = RenderPipelines.endPortal(new RenderPipelines.EndPortalParameters(true, false));
	public static final RenderPipeline END_PORTAL = RenderPipelines.endPortal(new RenderPipelines.EndPortalParameters(false, false));
	public static final RenderPipeline END_SKY = RenderPipelines.sky(new RenderPipelines.SkyParameters(SkyRenderer.SkyElement.END_SKY));
	public static final RenderPipeline ENERGY_SWIRL = RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.ENERGY_SWIRL, null));
	public static final RenderPipeline ENTITY_CUTOUT = RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.CUTOUT, null));
	public static final RenderPipeline ENTITY_CUTOUT_CULL = RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.CUTOUT_CULL, null));
	public static final RenderPipeline ENTITY_CUTOUT_DISSOLVE = RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.CUTOUT_DISSOLVE, null));
	public static final RenderPipeline ENTITY_SHADOW = RenderPipelines.entityShadow(null);
	public static final RenderPipeline ENTITY_SOLID = RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.SOLID, null));
	public static final RenderPipeline ENTITY_SOLID_GLINT = RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.SOLID_GLINT, null));
	public static final RenderPipeline ENTITY_TRANSLUCENT = RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.TRANSLUCENT, null));
	public static final RenderPipeline ENTITY_TRANSLUCENT_CULL = RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.TRANSLUCENT_CULL, null));
	public static final RenderPipeline ENTITY_TRANSLUCENT_EMISSIVE = RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.TRANSLUCENT_EMISSIVE, null));
	public static final RenderPipeline EYES = RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.EYES, null));
	public static final RenderPipeline FLAT_CLOUDS = RenderPipelines.clouds(new RenderPipelines.CloudParameters(false));
	public static final RenderPipeline GLINT = RenderPipelines.GLINT;
	public static final RenderPipeline ITEM_CUTOUT = RenderPipelines.item(new RenderPipelines.ItemParameters(ItemRenderPipelineVariant.CUTOUT, null));
	public static final RenderPipeline ITEM_CUTOUT_GLINT = RenderPipelines.item(new RenderPipelines.ItemParameters(ItemRenderPipelineVariant.CUTOUT_GLINT, null));
	public static final RenderPipeline ITEM_CUTOUT_GLINT_SPECIAL = RenderPipelines.item(new RenderPipelines.ItemParameters(ItemRenderPipelineVariant.CUTOUT_GLINT_SPECIAL, null));
	public static final RenderPipeline ITEM_TRANSLUCENT = RenderPipelines.item(new RenderPipelines.ItemParameters(ItemRenderPipelineVariant.TRANSLUCENT, null));
	public static final RenderPipeline ITEM_TRANSLUCENT_GLINT = RenderPipelines.item(new RenderPipelines.ItemParameters(ItemRenderPipelineVariant.TRANSLUCENT_GLINT, null));
	public static final RenderPipeline ITEM_TRANSLUCENT_GLINT_SPECIAL = RenderPipelines.item(new RenderPipelines.ItemParameters(ItemRenderPipelineVariant.TRANSLUCENT_GLINT_SPECIAL, null));
	public static final RenderPipeline LEASH = RenderPipelines.LEASH;
	public static final RenderPipeline LIGHTNING = RenderPipelines.additiveVisualEffect(new RenderPipelines.AdditiveVisualEffectParameters(PrimitiveTopology.QUADS, null));
	public static final RenderPipeline LINES = RenderPipelines.lines(new RenderPipelines.LinesParameters(LineRenderPipelineVariant.SOLID, null));
	public static final RenderPipeline LINES_DEPTH_BIAS = RenderPipelines.lines(new RenderPipelines.LinesParameters(LineRenderPipelineVariant.SOLID_WITH_DEPTH_BIAS, null));
	public static final RenderPipeline LINES_TRANSLUCENT = RenderPipelines.lines(new RenderPipelines.LinesParameters(LineRenderPipelineVariant.TRANSLUCENT, null));
	public static final RenderPipeline LINES_TRANSLUCENT_NO_DEPTH_WRITE = RenderPipelines.lines(new RenderPipelines.LinesParameters(LineRenderPipelineVariant.TRANSLUCENT_NO_DEPTH_WRITE, null));
	public static final RenderPipeline OPAQUE_PARTICLE = RenderPipelines.particle(new RenderPipelines.ParticleParameters(ParticleRenderPipelineVariant.OPAQUE, null));
	public static final RenderPipeline SKY = RenderPipelines.sky(new RenderPipelines.SkyParameters(SkyRenderer.SkyElement.SKY_DISC));
	public static final RenderPipeline SKY_OCCLUDER = RenderPipelines.sky(new RenderPipelines.SkyParameters(SkyRenderer.SkyElement.SKY_OCCLUDER));
	public static final RenderPipeline SOLID_BLOCK = RenderPipelines.block(new RenderPipelines.BlockParameters(BlockRenderPipelineVariant.SOLID, null));
	public static final RenderPipeline SOLID_TERRAIN = RenderPipelines.terrain(new RenderPipelines.TerrainParameters(TerrainRenderPipelineVariant.SOLID, false, false, false, false, null, false));
	public static final RenderPipeline SOLID_TERRAIN_MULTIDRAW = RenderPipelines.terrain(new RenderPipelines.TerrainParameters(TerrainRenderPipelineVariant.SOLID, false, false, true, false, null, false));
	public static final RenderPipeline STARS = RenderPipelines.sky(new RenderPipelines.SkyParameters(SkyRenderer.SkyElement.STARS));
	public static final RenderPipeline SUNRISE_SUNSET = RenderPipelines.sky(new RenderPipelines.SkyParameters(SkyRenderer.SkyElement.SUNRISE_SUNSET));
	public static final RenderPipeline TEXT = RenderPipelines.text(new RenderPipelines.TextParameters(TextRenderPipelineVariant.WORLD, null));
	public static final RenderPipeline TEXT_GRAYSCALE = RenderPipelines.text(new RenderPipelines.TextParameters(TextRenderPipelineVariant.WORLD_GRAYSCALE, null));
	public static final RenderPipeline TEXT_GRAYSCALE_POLYGON_OFFSET = RenderPipelines.text(new RenderPipelines.TextParameters(TextRenderPipelineVariant.WORLD_GRAYSCALE_POLYGON_OFFSET, null));
	public static final RenderPipeline TEXT_GRAYSCALE_SEE_THROUGH = RenderPipelines.text(new RenderPipelines.TextParameters(TextRenderPipelineVariant.WORLD_GRAYSCALE_SEE_THROUGH, null));
	public static final RenderPipeline TEXT_POLYGON_OFFSET = RenderPipelines.text(new RenderPipelines.TextParameters(TextRenderPipelineVariant.WORLD_POLYGON_OFFSET, null));
	public static final RenderPipeline TEXT_SEE_THROUGH = RenderPipelines.text(new RenderPipelines.TextParameters(TextRenderPipelineVariant.WORLD_SEE_THROUGH, null));
	public static final RenderPipeline TRANSLUCENT_BLOCK = RenderPipelines.block(new RenderPipelines.BlockParameters(BlockRenderPipelineVariant.TRANSLUCENT, null));
	public static final RenderPipeline TRANSLUCENT_PARTICLE = RenderPipelines.particle(new RenderPipelines.ParticleParameters(ParticleRenderPipelineVariant.TRANSLUCENT, null));
	public static final RenderPipeline TRANSLUCENT_TERRAIN = RenderPipelines.terrain(new RenderPipelines.TerrainParameters(TerrainRenderPipelineVariant.TRANSLUCENT, false, false, false, false, null, false));
	public static final RenderPipeline TRANSLUCENT_TERRAIN_MULTIDRAW = RenderPipelines.terrain(new RenderPipelines.TerrainParameters(TerrainRenderPipelineVariant.TRANSLUCENT, false, false, true, false, null, false));
	public static final RenderPipeline WATER_MASK = RenderPipelines.WATER_MASK;
	public static final RenderPipeline WEATHER = RenderPipelines.particle(new RenderPipelines.ParticleParameters(ParticleRenderPipelineVariant.WEATHER, null));
	public static final RenderPipeline WOLF_ARMOR_CRACKS = RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.WOLF_ARMOR_CRACKS, null));
	public static final RenderPipeline WORLD_BORDER = RenderPipelines.worldBorder(null);
}
