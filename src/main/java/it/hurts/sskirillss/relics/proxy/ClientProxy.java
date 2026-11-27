package it.hurts.sskirillss.relics.proxy;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import it.hurts.sskirillss.relics.handlers.CacheHandler;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import net.minecraft.client.Minecraft;

public class ClientProxy extends CommonProxy {
    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);

        NetworkHandler.setClientPlayerSupplier(() -> Minecraft.getMinecraft().thePlayer);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);

        FMLCommonHandler.instance().bus().register(new CacheHandler.ClientEvents());
    }
}
