package it.hurts.sskirillss.relics.utils;

import it.hurts.sskirillss.relics.utils.mc.BlockPos;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import net.minecraft.entity.Entity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public class WorldUtils {
    public static List<BlockPos> getBlockSphere(BlockPos center, double radius) {
        List<BlockPos> sphere = new ArrayList<>((int) Math.pow(radius, 3));

        for (int i = -(int) radius; i <= radius; i++) {
            float r1 = Mth.sqrt((float) (radius * radius - i * i));

            for (int j = -(int) r1; j <= r1; j++) {
                float r2 = Mth.sqrt((float) (radius * radius - i * i - j * j));

                for (int k = -(int) r2; k <= r2; k++)
                    sphere.add(center.offset(i, j, k));
            }
        }

        return sphere;
    }

    /**
     * Y of the first solid block (or liquid surface) below {@code position}, within {@code iterations} blocks.
     */
    public static double getGroundHeight(Entity entity, Vec3 position, int iterations) {
        World level = entity.worldObj;

        MovingObjectPosition result = level.func_147447_a(position.toVanilla(), position.add(0, -iterations, 0).toVanilla(), true, false, false);

        if (result != null && result.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK)
            return result.hitVec.yCoord;

        return -level.getHeight();
    }

    public static int findSurfaceY(World level, int x, int z, int centerY, int maxOffset) {
        for (int dy = 0; dy <= maxOffset; dy++) {
            int y = centerY - dy;

            if (y < 0)
                break;

            if (!level.isAirBlock(x, y, z) && level.isAirBlock(x, y + 1, z))
                return y;
        }

        for (int dy = 1; dy <= maxOffset; dy++) {
            int y = centerY + dy;

            if (y > level.getHeight())
                break;

            if (!level.isAirBlock(x, y, z) && level.isAirBlock(x, y + 1, z))
                return y;
        }

        return centerY;
    }

    /**
     * Modern {@code ServerLevel#getEntity(UUID)}: a loaded entity with that UUID, or {@code null}.
     */
    public static net.minecraft.entity.Entity getEntityByUUID(World world, java.util.UUID uuid) {
        if (world == null || uuid == null)
            return null;

        for (Object object : world.loadedEntityList) {
            var entity = (net.minecraft.entity.Entity) object;

            if (uuid.equals(entity.getUniqueID()))
                return entity;
        }

        return null;
    }

    /**
     * Modern {@code level.getEntitiesOfClass(type, box[, predicate])}.
     */
    @SuppressWarnings("unchecked")
    public static <T extends net.minecraft.entity.Entity> java.util.List<T> getEntitiesOfClass(World world, Class<T> type, net.minecraft.util.AxisAlignedBB box,
                                                                                           java.util.function.Predicate<? super T> predicate) {
        var result = new java.util.ArrayList<T>();

        for (Object object : world.getEntitiesWithinAABB(type, box)) {
            var entity = (T) object;

            if (predicate == null || predicate.test(entity))
                result.add(entity);
        }

        return result;
    }

    public static <T extends net.minecraft.entity.Entity> java.util.List<T> getEntitiesOfClass(World world, Class<T> type, net.minecraft.util.AxisAlignedBB box) {
        return getEntitiesOfClass(world, type, box, null);
    }

    /**
     * Modern {@code level.playSound(null, pos, sound, source, volume, pitch)}: heard by everyone nearby (1.7.10 has no
     * sound categories).
     */
    public static void playSound(World world, BlockPos pos, it.hurts.sskirillss.relics.utils.mc.SoundEvent sound, float volume, float pitch) {
        sound.play(world, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, volume, pitch);
    }

    public static void playSound(World world, it.hurts.sskirillss.relics.utils.mc.Vec3 pos, it.hurts.sskirillss.relics.utils.mc.SoundEvent sound, float volume, float pitch) {
        sound.play(world, pos.x, pos.y, pos.z, volume, pitch);
    }

    public static void playSound(World world, double x, double y, double z, it.hurts.sskirillss.relics.utils.mc.SoundEvent sound, float volume, float pitch) {
        sound.play(world, x, y, z, volume, pitch);
    }

    /**
     * Modern {@code level.players()}.
     */
    @SuppressWarnings("unchecked")
    public static java.util.List<net.minecraft.entity.player.EntityPlayer> players(World world) {
        return (java.util.List<net.minecraft.entity.player.EntityPlayer>) world.playerEntities;
    }
}
