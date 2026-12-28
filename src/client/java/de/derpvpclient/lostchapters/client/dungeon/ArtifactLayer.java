package de.derpvpclient.lostchapters.client.dungeon;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.derpvpclient.lostchapters.dungeon.Dungeons;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import de.derpvpclient.lostchapters.Ids;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Zeichnet getragene Artefakte am Körper: Amulett auf der Brust, Ringe an den Händen, Gürtel um die Hüfte, Talisman an der Seite.
 * Bei Bossen (eigene Modelle) hängt ihr Artefakt groß vor der Brust.
 */
public class ArtifactLayer<S extends LivingEntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
	static final RenderStateDataKey<ItemStackRenderState[]> KEY = RenderStateDataKey.create(() -> "lostchapters:artifacts");
	static final RenderStateDataKey<String[]> IDS = RenderStateDataKey.create(() -> "lostchapters:artifact_ids");
	private static final RenderType WORN = RenderTypes.entityCutout(Ids.of("textures/entity/artifact_worn.png"));
	private static final String[] BELTS = {"feather_belt", "giants_belt", "climbers_belt"};
	private static final String[] RINGS = {"ring_of_strength", "ring_of_haste", "ring_of_fortune", "ring_of_the_miner", "ring_of_reach", "drum_ring", "brine_ring"};
	private static final String[] BROOCHES = {"moon_brooch"};
	/** Getragene Gürtel und Ringe als echte Teile am Körper (Textur artifact_worn.png, 64 x 64); Amulett und Talisman bleiben Anhänger. */
	private static final ModelPart PARTS = createParts();

	private static ModelPart createParts() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		for (int i = 0; i < 3; i++) {
			CubeListBuilder belt = CubeListBuilder.create().texOffs(0, i * 8).addBox(-4.5F, 9.0F, -2.5F, 9, 2, 5);
			if (i == 0) belt.texOffs(32, 0).addBox(1.0F, 10.0F, -2.6F, 4, 5, 0); // Federn hängen vorn rechts herab
			if (i == 1) belt.texOffs(32, 8).addBox(-2.0F, 8.5F, -3.5F, 4, 3, 1); // riesige Schnalle
			if (i == 2) belt.texOffs(32, 16).addBox(4.6F, 9.0F, -2.0F, 0, 4, 4); // Seilrolle an der Hüfte
			root.addOrReplaceChild(BELTS[i], belt, PartPose.ZERO);
		}
		for (int i = 0; i < 5; i++) {
			root.addOrReplaceChild(RINGS[i], CubeListBuilder.create().texOffs(0, 32 + i * 6).addBox(-2.5F, 0, -2.5F, 5, 1, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25F, 0, -0.25F))
				.texOffs(24, 32 + i * 6).addBox(-0.5F, -0.5F, -3.0F, 1, 1, 1), PartPose.ZERO);
		}
		// Trommelring: eigenes Feld, statt des Steins eine kleine Trommel.
		root.addOrReplaceChild("drum_ring", CubeListBuilder.create().texOffs(40, 32).addBox(-2.5F, 0, -2.5F, 5, 1, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25F, 0, -0.25F))
			.texOffs(40, 40).addBox(-1.5F, -1.0F, -4.0F, 3, 2, 2), PartPose.ZERO);
		// Laugenring: Knochenreif mit einem Tropfen darauf.
		root.addOrReplaceChild("brine_ring", CubeListBuilder.create().texOffs(40, 46).addBox(-2.5F, 0, -2.5F, 5, 1, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25F, 0, -0.25F))
			.texOffs(40, 53).addBox(-1.0F, -0.5F, -3.5F, 2, 2, 1), PartPose.ZERO);
		// Mondbrosche: Mondsichel, vorn an die linke Brust gesteckt.
		root.addOrReplaceChild("moon_brooch", CubeListBuilder.create().texOffs(52, 58).addBox(-2.5F, -2.5F, -2.6F, 5, 5, 0), PartPose.ZERO);
		return LayerDefinition.create(mesh, 64, 64).bakeRoot();
	}

	/** Für Bosse: Höhe der Brust und Vorderseite des Körpers in Pixeln, relativ zum Teil "body". */
	private final float chestY, frontZ, size;

	public ArtifactLayer(RenderLayerParent<S, M> parent, float chestY, float frontZ, float size) {
		super(parent);
		this.chestY = chestY;
		this.frontZ = frontZ;
		this.size = size;
	}

	public static void extract(LivingEntity entity, LivingEntityRenderState state, ItemModelResolver resolver) {
		List<ItemStack> worn = entity.getAttached(Dungeons.VISIBLE);
		if (worn == null || worn.stream().allMatch(ItemStack::isEmpty)) {
			state.setData(KEY, null);
			return;
		}
		ItemStackRenderState[] out = new ItemStackRenderState[worn.size()];
		String[] ids = new String[worn.size()];
		for (int i = 0; i < out.length; i++) {
			ids[i] = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(worn.get(i).getItem()).getPath();
			out[i] = new ItemStackRenderState();
			resolver.updateForLiving(out[i], worn.get(i), ItemDisplayContext.FIXED, entity);
		}
		state.setData(KEY, out);
		state.setData(IDS, ids);
	}

	@Override
	public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
		ItemStackRenderState[] items = state.getData(KEY);
		if (items == null || state.isInvisible) return;
		if (this.getParentModel() instanceof HumanoidModel<?> m) {
			// Reihenfolge wie im Fenster: Amulett, Ring, Ring, Gürtel, Talisman. Maße in Pixeln am Spielermodell.
			String[] ids = state.getData(IDS);
			if (!this.part(ids, 0, BROOCHES, m.body, 1.2F, 3.5F, pose, collector, light))
				this.draw(items, 0, m.body, 0, 3.0F, -2.25F, 0, 0.28F, pose, collector, light, state);
			if (!this.part(ids, 1, RINGS, m.rightArm, -1.0F, 8.5F, pose, collector, light))
				this.draw(items, 1, m.rightArm, -1.0F, 10.2F, 0, 0, 0.16F, pose, collector, light, state);
			if (!this.part(ids, 2, RINGS, m.leftArm, 1.0F, 8.5F, pose, collector, light))
				this.draw(items, 2, m.leftArm, 1.0F, 10.2F, 0, 0, 0.16F, pose, collector, light, state);
			if (!this.part(ids, 3, BELTS, m.body, 0, 0, pose, collector, light))
				this.draw(items, 3, m.body, 0, 10.5F, -2.25F, 0, 0.42F, pose, collector, light, state);
			this.draw(items, 4, m.body, 4.25F, 10.5F, 0, 90, 0.26F, pose, collector, light, state);
		} else {
			this.draw(items, 0, this.getParentModel().root().getChild("body"), 0, this.chestY, this.frontZ, 0, this.size, pose, collector, light, state);
		}
	}

	/** Zeichnet das 3D-Teil, wenn es für dieses Artefakt eines gibt. */
	private boolean part(String[] ids, int i, String[] names, ModelPart on, float x, float y, PoseStack pose, SubmitNodeCollector collector, int light) {
		if (ids == null || i >= ids.length || !java.util.Arrays.asList(names).contains(ids[i])) return false;
		pose.pushPose();
		on.translateAndRotate(pose);
		pose.translate(x / 16.0F, y / 16.0F, 0);
		collector.submitModelPart(PARTS.getChild(ids[i]), pose, WORN, light, OverlayTexture.NO_OVERLAY, null);
		pose.popPose();
		return true;
	}

	private void draw(ItemStackRenderState[] items, int i, ModelPart part, float x, float y, float z, float yaw, float scale,
		PoseStack pose, SubmitNodeCollector collector, int light, S state) {
		if (i >= items.length || items[i].isEmpty()) return;
		pose.pushPose();
		part.translateAndRotate(pose);
		pose.translate(x / 16.0F, y / 16.0F, z / 16.0F);
		pose.rotateDegrees(Axis.YP, yaw + 180);
		pose.rotateDegrees(Axis.ZP, 180);
		pose.scale(scale, scale, scale);
		items[i].submit(pose, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
		pose.popPose();
	}
}
