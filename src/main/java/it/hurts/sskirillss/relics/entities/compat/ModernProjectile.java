package it.hurts.sskirillss.relics.entities.compat;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.UUID;

/**
 * Base for upstream {@code Projectile}s that move themselves: a {@link ModernEntity} with an owner (saved by UUID,
 * sent to clients with the spawn).
 */
public abstract class ModernProjectile extends ModernEntity {
    private UUID ownerId;
    private Entity cachedOwner;
    private int ownerNetworkId = -1;

    protected ModernProjectile(EntityType<?> type, World world) {
        super(type, world);
    }

    public void setOwner(Entity owner) {
        this.cachedOwner = owner;
        this.ownerId = owner == null ? null : owner.getUniqueID();
        this.ownerNetworkId = owner == null ? -1 : owner.getEntityId();
    }

    public Entity getOwner() {
        if (cachedOwner != null && !cachedOwner.isDead)
            return cachedOwner;

        if (worldObj == null)
            return null;

        if (ownerNetworkId >= 0 && worldObj.isRemote) {
            cachedOwner = worldObj.getEntityByID(ownerNetworkId);

            return cachedOwner;
        }

        if (ownerId != null)
            cachedOwner = it.hurts.sskirillss.relics.utils.WorldUtils.getEntityByUUID(worldObj, ownerId);

        return cachedOwner;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        if (tag.hasKey("OwnerMost"))
            ownerId = new UUID(tag.getLong("OwnerMost"), tag.getLong("OwnerLeast"));

        super.readEntityFromNBT(tag);
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        if (ownerId != null) {
            tag.setLong("OwnerMost", ownerId.getMostSignificantBits());
            tag.setLong("OwnerLeast", ownerId.getLeastSignificantBits());
        }

        super.writeEntityToNBT(tag);
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        var owner = getOwner();

        buffer.writeInt(owner == null ? -1 : owner.getEntityId());
        buffer.writeDouble(motionX);
        buffer.writeDouble(motionY);
        buffer.writeDouble(motionZ);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        ownerNetworkId = buffer.readInt();
        motionX = buffer.readDouble();
        motionY = buffer.readDouble();
        motionZ = buffer.readDouble();
    }
}
