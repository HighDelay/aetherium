package dev.spacebod.aetherium.shaders.engine;

import com.mojang.renderpearl.api.pipeline.ShaderType;
import com.mojang.renderpearl.frontend.shaders.SPIRVModule;
import com.mojang.renderpearl.util.ShaderCompileException;
import org.lwjgl.system.MemoryUtil;

/** Exercise both reflection passes with a real pack fragment module and a loading storage layout. */
public final class StorageSetFixtures {
	private StorageSetFixtures() {
	}

	public static boolean check(int[] words) {
		String name = "aetherium_shaders:world/fixture";
		var code = MemoryUtil.memAlloc(words.length * Integer.BYTES);
		code.asIntBuffer().put(words);
		try (var module = new SPIRVModule(name, code, ShaderType.FRAGMENT, "main")) {
			var all = module.reflect().descriptors();
			if (StorageSet.vanillaDescriptors(name, all) != all) {
				return false;
			}
			StorageSet.loading(1L);
			try {
				var builder = StorageSet.vanillaDescriptors(name, all);
				var validator = StorageSet.vanillaDescriptors(name, module.reflect().descriptors());
				return builder.equals(validator) && builder.equals(all.stream().filter(d -> d.descriptorSetIndex() == 0).toList())
						&& builder.stream().anyMatch(d -> d.name().equals("Sampler0"))
						&& all.stream().filter(d -> d.descriptorSetIndex() == StorageBindings.SET).count() == 3
						&& StorageSet.vanillaDescriptors("minecraft:fixture", all) == all;
			} finally {
				StorageSet.loadAbandoned(1L);
			}
		} catch (ShaderCompileException e) {
			throw new AssertionError("Cannot reflect pack descriptors", e);
		}
	}
}
