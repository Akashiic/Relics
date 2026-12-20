package it.hurts.sskirillss.relics.client.renderer.sky;

import it.hurts.sskirillss.relics.octolib.util.OctoColor;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

record SkyStar(Vector3f position, float size, float angle, float pulseOffset, float pulseSpeed, float sinYaw, float cosYaw, float sinPitch, float cosPitch) {
    static SkyStar create(Vector3f position, float size, float angle, float pulseOffset, float pulseSpeed) {
        var length = position.length();
        var unitX = position.x / length;
        var unitZ = position.z / length;
        var horizontal = Mth.sqrt(unitX * unitX + unitZ * unitZ);
        var flat = horizontal == 0F;

        return new SkyStar(position, size, angle, pulseOffset, pulseSpeed, flat ? 0F : unitX / horizontal, flat ? 1F : unitZ / horizontal, horizontal, position.y / length);
    }

    float flare(double ticks) {
        return (float) Math.pow(Math.max(0D, Math.sin(ticks * 0.4D * pulseSpeed + pulseOffset)), 8);
    }

    float size(float flash) {
        return size * (1F + 0.52F * flash);
    }

    float alphaPulse(double time) {
        return 0.78F + 0.22F * (float) Math.sin(time * (pulseSpeed * 1.17F) + (pulseOffset + 1.4F));
    }

    int color(double time, OctoColor tone) {
        var pulse = 0.5F + 0.5F * (float) Math.sin(time * pulseSpeed + pulseOffset);
        var red = Mth.clamp(Mth.lerp(pulse, 1F, tone.r()) * 1.25F, 0F, 1F);
        var green = Mth.clamp(Mth.lerp(pulse, 1F, tone.g()) * 1.25F, 0F, 1F);
        var blue = Mth.clamp(Mth.lerp(pulse, 1F, tone.b()) * 1.25F, 0F, 1F);

        return 0xFF000000 | (int) (red * 255F) << 16 | (int) (green * 255F) << 8 | (int) (blue * 255F);
    }

    void quad(SkyBuffer buffer, Matrix4f matrix, float radius, double spin, float inset, int color, int alpha) {
        var sin = (float) Math.sin(spin) * radius;
        var cos = (float) Math.cos(spin) * radius;
        var argb = Mth.clamp(alpha, 0, 255) << 24 | color & 0xFFFFFF;

        for (var i = 0; i < 4; i++) {
            var x = (i & 2) - 1;
            var y = (i + 1 & 2) - 1;

            vertex(buffer, matrix, x * cos - y * sin, y * cos + x * sin)
                    .setUv(x < 0 ? inset : 1F - inset, y < 0 ? inset : 1F - inset)
                    .setColor(argb);
        }
    }

    SkyBuffer vertex(SkyBuffer buffer, Matrix4f matrix, float x, float y) {
        var depth = -x * cosPitch;

        return buffer.addVertex(matrix,
                position.x + depth * sinYaw - y * cosYaw,
                position.y + x * sinPitch,
                position.z + y * sinYaw + depth * cosYaw);
    }
}
