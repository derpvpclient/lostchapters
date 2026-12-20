package de.derpvpclient.lostchapters.mixin.client;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lage des Inventarfensters, damit der Artefakt-Knopf mit dem Rezeptbuch mitwandert. */
@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenAccess {
	@Accessor("leftPos")
	int lostchapters$leftPos();

	@Accessor("topPos")
	int lostchapters$topPos();
}
