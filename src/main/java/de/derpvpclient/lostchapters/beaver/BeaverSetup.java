package de.derpvpclient.lostchapters.beaver;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.ModBlocks;
import de.derpvpclient.lostchapters.ModItems;
import de.derpvpclient.lostchapters.beaver.entity.BeaverEntities;
import de.derpvpclient.lostchapters.beaver.world.BeaverFeature;
import de.derpvpclient.lostchapters.beaver.world.BeaverPondStructure;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/** Einstieg für das Biberfluss-Update. Wird aus LostChapters.onInitialize aufgerufen. */
public final class BeaverSetup {
	private BeaverSetup() {}

	public static void init() {
		BeaverBlocks.init();
		BeaverEntities.init();
		BeaverItems.init();
		BeaverSounds.init();
		BeaverFeature.init();
		BeaverPondStructure.init();

		FlammableBlockRegistry fire = FlammableBlockRegistry.getDefaultInstance();
		BeaverBlocks.GNAWING.values().forEach(b -> fire.add(b, 5, 5));
		fire.add(BeaverBlocks.REEDS, 60, 100);

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Ids.of("beaver"), CreativeModeTab.builder(CreativeModeTab.Row.TOP, 6)
			.title(Component.translatable("itemGroup.lostchapters.beaver"))
			.icon(() -> new ItemStack(ModBlocks.BEAVER_DAM))
			.displayItems((params, out) -> {
				out.accept(ModBlocks.BEAVER_DAM);
				BeaverBlocks.CREATIVE.stream().filter(i -> !i.components().has(DataComponents.FOOD)).forEach(out::accept);
				out.accept(ModItems.BEAVER_SPAWN_EGG);
			})
			.build());
	}
}
