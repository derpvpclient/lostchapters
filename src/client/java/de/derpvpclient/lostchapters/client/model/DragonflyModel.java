package de.derpvpclient.lostchapters.client.model;

import de.derpvpclient.lostchapters.client.render.DragonflyRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

/**
 * Libelle, Textur 32x16. UV-Felder: Leib 0,0 (1x1x7) · Kopf 16,0 (2x1x2) · vier Flügel 0,8 (5x0x2, flache Flächen,
 * oben 5x2 bei 2,8; durchsichtig).
 */
public class DragonflyModel extends EntityModel<DragonflyRenderer.State> {
	private final ModelPart frontRight;
	private final ModelPart frontLeft;
	private final ModelPart backRight;
	private final ModelPart backLeft;

	public DragonflyModel(ModelPart root) {
		super(root, RenderTypes::entityTranslucent);
		this.frontRight = root.getChild("front_right");
		this.frontLeft = root.getChild("front_left");
		this.backRight = root.getChild("back_right");
		this.backLeft = root.getChild("back_left");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 7.0F), PartPose.offset(0.0F, 22.0F, 0.0F));
		root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(16, 0).addBox(-1.0F, -0.5F, -2.0F, 2.0F, 1.0F, 2.0F), PartPose.offset(0.0F, 22.0F, -2.0F));
		CubeListBuilder right = CubeListBuilder.create().texOffs(0, 8).addBox(-5.0F, 0.0F, -1.0F, 5.0F, 0.0F, 2.0F);
		CubeListBuilder left = CubeListBuilder.create().texOffs(0, 8).mirror().addBox(0.0F, 0.0F, -1.0F, 5.0F, 0.0F, 2.0F);
		root.addOrReplaceChild("front_right", right, PartPose.offset(-0.5F, 21.5F, -0.5F));
		root.addOrReplaceChild("front_left", left, PartPose.offset(0.5F, 21.5F, -0.5F));
		root.addOrReplaceChild("back_right", right, PartPose.offset(-0.5F, 21.5F, 1.5F));
		root.addOrReplaceChild("back_left", left, PartPose.offset(0.5F, 21.5F, 1.5F));
		return LayerDefinition.create(mesh, 32, 16);
	}

	@Override
	public void setupAnim(DragonflyRenderer.State state) {
		super.setupAnim(state);
		float beat = state.perched ? 0.0F : Mth.sin(state.ageInTicks * 3.0F) * 0.5F;
		this.frontRight.zRot = beat;
		this.frontLeft.zRot = -beat;
		this.backRight.zRot = -beat;
		this.backLeft.zRot = beat;
	}
}
