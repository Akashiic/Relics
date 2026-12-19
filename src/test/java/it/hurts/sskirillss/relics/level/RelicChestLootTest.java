package it.hurts.sskirillss.relics.level;

import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootEntry;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.misc.LootEntries;
import org.junit.jupiter.api.Test;

import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The 1.7.10 chest, dimension and biome names must still match upstream's loot rules.
 */
class RelicChestLootTest {
    private static boolean matches(LootEntry entry, String table, String dimension, String biome) {
        return entry.getTables().stream().anyMatch(p -> Pattern.compile(p).matcher(table).matches())
                && entry.getDimensions().stream().anyMatch(p -> Pattern.compile(p).matcher(dimension).matches())
                && entry.getBiomes().stream().anyMatch(p -> Pattern.compile(p).matcher(biome).matches());
    }

    @Test
    void tablesAreNamedLikeModernOnes() {
        assertEquals("minecraft:chests/simple_dungeon", RelicChestLoot.tableId("dungeonChest", "minecraft:overworld"));
        assertEquals("forge:chests/somemodchest", RelicChestLoot.tableId("SomeModChest", "minecraft:overworld"));
        assertEquals("minecraft:chests/nether_bridge", RelicChestLoot.tableId(null, "minecraft:the_nether"));
        assertEquals("forge:chests/generic", RelicChestLoot.tableId(null, "minecraft:overworld"));
        assertEquals("extreme_hills_edge", RelicChestLoot.normalize("Extreme Hills Edge"));
    }

    @Test
    void upstreamRulesMatch() {
        assertTrue(matches(LootEntries.OVERWORLD, "minecraft:chests/simple_dungeon", "minecraft:overworld", "minecraft:plains"));
        assertTrue(matches(LootEntries.OVERWORLD, "forge:chests/generic", "minecraft:overworld", "minecraft:forest"));
        assertTrue(matches(LootEntries.END_LIKE, "minecraft:chests/stronghold_library", "minecraft:overworld", "minecraft:plains"));
        assertTrue(matches(LootEntries.NETHER_LIKE, "minecraft:chests/nether_bridge", "minecraft:the_nether", "minecraft:hell"));
        assertTrue(matches(LootEntries.DESERT, "minecraft:chests/desert_pyramid", "minecraft:overworld", "minecraft:desert"));
        assertFalse(matches(LootEntries.THE_END, "minecraft:chests/simple_dungeon", "minecraft:overworld", "minecraft:plains"));
    }
}
