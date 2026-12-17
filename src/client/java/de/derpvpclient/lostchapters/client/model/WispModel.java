package de.derpvpclient.lostchapters.client.model;

import de.derpvpclient.lostchapters.client.render.WispRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

/** Irrlicht, Textur 64x32: Kern 0,0 (4x4x4), Schein 16,0 (8x8x8, halb durchsichtig). Leuchtet selbst. */
public class WispModel extends EntityModel<WispRenderer.State> {
	private final ModelPart core;
	private final ModelPart glow;

	public WispModel(ModelPart root) {
		super(root, RenderTypes::entityTranslucentEmissive);
		this.core = root.getChild("core");
		this.glow = root.getChild("glow");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		mesh.getRoot().addOrReplaceChild("core", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
		mesh.getRoot().addOrReplaceChild("glow", CubeListBuilder.create().texOffs(16, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public void setupAnim(WispRenderer.State state) {
		super.setupAnim(state);
		float t = state.ageInTicks;
		this.core.yRot = t * 0.12F;
		this.core.xRot = t * 0.07F;
		this.glow.yRot = -t * 0.05F;
		// Flackern: der Schein pulsiert unregelmäßig.
		float pulse = 0.85F + 0.15F * Mth.sin(t * 0.6F) * Mth.sin(t * 0.23F + 1.0F);
		this.glow.xScale = this.glow.yScale = this.glow.zScale = pulse;
		float bob = Mth.sin(t * 0.1F) * 1.0F;
		this.core.y += bob;
		this.glow.y += bob;
	}
}
