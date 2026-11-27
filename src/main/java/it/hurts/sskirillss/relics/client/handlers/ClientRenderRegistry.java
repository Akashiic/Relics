package it.hurts.sskirillss.relics.client.handlers;

import cpw.mods.fml.client.registry.RenderingRegistry;
import it.hurts.sskirillss.relics.client.compat.entity.EntityRendererProvider;
import it.hurts.sskirillss.relics.client.compat.entity.NullRenderer;
import it.hurts.sskirillss.relics.client.compat.model.ModelLayers;
import it.hurts.sskirillss.relics.client.models.items.ChefHatModel;
import it.hurts.sskirillss.relics.client.models.items.RollerSkateModel;
import it.hurts.sskirillss.relics.client.renderer.items.ChefHatRenderer;
import it.hurts.sskirillss.relics.client.renderer.items.RollerSkateRenderer;
import it.hurts.sskirillss.relics.entities.RollerSparkEntity;
import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.init.RelicsItems;
import it.hurts.sskirillss.relics.init.RelicsRelicRenderers;
import it.hurts.sskirillss.relics.octolib.particle.trail.EntityTrailRegistry;
import net.minecraft.entity.Entity;

/**
 * Model layers, worn-relic renderers, entity renderers and trails; upstream registers them in {@code ClientHandler}
 * through {@code EntityRenderersEvent}.
 */
public final class ClientRenderRegistry {
    private ClientRenderRegistry() {
    }

    public static void registerLayers() {
        ModelLayers.register(ChefHatModel.LAYER, ChefHatModel::constructLayerDefinition);
        ModelLayers.register(RollerSkateModel.LAYER, RollerSkateModel::constructLayerDefinition);
    }

    public static void registerRelicRenderers() {
        RelicsRelicRenderers.register(RelicsItems.CHEF_HAT.get(), ChefHatRenderer::new);
        RelicsRelicRenderers.register(RelicsItems.ROLLER_SKATE.get(), RollerSkateRenderer::new);
    }

    public static void registerEntityRenderers() {
        entity(RelicsEntities.ROLLER_SPARK, NullRenderer::new);
    }

    public static void registerTrails() {
        EntityTrailRegistry.registerProvider(RelicsEntities.ROLLER_SPARK.get(), RollerSparkEntity.TrailProvider::new);
    }

    private static <T extends Entity> void entity(RelicsEntities.EntityHolder<T> holder, EntityRendererProvider<T> provider) {
        RenderingRegistry.registerEntityRenderingHandler(holder.get().getEntityClass(), provider.create(EntityRendererProvider.Context.INSTANCE));
    }
}
