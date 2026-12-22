package de.derpvpclient.lostchapters.mixin.client;

import de.derpvpclient.lostchapters.dungeon.ArtifactSlot;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Trankeffekte rücken neben die Artefakt-Leiste statt darunter. */
@Mixin(EffectsInInventory.class)
abstract class EffectsShiftMixin {
	@Shadow @Final private AbstractContainerScreen<?> screen;

	@ModifyVariable(method = {"canSeeEffects", "extractRenderState"}, at = @At("STORE"), ordinal = 0)
	private int lostchapters$shift(int xo) {
		return this.screen.getMenu().slots.stream().anyMatch(s -> s.container instanceof ArtifactSlot.View) ? xo + 28 : xo;
	}
}
