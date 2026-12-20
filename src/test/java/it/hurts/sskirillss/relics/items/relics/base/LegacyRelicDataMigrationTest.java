package it.hurts.sskirillss.relics.items.relics.base;

import it.hurts.sskirillss.relics.api.relics.LevelingComponent;
import it.hurts.sskirillss.relics.api.relics.RelicComponent;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilitiesComponent;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityComponent;
import net.minecraft.nbt.NBTTagCompound;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyRelicDataMigrationTest {
    private static RelicComponent current() {
        return RelicComponent.EMPTY.toBuilder()
                .abilities(AbilitiesComponent.EMPTY.toBuilder().ability("blast", AbilityComponent.EMPTY.toBuilder().mode("burst").build()).build())
                .leveling(LevelingComponent.builder().rank(1).level(7).experience(3D).sourceExperience(new java.util.HashMap<>()).build())
                .build();
    }

    /**
     * A relic saved before 0.12.14: same data plus leveling points, ability points and the stack lock.
     */
    private static NBTTagCompound legacy() {
        var tag = (NBTTagCompound) RelicComponent.CODEC.encode(current());
        var ability = tag.getCompoundTag("abilities").getCompoundTag("abilities").getCompoundTag("blast");
        var lock = new NBTTagCompound();

        lock.setInteger("breaks", 5);
        ability.setTag("lock", lock);
        ability.setInteger("points", 3);
        tag.getCompoundTag("leveling").setInteger("points", 4);

        return tag;
    }

    @Test
    void legacyDataStillDecodes() {
        assertEquals(current(), RelicComponent.CODEC.decode(legacy()));
    }

    @Test
    void detectsAndStripsLegacyKeys() {
        var tag = legacy();

        assertTrue(LegacyRelicDataMigration.isLegacy(tag));

        LegacyRelicDataMigration.strip(tag);

        assertFalse(LegacyRelicDataMigration.isLegacy(tag));
        assertEquals(RelicComponent.CODEC.encode(current()), tag);
    }

    @Test
    void currentDataIsNotLegacy() {
        assertFalse(LegacyRelicDataMigration.isLegacy((NBTTagCompound) RelicComponent.CODEC.encode(current())));
    }
}
