package it.hurts.sskirillss.relics.client.screen.description.research.misc;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The CPU fog must hide the panel everywhere but around the points, as upstream's reveal shader does.
 */
class RevealMaskTest {
    private static final int W = 110;
    private static final int H = 155;

    private static int[] run(float[] positions, float[] radiuses, float[] spreads) {
        var fog = new int[W * H];

        Arrays.fill(fog, 0xFF102030);

        var out = new int[W * H];

        RevealMask.compute(fog, W, H, W, H, 110F, positions, radiuses, spreads, radiuses.length, 1.5F, 0.035F,
                new float[]{0F, 0F, 1F}, new float[]{1F, 0F, 0F}, out);

        return out;
    }

    @Test
    void clearsAroundTheCursorAndHidesTheRest() {
        // The cursor at the panel's centre, as the screen sends it: radius 0.15, spread 10.
        var out = run(new float[]{0.5F, 0.5F}, new float[]{0.15F}, new float[]{10F});

        assertEquals(0, out[(H / 2) * W + W / 2] >>> 24, "the centre is revealed");
        assertEquals(0xFF, out[2 * W + 2] >>> 24, "a far corner is fogged");
        assertEquals(0x102030, out[2 * W + 2] & 0xFFFFFF, "the fog keeps its color away from the rim");
    }

    @Test
    void theRimGlows() {
        var out = run(new float[]{0.5F, 0.5F}, new float[]{0.15F}, new float[]{0F});

        var glowing = false;

        for (var pixel : out)
            if ((pixel >>> 24) == 0xFF && (pixel & 0xFFFFFF) != 0x102030)
                glowing = true;

        assertTrue(glowing, "some fogged pixels next to the hole are tinted");
    }

    @Test
    void severalPointsEachClearTheirOwnHole() {
        var out = run(new float[]{0.2F, 0.2F, 0.8F, 0.8F}, new float[]{0.05F, 0.05F}, new float[]{0F, 0F});

        assertEquals(0, out[(int) (0.2F * H) * W + (int) (0.2F * W)] >>> 24);
        assertEquals(0, out[(int) (0.8F * H) * W + (int) (0.8F * W)] >>> 24);
        assertEquals(0xFF, out[(H / 2) * W + W / 2] >>> 24);
    }
}
