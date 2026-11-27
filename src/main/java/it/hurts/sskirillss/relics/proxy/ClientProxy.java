package it.hurts.sskirillss.relics.proxy;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import it.hurts.sskirillss.relics.handlers.CacheHandler;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.client.particles.BasicColoredParticle;
import it.hurts.sskirillss.relics.client.particles.GhostlyFogParticle;
import it.hurts.sskirillss.relics.init.RelicsHotkeys;
import it.hurts.sskirillss.relics.init.RelicsParticles;
import it.hurts.sskirillss.relics.utils.mc.Particles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;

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
    }
}
