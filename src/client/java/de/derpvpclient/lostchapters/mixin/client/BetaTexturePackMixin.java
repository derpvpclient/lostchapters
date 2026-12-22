package de.derpvpclient.lostchapters.mixin.client;

import de.derpvpclient.lostchapters.client.beta.BetaTexturePack;
import java.util.List;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Lädt die alten Bilder für das Beta-Land mit, siehe BetaTexturePack. */
@Mixin(ReloadableResourceManager.class)
abstract class BetaTexturePackMixin {
	@Shadow @Final private PackType type;

	@ModifyVariable(method = "createReload", at = @At("HEAD"), argsOnly = true)
	private List<PackResources> lostchapters$addBetaTextures(List<PackResources> packs) {
		return this.type == PackType.CLIENT_RESOURCES ? BetaTexturePack.append(packs) : packs;
	}
}
