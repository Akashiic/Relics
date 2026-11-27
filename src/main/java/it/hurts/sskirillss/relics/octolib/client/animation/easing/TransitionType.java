package it.hurts.sskirillss.relics.octolib.client.animation.easing;

/**
 * Easing curves (Godot-style transitions, as in OctoLib). {@link #easeIn} is the base curve; the other ease types
 * are derived from it.
 */
public enum TransitionType {
    LINEAR {
        @Override
        public double easeIn(double t) {
            return t;
        }
    },
    SINE {
        @Override
        public double easeIn(double t) {
            return 1D - Math.cos(t * Math.PI / 2D);
        }
    },
    QUAD {
        @Override
        public double easeIn(double t) {
            return t * t;
        }
    },
    CUBIC {
        @Override
        public double easeIn(double t) {
            return t * t * t;
        }
    },
    QUART {
        @Override
        public double easeIn(double t) {
            return t * t * t * t;
        }
    },
    QUINT {
        @Override
        public double easeIn(double t) {
            return t * t * t * t * t;
        }
    },
    EXPO {
        @Override
        public double easeIn(double t) {
            return t <= 0D ? 0D : Math.pow(2D, 10D * t - 10D);
        }
    },
    CIRC {
        @Override
        public double easeIn(double t) {
            return 1D - Math.sqrt(1D - t * t);
        }
    },
    BACK {
        @Override
        public double easeIn(double t) {
            double c1 = 1.70158D;

            return (c1 + 1D) * t * t * t - c1 * t * t;
        }
    },
    ELASTIC {
        @Override
        public double easeIn(double t) {
            if (t <= 0D || t >= 1D)
                return t;

            return -Math.pow(2D, 10D * t - 10D) * Math.sin((t * 10D - 10.75D) * (2D * Math.PI / 3D));
        }
    },
    BOUNCE {
        @Override
        public double easeIn(double t) {
            return 1D - bounceOut(1D - t);
        }
    },
    SPRING {
        @Override
        public double easeIn(double t) {
            return 1D - springOut(1D - t);
        }
    };

    public abstract double easeIn(double t);

    public double apply(EaseType ease, double t) {
        t = Math.max(0D, Math.min(1D, t));

        return switch (ease) {
            case EASE_IN -> easeIn(t);
            case EASE_OUT -> 1D - easeIn(1D - t);
            case EASE_IN_OUT -> t < 0.5D ? easeIn(t * 2D) / 2D : 1D - easeIn((1D - t) * 2D) / 2D;
            case EASE_OUT_IN -> t < 0.5D ? (1D - easeIn(1D - t * 2D)) / 2D : 0.5D + easeIn(t * 2D - 1D) / 2D;
        };
    }

    private static double bounceOut(double t) {
        double n1 = 7.5625D;
        double d1 = 2.75D;

        if (t < 1D / d1)
            return n1 * t * t;

        if (t < 2D / d1)
            return n1 * (t -= 1.5D / d1) * t + 0.75D;

        if (t < 2.5D / d1)
            return n1 * (t -= 2.25D / d1) * t + 0.9375D;

        return n1 * (t -= 2.625D / d1) * t + 0.984375D;
    }

    private static double springOut(double t) {
        return 1D - Math.cos(t * Math.PI * 4.5D) * Math.exp(-t * 6D);
    }
}
