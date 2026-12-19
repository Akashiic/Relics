package it.hurts.sskirillss.relics.level;

import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.init.RelicsConfigs;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.ChestGenHooks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Relics in generated chests (upstream's RelicLootModifier, a global loot modifier). 1.7.10 has no loot tables: chests
 * are filled through WeightedRandomChestContent#generateChestContents, so a relic is added there
 * ({@code WeightedRandomChestContentMixin}). The relics' loot rules match upstream's ids: the chest kind comes from the
 * ChestGenHooks category asked for just before ({@code ChestGenHooksCategoryMixin}), named like the modern loot table;
 * dimensions and biomes are named like modern ids.
 */
public final class RelicChestLoot {
    /**
     * The ChestGenHooks category of the chest being filled, set when its items are asked for.
     */
    public static final ThreadLocal<String> CATEGORY = new ThreadLocal<>();

    private static final Map<String, String> TABLES = new HashMap<>();
    private static final List<Entry> ENTRIES = new ArrayList<>();

    static {
        TABLES.put(ChestGenHooks.DUNGEON_CHEST, "minecraft:chests/simple_dungeon");
        TABLES.put(ChestGenHooks.MINESHAFT_CORRIDOR, "minecraft:chests/abandoned_mineshaft");
        TABLES.put(ChestGenHooks.STRONGHOLD_CORRIDOR, "minecraft:chests/stronghold_corridor");
        TABLES.put(ChestGenHooks.STRONGHOLD_LIBRARY, "minecraft:chests/stronghold_library");
        TABLES.put(ChestGenHooks.STRONGHOLD_CROSSING, "minecraft:chests/stronghold_crossing");
        TABLES.put(ChestGenHooks.PYRAMID_DESERT_CHEST, "minecraft:chests/desert_pyramid");
        TABLES.put(ChestGenHooks.PYRAMID_JUNGLE_CHEST, "minecraft:chests/jungle_temple");
        TABLES.put(ChestGenHooks.PYRAMID_JUNGLE_DISPENSER, "minecraft:chests/jungle_temple_dispenser");
        TABLES.put(ChestGenHooks.VILLAGE_BLACKSMITH, "minecraft:chests/village/village_weaponsmith");
        TABLES.put(ChestGenHooks.BONUS_CHEST, "minecraft:chests/spawn_bonus_chest");
    }

    private RelicChestLoot() {
    }

    /**
     * Upstream's processRelicCache: the relic's loot rules, compiled. Called for every relic once the server starts.
     */
    public static synchronized void cache(IRelicItem relic) {
        var item = relic.getItem();

        ENTRIES.removeIf(entry -> entry.item == item);

        if (item == null)
            return;

        // As upstream (its FIXME): the default template's entries.
        for (var entry : relic.getDefaultLootTemplate().getEntries())
            ENTRIES.add(new Entry(compile(entry.getDimensions()), compile(entry.getBiomes()), compile(entry.getTables()), entry.getWeight(), item));
    }

    public static synchronized void cacheAll() {
        ENTRIES.clear();

        for (var object : Item.itemRegistry) {
            if (object instanceof IRelicItem relic)
                cache(relic);
        }
    }

    /**
     * After a chest was filled: maybe a relic, by the matching rules' weights.
     */
    public static void onChestFilled(Random random, IInventory inventory) {
        var category = CATEGORY.get();

        CATEGORY.remove();

        World world;
        int x, y, z;

        if (inventory instanceof TileEntity tile) {
            world = tile.getWorldObj();
            x = tile.xCoord;
            y = tile.yCoord;
            z = tile.zCoord;
        } else if (inventory instanceof Entity entity) {
            world = entity.worldObj;
            x = MathHelper.floor_double(entity.posX);
            y = MathHelper.floor_double(entity.posY);
            z = MathHelper.floor_double(entity.posZ);
        } else {
            return;
        }

        if (world == null || world.isRemote || random.nextDouble() > RelicsConfigs.LOOT_CONFIG.getRelicGenChance())
            return;

        var dimension = dimensionId(world);
        var table = tableId(category, dimension);
        var biome = biomeId(world, x, z);

        List<Entry> matching = new ArrayList<>();

        synchronized (RelicChestLoot.class) {
            if (ENTRIES.isEmpty())
                cacheAll();

            for (var entry : ENTRIES)
                if (matches(entry.tables, table) && matches(entry.dimensions, dimension) && matches(entry.biomes, biome))
                    matching.add(entry);
        }

        var weight = matching.stream().mapToDouble(entry -> entry.weight).sum();

        if (weight <= 0D)
            return;

        var range = random.nextDouble() * weight;

        for (var entry : matching) {
            range -= entry.weight;

            if (range <= 0D) {
                put(random, inventory, new ItemStack(entry.item));

                return;
            }
        }
    }

    private static void put(Random random, IInventory inventory, ItemStack stack) {
        var free = new ArrayList<Integer>();

        for (int i = 0; i < inventory.getSizeInventory(); i++)
            if (inventory.getStackInSlot(i) == null)
                free.add(i);

        // A full chest gets its last slot replaced, as a loot table adds past its rolls.
        var slot = free.isEmpty() ? inventory.getSizeInventory() - 1 : free.get(random.nextInt(free.size()));

        if (slot >= 0)
            inventory.setInventorySlotContents(slot, stack);
    }

    /**
     * A modern loot table id for a chest: vanilla categories by their modern names, other mods' categories as
     * {@code forge:chests/<category>}, and chests filled outside ChestGenHooks as the dimension's generic chest (the
     * nether fortress among them).
     */
    static String tableId(String category, String dimension) {
        if (category != null) {
            var vanilla = TABLES.get(category);

            return vanilla != null ? vanilla : "forge:chests/" + normalize(category);
        }

        if (dimension.equals("minecraft:the_nether"))
            return "minecraft:chests/nether_bridge";

        if (dimension.equals("minecraft:the_end"))
            return "minecraft:chests/end_city_treasure";

        return "forge:chests/generic";
    }

    static String dimensionId(World world) {
        var id = world.provider.dimensionId;

        if (id == 0)
            return "minecraft:overworld";

        if (id == -1)
            return "minecraft:the_nether";

        if (id == 1)
            return "minecraft:the_end";

        return "forge:" + normalize(world.provider.getDimensionName());
    }

    static String biomeId(World world, int x, int z) {
        var biome = world.getBiomeGenForCoords(x, z);

        return "minecraft:" + normalize(biome == null ? "plains" : biome.biomeName);
    }

    /**
     * Lower case, spaces and dashes as underscores: "Extreme Hills" becomes "extreme_hills".
     */
    static String normalize(String name) {
        return name == null ? "" : name.trim().toLowerCase(Locale.ROOT).replaceAll("[\\s\\-]+", "_").replaceAll("[^a-z0-9_/.]", "");
    }

    private static boolean matches(List<Pattern> patterns, String input) {
        for (var pattern : patterns)
            if (pattern.matcher(input).matches())
                return true;

        return false;
    }

    private static List<Pattern> compile(List<String> patterns) {
        var compiled = new ArrayList<Pattern>();

        for (var pattern : patterns) {
            try {
                compiled.add(Pattern.compile(pattern));
            } catch (PatternSyntaxException e) {
                compiled.add(Pattern.compile(Pattern.quote(pattern)));
            }
        }

        return compiled;
    }

    private static final class Entry {
        final List<Pattern> dimensions;
        final List<Pattern> biomes;
        final List<Pattern> tables;
        final int weight;
        final Item item;

        Entry(List<Pattern> dimensions, List<Pattern> biomes, List<Pattern> tables, int weight, Item item) {
            this.dimensions = dimensions;
            this.biomes = biomes;
            this.tables = tables;
            this.weight = weight;
            this.item = item;
        }
    }
}
