package it.hurts.sskirillss.relics.proxy;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class CommonProxy {
    public void preInit(FMLPreInitializationEvent event) {
    }

    public void init(FMLInitializationEvent event) {
    }

    public void postInit(FMLPostInitializationEvent event) {
    }

    /**
     * The client's world, or null on a dedicated server. Common code reads the client world through this instead of
     * {@code Minecraft.theWorld}: a {@code WorldClient} passed on as a {@code World} makes the JVM verifier load the
     * client-only class when the common class is loaded, which crashes a dedicated server.
     */
    @Nullable
    public World getClientWorld() {
        return null;
    }
}
