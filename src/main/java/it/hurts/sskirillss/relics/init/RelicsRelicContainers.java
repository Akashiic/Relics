package it.hurts.sskirillss.relics.init;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relic_containers.RelicContainer;
import it.hurts.sskirillss.relics.relic_containers.BaublesRelicContainer;
import it.hurts.sskirillss.relics.relic_containers.HandRelicContainer;
import it.hurts.sskirillss.relics.relic_containers.InventoryRelicContainer;

import it.hurts.sskirillss.relics.utils.registry.DeferredRegister;
import java.util.function.Supplier;

public class RelicsRelicContainers {
    public static final DeferredRegister<RelicContainer> RELIC_CONTAINERS = DeferredRegister.create(RelicsRegistries.RELIC_CONTAINER_REGISTRY, Relics.MODID);

    public static final Supplier<BaublesRelicContainer> BAUBLES = RELIC_CONTAINERS.register("baubles", BaublesRelicContainer::new);
    public static final Supplier<InventoryRelicContainer> INVENTORY = RELIC_CONTAINERS.register("inventory", InventoryRelicContainer::new);
    public static final Supplier<HandRelicContainer> HANDS = RELIC_CONTAINERS.register("hands", HandRelicContainer::new);

    public static void register() {
        RELIC_CONTAINERS.register();
    }
}
