package net.razetka.scguns_oregunized.common.entity.mobs.manadel;// Made with Blockbench 5.1.6
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HierarchicalModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import top.ribs.scguns.item.GunItem;


public class ManadelModelOld<T extends ManadelEntity> extends HierarchicalModel<T> implements ArmedModel {
	private final ModelPart waist;
	private final ModelPart head;
	private final ModelPart body;
	private final ModelPart right_arm;
	private final ModelPart left_arm;
	private final ModelPart left_leg;
	private final ModelPart head2;
	private final ModelPart right_leg;

	private final PartPose headDefault;
	private final PartPose leftArmDefault;
	private final PartPose rightArmDefault;
	private final PartPose leftLegDefault;
	private final PartPose rightLegDefault;

	public ManadelModelOld(ModelPart root) {
		this.waist = root.getChild("waist");
		this.head = this.waist.getChild("head");
		this.body = this.waist.getChild("body");
		this.right_arm = this.waist.getChild("right_arm");
		this.left_arm = this.waist.getChild("left_arm");
		this.left_leg = root.getChild("left_leg");
		this.head2 = this.left_leg.getChild("head2");
		this.right_leg = root.getChild("right_leg");

		this.headDefault = this.head.storePose();
		this.leftArmDefault = this.left_arm.storePose();
		this.rightArmDefault = this.right_arm.storePose();
		this.leftLegDefault = this.left_leg.storePose();
		this.rightLegDefault = this.right_leg.storePose();
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition waist = partdefinition.addOrReplaceChild("waist", CubeListBuilder.create(), PartPose.offset(-2.0F, 10.0F, 0.0F));

		PartDefinition head = waist.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -3.9473F, -3.9449F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, -15.3375F, 0.0652F, -0.7854F, 0.0F, 0.0F));

		PartDefinition cube_r1 = head.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(52, 0).addBox(-1.9419F, -2.1187F, -2.5F, 3.0F, 3.0F, 2.0F, new CubeDeformation(-0.25F))
		.texOffs(44, 50).addBox(-1.4116F, -1.5884F, -1.5F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.5F, 1.0166F, -3.6796F, 0.6155F, 0.5236F, -0.6155F));

		PartDefinition cube_r2 = head.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(50, 13).addBox(-3.0F, -11.3478F, 6.2654F, 10.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, 6.9005F, -2.1796F, 0.7854F, 0.0F, 0.0F));

		PartDefinition cube_r3 = head.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(32, 0).addBox(-5.0F, -6.5F, 0.0F, 10.0F, 13.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.103F, -0.1165F, -0.3927F, 0.0F, 0.0F));

		PartDefinition cube_r4 = head.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -1.5F, -1.5F, 1.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.5F, 0.0224F, 0.0854F, -0.7854F, 0.0F, 0.0F));

		PartDefinition body = waist.addOrReplaceChild("body", CubeListBuilder.create().texOffs(26, 16).addBox(-2.0F, -12.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(66, 51).addBox(-2.0F, -12.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.3F))
		.texOffs(0, 16).addBox(-2.0F, -11.5F, 2.0F, 8.0F, 10.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(70, 7).addBox(0.0F, -10.5F, 7.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(70, 30).addBox(-1.5F, -9.5F, 7.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(32, 13).addBox(-2.0F, -13.5F, 5.0F, 8.0F, 2.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(52, 5).addBox(3.5F, -7.0F, 7.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(44, 55).addBox(6.0F, -11.0F, 3.625F, 2.0F, 9.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(54, 50).addBox(-3.0F, -16.5F, 4.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(0, 50).addBox(-2.0F, -1.5F, 2.0F, 8.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition right_arm = waist.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(46, 32).addBox(-3.0F, -2.0F, -2.0F, 3.0F, 14.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, -10.0F, 0.0F));

		PartDefinition left_arm = waist.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 32).addBox(0.0F, -2.0F, -2.0F, 3.0F, 14.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(6.0F, -10.0F, 0.0F));

		PartDefinition cube_r5 = left_arm.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(50, 21).addBox(-3.0F, 0.375F, -2.5F, 3.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.25F, -2.875F, 0.0F, 0.0F, 0.0F, -0.0873F));

		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(25, 50).addBox(2.0F, 2.5F, -1.5F, 1.0F, 4.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(0, 31).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 14.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(34, 50).mirror().addBox(-2.0F, 9.0F, -3.0F, 4.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(2.0F, 10.0F, 0.0F));

		PartDefinition head2 = left_leg.addOrReplaceChild("head2", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.0F, -15.3375F, 0.0652F, -0.7854F, 0.0F, 0.0F));

		PartDefinition cube_r6 = head2.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-0.5F, -1.5F, -1.5F, 1.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(4.5F, 0.0224F, 0.0854F, -0.7854F, 0.0F, 0.0F));

		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(16, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 14.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(34, 50).addBox(-2.0F, 9.0F, -3.0F, 4.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, 10.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		waist.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
		left_leg.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
		right_leg.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}

	@Override
	public ModelPart root() {
		return root();
	}

	@Override
	public void translateToHand(HumanoidArm pSide, PoseStack pPoseStack) {
		if (pSide == HumanoidArm.RIGHT) {
			this.right_arm.translateAndRotate(pPoseStack);

			pPoseStack.translate(-0.05, -0.0, 0.75);
			pPoseStack.scale(1.0F, 1.0F, 1.0F);
		}
	}

	@Override
	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float pAgeInTicks, float netHeadYaw, float headPitch) {
		head.loadPose(headDefault);
		left_arm.loadPose(leftArmDefault);
		right_arm.loadPose(rightArmDefault);
		left_leg.loadPose(leftLegDefault);
		right_leg.loadPose(rightLegDefault);

		float legSwing = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
		float armSwing = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.0F * limbSwingAmount;

		this.right_leg.xRot += legSwing;
		this.left_leg.xRot -= legSwing;

		this.right_arm.xRot += armSwing;
		this.left_arm.xRot -= armSwing;

		float clampedYaw = Mth.clamp(netHeadYaw, -60.0F, 60.0F);
		float clampedPitch = Mth.clamp(headPitch, -25.0F, 25.0F);

		if (entity.isReloading()) {
			this.head.yRot += clampedYaw * ((float) Math.PI / 180F);
			this.head.xRot = 0.610865238f;
		}
		else {
			this.head.yRot += clampedYaw * ((float) Math.PI / 180F);
			this.head.xRot += clampedPitch * ((float) Math.PI / 180F) * 0.5F;
		}

		boolean holdingGun = entity.getMainHandItem().getItem() instanceof GunItem;

		if (holdingGun && entity.isAggressive()) {
			if (entity.isReloading()) {
				this.right_arm.xRot = -1.2708F;
				this.right_arm.yRot = 0.0F;
				this.right_arm.zRot = 0.0F;

				this.left_arm.xRot = -1.1F;
				this.left_arm.yRot = 0.6F;
				this.left_arm.zRot = 0.3F;
			}
			else {
				this.right_arm.xRot = -1.5708F;
				this.right_arm.yRot = 0.0F;
				this.right_arm.zRot = 0.0F;

				this.left_arm.xRot = -1.3F;
				this.left_arm.yRot = 0.6F;
				this.left_arm.zRot = 0.3F;
			}
		}
	}
}