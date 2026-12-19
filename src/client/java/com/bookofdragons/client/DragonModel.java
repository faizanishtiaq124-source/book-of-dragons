package com.bookofdragons.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** One shared dragon body; each species just gets its own 64x64 texture and scale. */
public class DragonModel extends EntityModel<DragonRenderState> {
	private final ModelPart head;
	private final ModelPart tail1;
	private final ModelPart tail2;
	private final ModelPart wingL;
	private final ModelPart wingR;

	public DragonModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.tail1 = root.getChild("tail1");
		this.tail2 = tail1.getChild("tail2");
		this.wingL = root.getChild("wing_l");
		this.wingR = root.getChild("wing_r");
	}

	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4, 10, -8, 8, 8, 16), PartPose.ZERO);
		root.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(28, 24).addBox(-2, 10, -14, 4, 4, 6), PartPose.ZERO);
		root.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 24).addBox(-3, -2.5F, -7, 6, 5, 7)
				.texOffs(50, 0).addBox(-2.5F, -4.5F, -2, 1, 2, 1)
				.texOffs(50, 0).addBox(1.5F, -4.5F, -2, 1, 2, 1),
				PartPose.offset(0, 12, -14));

		PartDefinition tail1 = root.addOrReplaceChild("tail1",
				CubeListBuilder.create().texOffs(0, 36).addBox(-2, -2, 0, 4, 4, 10), PartPose.offset(0, 14, 8));
		tail1.addOrReplaceChild("tail2", CubeListBuilder.create()
				.texOffs(30, 36).addBox(-1.5F, -1.5F, 0, 3, 3, 10)
				.texOffs(50, 0).addBox(-0.5F, -4.5F, 6, 1, 3, 3),
				PartPose.offset(0, 0, 10));

		root.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(0, 50).addBox(0, -0.5F, -4, 16, 1, 9),
				PartPose.offset(4, 10.5F, 0));
		root.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(0, 50).addBox(-16, -0.5F, -4, 16, 1, 9),
				PartPose.offset(-4, 10.5F, 0));

		root.addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(48, 24).addBox(2, 18, -6, 2, 6, 2), PartPose.ZERO);
		root.addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(48, 24).addBox(-4, 18, -6, 2, 6, 2), PartPose.ZERO);
		root.addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(48, 32).addBox(2, 18, 4, 2, 6, 3), PartPose.ZERO);
		root.addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(48, 32).addBox(-4, 18, 4, 2, 6, 3), PartPose.ZERO);

		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(DragonRenderState state) {
		super.setupAnim(state);
		float flap = Mth.sin(state.ageInTicks * 0.45F) * 0.6F;
		wingL.zRot = flap;
		wingR.zRot = -flap;
		tail1.yRot = Mth.sin(state.ageInTicks * 0.2F) * 0.15F;
		tail2.yRot = Mth.sin(state.ageInTicks * 0.2F + 0.7F) * 0.2F;
		head.yRot = state.yRot * ((float) Math.PI / 180.0F);
		head.xRot = state.xRot * ((float) Math.PI / 180.0F);
	}
}
