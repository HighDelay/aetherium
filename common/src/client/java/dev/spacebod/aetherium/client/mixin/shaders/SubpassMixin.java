package dev.spacebod.aetherium.client.mixin.shaders;

import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import dev.spacebod.aetherium.client.gpu.DeviceTraits;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** The 26.4 layout builder checks a fixed index even though the Vulkan backend sizes its arrays per subpass. */
@Mixin(RenderPassLayout.Builder.Subpass.class)
abstract class SubpassMixin {
	@ModifyConstant(method = "withColorAttachment(Lcom/mojang/renderpearl/api/pipeline/RenderPassLayout$Builder$Attachment;I)"
			+ "Lcom/mojang/renderpearl/api/pipeline/RenderPassLayout$Builder$Subpass;", constant = @Constant(intValue = 4))
	private int aetherium$colorLimit(int original, RenderPassLayout.Builder.Attachment attachment, int index) {
		return index > original ? Math.max(original, DeviceTraits.colorAttachments() - 1) : original;
	}
}
