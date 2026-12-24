package de.derpvpclient.lostchapters.client.beta;

import de.derpvpclient.lostchapters.beta.BetaSetup;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;
import de.derpvpclient.lostchapters.Ids;

/** Aussehen des Beta-Lands: feste Grüntöne aus der Farbtabelle der Beta (warm und feucht) und die alten Bilder für Tiere und Monster, die darin stehen. */
public final class BetaClient {
	private BetaClient() {}

	/** Dieselben Werte stehen in tools/beta-worldgen.js (Biom und Items). */
	private static final int GRASS = 0xFF76C441, LEAVES = 0xFF4EB224;

	/** Steht das Wesen im Beta-Land? Gesetzt in BetaMobLookMixin. */
	public static final RenderStateDataKey<Boolean> IN_BETA = RenderStateDataKey.create(() -> "lostchapters:in_beta");
	private static final String ENTITY = "textures/entity/";
	private static final Set<String> MOBS = Set.of("pig/pig_temperate.png", "cow/cow_temperate.png", "chicken/chicken_temperate.png",
		"sheep/sheep.png", "sheep/sheep_wool.png", "wolf/wolf.png", "wolf/wolf_tame.png", "wolf/wolf_angry.png",
		"zombie/zombie.png", "skeleton/skeleton.png", "spider/spider.png", "slime/slime.png");

	public static void init() {
		BetaBlockLook.init();
		BlockColorRegistry.register(List.of(BlockTintSources.constant(GRASS)), BetaSetup.GRASS_BLOCK, BetaSetup.SHORT_GRASS);
		BlockColorRegistry.register(List.of(BlockTintSources.constant(LEAVES)), BetaSetup.OAK_LEAVES);
	}

	public static Identifier look(Identifier texture, EntityRenderState state) {
		if (!state.getDataOrDefault(IN_BETA, false) || !texture.getNamespace().equals("minecraft") || !texture.getPath().startsWith(ENTITY)) return texture;
		String mob = texture.getPath().substring(ENTITY.length());
		return MOBS.contains(mob) ? Ids.of(ENTITY + "beta/" + mob) : texture;
	}
}
