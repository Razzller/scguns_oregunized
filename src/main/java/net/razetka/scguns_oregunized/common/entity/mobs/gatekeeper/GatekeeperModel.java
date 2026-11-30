package net.razetka.scguns_oregunized.common.entity.mobs.gatekeeper;// Made with Blockbench 5.2.1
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.razetka.scguns_oregunized.common.entity.mobs.abstractMobs.AbstractOregunizedGunnerEntity;
import top.ribs.scguns.item.AmmoItem;
import top.ribs.scguns.item.GunItem;

public class GatekeeperModel<T extends GatekeeperEntity> extends HierarchicalModel<T> implements ArmedModel {
	public final ModelPart root;
	private final ModelPart body;
	private final ModelPart right_arm;
	private final ModelPart right_item_bone;
	private final ModelPart left_arm;
	private final ModelPart left_item_bone;
	private final ModelPart head;
	private final ModelPart left_leg;
	private final ModelPart right_leg;

	private final PartPose headDefault;
	private final PartPose leftArmDefault;
	private final PartPose rightArmDefault;
	private final PartPose leftLegDefault;
	private final PartPose rightLegDefault;

	public GatekeeperModel(ModelPart root) {
		this.root = root;
        this.body = root.getChild("body");
		this.right_arm = this.body.getChild("right_hand");
		this.right_item_bone = this.right_arm.getChild("right_item_bone");
		this.left_arm = this.body.getChild("left_hand");
		this.left_item_bone = this.left_arm.getChild("left_item_bone");
		this.head = this.body.getChild("head");
		this.left_leg = root.getChild("left_leg");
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

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 21).addBox(-6.0F, -15.0F, -2.0F, 12.0F, 11.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(54, 12).addBox(-4.5F, -4.0F, -1.5F, 9.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 14.0F, -1.0F));

		PartDefinition cube_r1 = body.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 38).mirror().addBox(-2.5F, -3.5F, -3.5F, 5.0F, 7.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(6.0F, -15.5F, 1.0F, 0.0F, 0.0F, 0.7854F));

		PartDefinition cube_r2 = body.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 38).addBox(-2.5F, -3.5F, -3.5F, 5.0F, 7.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.0F, -15.5F, 1.0F, 0.0F, 0.0F, -0.7854F));

		PartDefinition cube_r3 = body.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(54, 46).addBox(-3.0F, 0.25F, 0.0F, 6.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -4.25F, -1.75F, -0.1745F, 0.0F, 0.0F));

		PartDefinition right_hand = body.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(36, 12).addBox(-4.0F, -2.0F, -2.5F, 4.0F, 16.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(54, 37).addBox(-5.0F, 5.0F, -2.5F, 1.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.5F, -14.0F, 1.0F));

		PartDefinition right_item_bone = right_hand.addOrReplaceChild("right_item_bone", CubeListBuilder.create(), PartPose.offset(7.5F, 12.0F, 0.0F));

		PartDefinition left_hand = body.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(54, 37).mirror().addBox(4.0F, 5.0F, -2.5F, 1.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(36, 12).mirror().addBox(0.0F, -2.0F, -2.5F, 4.0F, 16.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(5.5F, -14.0F, 1.0F));

		PartDefinition left_item_bone = left_hand.addOrReplaceChild("left_item_bone", CubeListBuilder.create(), PartPose.offset(-7.5F, 12.0F, 0.0F));

		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(81, 0).addBox(-6.5F, -8.625F, 0.0F, 2.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(77, 0).addBox(4.5F, -8.625F, 0.0F, 2.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -15.0F, 1.0F));

		PartDefinition cube_r4 = head.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(32, 0).addBox(-5.25F, -8.0F, -4.5F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).addBox(-4.25F, -6.0F, -3.5F, 8.0F, 12.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.125F, -6.0F, -0.5F, 0.0F, 0.7854F, 0.0F));

		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(24, 51).mirror().addBox(-2.5F, 8.0F, -3.5F, 5.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(54, 21).mirror().addBox(-2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(3.0F, 14.0F, 0.0F));

		PartDefinition cube_r5 = left_leg.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(44, 54).mirror().addBox(1.5F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-9.5F, 1.0F, -2.5F, -0.7854F, 0.0F, 0.0F));

		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(54, 21).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(24, 51).addBox(-2.5F, 8.0F, -3.5F, 5.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.0F, 14.0F, 0.0F));

		PartDefinition cube_r6 = right_leg.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(44, 54).addBox(-5.5F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(9.5F, 1.0F, -2.5F, -0.7854F, 0.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}

	@Override
	public ModelPart root() {
		return root;
	}


	@Override
	public void translateToHand(HumanoidArm pSide, PoseStack pPoseStack) {
		if (pSide == HumanoidArm.RIGHT) {
			this.body.translateAndRotate(pPoseStack);
			this.right_arm.translateAndRotate(pPoseStack);

			pPoseStack.translate(-0.05, 0.1, -0.0);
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

		this.setupAttackAnimation(entity, pAgeInTicks);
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

		this.head.yRot += clampedYaw * ((float)Math.PI / 180F);
		this.head.xRot += clampedPitch * ((float)Math.PI / 180F) * 0.5F;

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

	protected ModelPart getArm(HumanoidArm pSide) {
		return pSide == HumanoidArm.LEFT ? this.left_item_bone : this.right_item_bone;
	}

	private HumanoidArm getAttackArm(T pEntity) {
		HumanoidArm humanoidarm = pEntity.getMainArm();
		return pEntity.swingingArm == InteractionHand.MAIN_HAND ? humanoidarm : humanoidarm.getOpposite();
	}

	protected void setupAttackAnimation(T pLivingEntity, float pAgeInTicks) {
		if (!(this.attackTime <= 0.0F)) {
			HumanoidArm humanoidarm = this.getAttackArm(pLivingEntity);
			ModelPart modelpart = this.getArm(humanoidarm);
			float f = this.attackTime;
			this.body.yRot = Mth.sin(Mth.sqrt(f) * ((float)Math.PI * 2F)) * 0.2F;
			if (humanoidarm == HumanoidArm.LEFT) {
				this.body.yRot *= -1.0F;
			}

			this.right_arm.z = Mth.sin(this.body.yRot) * 5.0F;
			this.right_arm.x = -Mth.cos(this.body.yRot) * 5.0F;
			this.left_arm.z = -Mth.sin(this.body.yRot) * 5.0F;
			this.left_arm.x = Mth.cos(this.body.yRot) * 5.0F;
			this.right_arm.yRot += this.body.yRot;
			this.left_arm.yRot += this.body.yRot;
			this.left_arm.xRot += this.body.yRot;
			f = 1.0F - this.attackTime;
			f *= f;
			f *= f;
			f = 1.0F - f;
			float f1 = Mth.sin(f * (float)Math.PI);
			float f2 = Mth.sin(this.attackTime * (float)Math.PI) * -(this.head.xRot - 0.7F) * 0.75F;
			modelpart.xRot -= f1 * 1.2F + f2;
			modelpart.yRot += this.body.yRot * 2.0F;
			modelpart.zRot += Mth.sin(this.attackTime * (float)Math.PI) * -0.4F;
		}
	}

}