package net.razetka.scguns_oregunized.common.entity.mobs.abstractMobs;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import top.ribs.scguns.item.AmmoItem;
import top.ribs.scguns.item.GunItem;

public abstract class AbstractGunnerModel<T extends AbstractOregunizedGunnerEntity> extends HierarchicalModel<T> implements ArmedModel {

    public final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart right_arm;
    private final ModelPart left_arm;
    private final ModelPart right_leg;
    private final ModelPart left_leg;

    private final PartPose headDefault;
    private final PartPose leftArmDefault;
    private final PartPose rightArmDefault;
    private final PartPose leftLegDefault;
    private final PartPose rightLegDefault;

    public AbstractGunnerModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.right_arm = root.getChild("right_arm");
        this.left_arm = root.getChild("left_arm");
        this.right_leg = root.getChild("right_leg");
        this.left_leg = root.getChild("left_leg");

        this.headDefault = this.head.storePose();
        this.leftArmDefault = this.left_arm.storePose();
        this.rightArmDefault = this.right_arm.storePose();
        this.leftLegDefault = this.left_leg.storePose();
        this.rightLegDefault = this.right_leg.storePose();
    }




    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        right_leg.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        left_leg.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        body.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        head.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        left_arm.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        right_arm.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }


    @Override
    public void translateToHand(HumanoidArm pSide, PoseStack pPoseStack) {

    }

    protected ModelPart getArm(HumanoidArm pSide) {
        return pSide == HumanoidArm.LEFT ? this.left_arm : this.right_arm;
    }


    private HumanoidArm getAttackArm(AbstractOregunizedGunnerEntity pEntity) {
        HumanoidArm humanoidarm = pEntity.getMainArm();
        return pEntity.swingingArm == InteractionHand.MAIN_HAND ? humanoidarm : humanoidarm.getOpposite();
    }

    protected void setupAttackAnimation(AbstractOregunizedGunnerEntity pLivingEntity, float pAgeInTicks) {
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

    @Override
    public ModelPart root() {
        return root;
    }


    public void animSetup(Entity pEntity, float limbSwing, float limbSwingAmount, float pAgeInTicks, float netHeadYaw, float headPitch) {
        AbstractOregunizedGunnerEntity entity = (AbstractOregunizedGunnerEntity) pEntity;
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
        } else if (entity.getMainHandItem().getItem() instanceof AmmoItem) { //Grenade
            this.right_arm.xRot = 2.7925268F;
            this.right_arm.yRot = -0.785398163F;
            this.right_arm.zRot = -0.130899694F;
        }

    }
}
