package it.hurts.sskirillss.relics.utils;

import it.hurts.sskirillss.relics.particles.ParticleOptions;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import it.hurts.sskirillss.relics.utils.mc.Particles;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;

import it.hurts.sskirillss.relics.client.particles.BasicColoredParticle;
import it.hurts.sskirillss.relics.utils.mc.BlockPos;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import it.hurts.sskirillss.relics.utils.mc.Vec3;

import java.awt.*;

public class ParticleUtils {
    public static ParticleOptions constructSimpleSpark(Color color, float diameter, int lifetime, float scaleModifier) {
        return new BasicColoredParticle.Options(BasicColoredParticle.Constructor.builder()
                .color(color.getRGB())
                .diameter(diameter)
                .lifetime(lifetime)
                .scaleModifier(scaleModifier)
                .visibleThroughWalls(false)
                .physical(false)
                .roll(0.5F)
                .build());
    }

    public static void createBall(ParticleOptions particle, Vec3 vec, World world, int size, float speed) {
        if (!world.isRemote)
            return;

        for (int i = -size; i <= size; ++i) {
            for (int j = -size; j <= size; ++j) {
                for (int k = -size; k <= size; ++k) {
                    double d3 = (double) j + (world.rand.nextDouble() - world.rand.nextDouble()) * 0.5D;
                    double d4 = (double) i + (world.rand.nextDouble() - world.rand.nextDouble()) * 0.5D;
                    double d5 = (double) k + (world.rand.nextDouble() - world.rand.nextDouble()) * 0.5D;
                    double d6 = (double) Mth.sqrt((float) (d3 * d3 + d4 * d4 + d5 * d5)) / speed + world.rand.nextGaussian() * 0.05D;

                    Particles.add(world, particle, vec.x(), vec.y(), vec.z(),
                            d3 / d6, d4 / d6, d5 / d6);

                    if (i != -size && i != size && j != -size && j != size)
                        k += size * 2 - 1;
                }
            }
        }
    }

    @Deprecated(forRemoval = true)
    public static void createCyl(ParticleOptions particle, Vec3 center, World level, double radius, float step) {
        createCyl(particle, center, level, radius, step, false);
    }

    public static void createCyl(ParticleOptions particle, Vec3 center, World level, double radius, float step, boolean spherical) {
        int maxTries = 16;

        if (spherical) {
            var result = level.func_147447_a(net.minecraft.util.Vec3.createVectorHelper(center.x, center.y, center.z),
                    net.minecraft.util.Vec3.createVectorHelper(center.x, center.y - radius, center.z), true, false, false);

            if (result == null || result.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK)
                return;

            maxTries = (int) Math.ceil(radius * 2);

            radius -= Vec3.of(result.hitVec).distanceTo(center);
        }

        int numPoints = (int) Math.ceil((2 * Math.PI * radius) / step);
        double angleIncrement = (2 * Math.PI) / numPoints;

        for (int i = 0; i < numPoints; i++) {
            double angle = i * angleIncrement;
            double x = center.x() + radius * Math.cos(angle);
            double z = center.z() + radius * Math.sin(angle);
            double y = center.y();

            boolean foundSolid = false;
            int tries;

            for (tries = 0; tries < maxTries; tries++) {
                int bx = Mth.floor(x);
                int by = Mth.floor(y);
                int bz = Mth.floor(z);
                Block block = level.getBlock(bx, by, bz);

                // Liquids count as full blocks, like upstream.
                AxisAlignedBB bounds = block.getMaterial().isLiquid()
                        ? AxisAlignedBB.getBoundingBox(bx, by, bz, bx + 1, by + 1, bz + 1)
                        : block.getCollisionBoundingBoxFromPool(level, bx, by, bz);

                if (bounds == null) {
                    if (!foundSolid) {
                        y -= 1;

                        continue;
                    } else break;
                } else
                    foundSolid = true;

                if (!(x >= bounds.minX && x < bounds.maxX && y >= bounds.minY && y < bounds.maxY && z >= bounds.minZ && z < bounds.maxZ)) {
                    if (bounds.maxY - by >= 1.0) {
                        y += 1;

                        continue;
                    } else break;
                }

                y += step;
            }

            if (tries < maxTries)
                Particles.add(level, particle, x, y + 0.1, z, 0, 0, 0);
        }
    }

    public static void createLine(ParticleOptions particle, World level, Vec3 start, Vec3 end, int amount, Vec3 motion) {
        Vec3 delta = end.subtract(start);
        Vec3 dir = delta.normalize();

        for (int i = 0; i < amount; ++i) {
            double progress = i * delta.length() / amount;

            Particles.add(level, particle, start.x + dir.x * progress, start.y + dir.y * progress,
                    start.z + dir.z * progress, motion.x, motion.y, motion.z);
        }
    }

    public static void createLightning(World level, Vec3 start, Vec3 end, int minSegments, double segmentsPerBlock, double jitter, double particlesPerBlock, double motionScale, ParticleOptions particle) {
        if (!level.isRemote)
            return;

        var random = level.rand;
        var distance = start.distanceTo(end);
        var segments = Math.max(minSegments, (int) (distance * segmentsPerBlock));
        var previousPoint = start;

        for (var i = 1; i <= segments; i++) {
            var t = (double) i / segments;
            var nextPoint = start.add(end.subtract(start).scale(t));

            if (i < segments) {
                nextPoint = nextPoint.add(
                        (random.nextDouble() * 2D - 1D) * jitter,
                        (random.nextDouble() * 2D - 1D) * jitter,
                        (random.nextDouble() * 2D - 1D) * jitter
                );
            }
            var motion = new Vec3(
                    (random.nextDouble() * 2D - 1D) * motionScale,
                    (random.nextDouble() * 2D - 1D) * motionScale,
                    (random.nextDouble() * 2D - 1D) * motionScale
            );
            var amount = Math.max(1, (int) Math.ceil(previousPoint.distanceTo(nextPoint) * particlesPerBlock));

            createLine(particle, level, previousPoint, nextPoint, amount, motion);

            previousPoint = nextPoint;
        }
    }
}
