package net.razetka.scguns_oregunized.common.entity.mobs.shredder;// Made with Blockbench 5.1.6
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports

import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HierarchicalModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.world.entity.Mob;

public class ShredderModel<T extends Mob> extends HierarchicalModel<T> {
	private final ModelPart root;
	private final ModelPart shredder;
	private final ModelPart blade;
	private final ModelPart body;
	private final float bladeRotSpeed = 3.0f;

	public ShredderModel(ModelPart root) {
		this.root = root;
		this.shredder = root.getChild("shredder");
		this.blade = this.shredder.getChild("blade");
		this.body = this.shredder.getChild("body");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition shredder = partdefinition.addOrReplaceChild("shredder", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition blade = shredder.addOrReplaceChild("blade", CubeListBuilder.create().texOffs(-10, 0).addBox(-5.5F, -2.0F, -5.0F, 11.0F, 0.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -3.5F, -0.5F));

		PartDefinition body = shredder.addOrReplaceChild("body", CubeListBuilder.create().texOffs(18, 9).addBox(-1.0F, -9.0F, -3.0F, 2.0F, 7.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(0, 9).addBox(0.0F, -8.0F, -5.0F, 0.0F, 8.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition cube_r1 = body.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(44, 22).addBox(-0.5F, -1.375F, -0.5F, 2.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -3.5F, -3.0F, 0.0F, 0.0F, -0.7854F));

		PartDefinition cube_r2 = body.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(1, 37).addBox(-2.0F, -2.0F, 0.0F, 2.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -8.0F, -3.0F, 0.0F, -0.3927F, 0.0F));

		PartDefinition cube_r3 = body.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(28, 36).addBox(0.0F, -2.0F, 0.0F, 2.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -8.0F, -3.0F, 0.0F, 0.3927F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void setupAnim(Mob entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		blade.yRot = (ageInTicks * bladeRotSpeed) % ((float) Math.PI * 2);
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		shredder.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}

	@Override
	public ModelPart root() {
		return root;
	}
}