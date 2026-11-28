package it.hurts.sskirillss.relics.client.renderer.items;

import it.hurts.sskirillss.relics.client.compat.model.ModelLayers;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.client.models.items.ReflectiveNecklaceModel;
import it.hurts.sskirillss.relics.client.renderer.items.base.AbstractNecklaceRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.EntityLivingBase;

public class ReflectiveNecklaceRenderer extends AbstractNecklaceRenderer<EntityLivingBase, ReflectiveNecklaceModel> {
    public ReflectiveNecklaceRenderer() {
        super(() -> new ReflectiveNecklaceModel(ModelLayers.bake(ReflectiveNecklaceModel.LAYER)), new ResourceLocation(Relics.MODID, "textures/items/model/reflective_necklace.png"));
    }
}