package net.razetka.scguns_oregunized.common.entity.mobs.raven;// Made with Blockbench 5.2.2
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


import net.minecraft.client.model.HierarchicalModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

import net.minecraft.world.entity.Entity;

public class RavenModel<T extends RavenEntity> extends HierarchicalModel<T> {
	public final ModelPart root;
	private final ModelPart cro;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart left_wing;
	private final ModelPart right_wing;
	private final ModelPart right_leg;
	private final ModelPart left_leg;

	private final PartPose headDefault;

	public RavenModel(ModelPart root) {
		this.root = root;
		this.cro = root.getChild("cro");
		this.body = this.cro.getChild("body");
		this.head = this.body.getChild("head");
		this.left_wing = this.body.getChild("left_wing");
		this.right_wing = this.body.getChild("right_wing");
		this.right_leg = this.cro.getChild("right_leg");
		this.left_leg = this.cro.getChild("left_leg");

		this.headDefault = this.head.storePose();

	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition cro = partdefinition.addOrReplaceChild("cro", CubeListBuilder.create(), PartPose.offset(0.0F, 16.0F, -4.0F));

		PartDefinition body = cro.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 3.0F, 6.0F));

		PartDefinition cube_r1 = body.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(24, 20).mirror().addBox(-3.0F, 9.0F, 4.0F, 5.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 26).mirror().addBox(-2.0F, 6.0F, 3.5F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 0).mirror().addBox(-2.5F, 0.0F, 0.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.5F, -6.0F, -6.0F, 0.3927F, 0.0F, 0.0F));

		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(7, 32).mirror().addBox(-0.5F, -3.0F, -5.5F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 12).mirror().addBox(-1.5F, -4.0F, -1.5F, 3.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(23, 38).mirror().addBox(-1.0F, -3.0F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(27, 48).mirror().addBox(-1.5F, -3.0F, -0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(20, 30).mirror().addBox(-1.5F, -4.0F, 2.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, -6.0F, -4.5F));

		PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(14, 12).addBox(0.5F, 0.0F, -2.0F, 1.0F, 8.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(32, 25).addBox(1.5F, 8.0F, -2.0F, 0.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.5F, -5.8415F, -3.7696F, 0.3927F, 0.0F, 0.0F));

		PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(14, 12).mirror().addBox(-1.5F, 0.0F, -2.0F, 1.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(32, 25).mirror().addBox(-1.5F, 8.0F, -2.0F, 0.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-1.5F, -5.8415F, -3.7696F, 0.3927F, 0.0F, 0.0F));

		PartDefinition right_leg = cro.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(25, 12).addBox(-0.5F, 0.0F, -2.0F, 1.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.0F, 3.0F, 6.0F));

		PartDefinition left_leg = cro.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(25, 12).mirror().addBox(-0.5F, 0.0F, -2.0F, 1.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(1.0F, 3.0F, 6.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void setupAnim(T pEntity, float pLimbSwing, float pLimbSwingAmount, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
		head.loadPose(headDefault);

		float clampedYaw = Mth.clamp(pNetHeadYaw, -60.0F, 60.0F);
		float clampedPitch = Mth.clamp(pHeadPitch, -25.0F, 25.0F);
		this.head.yRot += clampedYaw * ((float)Math.PI / 180F);
		this.head.xRot += clampedPitch * ((float)Math.PI / 180F) * 0.5F;
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}

	@Override
	public ModelPart root() {
		return root;
	}
}