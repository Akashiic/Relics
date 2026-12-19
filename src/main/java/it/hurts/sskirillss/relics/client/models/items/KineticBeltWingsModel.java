package it.hurts.sskirillss.relics.client.models.items;

import it.hurts.sskirillss.relics.entities.compat.ModernEntity;
import it.hurts.sskirillss.relics.client.compat.PoseStack;
import it.hurts.sskirillss.relics.client.compat.VertexConsumer;
import it.hurts.sskirillss.relics.client.compat.model.EntityModel;
import it.hurts.sskirillss.relics.client.compat.model.ModelPart;
import it.hurts.sskirillss.relics.client.compat.model.PartPose;
import it.hurts.sskirillss.relics.client.compat.model.*;
import net.minecraft.entity.Entity;

public class KineticBeltWingsModel<T extends ModernEntity> extends EntityModel<T> {
    public ModelPart part;

    public KineticBeltWingsModel() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();

        PartDefinition body = partDefinition.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(2.5F, 9.5F, -3.875F));

        PartDefinition cube_r1 = body.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 10).mirror().addBox(5.0F, -4.5F, 0.875F, 7.0F, 10.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

        PartDefinition cube_r2 = body.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 10).addBox(-12.0F, -4.5F, 0.875F, 7.0F, 10.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));

        this.part = LayerDefinition.create(meshDefinition, 32, 32).bakeRoot();
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {

    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        part.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}