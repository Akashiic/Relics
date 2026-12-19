package it.hurts.sskirillss.relics.utils.mc;

/**
 * Modern {@code net.minecraft.util.FastColor} packed-color helpers.
 */
public final class FastColor {
    private FastColor() {
    }

    public static final class ARGB32 {
        private ARGB32() {
        }

        public static int alpha(int color) {
            return color >>> 24;
        }

        public static int red(int color) {
            return color >> 16 & 255;
        }

        public static int green(int color) {
            return color >> 8 & 255;
        }

        public static int blue(int color) {
            return color & 255;
        }

        public static int color(int alpha, int red, int green, int blue) {
            return alpha << 24 | red << 16 | green << 8 | blue;
        }

        public static int color(int red, int green, int blue) {
            return color(255, red, green, blue);
        }

        public static int lerp(float delta, int from, int to) {
            return color(Mth.lerpInt(delta, alpha(from), alpha(to)), Mth.lerpInt(delta, red(from), red(to)),
                    Mth.lerpInt(delta, green(from), green(to)), Mth.lerpInt(delta, blue(from), blue(to)));
        }

        public static int multiply(int a, int b) {
            return color(alpha(a) * alpha(b) / 255, red(a) * red(b) / 255, green(a) * green(b) / 255, blue(a) * blue(b) / 255);
        }
    }

    /**
     * Native-image order (as read from GL/NativeImage): alpha, blue, green, red.
     */
    public static final class ABGR32 {
        private ABGR32() {
        }

        public static int alpha(int color) {
            return color >>> 24;
        }

        public static int red(int color) {
            return color & 255;
        }

        public static int green(int color) {
            return color >> 8 & 255;
        }

        public static int blue(int color) {
            return color >> 16 & 255;
        }

        public static int color(int alpha, int blue, int green, int red) {
            return alpha << 24 | blue << 16 | green << 8 | red;
        }
    }
}
