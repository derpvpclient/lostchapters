package de.derpvpclient.lostchapters.mixin.gametest;

import com.mojang.renderpearl.backend.vulkan.VulkanGpuSurface;
import org.lwjgl.vulkan.VkImageBlit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Fabrics Testfenster kopiert das Bild in der neuen Fenstergröße, obwohl die Vulkan-Fläche beim Vergrößern noch kurz die alte hat.
 * Das schreibt über den Rand und lässt den Grafiktreiber abstürzen (VK_ERROR_DEVICE_LOST), deshalb hier auf die Fläche begrenzen.
 */
@Mixin(VulkanGpuSurface.class)
abstract class TestWindowBlitMixin {
	@Shadow private int swapchainWidth;
	@Shadow private int swapchainHeight;

	@ModifyArg(method = "blitFromTexture", index = 5, at = @At(value = "INVOKE",
		target = "Lorg/lwjgl/vulkan/VK12;vkCmdBlitImage(Lorg/lwjgl/vulkan/VkCommandBuffer;JIJILorg/lwjgl/vulkan/VkImageBlit$Buffer;I)V"))
	private VkImageBlit.Buffer lostchapters$staySurfaceSized(VkImageBlit.Buffer region) {
		for (int i = 0; i < 2; i++) {
			var corner = region.dstOffsets(i);
			corner.x(Math.min(corner.x(), this.swapchainWidth)).y(Math.min(corner.y(), this.swapchainHeight));
		}
		return region;
	}
}
