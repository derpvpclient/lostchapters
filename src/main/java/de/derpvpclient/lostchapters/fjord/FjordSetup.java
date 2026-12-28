package de.derpvpclient.lostchapters.fjord;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.fjord.entity.FjordEntities;
import de.derpvpclient.lostchapters.fjord.world.BoathouseStructure;
import de.derpvpclient.lostchapters.fjord.world.FjordRock;
import de.derpvpclient.lostchapters.fjord.world.FjordTerrain;
import de.derpvpclient.lostchapters.fjord.world.SiteFeature;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/** Einstieg für das Fjord-Update. Wird aus LostChapters.onInitialize aufgerufen. */
public final class FjordSetup {
	private FjordSetup() {}

	public static void init() {
		FjordBlocks.init();
		FjordEntities.init();
		FjordItems.init();
		FjordSounds.init();
		Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, Ids.of("fjord_terrain"), FjordTerrain.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("fjord_rock"), FjordRock.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("fjord_site"), SiteFeature.CODEC);
		BoathouseStructure.init();

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Ids.of("fjord"), CreativeModeTab.builder(CreativeModeTab.Row.TOP, 6)
			.title(Component.translatable("itemGroup.lostchapters.fjord"))
			.icon(() -> new ItemStack(FjordBlocks.RUNE_STONE))
			.displayItems((params, out) -> FjordBlocks.CREATIVE.stream().filter(i -> !i.components().has(DataComponents.FOOD)).forEach(out::accept))
			.build());
	}
}
