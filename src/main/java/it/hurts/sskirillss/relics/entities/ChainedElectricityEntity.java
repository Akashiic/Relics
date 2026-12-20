package it.hurts.sskirillss.relics.entities;

import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.utils.WorldUtils;
import it.hurts.sskirillss.relics.utils.mc.DamageSources;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.api.relics.abilities.targeting.SelectorType;
import it.hurts.sskirillss.relics.utils.FlawlessUtils;
import it.hurts.sskirillss.relics.utils.ParticleUtils;
import it.hurts.sskirillss.relics.utils.TargetingUtils;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.nbt.NBTTagCompound;
import it.hurts.sskirillss.relics.entities.compat.EntityDataAccessor;
import it.hurts.sskirillss.relics.entities.compat.EntityDataSerializers;
import it.hurts.sskirillss.relics.entities.compat.SynchedEntityData;
import net.minecraft.world.WorldServer;
import it.hurts.sskirillss.relics.entities.compat.EntityType;
import net.minecraft.entity.EntityLivingBase;
import it.hurts.sskirillss.relics.entities.compat.ModernThrowableProjectile;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.util.AxisAlignedBB;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.util.UUID;

public class ChainedElectricityEntity extends ModernThrowableProjectile {
    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(ChainedElectricityEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> LIFETIME = SynchedEntityData.defineId(ChainedElectricityEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FLAWLESS = SynchedEntityData.defineId(ChainedElectricityEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> PREVIOUS_ENTITY_ID = SynchedEntityData.defineId(ChainedElectricityEntity.class, EntityDataSerializers.INT);

    @Getter
    @Setter
    private ItemStack stack = null;
    @Getter
    @Setter
    private long lastTrailTick;
    @Nullable
    private UUID previousEntityUuid;

    public ChainedElectricityEntity(World world) {

        this(RelicsEntities.KINETIC_ELECTRICITY.get(), world);

    }


    public ChainedElectricityEntity(EntityType<? extends ChainedElectricityEntity> type, World level) {
        super(type, level);
    }

    public void setDamage(float damage) {
        this.entityData().set(DAMAGE, damage);
    }

    public float getDamage() {
        return this.entityData().get(DAMAGE);
    }

    public void setLifetime(int lifetime) {
        this.entityData().set(LIFETIME, lifetime);
    }

    public int getLifetime() {
        return this.entityData().get(LIFETIME);
    }

    public void setFlawless(boolean flawless) {
        this.entityData().set(FLAWLESS, flawless);
    }

    public boolean isFlawless() {
        return this.entityData().get(FLAWLESS);
    }

    public void setPreviousEntityId(int entityId) {
        this.entityData().set(PREVIOUS_ENTITY_ID, entityId);

        if (entityId < 0) {
            this.previousEntityUuid = null;
            return;
        }

        var previous = this.worldObj.getEntityByID(entityId);

        if (previous != null)
            this.previousEntityUuid = previous.getUniqueID();
    }

    public void setPreviousEntity(ChainedElectricityEntity previous) {
        this.entityData().set(PREVIOUS_ENTITY_ID, previous.getId());
        this.previousEntityUuid = previous.getUUID();
    }

    public int getPreviousEntityId() {
        return this.entityData().get(PREVIOUS_ENTITY_ID);
    }

    @Nullable
    public ChainedElectricityEntity getPreviousEntity() {
        return this.resolvePreviousEntity(this.worldObj);
    }

    @Override
    public void tick() {
        super.tick();

        var level = this.worldObj;
        var segment = this.resolveChainSegment(level);

        if (segment != null && level.isRemote)
            this.spawnChainParticles(level, segment.start(), segment.end());

        if (segment != null && !level.isRemote)
            this.hurtEntitiesOnChain(level, segment.start(), segment.end());

        if (this.ticksExisted > this.getLifetime() * 20)
            this.discard();
    }

    @Nullable
    private ChainSegment resolveChainSegment(World level) {
        var previous = this.resolvePreviousEntity(level);

        if (previous == null)
            return null;

        var start = this.position().add(0, this.getBbHeight() * 0.5F, 0);
        var end = Vec3.position(previous).add(0, previous.getBbHeight() * 0.5F, 0);
        var distanceSqr = start.distanceToSqr(end);

        if (distanceSqr < 0.01D || distanceSqr > 100D)
            return null;

        return new ChainSegment(start, end);
    }

    @Nullable
    private ChainedElectricityEntity resolvePreviousEntity(World level) {
        var previousId = this.getPreviousEntityId();

        if (previousId >= 0) {
            var previousRawById = level.getEntityByID(previousId);

            if (previousRawById instanceof ChainedElectricityEntity previous && previous.isAlive()) {
                if (!level.isRemote)
                    this.previousEntityUuid = previous.getUUID();

                return previous;
            }
        }

        if (level.isRemote || this.previousEntityUuid == null || !(level instanceof WorldServer serverLevel))
            return null;

        var previousRawByUuid = WorldUtils.getEntityByUUID(serverLevel, this.previousEntityUuid);

        if (!(previousRawByUuid instanceof ChainedElectricityEntity previous) || !previous.isAlive())
            return null;

        this.entityData().set(PREVIOUS_ENTITY_ID, previous.getId());

        return previous;
    }

    private void hurtEntitiesOnChain(World level, Vec3 start, Vec3 end) {
        var damage = this.getDamage();
        var stack = this.getStack();

        if (damage <= 0F)
            return;

        var radius = 0.35D;

        var owner = this.getOwner();
        var segmentBox = AxisAlignedBB.getBoundingBox(
                Math.min(start.x, end.x) - radius,
                Math.min(start.y, end.y) - radius,
                Math.min(start.z, end.z) - radius,
                Math.max(start.x, end.x) + radius,
                Math.max(start.y, end.y) + radius,
                Math.max(start.z, end.z) + radius
        );

        for (var target : WorldUtils.getEntitiesOfClass(level, EntityLivingBase.class, segmentBox, entity -> entity != owner)) {
            if (target.boundingBox.expand(0.1D, 0.1D, 0.1D).calculateIntercept(start.toVanilla(), end.toVanilla()) == null)
                continue;

            if (stack != null && stack.getItem() instanceof IRelicItem relic) {
                var source = owner instanceof EntityLivingBase living ? living : target;
                var synergy = relic.getRelicData(source, stack).getAbilitiesData().getSynergyData("electricity");

                if (synergy == null || !TargetingUtils.canAffect(owner, target, synergy, SelectorType.HARMFUL))
                    continue;
            }

            target.attackEntityFrom(DamageSources.thrown(this, owner), damage);
        }
    }

    private void spawnChainParticles(World level, Vec3 start, Vec3 end) {
        var random = level.rand;
        var color = FlawlessUtils.getColor(this.isFlawless(), new Color(120 + random.nextInt(50), 190 + random.nextInt(50), 255));
        var particle = ParticleUtils.constructSimpleSpark(color, 0.2F + random.nextFloat() * 0.1F, 3, 0.85F);

        ParticleUtils.createLightning(level, start, end, 3, 3D, 0.25D, 14D, 0.005D, particle);
    }

    private record ChainSegment(Vec3 start, Vec3 end) {
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DAMAGE, 1F);
        builder.define(LIFETIME, 1);
        builder.define(FLAWLESS, false);
        builder.define(PREVIOUS_ENTITY_ID, -1);
    }

    @Override
    public void addAdditionalSaveData(NBTTagCompound tag) {
        super.addAdditionalSaveData(tag);

        tag.setFloat("damage", this.getDamage());
        tag.setInteger("lifetime", this.getLifetime());
        tag.setBoolean("flawless", this.isFlawless());
        if (this.getStack() != null)
            tag.setTag("stack", this.getStack().writeToNBT(new NBTTagCompound()));

        if (this.previousEntityUuid != null)
            tag.setString("previousEntityUuid", String.valueOf(this.previousEntityUuid));
    }

    @Override
    public void readAdditionalSaveData(NBTTagCompound tag) {
        super.readAdditionalSaveData(tag);

        this.setDamage(tag.getFloat("damage"));
        this.setLifetime(tag.getInteger("lifetime"));
        this.setFlawless(tag.getBoolean("flawless"));
        this.setStack(ItemStack.loadItemStackFromNBT(tag.getCompoundTag("stack")));
        this.entityData().set(PREVIOUS_ENTITY_ID, -1);
        this.previousEntityUuid = tag.hasKey("previousEntityUuid") ? UUID.fromString(tag.getString("previousEntityUuid")) : null;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    protected double getDefaultGravity() {
        return 0D;
    }
}
