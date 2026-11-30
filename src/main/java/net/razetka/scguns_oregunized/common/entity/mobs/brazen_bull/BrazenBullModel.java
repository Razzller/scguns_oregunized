package net.razetka.scguns_oregunized.common.entity.mobs.brazen_bull;// Made with Blockbench 5.1.6
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports

import net.minecraft.client.model.HierarchicalModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

public class BrazenBullModel<T extends BrazenBullEntity> extends HierarchicalModel<T> {
	private final ModelPart brazen_bull;
	private final ModelPart waist;
	private final ModelPart body;
	private final ModelPart left_arm;
	private final ModelPart right_cannon;
	private final ModelPart head;
	private final ModelPart right_leg;
	private final ModelPart left_leg;

	private final PartPose headDefault;
	private final PartPose leftArmDefault;
	private final PartPose leftLegDefault;
	private final PartPose rightLegDefault;

	public BrazenBullModel(ModelPart root) {
		this.brazen_bull = root.getChild("brazen_bull");
		this.waist = this.brazen_bull.getChild("waist");
		this.body = this.waist.getChild("body");
		this.left_arm = this.waist.getChild("left_arm");
		this.right_cannon = this.waist.getChild("right_cannon");
		this.head = this.waist.getChild("head");
		this.right_leg = this.brazen_bull.getChild("right_leg");
		this.left_leg = this.brazen_bull.getChild("left_leg");

		this.headDefault = this.head.storePose();
		this.leftArmDefault = this.left_arm.storePose();
		this.leftLegDefault = this.left_leg.storePose();
		this.rightLegDefault = this.right_leg.storePose();
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition brazen_bull = partdefinition.addOrReplaceChild("brazen_bull", CubeListBuilder.create(), PartPose.offset(0.0F, -20.0F, 0.0F));

		PartDefinition waist = brazen_bull.addOrReplaceChild("waist", CubeListBuilder.create(), PartPose.offset(0.0F, 32.0F, 0.0F));

		PartDefinition body = waist.addOrReplaceChild("body", CubeListBuilder.create().texOffs(48, 48).addBox(-7.0F, 10.0F, -5.0F, 14.0F, 15.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(0, 29).addBox(-9.0F, 25.0F, -6.0F, 18.0F, 7.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(96, 0).addBox(6.0F, 5.0F, -6.0F, 4.0F, 7.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(96, 0).mirror().addBox(-10.0F, 5.0F, -6.0F, 4.0F, 7.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 97).addBox(-6.0F, 27.0F, -7.0F, 12.0F, 10.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(0, 48).addBox(-8.0F, 9.0F, 3.0F, 16.0F, 22.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -32.0F, 0.0F));

		PartDefinition cube_r1 = body.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(60, 26).addBox(-8.35F, -4.0F, -4.0F, 17.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.15F, 6.0F, 7.0F, 0.3927F, 0.0F, 0.0F));

		PartDefinition left_arm = waist.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(96, 53).addBox(2.0F, 7.0F, -3.0F, 6.0F, 10.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(0, 78).mirror().addBox(0.5F, -4.0F, -4.0F, 9.0F, 11.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(88, 93).addBox(1.5F, 17.0F, -4.0F, 8.0F, 12.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(7.5F, -24.0F, 0.0F));

		PartDefinition right_cannon = waist.addOrReplaceChild("right_cannon", CubeListBuilder.create().texOffs(0, 78).addBox(-9.0F, -4.0F, -4.0F, 9.0F, 11.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(96, 53).mirror().addBox(-7.5F, 7.0F, -3.0F, 6.0F, 10.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(53, 1).addBox(-9.0F, 13.0F, -6.0F, 8.0F, 12.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(48, 73).addBox(-7.0F, 14.5F, -22.0F, 4.0F, 8.0F, 16.0F, new CubeDeformation(0.0F))
		.texOffs(44, 98).addBox(-7.5F, 14.0F, -21.0F, 5.0F, 9.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(34, 78).addBox(-7.5F, 14.0F, -24.0F, 5.0F, 9.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(44, 98).addBox(-7.5F, 14.0F, -10.0F, 5.0F, 9.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(26, 97).addBox(-7.5F, 14.0F, 7.0F, 6.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-8.0F, -24.0F, 0.0F));

		PartDefinition head = waist.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -11.0F, -8.0F, 12.0F, 15.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(96, 42).addBox(-6.0F, 4.0F, -9.0F, 12.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(72, 42).addBox(-4.0F, 7.0F, -8.25F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(60, 42).addBox(-2.0F, 9.0F, -8.25F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(72, 42).mirror().addBox(2.0F, 7.0F, -8.25F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, -24.0F, -4.0F));

		PartDefinition cube_r2 = head.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(60, 98).mirror().addBox(-9.0F, -4.0F, -1.5F, 3.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(60, 98).addBox(6.0F, -4.0F, -1.5F, 3.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -13.0F, -6.5F, 0.3927F, 0.0F, 0.0F));

		PartDefinition cube_r3 = head.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(72, 98).mirror().addBox(0.0F, 0.0F, -3.0F, 0.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(6.0F, -8.0F, 0.0F, 0.0F, 0.0F, -0.3927F));

		PartDefinition cube_r4 = head.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(72, 98).addBox(0.0F, 0.0F, -3.0F, 0.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.3927F));

		PartDefinition right_leg = brazen_bull.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(88, 73).mirror().addBox(-3.0F, 0.0F, -4.0F, 8.0F, 12.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-6.0F, 32.0F, 0.0F));

		PartDefinition left_leg = brazen_bull.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(88, 73).addBox(-5.0F, 0.0F, -4.0F, 8.0F, 12.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(6.0F, 32.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 256, 256);
	}

	@Override
	public void setupAnim(BrazenBullEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		head.loadPose(headDefault);
		right_cannon.yRot = head.yRot;
		right_cannon.zRot = head.zRot;
		right_cannon.xRot = head.xRot;
		left_arm.loadPose(leftArmDefault);
		left_leg.loadPose(leftLegDefault);
		right_leg.loadPose(rightLegDefault);

		float legSwing = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;

		this.right_leg.xRot += legSwing;
		this.left_leg.xRot -= legSwing;

		float clampedYaw = Mth.clamp(netHeadYaw, -60.0F, 60.0F);
		float clampedPitch = Mth.clamp(headPitch, -25.0F, 25.0F);
		this.head.yRot += clampedYaw * ((float)Math.PI / 180F);
		this.head.xRot += clampedPitch * ((float)Math.PI / 180F) * 0.5F;

	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		brazen_bull.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}

	@Override
	public ModelPart root() {
		return this.root();
	}
}