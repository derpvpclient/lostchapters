package de.derpvpclient.lostchapters.client.deadsea;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.deadsea.DeadSeaBlocks;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;

/** Darstellung des Nether-Updates. */
public final class DeadSeaClient {
	private DeadSeaClient() {}

	public static void init() {
		DeadSeaRenderers.init();
		LeviathanRenderers.init();
		FluidRenderingRegistry.register(DeadSeaBlocks.BRINE_FLUID,
			new FluidModel.Unbaked(new Material(Ids.of("block/brine_still")), new Material(Ids.of("block/brine_flow")), null, null));
	}
}
