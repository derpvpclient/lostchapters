package de.derpvpclient.lostchapters.crow;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.crow.entity.CrowEntities;
import de.derpvpclient.lostchapters.crow.world.CrowFarmStructure;
import de.derpvpclient.lostchapters.crow.world.CrowFeature;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** Einstieg für das Krähenfelder-Update. Wird aus LostChapters.onInitialize aufgerufen. */
public final class CrowSetup {
	private CrowSetup() {}

	public static void init() {
		CrowBlocks.init();
		CrowEntities.init();
		CrowItems.init();
		CrowSounds.init();
		CrowFeature.init();
		CrowFarmStructure.init();

		FlammableBlockRegistry fire = FlammableBlockRegistry.getDefaultInstance();
		for (Block b : new Block[] {CrowBlocks.STRAW_THATCH, CrowBlocks.STRAW_THATCH_STAIRS, CrowBlocks.STRAW_THATCH_SLAB}) fire.add(b, 60, 20);
		fire.add(CrowBlocks.WILD_GRAIN, 60, 100);
		fire.add(CrowBlocks.CROW_NEST, 30, 60);

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Ids.of("crow"), CreativeModeTab.builder(CreativeModeTab.Row.TOP, 6)
			.title(Component.translatable("itemGroup.lostchapters.crow"))
			.icon(() -> new ItemStack(CrowItems.STRAW_HAT))
			.displayItems((params, out) -> CrowBlocks.CREATIVE.stream().filter(i -> !i.components().has(DataComponents.FOOD)).forEach(out::accept))
			.build());
	}
}
