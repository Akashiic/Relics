package it.hurts.sskirillss.relics.utils.mc;

/**
 * Modern {@code net.minecraft.world.phys.Vec2} (immutable float pair).
 */
public final class Vec2 {
    public static final Vec2 ZERO = new Vec2(0F, 0F);

    public final float x;
    public final float y;

    public Vec2(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public Vec2 scale(float factor) {
        return new Vec2(x * factor, y * factor);
    }

    public float dot(Vec2 other) {
        return x * other.x + y * other.y;
    }

    public Vec2 add(Vec2 other) {
        return new Vec2(x + other.x, y + other.y);
    }

    public Vec2 add(float value) {
        return new Vec2(x + value, y + value);
    }

    public Vec2 negated() {
        return new Vec2(-x, -y);
    }

    public boolean equals(Vec2 other) {
        return other != null && x == other.x && y == other.y;
    }

    public Vec2 normalized() {
        float length = length();

        return length < 1.0E-4F ? ZERO : new Vec2(x / length, y / length);
    }

    public float length() {
        return (float) Math.sqrt(x * x + y * y);
    }

    public float lengthSquared() {
        return x * x + y * y;
    }

    public float distanceToSqr(Vec2 other) {
        float dx = other.x - x;
        float dy = other.y - y;

        return dx * dx + dy * dy;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Vec2 other && equals(other);
    }

    @Override
    public int hashCode() {
        return 31 * Float.floatToIntBits(x) + Float.floatToIntBits(y);
    }
}
