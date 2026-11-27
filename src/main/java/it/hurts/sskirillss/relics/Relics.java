package it.hurts.sskirillss.relics;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

@Mod(modid = Relics.MODID, name = "Relics", version = Tags.VERSION, dependencies = "required-after:Baubles|Expanded;required-after:gtnhlib")
public class Relics {
    public static final String MODID = "relics";
    public static final Logger LOGGER = LogManager.getLogger(MODID);

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        // Sanity check for JVM Downgrader: modern stdlib API on a Java 8 runtime.
        var probe = List.of("a", "b").stream().map(String::toUpperCase).toList();
        LOGGER.info("Relics bootstrap ({}), probe={}", Tags.VERSION, probe.getFirst());
    }
}
