package it.hurts.sskirillss.relics.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 1.7.10 uses a different experience curve than 1.8+; relic costs must follow the 1.7.10 one.
 */
class ExperienceCurveTest {
    @Test
    void barCapMatchesVanilla1710() {
        // EntityPlayer#xpBarCap in 1.7.10
        assertEquals(17, EntityUtils.getExperienceForLevel(0));
        assertEquals(17, EntityUtils.getExperienceForLevel(14));
        assertEquals(17, EntityUtils.getExperienceForLevel(15));
        assertEquals(20, EntityUtils.getExperienceForLevel(16));
        assertEquals(62, EntityUtils.getExperienceForLevel(30));
        assertEquals(69, EntityUtils.getExperienceForLevel(31));
    }

    @Test
    void totalsAndInverse() {
        assertEquals(0, EntityUtils.getTotalExperienceForLevel(0));
        assertEquals(17 * 15, EntityUtils.getTotalExperienceForLevel(15));
        // level 30 in 1.7.10 = 825 total experience
        assertEquals(825, EntityUtils.getTotalExperienceForLevel(30));
        assertEquals(30D, EntityUtils.getLevelFromTotalExperience(825));
        assertEquals(15.5D, EntityUtils.getLevelFromTotalExperience(17 * 15 + 8), 0.051D);
    }
}
