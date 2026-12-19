package it.hurts.sskirillss.relics.client.compat.model;

import com.google.common.collect.ImmutableList;
import it.hurts.sskirillss.relics.client.compat.PoseStack;
import it.hurts.sskirillss.relics.client.compat.VertexConsumer;
import it.hurts.sskirillss.relics.client.compat.futura.FuturaBones;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;

/**
 * Modern {@code HumanoidModel}: the biped parts (head, hat, body, arms, legs) built from a layer. Worn models follow
 * the wearer through {@link #copyFrom(ModelBiped)} instead of animating themselves.
 */
public class HumanoidModel<T extends EntityLivingBase> extends EntityModel<T> {
    public final ModelPart head;
    public final ModelPart hat;
    public final ModelPart body;
    public final ModelPart rightArm;
    public final ModelPart leftArm;
    public final ModelPart rightLeg;
    public final ModelPart leftLeg;

    public ArmPose leftArmPose = ArmPose.EMPTY;
    public ArmPose rightArmPose = ArmPose.EMPTY;
    public boolean crouching;
    public float swimAmount;

    public HumanoidModel(ModelPart root) {
        this.head = root.getChild("head");
        this.hat = root.getChild("hat");
        this.body = root.getChild("body");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static MeshDefinition createMesh(CubeDeformation deformation, float yOffset) {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();

        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -8F, -4F, 8F, 8F, 8F, deformation), PartPose.offset(0F, yOffset, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4F, -8F, -4F, 8F, 8F, 8F, deformation.extend(0.5F)), PartPose.offset(0F, yOffset, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4F, 0F, -2F, 8F, 12F, 4F, deformation), PartPose.offset(0F, yOffset, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3F, -2F, -2F, 4F, 12F, 4F, deformation), PartPose.offset(-5F, 2F + yOffset, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1F, -2F, -2F, 4F, 12F, 4F, deformation), PartPose.offset(5F, 2F + yOffset, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2F, 0F, -2F, 4F, 12F, 4F, deformation), PartPose.offset(-1.9F, 12F + yOffset, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2F, 0F, -2F, 4F, 12F, 4F, deformation), PartPose.offset(1.9F, 12F + yOffset, 0F));

        return mesh;
    }

    protected Iterable<ModelPart> headParts() {
        return ImmutableList.of(head);
    }

    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of(body, rightArm, leftArm, rightLeg, leftLeg, hat);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color) {
        for (var part : headParts())
            part.render(poseStack, consumer, light, overlay, color);

        for (var part : bodyParts())
            part.render(poseStack, consumer, light, overlay, color);
    }

    /**
     * Takes the pose of the wearer's 1.7.10 biped model (rotations, pivots, sneaking).
     */
    public void copyFrom(ModelBiped biped) {
        head.copyFrom(biped.bipedHead);
        hat.copyFrom(biped.bipedHeadwear);
        body.copyFrom(biped.bipedBody);
        rightArm.copyFrom(biped.bipedRightArm);
        leftArm.copyFrom(biped.bipedLeftArm);
        rightLeg.copyFrom(biped.bipedRightLeg);
        leftLeg.copyFrom(biped.bipedLeftLeg);

        crouching = biped.isSneak;
        riding = biped.isRiding;
        young = biped.isChild;
    }

    /**
     * Places the parts at the bones of the player's 3D Futura Engine model, as drawn just now. The body keeps the
     * vanilla pivot (the neck): the body bone's rotation, moved to the head bone's origin.
     *
     * @return false if the model has no head bone (nothing is placed then)
     */
    public boolean anchorToFutura(net.minecraft.entity.player.EntityPlayer player) {
        var headFrame = FuturaBones.bone(player, "Head");

        if (headFrame == null) {
            for (var part : new ModelPart[]{head, hat, body, rightArm, leftArm, rightLeg, leftLeg})
                part.setAnchor(null);

            return false;
        }

        var bodyFrame = FuturaBones.bone(player, "UpperBody", "UpBody", "Body", "BackpackLocator");

        if (bodyFrame != null)
            bodyFrame.setTranslation(headFrame.getTranslation(new org.joml.Vector3f()));

        head.setAnchor(headFrame);
        hat.setAnchor(new org.joml.Matrix4f(headFrame));
        body.setAnchor(bodyFrame);
        rightArm.setAnchor(FuturaBones.bone(player, "RightArm"));
        leftArm.setAnchor(FuturaBones.bone(player, "LeftArm"));
        rightLeg.setAnchor(legFrame(player, "RightFoot", "RightLeg"));
        leftLeg.setAnchor(legFrame(player, "LeftFoot", "LeftLeg"));

        crouching = player.isSneaking();

        return true;
    }

    /**
     * Custom models bend the knee, so worn feet follow the foot bone: the vanilla leg is placed so that its ankle (about
     * 9.5 pixels below the hip, 2.5 above the ground) sits on the foot's pivot. Without a foot bone, the leg bone.
     */
    private static org.joml.Matrix4f legFrame(net.minecraft.entity.player.EntityPlayer player, String foot, String leg) {
        var footFrame = FuturaBones.bone(player, foot);

        if (footFrame != null)
            return footFrame.translate(0F, 9.5F / 16F, 0F);

        return FuturaBones.bone(player, leg);
    }

    public void copyPropertiesTo(HumanoidModel<T> other) {
        super.copyPropertiesTo(other);

        other.leftArmPose = leftArmPose;
        other.rightArmPose = rightArmPose;
        other.crouching = crouching;
        other.head.copyFrom(head);
        other.hat.copyFrom(hat);
        other.body.copyFrom(body);
        other.rightArm.copyFrom(rightArm);
        other.leftArm.copyFrom(leftArm);
        other.rightLeg.copyFrom(rightLeg);
        other.leftLeg.copyFrom(leftLeg);
    }

    public void setAllVisible(boolean visible) {
        head.visible = visible;
        hat.visible = visible;
        body.visible = visible;
        rightArm.visible = visible;
        leftArm.visible = visible;
        rightLeg.visible = visible;
        leftLeg.visible = visible;
    }

    public enum ArmPose {
        EMPTY,
        ITEM,
        BLOCK,
        BOW_AND_ARROW,
        THROW_SPEAR,
        CROSSBOW_CHARGE,
        CROSSBOW_HOLD,
        SPYGLASS,
        TOOT_HORN,
        BRUSH
    }
}
