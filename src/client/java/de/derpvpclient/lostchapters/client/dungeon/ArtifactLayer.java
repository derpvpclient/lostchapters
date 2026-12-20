package de.derpvpclient.lostchapters.client.dungeon;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.derpvpclient.lostchapters.dungeon.Dungeons;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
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
		for (int i = 0; i < out.length; i++) {
			out[i] = new ItemStackRenderState();
			resolver.updateForLiving(out[i], worn.get(i), ItemDisplayContext.FIXED, entity);
		}
		state.setData(KEY, out);
	}

	@Override
	public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
		ItemStackRenderState[] items = state.getData(KEY);
		if (items == null || state.isInvisible) return;
		if (this.getParentModel() instanceof HumanoidModel<?> m) {
			// Reihenfolge wie im Fenster: Amulett, Ring, Ring, Gürtel, Talisman. Maße in Pixeln am Spielermodell.
			this.draw(items, 0, m.body, 0, 3.0F, -2.25F, 0, 0.28F, pose, collector, light, state);
			this.draw(items, 1, m.rightArm, -1.0F, 10.2F, 0, 0, 0.16F, pose, collector, light, state);
			this.draw(items, 2, m.leftArm, 1.0F, 10.2F, 0, 0, 0.16F, pose, collector, light, state);
			this.draw(items, 3, m.body, 0, 10.5F, -2.25F, 0, 0.42F, pose, collector, light, state);
			this.draw(items, 4, m.body, 4.25F, 10.5F, 0, 90, 0.26F, pose, collector, light, state);
		} else {
			this.draw(items, 0, this.getParentModel().root().getChild("body"), 0, this.chestY, this.frontZ, 0, this.size, pose, collector, light, state);
		}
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
