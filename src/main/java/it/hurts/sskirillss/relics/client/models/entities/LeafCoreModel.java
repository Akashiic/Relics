package it.hurts.sskirillss.relics.client.models.entities;

import it.hurts.sskirillss.relics.entities.compat.ModernEntity;
import it.hurts.sskirillss.relics.client.compat.PoseStack;
import it.hurts.sskirillss.relics.client.compat.VertexConsumer;
import it.hurts.sskirillss.relics.client.compat.model.EntityModel;
import it.hurts.sskirillss.relics.client.compat.model.ModelPart;
import it.hurts.sskirillss.relics.client.compat.model.PartPose;
import it.hurts.sskirillss.relics.client.compat.model.*;
import net.minecraft.entity.Entity;

public class LeafCoreModel<T extends net.minecraft.entity.Entity> extends EntityModel<T> {
    private final ModelPart part;

    public LeafCoreModel() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("bone", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(1.5F, 23.0F, 1.5F));

        this.part = LayerDefinition.create(meshdefinition, 32, 32).bakeRoot();
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {

    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int seed) {
        part.render(poseStack, buffer, packedLight, packedOverlay, seed);
    }
}