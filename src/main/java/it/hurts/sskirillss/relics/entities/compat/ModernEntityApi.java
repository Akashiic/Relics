package it.hurts.sskirillss.relics.entities.compat;

import it.hurts.sskirillss.relics.utils.mc.BlockPos;
import it.hurts.sskirillss.relics.utils.mc.SoundEvent;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import java.util.Random;

/**
 * The modern entity methods upstream entities call on themselves, implemented over 1.7.10 fields. Shared by
 * {@link ModernEntity} and {@link ModernThrowableProjectile}.
 */
public interface ModernEntityApi {
    Entity self();

    default World level() {
        return self().worldObj;
    }

    default int getId() {
        return self().getEntityId();
    }

    default Vec3 position() {
        return Vec3.position(self());
    }

    default Vec3 getPosition(float partialTicks) {
        return Vec3.position(self(), partialTicks);
    }

    default Vec3 getEyePosition() {
        return Vec3.eyePosition(self());
    }

    default Vec3 getDeltaMovement() {
        return Vec3.deltaMovement(self());
    }

    default void setDeltaMovement(Vec3 motion) {
        Vec3.setDeltaMovement(self(), motion);
    }

    default void setDeltaMovement(double x, double y, double z) {
        Vec3.setDeltaMovement(self(), new Vec3(x, y, z));
    }

    default void addDeltaMovement(Vec3 motion) {
        Vec3.addDeltaMovement(self(), motion);
    }

    default double getX() {
        return self().posX;
    }

    default double getY() {
        return self().posY;
    }

    default double getZ() {
        return self().posZ;
    }

    default double getY(double scale) {
        return self().boundingBox.minY + self().height * scale;
    }

    default double getEyeY() {
        return self().boundingBox.minY + self().getEyeHeight();
    }

    default void setPos(double x, double y, double z) {
        self().setPosition(x, y, z);
    }

    default void setPos(Vec3 position) {
        self().setPosition(position.x, position.y, position.z);
    }

    default float getBbWidth() {
        return self().width;
    }

    default float getBbHeight() {
        return self().height;
    }

    default BlockPos blockPosition() {
        return BlockPos.of(self());
    }

    default AxisAlignedBB getBoundingBox() {
        return self().boundingBox;
    }

    default void discard() {
        self().setDead();
    }

    default boolean isRemoved() {
        return self().isDead;
    }

    default boolean isAlive() {
        return self().isEntityAlive();
    }

    default Random getRandom() {
        return self().worldObj != null ? self().worldObj.rand : new Random();
    }

    default boolean isOnFire() {
        return self().isBurning();
    }

    default float distanceTo(Entity other) {
        return self().getDistanceToEntity(other);
    }

    default double distanceToSqr(Entity other) {
        return self().getDistanceSqToEntity(other);
    }

    default double distanceToSqr(Vec3 position) {
        return self().getDistanceSq(position.x, position.y, position.z);
    }

    default void playSound(SoundEvent sound, float volume, float pitch) {
        sound.playAt(self(), volume, pitch);
    }

    default void move(MoverType type, Vec3 motion) {
        self().moveEntity(motion.x, motion.y, motion.z);
    }

    default float getYRot() {
        return self().rotationYaw;
    }

    default float getXRot() {
        return self().rotationPitch;
    }

    default void setYRot(float yaw) {
        self().rotationYaw = yaw;
    }

    default void setXRot(float pitch) {
        self().rotationPitch = pitch;
    }

    default String getStringUUID() {
        return self().getUniqueID().toString();
    }

    default java.util.UUID getUUID() {
        return self().getUniqueID();
    }

    default boolean onGround() {
        return self().onGround;
    }

    default boolean isInWater() {
        return self().isInWater();
    }
}
