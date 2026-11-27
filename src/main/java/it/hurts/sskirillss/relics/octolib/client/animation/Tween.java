package it.hurts.sskirillss.relics.octolib.client.animation;

import it.hurts.sskirillss.relics.octolib.client.animation.easing.EaseType;
import it.hurts.sskirillss.relics.octolib.client.animation.easing.TransitionType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Time-based tweens with the OctoLib call shape: {@code Tween.create().setParallel(true)}, {@code tweenMethod},
 * {@code tweenInterval}, {@code tweenCallback}, {@code start}/{@code kill}. Durations are in seconds; running tweens
 * advance with real time each rendered frame ({@link #updateAll()}, called from the client render tick).
 */
public final class Tween {
    private static final List<Tween> RUNNING = new CopyOnWriteArrayList<>();

    private final List<Step> steps = new ArrayList<>();
    private boolean parallel;
    private boolean running;
    private boolean finished;
    private double elapsed;
    private long lastNanos;
    private int loops = 1;
    private int loop;

    private Tween() {
    }

    public static Tween create() {
        return new Tween();
    }

    public static void start(Tween tween) {
        tween.start();
    }

    public static void kill(Tween tween) {
        if (tween != null)
            tween.kill();
    }

    public static void updateAll() {
        for (var tween : RUNNING)
            tween.update();
    }

    public Tween setParallel(boolean parallel) {
        this.parallel = parallel;

        return this;
    }

    public Tween setLoops(int loops) {
        this.loops = loops;

        return this;
    }

    public MethodTweener tweenMethod(Consumer<Double> setter, double from, double to, double duration) {
        var tweener = new MethodTweener(setter, from, to, duration);

        steps.add(tweener);

        return tweener;
    }

    public MethodTweener tweenMethod(Consumer<Float> setter, float from, float to, double duration) {
        return tweenMethod((Double value) -> setter.accept(value.floatValue()), (double) from, (double) to, duration);
    }

    public Step tweenInterval(double duration) {
        var step = new Step(duration);

        steps.add(step);

        return step;
    }

    public Step tweenCallback(Runnable callback) {
        var step = new Step(0D) {
            private boolean called;

            @Override
            void apply(double localTime) {
                if (!called && localTime >= delay) {
                    called = true;
                    callback.run();
                }
            }

            @Override
            void reset() {
                called = false;
            }
        };

        steps.add(step);

        return step;
    }

    public Tween start() {
        if (running)
            return this;

        running = true;
        finished = false;
        elapsed = 0D;
        lastNanos = System.nanoTime();

        steps.forEach(Step::reset);

        if (!RUNNING.contains(this))
            RUNNING.add(this);

        update();

        return this;
    }

    public Tween play() {
        return start();
    }

    public void stop() {
        running = false;

        RUNNING.remove(this);
    }

    public void kill() {
        stop();

        finished = true;
    }

    public void reset() {
        stop();

        finished = false;
        elapsed = 0D;
        loop = 0;

        steps.forEach(Step::reset);
    }

    public boolean isRunning() {
        return running;
    }

    public boolean isFinished() {
        return finished;
    }

    public void update() {
        if (!running)
            return;

        long now = System.nanoTime();

        elapsed += (now - lastNanos) / 1.0E9D;
        lastNanos = now;

        double total = 0D;

        if (parallel) {
            for (var step : steps) {
                step.apply(elapsed);
                total = Math.max(total, step.totalTime());
            }
        } else {
            double offset = 0D;

            for (var step : steps) {
                if (elapsed >= offset)
                    step.apply(elapsed - offset);

                offset += step.totalTime();
            }

            total = offset;
        }

        if (elapsed >= total) {
            loop++;

            if (loops <= 0 || loop < loops) {
                elapsed = 0D;
                steps.forEach(Step::reset);
            } else {
                running = false;
                finished = true;

                RUNNING.remove(this);
            }
        }
    }

    public static class Step {
        protected final double duration;
        protected double delay;

        Step(double duration) {
            this.duration = Math.max(0D, duration);
        }

        public Step setDelay(double delay) {
            this.delay = delay;

            return this;
        }

        double totalTime() {
            return delay + duration;
        }

        void apply(double localTime) {
        }

        void reset() {
        }
    }

    public static final class MethodTweener extends Step {
        private final Consumer<Double> setter;
        private final double from;
        private final double to;
        private EaseType ease = EaseType.EASE_IN_OUT;
        private TransitionType transition = TransitionType.LINEAR;
        private boolean done;

        MethodTweener(Consumer<Double> setter, double from, double to, double duration) {
            super(duration);

            this.setter = setter;
            this.from = from;
            this.to = to;
        }

        public MethodTweener setEaseType(EaseType ease) {
            this.ease = ease;

            return this;
        }

        public MethodTweener setTransitionType(TransitionType transition) {
            this.transition = transition;

            return this;
        }

        @Override
        public MethodTweener setDelay(double delay) {
            super.setDelay(delay);

            return this;
        }

        @Override
        void apply(double localTime) {
            if (done || localTime < delay)
                return;

            double t = duration <= 0D ? 1D : (localTime - delay) / duration;

            if (t >= 1D) {
                t = 1D;
                done = true;
            }

            setter.accept(from + (to - from) * transition.apply(ease, t));
        }

        @Override
        void reset() {
            done = false;
        }
    }
}
