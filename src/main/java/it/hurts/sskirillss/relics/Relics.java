package it.hurts.sskirillss.relics;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import it.hurts.sskirillss.relics.compat.etfuturum.OffHand;
import it.hurts.sskirillss.relics.commands.RelicsCommand;
import it.hurts.sskirillss.relics.compat.gtnhlib.GTNHLibTeamsTargetingProvider;
import it.hurts.sskirillss.relics.compat.minecraft.MinecraftTargetingProvider;
import it.hurts.sskirillss.relics.handlers.CacheHandler;
import it.hurts.sskirillss.relics.init.RelicsAttachments;
import it.hurts.sskirillss.relics.init.RelicsConfigs;
import it.hurts.sskirillss.relics.init.RelicsItems;
import it.hurts.sskirillss.relics.init.RelicsMobEffects;
import it.hurts.sskirillss.relics.init.RelicsAttributes;
import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.api.events.living.DamageEventHooks;
import it.hurts.sskirillss.relics.init.RelicsParticles;
import it.hurts.sskirillss.relics.init.RelicsSounds;
import it.hurts.sskirillss.relics.init.RelicsRelicContainers;
import it.hurts.sskirillss.relics.init.RelicsScalingModels;
import it.hurts.sskirillss.relics.items.relics.base.RelicSlots;
import it.hurts.sskirillss.relics.network.MainThreadExecutor;
import it.hurts.sskirillss.relics.items.AstralSatchelItem;
import it.hurts.sskirillss.relics.items.relics.ClotOfTimeItem;
import it.hurts.sskirillss.relics.items.relics.ShieldOfRetaliationItem;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.octolib.config.ConfigManager;
import it.hurts.sskirillss.relics.proxy.CommonProxy;
import it.hurts.sskirillss.relics.utils.ServerScheduler;
import it.hurts.sskirillss.relics.utils.attachment.RelicsEntityData;
import net.minecraftforge.common.MinecraftForge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = Relics.MODID, name = "Relics", version = Tags.VERSION,
        dependencies = "required-after:Baubles|Expanded;required-after:gtnhlib@[0.11.54,)")
public class Relics {
    public static final String MODID = "relics";
    public static final Logger LOGGER = LogManager.getLogger(MODID);

    @Mod.Instance(MODID)
    public static Relics instance;

    @SidedProxy(clientSide = "it.hurts.sskirillss.relics.proxy.ClientProxy", serverSide = "it.hurts.sskirillss.relics.proxy.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ConfigManager.setConfigDirectory(event.getModConfigurationDirectory());

        RelicSlots.register();

        RelicsScalingModels.register();
        RelicsRelicContainers.register();
        RelicsAttachments.register();
        RelicsMobEffects.register(event.getModConfigurationDirectory());
        RelicsItems.register();
        RelicsParticles.register();
        RelicsSounds.register();
        RelicsEntities.register();

        // Upstream: RelicsDispenserBehaviors.
        RelicsItems.RELIC_EXPERIENCE_BOTTLE.get().registerDispenserBehavior();

        MinecraftForge.EVENT_BUS.register(new RelicsEntityData.Events());
        MinecraftForge.EVENT_BUS.register(new RelicsAttributes.Events());
        MinecraftForge.EVENT_BUS.register(new DamageEventHooks.Events());
        MinecraftForge.EVENT_BUS.register(new it.hurts.sskirillss.relics.utils.KnownMovement.Events());
        FMLCommonHandler.instance().bus().register(new MainThreadExecutor.Events());

        NetworkHandler.init();

        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        it.hurts.sskirillss.relics.init.RelicsRecipes.register();

        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        // Configs are registered once every item (and so every relic template) exists.
        RelicsConfigs.register();

        MinecraftTargetingProvider.register();

        if (Loader.isModLoaded("gtnhlib"))
            GTNHLibTeamsTargetingProvider.register();

        OffHand.addNotSword(ShieldOfRetaliationItem.class);
        OffHand.addNotSword(ClotOfTimeItem.class);
        // Upstream: AstralSatchelItem.CommonEvents#onSwapHands.
        OffHand.addSwapCondition(player -> !AstralSatchelItem.isLocked(player, player.inventory.currentItem) && !AstralSatchelItem.isLocked(player, OffHand.SLOT));

        proxy.postInit(event);
    }

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        // Some mods write their potions into taken slots during init: check that every Relics effect kept its own.
        RelicsMobEffects.verifyAfterLoad();
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new RelicsCommand());
    }

    @Mod.EventHandler
    public void serverStopped(FMLServerStoppedEvent event) {
        CacheHandler.clearTemplateCache();
        ServerScheduler.reset();
        // Packets still queued for the stopped server would run in the next singleplayer world with a dead player.
        it.hurts.sskirillss.relics.network.MainThreadExecutor.clearServer();
    }
}
