package net.razetka.scguns_oregunized.common.entity.mobs.incinerator;// Made with Blockbench 5.1.4
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports

import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HierarchicalModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class IncineratorModel<T extends IncineratorEntity> extends HierarchicalModel<T> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("modid", "incinerator"), "main");

	public final ModelPart root;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart r_hand;
	private final ModelPart l_hand;
	private final ModelPart l_leg;
	private final ModelPart r_leg;
	private final ModelPart skirt;
	private final ModelPart flamethrower;

	private final PartPose headDefault;
	private final PartPose leftArmDefault;
	private final PartPose rightArmDefault;
	private final PartPose leftLegDefault;
	private final PartPose rightLegDefault;

	public IncineratorModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
        this.skirt = root.getChild("skirt");
        this.flamethrower = root.getChild("flamethrower");
        this.head = body.getChild("head");
		this.r_hand = body.getChild("r_hand");
		this.l_hand = body.getChild("l_hand");
		this.r_leg = root.getChild("r_leg");
		this.l_leg = root.getChild("l_leg");

		this.headDefault = this.head.storePose();
		this.leftArmDefault = this.l_hand.storePose();
		this.rightArmDefault = this.r_hand.storePose();
		this.leftLegDefault = this.l_leg.storePose();
		this.rightLegDefault = this.r_leg.storePose();

	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(20, 48).addBox(-6.0F, -12.0F, -2.0F, 8.0F, 9.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, 12.0F, 0.0F));

		PartDefinition cube_r1 = body.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 48).addBox(-2.5F, -7.0F, -2.5F, 5.0F, 14.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, -6.0F, 3.5F, 0.0F, 0.7854F, 0.0F));

		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5F, -7.0F, -4.5F, 9.0F, 7.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(36, 31).addBox(-4.0F, -9.0F, -5.5F, 0.0F, 6.0F, 11.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).addBox(-5.625F, -5.5F, -5.5F, 11.0F, 1.0F, 11.0F, new CubeDeformation(0.0F))
		.texOffs(60, 50).addBox(-1.0F, -8.0F, -4.5F, 2.0F, 1.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(36, 31).addBox(4.0F, -9.0F, -5.5F, 0.0F, 6.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, -12.0F, 0.0F));

		PartDefinition cube_r2 = head.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(74, 68).addBox(-4.25F, -2.0F, -3.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(0, 67).addBox(-3.75F, -1.5F, -1.0F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.25F, 0.5F, -4.5F, 1.1781F, 0.0F, 0.0F));

		PartDefinition r_hand = body.addOrReplaceChild("r_hand", CubeListBuilder.create().texOffs(62, 20).addBox(-4.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(20, 61).addBox(-4.5F, 9.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(62, 68).addBox(-3.5F, 2.0F, -1.5F, 3.0F, 7.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.0F, -10.0F, 0.0F, 0.4322F, 0.1037F, -0.08F));

		PartDefinition l_hand = body.addOrReplaceChild("l_hand", CubeListBuilder.create().texOffs(66, 0).addBox(0.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(62, 11).addBox(0.5F, 9.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(16, 70).addBox(0.5F, 2.0F, -1.5F, 3.0F, 7.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, -10.0F, 0.0F, -1.0591F, 1.1209F, -0.4784F));

		PartDefinition l_leg = partdefinition.addOrReplaceChild("l_leg", CubeListBuilder.create().texOffs(60, 31).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 15.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, 9.0F, 0.0F));

		PartDefinition r_leg = partdefinition.addOrReplaceChild("r_leg", CubeListBuilder.create().texOffs(44, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 15.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, 9.0F, 0.0F));

		PartDefinition skirt = partdefinition.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(34, 12).addBox(-6.5F, -17.0F, -2.0F, 9.0F, 14.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, 25.0F, -0.5F));

		PartDefinition flamethrower = partdefinition.addOrReplaceChild("flamethrower", CubeListBuilder.create().texOffs(0, 12).addBox(1.0F, -6.0F, -15.5F, 2.0F, 5.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(36, 67).addBox(0.5F, -6.5F, -19.5F, 3.0F, 6.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(44, 0).addBox(0.5F, -6.5F, -15.5F, 3.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(60, 60).addBox(0.5F, -2.5F, -11.5F, 3.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(-6.5F, 13.5F, 1.5F));

		PartDefinition cube_r3 = flamethrower.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(36, 61).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, -3.5F, 0.0F, 0.0F, 0.0F, -0.7854F));

		PartDefinition cube_r4 = flamethrower.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(50, 68).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, 0.0F, 2.0F, 1.1781F, 0.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	@Override
	public void setupAnim(IncineratorEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		head.loadPose(headDefault);
		r_hand.loadPose(leftArmDefault);
		r_hand.loadPose(rightArmDefault);
		l_leg.loadPose(leftLegDefault);
		r_leg.loadPose(rightLegDefault);

		float legSwing = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;

		this.r_leg.xRot += legSwing;
		this.l_leg.xRot -= legSwing;

		float clampedYaw = Mth.clamp(netHeadYaw, -60.0F, 60.0F);
		float clampedPitch = Mth.clamp(headPitch, -25.0F, 25.0F);
		this.head.yRot += clampedYaw * ((float)Math.PI / 180F);
		this.head.xRot += clampedPitch * ((float)Math.PI / 180F) * 0.5F;

	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		root().render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}

	@Override
	public ModelPart root() {
		return root;
	}
}