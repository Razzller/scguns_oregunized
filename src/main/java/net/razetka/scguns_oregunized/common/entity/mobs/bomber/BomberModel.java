package net.razetka.scguns_oregunized.common.entity.mobs.bomber;// Made with Blockbench 5.1.6
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports

import net.minecraft.client.model.HierarchicalModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;


public class BomberModel<T extends BomberEntity> extends HierarchicalModel<T> {
	public final ModelPart root;
	private final ModelPart bone;
	private final PartPose headDefault;

	public BomberModel(ModelPart root) {
		this.root = root;
		this.bone = root.getChild("bone");
		this.headDefault = this.root.storePose();
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition bone = partdefinition.addOrReplaceChild("bone", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -10.0F, -6.0F, 12.0F, 12.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(3, 25).addBox(-9.0F, -7.0F, 5.0F, 18.0F, 0.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(26, 35).addBox(6.0F, -8.0F, -4.0F, 4.0F, 8.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(62, 1).addBox(9.0F, -4.0F, -1.0F, 6.0F, 0.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(3, 25).addBox(-9.0F, -1.0F, 5.0F, 18.0F, 0.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(60, 41).addBox(6.5F, -6.5F, 5.0F, 3.0F, 5.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(71, 42).addBox(6.5F, -6.5F, 7.0F, 3.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(60, 41).mirror().addBox(-9.5F, -6.5F, 5.0F, 3.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(71, 42).mirror().addBox(-9.5F, -6.5F, 7.0F, 3.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(26, 35).mirror().addBox(-10.0F, -8.0F, -4.0F, 4.0F, 8.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(62, 1).mirror().addBox(-15.0F, -4.0F, -1.0F, 6.0F, 0.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 22.0F, 0.0F));

		PartDefinition cube_r1 = bone.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 52).mirror().addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(-0.1F)).mirror(false), PartPose.offsetAndRotation(8.0F, -4.5F, -5.0F, 0.0F, 0.0F, 0.7854F));

		PartDefinition cube_r2 = bone.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 52).addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(-8.0F, -4.5F, -5.0F, 0.0F, 0.0F, -0.7854F));

		PartDefinition cube_r3 = bone.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(48, 10).addBox(-2.5F, -2.5F, -1.0F, 5.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -4.0F, -7.0F, 0.0F, 0.0F, -0.7854F));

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
	public void setupAnim(T pEntity, float pLimbSwing, float pLimbSwingAmount, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
		root.loadPose(headDefault);

		float clampedYaw = Mth.clamp(pNetHeadYaw, -60.0F, 60.0F);
		float clampedPitch = Mth.clamp(pHeadPitch, -25.0F, 25.0F);

		if (pEntity.isAggressive()) {
			this.root.yRot += clampedYaw * ((float) Math.PI / 180F);
			this.root.xRot += clampedPitch * ((float) Math.PI / 180F) * 0.5F;
		}
	}
}