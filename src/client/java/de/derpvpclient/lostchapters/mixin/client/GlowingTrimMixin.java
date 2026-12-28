package de.derpvpclient.lostchapters.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import de.derpvpclient.lostchapters.meteor.MeteorItems;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Verzierungen aus Sternensplittern werden voll hell gezeichnet, sie leuchten also im Dunkeln. */
@Mixin(EquipmentLayerRenderer.class)
abstract class GlowingTrimMixin {
	// Der zweite submitModel-Aufruf zeichnet die Verzierung, Argument 4 ist die Helligkeit.
	@ModifyArg(method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)I",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/UvMapping;I)V", ordinal = 1),
		index = 4)
	private int lostchapters$glow(int light, @Local(argsOnly = true) ItemStack stack) {
		var trim = stack.get(DataComponents.TRIM);
		return trim != null && (trim.material().is(MeteorItems.STAR_TRIM) || trim.material().is(MeteorItems.PURPLE_STAR_TRIM)) ? 0xF000F0 : light;
	}
}
