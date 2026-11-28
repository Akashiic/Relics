package it.hurts.sskirillss.relics.entities.compat;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/**
 * Base for upstream entities that extend {@code Entity}: the modern lifecycle ({@link #tick()},
 * {@link #defineSynchedData}, {@link #addAdditionalSaveData}/{@link #readAdditionalSaveData}, {@link #hurt},
 * {@link #isPickable()}, {@link #isPushedByFluid()}) mapped onto 1.7.10's. Subclasses also declare a public
 * {@code (World)} constructor, which 1.7.10 uses to load and spawn them.
 */
public abstract class ModernEntity extends Entity implements ModernEntityApi, IEntityAdditionalSpawnData {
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

    protected ModernEntity(EntityType<?> type, World world) {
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

    @Override
    public void onUpdate() {
        tick();
    }

    public void tick() {
        super.onUpdate();
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        noGravity = tag.getBoolean("NoGravity");

        readAdditionalSaveData(tag);
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setBoolean("NoGravity", noGravity);

        addAdditionalSaveData(tag);
    }

    protected void readAdditionalSaveData(NBTTagCompound tag) {
    }

    protected void addAdditionalSaveData(NBTTagCompound tag) {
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

    @Override
    public void writeSpawnData(ByteBuf buffer) {
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
    }
}
