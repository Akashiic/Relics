package it.hurts.sskirillss.relics.proxy;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import it.hurts.sskirillss.relics.client.compat.MouseHandler;
import it.hurts.sskirillss.relics.client.gui.layers.ActiveAbilitiesLayer;
import it.hurts.sskirillss.relics.client.gui.layers.PiglinMaskTeethLayer;
import it.hurts.sskirillss.relics.client.gui.layers.StunEffectLayer;
import it.hurts.sskirillss.relics.client.gui.layers.LeafyMantleHideLayer;
import it.hurts.sskirillss.relics.client.handlers.CameraEffectsHandler;
import it.hurts.sskirillss.relics.client.handlers.ClientRenderRegistry;
import it.hurts.sskirillss.relics.octolib.particle.trail.EntityTrailRenderer;
import it.hurts.sskirillss.relics.client.layer.WornRelicsLayer;
import it.hurts.sskirillss.relics.handlers.CacheHandler;
import it.hurts.sskirillss.relics.init.RelicsRelicRenderers;
import net.minecraftforge.common.MinecraftForge;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.client.particles.BasicColoredParticle;
import it.hurts.sskirillss.relics.client.particles.GhostlyFogParticle;
import it.hurts.sskirillss.relics.init.RelicsHotkeys;
import it.hurts.sskirillss.relics.init.RelicsParticles;
import it.hurts.sskirillss.relics.utils.mc.Particles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;

public class ClientProxy extends CommonProxy {
    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);

        NetworkHandler.setClientPlayerSupplier(() -> Minecraft.getMinecraft().thePlayer);

        Particles.setClientSink(particle -> Minecraft.getMinecraft().effectRenderer.addEffect((EntityFX) particle));
        RelicsParticles.BASIC_COLORED.setFactory((options, world, x, y, z, vx, vy, vz) -> new BasicColoredParticle(world, x, y, z, vx, vy, vz, options.getData()));
        RelicsParticles.GHOSTLY_FOG.setFactory((options, world, x, y, z, vx, vy, vz) -> new GhostlyFogParticle(world, x, y, z, vx, vy, vz, options.lifetimeLimit()));
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);

        FMLCommonHandler.instance().bus().register(new CacheHandler.ClientEvents());

        RelicsHotkeys.register();

        ClientRenderRegistry.registerLayers();
        ClientRenderRegistry.registerRelicRenderers();
        ClientRenderRegistry.registerEntityRenderers();
        ClientRenderRegistry.registerTrails();
        ClientRenderRegistry.registerDescriptionCategories();
        ClientRenderRegistry.registerPostEffects();
        ClientRenderRegistry.registerStyles();
        it.hurts.sskirillss.relics.client.model.RelicItemModels.register();

        if (cpw.mods.fml.common.Loader.isModLoaded("chromatictooltips"))
            it.hurts.sskirillss.relics.client.tooltip.ChromaticTooltipsCompat.init();

        var trails = new EntityTrailRenderer();

        FMLCommonHandler.instance().bus().register(trails);
        MinecraftForge.EVENT_BUS.register(trails);

        MinecraftForge.EVENT_BUS.register(new it.hurts.sskirillss.relics.api.tooltip.TooltipImages.Events());
        MinecraftForge.EVENT_BUS.register(new WornRelicsLayer());
        MinecraftForge.EVENT_BUS.register(new ActiveAbilitiesLayer());
        MinecraftForge.EVENT_BUS.register(new PiglinMaskTeethLayer());
        MinecraftForge.EVENT_BUS.register(new LeafyMantleHideLayer());
        MinecraftForge.EVENT_BUS.register(new StunEffectLayer());
        FMLCommonHandler.instance().bus().register(new MouseHandler.Events());

        var cameraEffects = new CameraEffectsHandler.Events();

        FMLCommonHandler.instance().bus().register(cameraEffects);
        MinecraftForge.EVENT_BUS.register(cameraEffects);
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        super.postInit(event);

        RelicsRelicRenderers.init();
    }

    @Override
    public World getClientWorld() {
        return Minecraft.getMinecraft().theWorld;
    }
}
