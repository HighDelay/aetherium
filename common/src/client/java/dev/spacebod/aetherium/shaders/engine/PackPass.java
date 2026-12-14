package dev.spacebod.aetherium.shaders.engine;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.commands.RenderPassDescriptor;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.jspecify.annotations.Nullable;

/** One subpass per pack draw. Pipeline compilation and recording share layouts by ordered attachment format. */
final class PackPass {
	private static final ConcurrentHashMap<List<GpuFormat>, RenderPassLayout> LAYOUTS = new ConcurrentHashMap<>();
	private final Supplier<String> label;
	private final List<RenderPassDescriptor.Attachment> attachments = new ArrayList<>();
	private RenderPass.@Nullable RenderArea area;

	PackPass(Supplier<String> label) {
		this.label = label;
	}

	private static RenderPassLayout layout(List<GpuFormat> formats) {
		return LAYOUTS.computeIfAbsent(formats, key -> {
			var builder = RenderPassLayout.builder("Aetherium");
			var pass = builder.withSubpass("Aetherium");
			for (GpuFormat format : key) {
				var attachment = builder.withAttachment(format);
				if (format.hasColorAspect()) pass.withColorAttachment(attachment);
				else pass.withDepthAttachment(attachment);
			}
			return builder.build();
		});
	}

	static RenderPassLayout.Subpass color(GpuFormat format) {
		return layout(List.of(format)).subpass(0);
	}

	static RenderPassLayout.Subpass subpass(int[] targets, IntFunction<GpuFormat> format, boolean depth) {
		List<GpuFormat> formats = new ArrayList<>();
		for (int target : targets) formats.add(format.apply(target));
		if (depth) formats.add(GpuFormat.D32_FLOAT);
		return layout(List.copyOf(formats)).subpass(0);
	}

	static RenderPassDescriptor.@Nullable Attachment depth(RenderPassDescriptor pass) {
		int index = pass.layout().subpass(0).depthStencilAttachment();
		return index < 0 ? null : pass.attachments().get(index);
	}

	PackPass withColorAttachment(GpuTextureView view) {
		return withColorAttachment(view, Optional.empty());
	}

	PackPass withColorAttachment(GpuTextureView view, Optional<Vector4fc> clear) {
		attachments.add(new RenderPassDescriptor.Attachment(view, true, true, clear.isEmpty() ? null
				: new RenderPassDescriptor.Attachment.ClearValue(clear.get(), 0, (byte) 0)));
		return this;
	}

	void withDepthAttachment(GpuTextureView view, OptionalDouble clear) {
		attachments.add(new RenderPassDescriptor.Attachment(view, true, true, clear.isEmpty() ? null
				: new RenderPassDescriptor.Attachment.ClearValue(new Vector4f(), (float) clear.getAsDouble(), (byte) 0)));
	}

	void withDepthAttachment(RenderPassDescriptor.Attachment attachment) {
		attachments.add(attachment);
	}

	void withRenderArea(RenderPass.RenderArea area) {
		this.area = area;
	}

	RenderPassDescriptor build() {
		var formats = attachments.stream().map(a -> a.textureView().texture().getFormat()).toList();
		var builder = RenderPassDescriptor.builder(label, layout(formats));
		attachments.forEach(builder::withAttachment);
		return area == null ? builder.build() : builder.build(area);
	}
}
