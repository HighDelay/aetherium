package dev.spacebod.aetherium.shaders.pipeline;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.spacebod.aetherium.shaders.compat.lod.LodCompat;
import dev.spacebod.aetherium.shaders.pipeline.programs.ShaderKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.jspecify.annotations.Nullable;

/**
 * Maps the variants in {@link WorldPipelines} to pack programs for the main and shadow passes. A pipeline missing here is drawn with its own vanilla shader, widened to the pack's gbuffer targets
 * (it writes the first one only).
 */
public final class PipelinePrograms {
	/** Context a key choice may depend on (hand pass, solid/translucent hand, block-entity geometry). */
	public record Context(boolean hand, boolean handSolid, boolean blockEntity) {
		public static final Context WORLD = new Context(false, false, false);
		/**
		 * The first-person hand's solid part: the early hand drawn before the deferred passes, or vanilla's whole hand pass
		 * when the hand is not split.
		 */
		public static final Context HAND = new Context(true, true, false);
		/** The translucent rest of the hand (translucent held items), drawn after the early solid hand: the hand_water programs. */
		public static final Context HAND_TRANSLUCENT = new Context(true, false, false);
		/** Block-entity geometry (chests, signs, banners ...): the pack's block programs. */
		public static final Context BLOCK_ENTITY = new Context(false, false, true);
	}

	private interface Choice {
		@Nullable ShaderKey choose(Context context);
	}

	private static final Map<RenderPipeline, Choice> MAIN = new IdentityHashMap<>();
	private static final Map<RenderPipeline, ShaderKey> SHADOW = new IdentityHashMap<>();
	/** Explicit registrations, separate from compatible copies cached in the lookup maps. */
	private static final Set<RenderPipeline> MAIN_REGISTERED = Collections.newSetFromMap(new IdentityHashMap<>());
	private static final Set<RenderPipeline> SHADOW_REGISTERED = Collections.newSetFromMap(new IdentityHashMap<>());
	/** Pipelines already checked for compatible copies, without a match. */
	private static final Set<RenderPipeline> MAIN_MISSES = Collections.newSetFromMap(new IdentityHashMap<>());
	private static final Set<RenderPipeline> SHADOW_MISSES = Collections.newSetFromMap(new IdentityHashMap<>());
	/** Registration order (terrain first): the order programs are prebuilt in. */
	private static final List<RenderPipeline> MAIN_ORDER = new ArrayList<>();
	private static final List<RenderPipeline> SHADOW_ORDER = new ArrayList<>();

	static {
		main(WorldPipelines.SOLID_BLOCK, ShaderKey.TERRAIN_SOLID);
		main(WorldPipelines.CUTOUT_BLOCK, ShaderKey.TERRAIN_CUTOUT);
		main(WorldPipelines.SOLID_TERRAIN, ShaderKey.TERRAIN_SOLID);
		main(WorldPipelines.SOLID_TERRAIN_MULTIDRAW, ShaderKey.TERRAIN_SOLID);
		main(WorldPipelines.CUTOUT_TERRAIN, ShaderKey.TERRAIN_CUTOUT);
		main(WorldPipelines.CUTOUT_TERRAIN_MULTIDRAW, ShaderKey.TERRAIN_CUTOUT);
		main(WorldPipelines.TRANSLUCENT_TERRAIN, ShaderKey.TERRAIN_TRANSLUCENT);
		main(WorldPipelines.TRANSLUCENT_TERRAIN_MULTIDRAW, ShaderKey.TERRAIN_TRANSLUCENT);
		main(WorldPipelines.TRANSLUCENT_BLOCK, ShaderKey.MOVING_BLOCK);
		main(WorldPipelines.WORLD_BORDER, ShaderKey.TEXTURED);
		mainChoice(WorldPipelines.ENTITY_CUTOUT, PipelinePrograms::cutout);
		mainChoice(WorldPipelines.ENTITY_CUTOUT_CULL, PipelinePrograms::cutout);
		mainChoice(WorldPipelines.ENTITY_CUTOUT_DISSOLVE, PipelinePrograms::cutout);
		mainChoice(WorldPipelines.ENTITY_TRANSLUCENT_CULL, PipelinePrograms::translucent);
		mainChoice(WorldPipelines.ITEM_TRANSLUCENT, PipelinePrograms::itemTranslucent);
		mainChoice(WorldPipelines.ITEM_CUTOUT, PipelinePrograms::cutout);
		mainChoice(WorldPipelines.ENTITY_TRANSLUCENT, PipelinePrograms::translucent);
		mainChoice(WorldPipelines.ENTITY_SHADOW, PipelinePrograms::translucent);
		main(WorldPipelines.LINES, ShaderKey.LINES);
		main(WorldPipelines.LINES_TRANSLUCENT, ShaderKey.LINES);

		main(WorldPipelines.LINES_DEPTH_BIAS, ShaderKey.LINES);
		main(WorldPipelines.LINES_TRANSLUCENT_NO_DEPTH_WRITE, ShaderKey.LINES);
		main(WorldPipelines.STARS, ShaderKey.SKY_BASIC);
		main(WorldPipelines.SUNRISE_SUNSET, ShaderKey.SKY_BASIC_COLOR);
		main(WorldPipelines.SKY, ShaderKey.SKY_BASIC);
		main(WorldPipelines.SKY_OCCLUDER, ShaderKey.SKY_BASIC);
		main(WorldPipelines.CELESTIAL, ShaderKey.SKY_TEXTURED);
		main(WorldPipelines.OPAQUE_PARTICLE, ShaderKey.PARTICLES);
		main(WorldPipelines.TRANSLUCENT_PARTICLE, ShaderKey.PARTICLES_TRANS);
		main(WorldPipelines.WATER_MASK, ShaderKey.BASIC);
		main(WorldPipelines.GLINT, ShaderKey.GLINT);
		mainChoice(WorldPipelines.ARMOR_CUTOUT_NO_CULL, PipelinePrograms::cutout);
		main(WorldPipelines.EYES, ShaderKey.ENTITIES_EYES);
		main(WorldPipelines.ENTITY_TRANSLUCENT_EMISSIVE, ShaderKey.ENTITIES_EYES_TRANS);
		mainChoice(WorldPipelines.ARMOR_DECAL_CUTOUT_NO_CULL, PipelinePrograms::cutout);
		mainChoice(WorldPipelines.WOLF_ARMOR_CRACKS, PipelinePrograms::translucent);
		mainChoice(WorldPipelines.BREEZE_WIND, PipelinePrograms::translucent);
		mainChoice(WorldPipelines.ENTITY_SOLID, PipelinePrograms::solid);
		main(WorldPipelines.END_GATEWAY, ShaderKey.BLOCK_ENTITY);
		main(WorldPipelines.ENERGY_SWIRL, ShaderKey.ENTITIES_CUTOUT);
		main(WorldPipelines.END_CRYSTAL_BEAM, ShaderKey.ENTITIES_CUTOUT);

		main(WorldPipelines.LIGHTNING, ShaderKey.LIGHTNING);
		main(WorldPipelines.DRAGON_RAYS, ShaderKey.LIGHTNING);
		main(WorldPipelines.BEACON_BEAM_OPAQUE, ShaderKey.BEACON);
		main(WorldPipelines.BEACON_BEAM_TRANSLUCENT, ShaderKey.BEACON);
		main(WorldPipelines.END_PORTAL, ShaderKey.BLOCK_ENTITY);
		main(WorldPipelines.END_SKY, ShaderKey.SKY_TEXTURED);
		main(WorldPipelines.WEATHER, ShaderKey.WEATHER);
		mainChoice(WorldPipelines.TEXT, PipelinePrograms::text);
		mainChoice(WorldPipelines.TEXT_POLYGON_OFFSET, PipelinePrograms::text);
		mainChoice(WorldPipelines.TEXT_SEE_THROUGH, PipelinePrograms::text);
		mainChoice(WorldPipelines.TEXT_GRAYSCALE, PipelinePrograms::text);
		mainChoice(WorldPipelines.TEXT_GRAYSCALE_POLYGON_OFFSET, PipelinePrograms::text);
		mainChoice(WorldPipelines.TEXT_GRAYSCALE_SEE_THROUGH, PipelinePrograms::text);
		main(WorldPipelines.CRUMBLING, ShaderKey.CRUMBLING);
		main(WorldPipelines.LEASH, ShaderKey.LEASH);
		main(WorldPipelines.CLOUDS, ShaderKey.CLOUDS);
		main(WorldPipelines.FLAT_CLOUDS, ShaderKey.CLOUDS);
		mainChoice(WorldPipelines.BANNER_PATTERN, PipelinePrograms::translucent);
		// 26.3 draws the enchantment glint in the same draw (GLINT define): the pack's base program lights the item and
		// adds vanilla's glint term itself, or, when the pack has gbuffers_armor_glint, that program draws the glint over
		// the item right after (WorldPrograms.glint).
		mainChoice(WorldPipelines.ITEM_CUTOUT_GLINT, PipelinePrograms::cutout);
		mainChoice(WorldPipelines.ITEM_CUTOUT_GLINT_SPECIAL, PipelinePrograms::cutout);
		mainChoice(WorldPipelines.ITEM_TRANSLUCENT_GLINT, PipelinePrograms::itemTranslucent);
		mainChoice(WorldPipelines.ITEM_TRANSLUCENT_GLINT_SPECIAL, PipelinePrograms::itemTranslucent);
		mainChoice(WorldPipelines.ENTITY_SOLID_GLINT, PipelinePrograms::solid);
		mainChoice(WorldPipelines.ARMOR_CUTOUT_NO_CULL_GLINT, PipelinePrograms::cutout);

		shadow(WorldPipelines.SOLID_BLOCK, ShaderKey.SHADOW_TERRAIN_CUTOUT);
		shadow(WorldPipelines.SOLID_TERRAIN, ShaderKey.SHADOW_TERRAIN_CUTOUT);
		shadow(WorldPipelines.SOLID_TERRAIN_MULTIDRAW, ShaderKey.SHADOW_TERRAIN_CUTOUT);
		shadow(WorldPipelines.CUTOUT_TERRAIN, ShaderKey.SHADOW_TERRAIN_CUTOUT);
		shadow(WorldPipelines.CUTOUT_TERRAIN_MULTIDRAW, ShaderKey.SHADOW_TERRAIN_CUTOUT);
		shadow(WorldPipelines.TRANSLUCENT_TERRAIN, ShaderKey.SHADOW_TRANSLUCENT);
		shadow(WorldPipelines.TRANSLUCENT_TERRAIN_MULTIDRAW, ShaderKey.SHADOW_TRANSLUCENT);
		shadow(WorldPipelines.CUTOUT_BLOCK, ShaderKey.SHADOW_TERRAIN_CUTOUT);
		shadow(WorldPipelines.TRANSLUCENT_BLOCK, ShaderKey.SHADOW_TRANSLUCENT);
		for (RenderPipeline entity : new RenderPipeline[]{WorldPipelines.ENTITY_CUTOUT, WorldPipelines.ARMOR_CUTOUT_NO_CULL,
				WorldPipelines.ARMOR_DECAL_CUTOUT_NO_CULL, WorldPipelines.ENTITY_SOLID,
				WorldPipelines.ENTITY_CUTOUT_CULL, WorldPipelines.ITEM_CUTOUT, WorldPipelines.ITEM_TRANSLUCENT, WorldPipelines.ENTITY_TRANSLUCENT,
				WorldPipelines.ENTITY_CUTOUT_DISSOLVE, WorldPipelines.ENTITY_TRANSLUCENT_CULL, WorldPipelines.END_CRYSTAL_BEAM,
				WorldPipelines.ENTITY_TRANSLUCENT_EMISSIVE, WorldPipelines.BREEZE_WIND, WorldPipelines.EYES,
				WorldPipelines.BANNER_PATTERN, WorldPipelines.ENERGY_SWIRL, WorldPipelines.GLINT,
				WorldPipelines.WOLF_ARMOR_CRACKS, WorldPipelines.ITEM_CUTOUT_GLINT, WorldPipelines.ITEM_CUTOUT_GLINT_SPECIAL,
				WorldPipelines.ITEM_TRANSLUCENT_GLINT, WorldPipelines.ITEM_TRANSLUCENT_GLINT_SPECIAL, WorldPipelines.ENTITY_SOLID_GLINT,
				WorldPipelines.ARMOR_CUTOUT_NO_CULL_GLINT}) {
			if (entity != null) {
				shadow(entity, ShaderKey.SHADOW_ENTITIES_CUTOUT);
			}
		}
		// CRUMBLING has none: the block-breaking crack casts no shadow.
		shadow(WorldPipelines.WEATHER, ShaderKey.SHADOW_PARTICLES);
		shadow(WorldPipelines.OPAQUE_PARTICLE, ShaderKey.SHADOW_PARTICLES);
		shadow(WorldPipelines.TRANSLUCENT_PARTICLE, ShaderKey.SHADOW_PARTICLES);
		shadow(WorldPipelines.LEASH, ShaderKey.SHADOW_LEASH);
		shadow(WorldPipelines.WATER_MASK, ShaderKey.SHADOW_BASIC);
		shadow(WorldPipelines.LINES, ShaderKey.SHADOW_LINES);

		// Sign text, name tags and map contents; intensity glyphs read their single channel through the pipeline's define.
		for (RenderPipeline text : new RenderPipeline[]{WorldPipelines.TEXT, WorldPipelines.TEXT_POLYGON_OFFSET, WorldPipelines.TEXT_SEE_THROUGH,
				WorldPipelines.TEXT_GRAYSCALE, WorldPipelines.TEXT_GRAYSCALE_POLYGON_OFFSET, WorldPipelines.TEXT_GRAYSCALE_SEE_THROUGH}) {
			shadow(text, ShaderKey.SHADOW_TEXT);
		}
		shadow(WorldPipelines.BEACON_BEAM_OPAQUE, ShaderKey.SHADOW_BEACON_BEAM);
		shadow(WorldPipelines.BEACON_BEAM_TRANSLUCENT, ShaderKey.SHADOW_BEACON_BEAM);
		// shadow_block is the End portal and gateway's program; other block entities cast through shadow_entities.
		shadow(WorldPipelines.END_PORTAL, ShaderKey.SHADOW_BLOCK);
		shadow(WorldPipelines.END_GATEWAY, ShaderKey.SHADOW_BLOCK);
		shadow(WorldPipelines.LIGHTNING, ShaderKey.SHADOW_LIGHTNING);
		shadow(WorldPipelines.DRAGON_RAYS, ShaderKey.SHADOW_LIGHTNING);
	}

	private PipelinePrograms() {
	}

	private static void main(RenderPipeline pipeline, ShaderKey key) {
		mainChoice(pipeline, context -> key);
	}

	private static void mainChoice(RenderPipeline pipeline, Choice choice) {
		MAIN.put(pipeline, choice);
		if (MAIN_REGISTERED.add(pipeline)) {
			MAIN_ORDER.add(pipeline);
			MAIN_MISSES.clear();
		}
	}

	private static void shadow(RenderPipeline pipeline, ShaderKey key) {
		SHADOW.put(pipeline, key);
		if (SHADOW_REGISTERED.add(pipeline)) {
			SHADOW_ORDER.add(pipeline);
			SHADOW_MISSES.clear();
		}
	}

	/**
	 * A terrain pipeline created after start-up (the chunk renderer's, one per terrain pass): drawn with {@code main} in
	 * the main pass and {@code shadow} in the shadow pass. False when it was already explicitly registered.
	 */
	public static boolean addTerrain(RenderPipeline pipeline, ShaderKey main, ShaderKey shadow) {
		if (MAIN_REGISTERED.contains(pipeline)) {
			return false;
		}
		main(pipeline, main);
		shadow(pipeline, shadow);
		return true;
	}

	/** A pipeline that draws the enchantment glint in the item's own draw (26.3's GLINT define). */
	public static boolean singlePassGlint(RenderPipeline pipeline) {
		return pipeline.getShaderDefines().flags().contains("GLINT");
	}

	/** Every vanilla pipeline with a main-pass program, terrain first. */
	public static List<RenderPipeline> mainPipelines() {
		return Collections.unmodifiableList(MAIN_ORDER);
	}

	/** Every vanilla pipeline with a shadow-pass program, terrain first. */
	public static List<RenderPipeline> shadowPipelines() {
		return Collections.unmodifiableList(SHADOW_ORDER);
	}

	/** The pack program for a vanilla pipeline in the main (gbuffers) pass, or null (draw it with its vanilla shader). */
	public static @Nullable ShaderKey main(RenderPipeline pipeline, Context context) {
		Choice choice = MAIN.get(pipeline);
		if (choice == null && !MAIN_MISSES.contains(pipeline)) {
			RenderPipeline original = originalCopy(pipeline, MAIN_ORDER);
			if (original != null) {
				choice = MAIN.get(original);
				MAIN.put(pipeline, choice);
			} else {
				MAIN_MISSES.add(pipeline);
			}
		}
		return choice == null ? LodCompat.key(pipeline, false) : choice.choose(context);
	}

	/**
	 * The pack program for a vanilla pipeline in the shadow pass, or null: not drawn into the shadow map (anything
	 * unlisted). The shadow programs do not depend on the context: block entities draw with their pipeline's program.
	 */
	public static @Nullable ShaderKey shadow(RenderPipeline pipeline, Context context) {
		ShaderKey key = SHADOW.get(pipeline);
		if (key == null && !SHADOW_MISSES.contains(pipeline)) {
			RenderPipeline original = originalCopy(pipeline, SHADOW_ORDER);
			if (original != null) {
				key = SHADOW.get(original);
				SHADOW.put(pipeline, key);
			} else {
				SHADOW_MISSES.add(pipeline);
			}
		}
		return key != null ? key : LodCompat.key(pipeline, true);
	}

	/**
	 * Cosmetic mods copy vanilla pipelines to change culling, blending or depth state. Keep their shader choice when
	 * the location and complete shader interface still match; WorldProgram builds with the copy's own render state.
	 */
	private static @Nullable RenderPipeline originalCopy(RenderPipeline pipeline, List<RenderPipeline> originals) {
		for (RenderPipeline original : originals) {
			if (pipeline.getLocation().equals(original.getLocation())
					&& pipeline.getShaders().equals(original.getShaders())
					&& pipeline.getShaderDefines().equals(original.getShaderDefines())
					&& pipeline.getVertexFormatBindings().equals(original.getVertexFormatBindings())
					&& pipeline.getPrimitiveTopology() == original.getPrimitiveTopology()
					&& pipeline.pushConstantSize() == original.pushConstantSize()
					&& pipeline.getBindGroupLayouts().size() == original.getBindGroupLayouts().size()
					&& pipeline.getBindGroupLayouts().containsAll(original.getBindGroupLayouts())) {
				return original;
			}
		}
		return null;
	}

	private static ShaderKey cutout(Context c) {
		if (c.hand()) {
			return c.handSolid() ? ShaderKey.HAND_CUTOUT_DIFFUSE : ShaderKey.HAND_WATER_DIFFUSE;
		}
		return c.blockEntity() ? ShaderKey.BLOCK_ENTITY_DIFFUSE : ShaderKey.ENTITIES_CUTOUT_DIFFUSE;
	}

	private static ShaderKey solid(Context c) {
		if (c.hand()) {
			return c.handSolid() ? ShaderKey.HAND_CUTOUT : ShaderKey.HAND_TRANSLUCENT;
		}
		return c.blockEntity() ? ShaderKey.BLOCK_ENTITY : ShaderKey.ENTITIES_SOLID;
	}

	private static ShaderKey translucent(Context c) {
		if (c.hand()) {
			// The bare arm draws with entity_translucent, in the solid hand: gbuffers_hand.
			return c.handSolid() ? ShaderKey.HAND_CUTOUT_DIFFUSE : ShaderKey.HAND_WATER_DIFFUSE;
		}
		return c.blockEntity() ? ShaderKey.BE_TRANSLUCENT : ShaderKey.ENTITIES_TRANSLUCENT;
	}

	/** Translucent items (stained glass, ice ...): in the hand, gbuffers_hand_water (also when the hand is drawn in one pass). */
	private static ShaderKey itemTranslucent(Context c) {
		return c.hand() ? ShaderKey.HAND_WATER_DIFFUSE : ShaderKey.ENTITIES_TRANSLUCENT;
	}

	private static ShaderKey text(Context c) {
		if (c.hand()) {
			return c.handSolid() ? ShaderKey.HAND_TEXT : ShaderKey.HAND_TEXT_TRANSLUCENT;
		}
		return c.blockEntity() ? ShaderKey.TEXT_BE : ShaderKey.TEXT;
	}
}
