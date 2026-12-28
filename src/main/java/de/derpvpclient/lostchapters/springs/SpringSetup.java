package de.derpvpclient.lostchapters.springs;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.springs.entity.SpringEntities;
import de.derpvpclient.lostchapters.springs.world.PoolFeature;
import de.derpvpclient.lostchapters.springs.world.ShrineStructure;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

/** Einstieg für das Heiße-Quellen-Update. Wird aus LostChapters.onInitialize aufgerufen. */
public final class SpringSetup {
	private SpringSetup() {}

	public static void init() {
		SpringBlocks.init();
		SpringEntities.init();
		SpringItems.init();
		SpringSounds.init();
		SpringParticles.init();
		Warmth.init();
		PoolFeature.init();
		ShrineStructure.init();
		SpringBlocks.PAPER_LANTERNS.values().forEach(b -> FlammableBlockRegistry.getDefaultInstance().add(b, 60, 60));

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Ids.of("springs"), CreativeModeTab.builder(CreativeModeTab.Row.TOP, 6)
			.title(Component.translatable("itemGroup.lostchapters.springs"))
			.icon(() -> new ItemStack(SpringBlocks.PAPER_LANTERNS.get(DyeColor.RED)))
			.displayItems((params, out) -> SpringBlocks.CREATIVE.stream().filter(i -> !i.components().has(DataComponents.FOOD)).forEach(out::accept))
			.build());
	}
}
