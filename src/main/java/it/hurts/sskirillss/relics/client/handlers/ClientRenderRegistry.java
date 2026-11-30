package it.hurts.sskirillss.relics.client.handlers;

import cpw.mods.fml.client.registry.RenderingRegistry;
import it.hurts.sskirillss.relics.client.compat.entity.EntityRendererProvider;
import it.hurts.sskirillss.relics.client.compat.entity.NullRenderer;
import it.hurts.sskirillss.relics.client.compat.model.ModelLayers;
import it.hurts.sskirillss.relics.client.models.items.ChefHatModel;
import it.hurts.sskirillss.relics.client.models.items.RollerSkateModel;
import it.hurts.sskirillss.relics.client.models.items.SpringyBootModel;
import it.hurts.sskirillss.relics.client.models.items.CutGlassBootModel;
import it.hurts.sskirillss.relics.client.models.items.ReflectiveNecklaceModel;
import it.hurts.sskirillss.relics.client.renderer.items.ReflectiveNecklaceRenderer;
import it.hurts.sskirillss.relics.client.renderer.entities.ReflectiveOrbRenderer;
import it.hurts.sskirillss.relics.entities.ReflectiveOrbEntity;
import it.hurts.sskirillss.relics.entities.GoldenToothEntity;
import it.hurts.sskirillss.relics.entities.SelfSacrificeProjectileEntity;
import it.hurts.sskirillss.relics.entities.LeavesBlockEntity;
import it.hurts.sskirillss.relics.client.renderer.entities.LeavesBlockRenderer;
import it.hurts.sskirillss.relics.client.renderer.items.LeafyMantleRenderer;
import it.hurts.sskirillss.relics.client.models.items.LeafyMantleModel;
import it.hurts.sskirillss.relics.client.models.items.GhostlyMantleModel;
import it.hurts.sskirillss.relics.client.renderer.items.GhostlyMantleRenderer;
import it.hurts.sskirillss.relics.client.renderer.items.MidnightMantleRenderer;
import it.hurts.sskirillss.relics.client.models.items.MidnightMantleModel;
import it.hurts.sskirillss.relics.client.models.items.GlitchyMantleModel;
import it.hurts.sskirillss.relics.client.renderer.items.GlitchyMantleRenderer;
import it.hurts.sskirillss.relics.client.renderer.entities.GlitchyIllusionRenderer;
import it.hurts.sskirillss.relics.client.renderer.entities.FallingStarRenderer;
import it.hurts.sskirillss.relics.client.renderer.entities.ConstellationStarRenderer;
import it.hurts.sskirillss.relics.entities.FallingStarShockwaveBlockEntity;
import it.hurts.sskirillss.relics.entities.relic.midnight_mantle.FallingStarEntity;
import it.hurts.sskirillss.relics.client.renderer.entities.GoldenToothRenderer;
import it.hurts.sskirillss.relics.client.renderer.items.PiglinMaskRenderer;
import it.hurts.sskirillss.relics.client.models.items.PiglinMaskModel;
import it.hurts.sskirillss.relics.client.renderer.items.JellyfishNecklaceRenderer;
import it.hurts.sskirillss.relics.client.renderer.items.KineticBeltRenderer;
import it.hurts.sskirillss.relics.client.models.items.JellyfishNecklaceModel;
import it.hurts.sskirillss.relics.client.models.items.KineticBeltModel;
import it.hurts.sskirillss.relics.client.renderer.items.CutGlassBootRenderer;
import it.hurts.sskirillss.relics.client.renderer.entities.ShockwaveBlockRenderer;
import it.hurts.sskirillss.relics.client.renderer.items.SpringyBootRenderer;
import it.hurts.sskirillss.relics.client.renderer.items.ChefHatRenderer;
import it.hurts.sskirillss.relics.client.renderer.items.RollerSkateRenderer;
import it.hurts.sskirillss.relics.entities.RollerSparkEntity;
import it.hurts.sskirillss.relics.entities.SpringyBootShockwaveBlockEntity;
import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.init.RelicsItems;
import it.hurts.sskirillss.relics.init.RelicsRelicRenderers;
import it.hurts.sskirillss.relics.octolib.particle.trail.EntityTrailRegistry;
import net.minecraft.entity.Entity;
import it.hurts.sskirillss.relics.api.relics.description.DescriptionCategories;
import it.hurts.sskirillss.relics.api.relics.description.DescriptionSubcategories;
import it.hurts.sskirillss.relics.description_categories.AbilityDescriptionCategory;
import it.hurts.sskirillss.relics.description_categories.RelicDescriptionCategory;
import it.hurts.sskirillss.relics.description_categories.SynergyDescriptionCategory;
import it.hurts.sskirillss.relics.description_subcategories.*;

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
        ModelLayers.register(SpringyBootModel.LAYER, SpringyBootModel::constructLayerDefinition);
        ModelLayers.register(CutGlassBootModel.LAYER, CutGlassBootModel::constructLayerDefinition);
        ModelLayers.register(ReflectiveNecklaceModel.LAYER, ReflectiveNecklaceModel::constructLayerDefinition);
        ModelLayers.register(PiglinMaskModel.LAYER, PiglinMaskModel::constructLayerDefinition);
        ModelLayers.register(JellyfishNecklaceModel.LAYER, JellyfishNecklaceModel::constructLayerDefinition);
        ModelLayers.register(KineticBeltModel.LAYER, KineticBeltModel::constructLayerDefinition);
        ModelLayers.register(LeafyMantleModel.LAYER, LeafyMantleModel::constructLayerDefinition);
        ModelLayers.register(GhostlyMantleModel.LAYER, GhostlyMantleModel::constructLayerDefinition);
        ModelLayers.register(MidnightMantleModel.LAYER, MidnightMantleModel::constructLayerDefinition);
        ModelLayers.register(GlitchyMantleModel.LAYER, GlitchyMantleModel::constructLayerDefinition);
    }

    public static void registerRelicRenderers() {
        RelicsRelicRenderers.register(RelicsItems.CHEF_HAT.get(), ChefHatRenderer::new);
        RelicsRelicRenderers.register(RelicsItems.ROLLER_SKATE.get(), RollerSkateRenderer::new);
        RelicsRelicRenderers.register(RelicsItems.SPRINGY_BOOT.get(), SpringyBootRenderer::new);
        RelicsRelicRenderers.register(RelicsItems.CUT_GLASS_BOOT.get(), CutGlassBootRenderer::new);
        RelicsRelicRenderers.register(RelicsItems.REFLECTIVE_NECKLACE.get(), ReflectiveNecklaceRenderer::new);
        RelicsRelicRenderers.register(RelicsItems.PIGLIN_MASK.get(), PiglinMaskRenderer::new);
        RelicsRelicRenderers.register(RelicsItems.JELLYFISH_NECKLACE.get(), JellyfishNecklaceRenderer::new);
        RelicsRelicRenderers.register(RelicsItems.KINETIC_BELT.get(), KineticBeltRenderer::new);
        RelicsRelicRenderers.register(RelicsItems.LEAFY_MANTLE.get(), LeafyMantleRenderer::new);
        RelicsRelicRenderers.register(RelicsItems.GHOSTLY_MANTLE.get(), GhostlyMantleRenderer::new);
        RelicsRelicRenderers.register(RelicsItems.MIDNIGHT_MANTLE.get(), MidnightMantleRenderer::new);
        RelicsRelicRenderers.register(RelicsItems.GLITCHY_MANTLE.get(), GlitchyMantleRenderer::new);
    }

    public static void registerEntityRenderers() {
        entity(RelicsEntities.ROLLER_SPARK, NullRenderer::new);
        entity(RelicsEntities.SHOCKWAVE_BLOCK, ShockwaveBlockRenderer::new);
        entity(RelicsEntities.REFLECTIVE_ORB, ReflectiveOrbRenderer::new);
        entity(RelicsEntities.GOLDEN_TOOTH, GoldenToothRenderer::new);
        entity(RelicsEntities.ELECTRIC_SPARK, NullRenderer::new);
        entity(RelicsEntities.KINETIC_ELECTRICITY, NullRenderer::new);
        entity(RelicsEntities.SELF_SACRIFICE_PROJECTILE, NullRenderer::new);
        entity(RelicsEntities.LEAVES_BLOCK, LeavesBlockRenderer::new);
        entity(RelicsEntities.GHOSTLY_FOG, NullRenderer::new);
        entity(RelicsEntities.GLITCHY_ILLUSION, GlitchyIllusionRenderer::new);
        entity(RelicsEntities.FALLING_STAR, FallingStarRenderer::new);
        entity(RelicsEntities.CONSTELLATION_STAR, ConstellationStarRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(it.hurts.sskirillss.relics.entities.RelicExperienceOrbEntity.class, new it.hurts.sskirillss.relics.client.renderer.entities.RelicExperienceOrbRenderer());
        RenderingRegistry.registerEntityRenderingHandler(it.hurts.sskirillss.relics.entities.ThrownRelicExperienceBottle.class, new net.minecraft.client.renderer.entity.RenderSnowball(RelicsItems.RELIC_EXPERIENCE_BOTTLE.get()));
        RenderingRegistry.registerEntityRenderingHandler(FallingStarShockwaveBlockEntity.class, new ShockwaveBlockRenderer(EntityRendererProvider.Context.INSTANCE));
        // Same renderer as its upstream entity type (a subclass of ShockwaveBlockEntity).
        RenderingRegistry.registerEntityRenderingHandler(SpringyBootShockwaveBlockEntity.class, new ShockwaveBlockRenderer(EntityRendererProvider.Context.INSTANCE));
    }

    public static void registerTrails() {
        EntityTrailRegistry.registerProvider(RelicsEntities.ROLLER_SPARK.get(), RollerSparkEntity.TrailProvider::new);
        EntityTrailRegistry.registerProvider(RelicsEntities.REFLECTIVE_ORB.get(), ReflectiveOrbEntity.TrailProvider::new);
        EntityTrailRegistry.registerProvider(RelicsEntities.GOLDEN_TOOTH.get(), GoldenToothEntity.TrailProvider::new);
        EntityTrailRegistry.registerProvider(RelicsEntities.SELF_SACRIFICE_PROJECTILE.get(), SelfSacrificeProjectileEntity.TrailProvider::new);
        EntityTrailRegistry.registerProvider(RelicsEntities.LEAVES_BLOCK.get(), LeavesBlockEntity.TrailProvider::new);
        EntityTrailRegistry.registerProvider(RelicsEntities.FALLING_STAR.get(), FallingStarEntity.TrailProvider::new);
    }

    /** Upstream: {@code RelicsRelicStyles.register} in {@code ClientHandler#setupClient}. */
    public static void registerStyles() {
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.RING_OF_THE_SEVEN_DEADLY_SINS.get(), it.hurts.sskirillss.relics.client.style.RingOfTheSevenDeadlySinsStyle::new);
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.SPHERE_OF_SELF_SACRIFICE.get(), it.hurts.sskirillss.relics.client.style.SphereOfSelfSacrificeStyle::new);
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.SHIELD_OF_RETALIATION.get(), it.hurts.sskirillss.relics.client.style.ShieldOfRetaliationStyle::new);
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.EXPERIENCE_DISPERSER.get(), it.hurts.sskirillss.relics.client.style.ExperienceDisperserStyle::new);
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.REFLECTIVE_NECKLACE.get(), it.hurts.sskirillss.relics.client.style.ReflectiveNecklaceStyle::new);
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.JELLYFISH_NECKLACE.get(), it.hurts.sskirillss.relics.client.style.JellyfishNecklaceStyle::new);
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.MIDNIGHT_MANTLE.get(), it.hurts.sskirillss.relics.client.style.MidnightMantleStyle::new);
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.GHOSTLY_MANTLE.get(), it.hurts.sskirillss.relics.client.style.GhostlyMantleStyle::new);
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.GLITCHY_MANTLE.get(), it.hurts.sskirillss.relics.client.style.GlitchyMantleStyle::new);
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.CUT_GLASS_BOOT.get(), it.hurts.sskirillss.relics.client.style.CutGlassBootStyle::new);
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.HUNTING_BELT.get(), it.hurts.sskirillss.relics.client.style.HuntingBeltStyle::new);
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.CHORUS_STAFF.get(), it.hurts.sskirillss.relics.client.style.ChorusStaffStyle::new);
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.LEAFY_MANTLE.get(), it.hurts.sskirillss.relics.client.style.LeafyMantleStyle::new);
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.SPRINGY_BOOT.get(), it.hurts.sskirillss.relics.client.style.SpringyBootStyle::new);
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.KINETIC_BELT.get(), it.hurts.sskirillss.relics.client.style.KineticBeltStyle::new);
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.ROLLER_SKATE.get(), it.hurts.sskirillss.relics.client.style.RollerSkateStyle::new);
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.CLOT_OF_TIME.get(), it.hurts.sskirillss.relics.client.style.ClotOfTimeStyle::new);
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.PIGLIN_MASK.get(), it.hurts.sskirillss.relics.client.style.PiglinMaskStyle::new);
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.RIDER_FLUTE.get(), it.hurts.sskirillss.relics.client.style.RiderFluteStyle::new);
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.CHEF_HAT.get(), it.hurts.sskirillss.relics.client.style.ChefHatStyle::new);
        it.hurts.sskirillss.relics.init.RelicsRelicStyles.register(RelicsItems.ASTRAL_SATCHEL.get(), it.hurts.sskirillss.relics.client.style.AstralSatchelStyle::new);

        it.hurts.sskirillss.relics.init.RelicsRelicStyles.init();
    }

    /** Upstream: {@code RelicsPostEffects.register} in {@code ClientHandler#setupClient}. */
    public static void registerPostEffects() {
        it.hurts.sskirillss.relics.client.post_effects.PostEffects.registerDefaults();
    }

    /** The pages of the description screens (upstream: {@code ClientHandler#setupClient}). */
    public static void registerDescriptionCategories() {
        DescriptionCategories.registerCategory(AbilityDescriptionCategory::new);
        DescriptionCategories.registerCategory(SynergyDescriptionCategory::new);
        DescriptionCategories.registerCategory(RelicDescriptionCategory::new);

        DescriptionSubcategories.registerSubcategory(AbilityDescriptionDescriptionSubcategory::new);
        DescriptionSubcategories.registerSubcategory(SynergyDescriptionDescriptionSubcategory::new);
        DescriptionSubcategories.registerSubcategory(AbilityExperienceDescriptionSubcategory::new);
        DescriptionSubcategories.registerSubcategory(AbilityStatisticDescriptionSubcategory::new);
        DescriptionSubcategories.registerSubcategory(AbilityTargetingDescriptionSubcategory::new);
        DescriptionSubcategories.registerSubcategory(SynergyTargetingDescriptionSubcategory::new);
        DescriptionSubcategories.registerSubcategory(RelicDescriptionDescriptionSubcategory::new);
        DescriptionSubcategories.registerSubcategory(RelicStatisticDescriptionSubcategory::new);
        DescriptionSubcategories.registerSubcategory(RelicOptionsSubcategory::new);
    }

    private static <T extends Entity> void entity(RelicsEntities.EntityHolder<T> holder, EntityRendererProvider<T> provider) {
        RenderingRegistry.registerEntityRenderingHandler(holder.get().getEntityClass(), provider.create(EntityRendererProvider.Context.INSTANCE));
    }
}
