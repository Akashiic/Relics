package it.hurts.sskirillss.relics.client.screen.description.research.misc;

/**
 * The research fog, computed on the CPU: a line-for-line port of upstream's {@code shaders/core/reveal_panel.fsh}
 * (GLSL 330, which 1.7.10 clients on legacy GL contexts and under Angelica cannot be counted on to run). The fog is
 * 110 x 155 pixel art and the shader works on a 110-cell grid, so one cell is one fog pixel and the whole panel is
 * about 17 000 cells a frame.
 *
 * <p>Each point (the cursor, the burn points the cursor leaves, the stars) clears a noisy disc of the fog; a thin
 * rim around each disc glows between {@code col1} and {@code col2}.
 */
public final class RevealMask {
    private RevealMask() {
    }

    /**
     * @param fog         the fog's ARGB pixels, {@code fogWidth * fogHeight}
     * @param width       the output's width in pixels (the panel's size on screen)
     * @param height      the output's height in pixels
     * @param pixelCount  cells across the panel
     * @param positions   the points' x, y pairs, normalized to the panel (0..1)
     * @param radiuses    each point's reveal radius, in panel widths
     * @param spreads     each point's noise spread, in cells
     * @param count       how many points are used
     * @param time        the noise's time
     * @param greenRadius the glowing rim's width, in panel widths
     * @param col1        the rim's color on the inner side of the noise, RGB 0..1
     * @param col2        the rim's color on the outer side of the noise, RGB 0..1
     * @param out         receives {@code width * height} ARGB pixels
     */
    public static void compute(int[] fog, int fogWidth, int fogHeight, int width, int height, float pixelCount,
                               float[] positions, float[] radiuses, float[] spreads, int count, float time,
                               float greenRadius, float[] col1, float[] col2, int[] out) {
        var m = (float) height / width;

        // The points in cells, computed once rather than per pixel.
        var px = new float[count];
        var py = new float[count];

        for (var i = 0; i < count; i++) {
            px[i] = (float) Math.floor(positions[i * 2] * pixelCount);
            py[i] = (float) Math.floor(positions[i * 2 + 1] * m * pixelCount);
        }

        for (var y = 0; y < height; y++) {
            var v0 = (y + 0.5F) / height;
            var cy = (float) Math.floor(v0 * m * pixelCount);

            for (var x = 0; x < width; x++) {
                var u0 = (x + 0.5F) / width;
                var cx = (float) Math.floor(u0 * pixelCount);

                var dist = 1000000F;
                var revealRadius = 0F;
                var pointX = 0F;
                var pointY = 0F;
                var mod = 0F;
                var noisePixelSpread = 5F;

                for (var i = 0; i < count; i++) {
                    var rad = Math.max(radiuses[i], 0.0001F);
                    var spread = spreads[i];

                    var bx = cx - px[i];
                    var by = cy - py[i];
                    var length = (float) Math.sqrt(bx * bx + by * by);

                    if ((length - spread * 1.75F - 0.5F) / rad >= dist)
                        continue;

                    var additional = 0F;

                    if (length > 0) {
                        var b1x = bx / length * rad;
                        var b1y = by / length * rad;

                        // The shader's loop index steps by two (x, y pairs).
                        additional = Math.round(perlin(b1x + 0.143223F, b1y + 0.143223F, time + 0.22343F * (i * 2), 10F) * spread);
                    }

                    var l = (length + additional) / rad;

                    if (l < dist) {
                        noisePixelSpread = spread;
                        revealRadius = rad;
                        dist = l;
                        pointX = px[i];
                        pointY = py[i];
                        mod = additional;
                    }
                }

                var bx = cx - pointX;
                var by = cy - pointY;
                var len = ((float) Math.sqrt(bx * bx + by * by) + mod) / pixelCount;

                if (len <= revealRadius) {
                    out[y * width + x] = 0;

                    continue;
                }

                var coefficient = Math.max(0F, greenRadius - (len - revealRadius)) / greenRadius;

                var fx = Math.min(fogWidth - 1, (int) (u0 * fogWidth));
                var fy = Math.min(fogHeight - 1, (int) (v0 * fogHeight));
                var color = fog[fy * fogWidth + fx];

                var t = (mod / noisePixelSpread + 1F) / 2F;

                var r = ((color >> 16) & 255) / 255F + (col1[0] + (col2[0] - col1[0]) * t) * coefficient;
                var g = ((color >> 8) & 255) / 255F + (col1[1] + (col2[1] - col1[1]) * t) * coefficient;
                var b = (color & 255) / 255F + (col1[2] + (col2[2] - col1[2]) * t) * coefficient;

                out[y * width + x] = (color & 0xFF000000) | channel(r) << 16 | channel(g) << 8 | channel(b);
            }
        }
    }

    private static int channel(float value) {
        return Math.max(0, Math.min(255, (int) (value * 255F)));
    }

    // The shader's hash-based 3D Perlin noise. GLSL's uint arithmetic is Java's int arithmetic read unsigned.

    private static final int K = 1103515245;

    private static float perlin(float x, float y, float z, float sections) {
        x *= sections;
        y *= sections;
        z *= sections;

        var dx = (float) Math.floor(x);
        var dy = (float) Math.floor(y);
        var dz = (float) Math.floor(z);

        var lx = x - dx;
        var ly = y - dy;
        var lz = z - dz;

        var v1 = dot(dx, dy, dz, lx, ly, lz, 0, 0, 0);
        var v2 = dot(dx, dy, dz, lx, ly, lz, 1, 0, 0);
        var v3 = dot(dx, dy, dz, lx, ly, lz, 0, 1, 0);
        var v4 = dot(dx, dy, dz, lx, ly, lz, 1, 1, 0);
        var v5 = dot(dx, dy, dz, lx, ly, lz, 0, 0, 1);
        var v6 = dot(dx, dy, dz, lx, ly, lz, 1, 0, 1);
        var v7 = dot(dx, dy, dz, lx, ly, lz, 0, 1, 1);
        var v8 = dot(dx, dy, dz, lx, ly, lz, 1, 1, 1);

        lx = fade(lx);
        ly = fade(ly);
        lz = fade(lz);

        var v9 = mix(v1, v2, lx);
        var v10 = mix(v3, v4, lx);
        var v11 = mix(v5, v6, lx);
        var v12 = mix(v7, v8, lx);

        return mix(mix(v9, v10, ly), mix(v11, v12, ly), lz);
    }

    private static float dot(float dx, float dy, float dz, float lx, float ly, float lz, float xo, float yo, float zo) {
        // uvec3(x * 2329., y * 1209., z * 2239.): negative floats wrap as they do on common GPUs.
        int hx = (int) (long) ((dx + xo) * 2329F);
        int hy = (int) (long) ((dy + yo) * 1209F);
        int hz = (int) (long) ((dz + zo) * 2239F);

        for (var round = 0; round < 3; round++) {
            var nx = ((hx >>> 8) ^ hy) * K;
            var ny = ((hy >>> 8) ^ hz) * K;
            var nz = ((hz >>> 8) ^ hx) * K;

            hx = nx;
            hy = ny;
            hz = nz;
        }

        var gx = ((hx & 0xFFFFFFFFL) / 4294967295F - 0.5F) * 2F;
        var gy = ((hy & 0xFFFFFFFFL) / 4294967295F - 0.5F) * 2F;
        var gz = ((hz & 0xFFFFFFFFL) / 4294967295F - 0.5F) * 2F;
        var gl = (float) Math.sqrt(gx * gx + gy * gy + gz * gz);

        if (gl == 0)
            return 0;

        return ((lx - xo) * gx + (ly - yo) * gy + (lz - zo) * gz) / gl;
    }

    private static float fade(float t) {
        return t * t * t * (t * (t * 6F - 15F) + 10F);
    }

    private static float mix(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
