package it.hurts.sskirillss.relics.client.models.items;

import it.hurts.sskirillss.relics.entities.compat.ModernEntity;
import it.hurts.sskirillss.relics.client.compat.PoseStack;
import it.hurts.sskirillss.relics.client.compat.VertexConsumer;
import it.hurts.sskirillss.relics.client.compat.model.EntityModel;
import it.hurts.sskirillss.relics.client.compat.model.ModelPart;
import it.hurts.sskirillss.relics.client.compat.model.PartPose;
import it.hurts.sskirillss.relics.client.compat.model.*;
import net.minecraft.entity.Entity;

public class JellyfishNecklaceArcModel<T extends ModernEntity> extends EntityModel<T> {
    private final ModelPart part;

    public JellyfishNecklaceArcModel() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();

        PartDefinition model = partDefinition.addOrReplaceChild("arc", CubeListBuilder.create().texOffs(0, 3).addBox(-16.0F, -12.0F, 0.0F, 16.0F, 27.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 9.0F, 0.0F));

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