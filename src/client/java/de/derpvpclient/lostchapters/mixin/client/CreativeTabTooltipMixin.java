package de.derpvpclient.lostchapters.mixin.client;

import de.derpvpclient.lostchapters.LostChapters;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Die blaue Reiter-Zeile im Item-Tooltip zeigt bei allen Lost-Chapters-Reitern nur den Mod-Namen. */
@Mixin(CreativeModeInventoryScreen.class)
public class CreativeTabTooltipMixin {
	@Redirect(method = "lambda$new$4", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/CreativeModeTab;getDisplayName()Lnet/minecraft/network/chat/Component;"))
	private Component lostchapters$modName(CreativeModeTab tab) {
		Identifier id = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);
		return id != null && id.getNamespace().equals(LostChapters.MOD_ID) ? Component.literal("Lost Chapters") : tab.getDisplayName();
	}
}
