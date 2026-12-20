package it.hurts.sskirillss.relics.entities;

import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.utils.WorldUtils;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import it.hurts.sskirillss.relics.utils.mc.Particles;
import it.hurts.sskirillss.relics.utils.mc.DamageSources;
import it.hurts.sskirillss.relics.entities.compat.ModernEntity;
import it.hurts.sskirillss.relics.client.particles.GhostlyFogParticle;
import it.hurts.sskirillss.relics.init.RelicsItems;
import it.hurts.sskirillss.relics.init.RelicsMobEffects;
import it.hurts.sskirillss.relics.items.relics.back.GhostlyMantleItem;
import it.hurts.sskirillss.relics.utils.EntityUtils;
import it.hurts.sskirillss.relics.utils.MathUtils;
import it.hurts.sskirillss.relics.utils.TargetingUtils;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.nbt.NBTTagCompound;
import it.hurts.sskirillss.relics.entities.compat.EntityDataAccessor;
import it.hurts.sskirillss.relics.entities.compat.EntityDataSerializers;
import it.hurts.sskirillss.relics.entities.compat.SynchedEntityData;
import net.minecraft.world.WorldServer;
import net.minecraft.potion.PotionEffect;
import net.minecraft.entity.Entity;
import it.hurts.sskirillss.relics.entities.compat.EntityType;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GhostlyFogEntity extends ModernEntity {
    public static final int PARTICLE_MIN_LIFETIME = 55;
    public static final int PARTICLE_RANDOM_LIFETIME_BOUND = 35;

    private static final Map<String, Long> LAST_EXPOSURE_TICK = new HashMap<>();
    private static long lastExposureCleanupTick = Long.MIN_VALUE;

    private static final EntityDataAccessor<Integer> OWNER_ID = SynchedEntityData.defineId(GhostlyFogEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LIFETIME = SynchedEntityData.defineId(GhostlyFogEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(GhostlyFogEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> AIR_DRAIN = SynchedEntityData.defineId(GhostlyFogEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SUFFOCATION_DAMAGE = SynchedEntityData.defineId(GhostlyFogEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> TREMOR_TICKS = SynchedEntityData.defineId(GhostlyFogEntity.class, EntityDataSerializers.INT);

    @Nullable
    private UUID ownerUuid;

    @Getter
    @Setter
    private ItemStack stack = null;

    public GhostlyFogEntity(World world) {

        this(RelicsEntities.GHOSTLY_FOG.get(), world);

    }


    public GhostlyFogEntity(EntityType<? extends GhostlyFogEntity> type, World level) {
        super(type, level);

        this.noClip = true;
    }

    public void setOwner(EntityLivingBase owner) {
        this.ownerUuid = owner.getUniqueID();
        this.entityData().set(OWNER_ID, owner.getEntityId());
    }

    @Nullable
    public EntityLivingBase getOwner() {
        var ownerId = this.entityData().get(OWNER_ID);
        var entity = ownerId >= 0 ? this.worldObj.getEntityByID(ownerId) : null;

        if (entity instanceof EntityLivingBase owner) {
            if (!this.worldObj.isRemote)
                this.ownerUuid = owner.getUniqueID();

            return owner;
        }

        if (this.worldObj.isRemote || this.ownerUuid == null || !(this.worldObj instanceof WorldServer serverLevel))
            return null;

        var uuidEntity = WorldUtils.getEntityByUUID(serverLevel, this.ownerUuid);

        if (uuidEntity instanceof EntityLivingBase owner) {
            this.entityData().set(OWNER_ID, owner.getEntityId());

            return owner;
        }

        return null;
    }

    public void setLifetime(int lifetime) {
        this.entityData().set(LIFETIME, Math.max(1, lifetime));
    }

    public int getLifetime() {
        return this.entityData().get(LIFETIME);
    }

    public void setRadius(float radius) {
        this.entityData().set(RADIUS, Math.max(0.1F, radius));
    }

    public float getRadius() {
        return this.entityData().get(RADIUS);
    }

    public void setAirDrain(int airDrain) {
        this.entityData().set(AIR_DRAIN, Math.max(0, airDrain));
    }

    public int getAirDrain() {
        return this.entityData().get(AIR_DRAIN);
    }

    public void setSuffocationDamage(float suffocationDamage) {
        this.entityData().set(SUFFOCATION_DAMAGE, Math.max(0F, suffocationDamage));
    }

    public float getSuffocationDamage() {
        return this.entityData().get(SUFFOCATION_DAMAGE);
    }

    public void setTremorTicks(int tremorTicks) {
        this.entityData().set(TREMOR_TICKS, Math.max(0, tremorTicks));
    }

    public int getTremorTicks() {
        return this.entityData().get(TREMOR_TICKS);
    }

    @Override
    public void tick() {
        super.tick();

        this.setDeltaMovement(0D, 0D, 0D);

        if (this.worldObj.isRemote) {
            if (this.getLifetime() - this.ticksExisted > 1) {
                var random = this.rand;
                var radius = this.getRadius();

                var x = this.getX() + MathUtils.randomFloat(random) * radius;
                var z = this.getZ() + MathUtils.randomFloat(random) * radius;

                Particles.add(this.worldObj, new GhostlyFogParticle.Options(this.getLifetime() - this.ticksExisted - 1),
                        x,
                        this.getY() + random.nextDouble() * 2,
                        z,
                        MathUtils.randomFloat(random) * 0.01F,
                        -0.025F,
                        MathUtils.randomFloat(random) * 0.01F);
            }

            return;
        }

        if (this.ticksExisted > this.getLifetime()) {
            this.discard();

            return;
        }

        var owner = this.getOwner();
        var radius = this.getRadius();
        var gameTime = this.worldObj.getTotalWorldTime();

        if (lastExposureCleanupTick != gameTime && gameTime % 200L == 0L) {
            lastExposureCleanupTick = gameTime;

            LAST_EXPOSURE_TICK.values().removeIf(tick -> tick < gameTime - 200L);
        }

        for (var target : WorldUtils.getEntitiesOfClass(this.worldObj, EntityLivingBase.class, this.boundingBox.expand(radius, radius, radius),
                entity -> entity != owner && entity.isEntityAlive() && TargetingUtils.canHarm(owner, entity, this.getStack(), "fog"))) {
            EntityUtils.persistentData(target).setFloat(GhostlyMantleItem.FOG_SUFFOCATION_DAMAGE_TAG, this.getSuffocationDamage());
            EntityUtils.persistentData(target).setLong(GhostlyMantleItem.FOG_SUFFOCATION_UNTIL_TAG, this.worldObj.getTotalWorldTime() + 5L);

            // 1.7.10 sets a living entity's air back to 300 every tick it is out of water, so the fog keeps its own count,
            // with the modern regain of 4 a tick. To be checked in game.
            var fogAir = drainFogAir(target, this.getAirDrain(), gameTime);

            if (this.getTremorTicks() > 0)
                TargetingUtils.addHarmfulEffect(target, Effects.instance(RelicsMobEffects.TREMOR, this.getTremorTicks(), 0, false, false), owner, this.getStack(), "fog");

            if (fogAir <= -20 && this.ticksExisted % 20 == 0)
                target.attackEntityFrom(DamageSources.inWall(), 1F);

            if (owner == null)
                continue;

            var key = owner.getUniqueID().toString() + ":" + target.getUniqueID().toString();

            if (LAST_EXPOSURE_TICK.getOrDefault(key, Long.MIN_VALUE) == gameTime)
                continue;

            LAST_EXPOSURE_TICK.put(key, gameTime);

            for (var stack : EntityUtils.findEquippedCurios(owner, RelicsItems.GHOSTLY_MANTLE.get())) {
                var relic = (GhostlyMantleItem) stack.getItem();
                var ability = relic.getRelicData(owner, stack).getAbilitiesData().getAbilityData("fog");

                if (!ability.canPlayerUse(owner))
                    continue;

                ability.getStatisticData().getMetricData("fog_exposure").addValue(1D / 20D);
                relic.getRelicData(owner, stack).getLevelingData().addExperience("fog", "fog_exposure", 1D / 20D);

                break;
            }
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER_ID, -1);
        builder.define(LIFETIME, 100);
        builder.define(RADIUS, 1.2F);
        builder.define(AIR_DRAIN, 2);
        builder.define(SUFFOCATION_DAMAGE, 0F);
        builder.define(TREMOR_TICKS, 0);
    }

    @Override
    protected void readAdditionalSaveData(NBTTagCompound tag) {
        this.setLifetime(tag.getInteger("lifetime"));
        this.setRadius(tag.getFloat("radius"));
        this.setAirDrain(tag.getInteger("airDrain"));
        this.setSuffocationDamage(tag.getFloat("suffocationDamage"));
        this.setTremorTicks(tag.getInteger("tremorTicks"));

        if (tag.hasKey("owner"))
            this.ownerUuid = UUID.fromString(tag.getString("owner"));

        this.setStack(ItemStack.loadItemStackFromNBT(tag.getCompoundTag("stack")));
    }

    @Override
    protected void addAdditionalSaveData(NBTTagCompound tag) {
        tag.setInteger("lifetime", this.getLifetime());
        tag.setFloat("radius", this.getRadius());
        tag.setInteger("airDrain", this.getAirDrain());
        tag.setFloat("suffocationDamage", this.getSuffocationDamage());
        tag.setInteger("tremorTicks", this.getTremorTicks());

        if (this.ownerUuid != null)
            tag.setString("owner", String.valueOf(this.ownerUuid));

        if (this.getStack() != null)
            tag.setTag("stack", this.getStack().writeToNBT(new NBTTagCompound()));
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    private static final String FOG_AIR_TAG = "relics:ghostly_fog_air";
    private static final String FOG_AIR_TICK_TAG = "relics:ghostly_fog_air_tick";

    private static int drainFogAir(EntityLivingBase target, int drain, long gameTime) {
        var data = EntityUtils.persistentData(target);
        var air = data.hasKey(FOG_AIR_TAG) ? data.getInteger(FOG_AIR_TAG) : 300;
        var last = data.getLong(FOG_AIR_TICK_TAG);

        // Upstream: every cloud drains each tick, and vanilla gives 4 back each tick out of water. So the first cloud
        // of a tick adds the 4 a tick since the last one (this tick's included), and every cloud then drains.
        if (last != gameTime)
            air = (int) Math.min(300L, air + 4L * Math.min(gameTime - last, 300L));

        air = Math.max(-20, air - Math.max(0, drain));

        data.setInteger(FOG_AIR_TAG, air);
        data.setLong(FOG_AIR_TICK_TAG, gameTime);

        return air;
    }
}
