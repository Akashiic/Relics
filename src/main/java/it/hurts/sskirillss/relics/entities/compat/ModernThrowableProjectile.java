package it.hurts.sskirillss.relics.entities.compat;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import java.util.UUID;

/**
 * Base for upstream {@code ThrowableProjectile}s, over 1.7.10's {@link EntityThrowable}: an owner of any kind (saved by
 * UUID, sent to clients with the spawn), {@link #onHit}/{@link #onHitEntity}/{@link #onHitBlock} from
 * {@code onImpact}, {@link #getDefaultGravity()}, {@link #shoot} and the modern lifecycle of {@link ModernEntity}.
 */
public abstract class ModernThrowableProjectile extends EntityThrowable implements ModernEntityApi, IEntityAdditionalSpawnData {
    /**
     * Modern {@code Entity.random}: the same generator as 1.7.10's {@code rand}.
     */
    protected final java.util.Random random = this.rand;

    /**
     * Upstream's {@code onRemovedFromLevel} with a destroying removal reason: the entity was killed or discarded, not
     * unloaded (1.7.10 unloads without {@link #setDead}). Runs once, on both sides.
     */
    protected void onDestroyed() {
    }

    @Override
    public void setDead() {
        var wasDead = this.isDead;

        super.setDead();

        if (!wasDead)
            this.onDestroyed();
    }

    protected EntityType<?> type;
    private SynchedEntityData syncedData;
    private boolean noGravity;

    private UUID ownerId;
    private Entity cachedOwner;
    private int ownerNetworkId = -1;

    protected ModernThrowableProjectile(EntityType<?> type, World world) {
        super(world);

        this.type = type;

        if (type != null)
            setSize(type.getWidth(), type.getHeight());
    }

    @Override
    public Entity self() {
        return this;
    }

    public EntityType<?> getType() {
        return type;
    }

    @Override
    protected final void entityInit() {
        defineSynchedData(new SynchedEntityData.Builder(this));
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    public SynchedEntityData entityData() {
        if (syncedData == null)
            syncedData = new SynchedEntityData(this);

        return syncedData;
    }

    // ----------------------------------------------------------------------------------------------------- owner

    public void setOwner(Entity owner) {
        this.cachedOwner = owner;
        this.ownerId = owner == null ? null : owner.getUniqueID();
        this.ownerNetworkId = owner == null ? -1 : owner.getEntityId();
    }

    /**
     * Modern {@code Projectile#ownedBy}: whether {@code entity} threw this.
     */
    public boolean ownedBy(Entity entity) {
        return entity != null && (ownerId != null ? ownerId.equals(entity.getUniqueID()) : entity == cachedOwner);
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

        if (ownerId != null) {
            for (Object object : worldObj.loadedEntityList) {
                var entity = (Entity) object;

                if (ownerId.equals(entity.getUniqueID())) {
                    cachedOwner = entity;

                    return entity;
                }
            }
        }

        return null;
    }

    @Override
    public EntityLivingBase getThrower() {
        return getOwner() instanceof EntityLivingBase living ? living : super.getThrower();
    }

    // ------------------------------------------------------------------------------------------------ lifecycle

    @Override
    public void onUpdate() {
        tick();
    }

    public void tick() {
        super.onUpdate();
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        onHit(HitResult.of(hit));
    }

    protected void onHit(HitResult result) {
        if (result instanceof EntityHitResult entityResult)
            onHitEntity(entityResult);
        else if (result instanceof BlockHitResult blockResult && result.getType() == HitResult.Type.BLOCK)
            onHitBlock(blockResult);
    }

    protected void onHitEntity(EntityHitResult result) {
    }

    protected void onHitBlock(BlockHitResult result) {
    }

    @Override
    protected float getGravityVelocity() {
        return noGravity ? 0F : (float) getDefaultGravity();
    }

    protected double getDefaultGravity() {
        return 0.03D;
    }

    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        setThrowableHeading(x, y, z, velocity, inaccuracy);
    }

    /**
     * Modern {@code Projectile#shootFromRotation}.
     */
    public void shootFromRotation(Entity shooter, float xRot, float yRot, float zOffset, float velocity, float inaccuracy) {
        float rad = (float) Math.PI / 180F;
        float x = -net.minecraft.util.MathHelper.sin(yRot * rad) * net.minecraft.util.MathHelper.cos(xRot * rad);
        float y = -net.minecraft.util.MathHelper.sin((xRot + zOffset) * rad);
        float z = net.minecraft.util.MathHelper.cos(yRot * rad) * net.minecraft.util.MathHelper.cos(xRot * rad);

        shoot(x, y, z, velocity, inaccuracy);

        motionX += shooter.motionX;
        motionZ += shooter.motionZ;

        if (!shooter.onGround)
            motionY += shooter.motionY;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return hurt(source, amount);
    }

    public boolean hurt(DamageSource source, float amount) {
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public boolean canBeCollidedWith() {
        return isPickable();
    }

    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushedByWater() {
        return isPushedByFluid();
    }

    public boolean isPushedByFluid() {
        return true;
    }

    public boolean isNoGravity() {
        return noGravity;
    }

    public void setNoGravity(boolean noGravity) {
        this.noGravity = noGravity;
    }

    // --------------------------------------------------------------------------------------------- persistence

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);

        noGravity = tag.getBoolean("NoGravity");

        if (tag.hasKey("OwnerMost"))
            ownerId = new UUID(tag.getLong("OwnerMost"), tag.getLong("OwnerLeast"));

        readAdditionalSaveData(tag);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);

        tag.setBoolean("NoGravity", noGravity);

        if (ownerId != null) {
            tag.setLong("OwnerMost", ownerId.getMostSignificantBits());
            tag.setLong("OwnerLeast", ownerId.getLeastSignificantBits());
        }

        addAdditionalSaveData(tag);
    }

    protected void readAdditionalSaveData(NBTTagCompound tag) {
    }

    protected void addAdditionalSaveData(NBTTagCompound tag) {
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
