package it.hurts.sskirillss.relics.init;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relic_containers.RelicContainer;
import it.hurts.sskirillss.relics.api.scaling_models.ScalingModel;
import it.hurts.sskirillss.relics.utils.registry.SimpleRegistry;
import net.minecraft.util.ResourceLocation;

public class RelicsRegistries {
    public static final SimpleRegistry<RelicContainer> RELIC_CONTAINER_REGISTRY = new SimpleRegistry<>(new ResourceLocation(Relics.MODID, "relic_containers"));
    public static final SimpleRegistry<ScalingModel> SCALING_MODEL_REGISTRY = new SimpleRegistry<>(new ResourceLocation(Relics.MODID, "scaling_models"));
}
