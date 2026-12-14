package dev.spacebod.aetherium.client.mixin.shaders;

import com.mojang.renderpearl.backend.vulkan.VulkanRenderPass;
import com.mojang.renderpearl.backend.vulkan.VulkanRenderPipeline;
import dev.spacebod.aetherium.shaders.engine.StorageSet;
import org.jspecify.annotations.Nullable;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VK10;
import org.lwjgl.vulkan.VkCommandBuffer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Binding a pack pipeline that has the storage set binds it as set 1. Every bind: set 0 differs per pipeline, which
 * makes the pipeline layouts incompatible for later sets, so a set bound for one pipeline does not carry over. A
 * full-screen pass binding targets as images binds its own set; a world or shadow pass whose programs do binds one
 * resolved at its first pack pipeline.
 */
@Mixin(VulkanRenderPass.class)
abstract class VulkanRenderPassMixin implements dev.spacebod.aetherium.client.gpu.PassViewport {
	@Shadow
	@Final
	private VkCommandBuffer commandBuffer;

	@Shadow
	protected @Nullable VulkanRenderPipeline pipeline;

	@Override
	public void aetherium$setViewport(float x, float y, float width, float height) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			org.lwjgl.vulkan.VkViewport.Buffer viewport = org.lwjgl.vulkan.VkViewport.calloc(1, stack);
			viewport.x(x).y(y).width(width).height(height).minDepth(0.0F).maxDepth(1.0F);
			VK10.vkCmdSetViewport(commandBuffer, 0, viewport);
		}
	}

	/** The set pack pipelines bind in this render pass when it has no pass set ({@link StorageSet#renderPassSet}); 0 = not asked yet. */
	@Unique
	private long aetherium$renderPassSet;

	@Inject(method = "setPipeline", at = @At("TAIL"))
	private void aetherium$bindStorageSet(CallbackInfo ci) {
		VulkanRenderPipeline p = pipeline;
		if (p == null || !StorageSet.has(p.pipelineLayout())) {
			return;
		}
		long set = StorageSet.passSet();
		if (set == 0) {
			if (aetherium$renderPassSet == 0) {
				aetherium$renderPassSet = StorageSet.renderPassSet();
			}
			set = aetherium$renderPassSet;
		}
		if (set != 0) {
			try (MemoryStack stack = MemoryStack.stackPush()) {
				VK10.vkCmdBindDescriptorSets(commandBuffer, VK10.VK_PIPELINE_BIND_POINT_GRAPHICS, p.pipelineLayout(), 1, stack.longs(set), null);
			}
		}
	}
}
