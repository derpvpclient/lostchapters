package de.derpvpclient.lostchapters.client.render;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.entity.BogBody;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.model.monster.zombie.BabyZombieModel;
import net.minecraft.client.model.monster.zombie.ZombieModel;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;

/** Moorleiche: Zombie-Körper mit eigener Textur (ledrige, dunkle Haut, Torf und Moos). */
public class BogBodyRenderer extends AbstractZombieRenderer<BogBody, ZombieRenderState, ZombieModel<ZombieRenderState>> {
	private static final Identifier TEXTURE = Ids.of("textures/entity/bog_body.png");

	public BogBodyRenderer(EntityRendererProvider.Context context) {
		super(
			context,
			new ZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE)),
			new BabyZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE_BABY)),
			ArmorModelSet.bake(ModelLayers.ZOMBIE_ARMOR, context.getModelSet(), ZombieModel::new),
			ArmorModelSet.bake(ModelLayers.ZOMBIE_BABY_ARMOR, context.getModelSet(), BabyZombieModel::new)
		);
	}

	@Override
	public ZombieRenderState createRenderState() {
		return new ZombieRenderState();
	}

	@Override
	public Identifier getTextureLocation(ZombieRenderState state) {
		return TEXTURE;
	}
}
