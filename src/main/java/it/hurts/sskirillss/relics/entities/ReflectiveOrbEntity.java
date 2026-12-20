package it.hurts.sskirillss.relics.entities;

import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import it.hurts.sskirillss.relics.utils.mc.Particles;
import it.hurts.sskirillss.relics.utils.mc.BlockState;
import it.hurts.sskirillss.relics.utils.mc.DamageSources;
import it.hurts.sskirillss.relics.octolib.particle.trail.EntityTrailProvider;
import it.hurts.sskirillss.relics.init.RelicsMobEffects;
import it.hurts.sskirillss.relics.items.relics.necklace.ReflectiveNecklaceItem;
import it.hurts.sskirillss.relics.utils.MathUtils;
import it.hurts.sskirillss.relics.utils.ParticleUtils;
import it.hurts.sskirillss.relics.utils.TargetingUtils;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.nbt.NBTTagCompound;
import it.hurts.sskirillss.relics.entities.compat.EntityDataAccessor;
import it.hurts.sskirillss.relics.entities.compat.EntityDataSerializers;
import it.hurts.sskirillss.relics.entities.compat.SynchedEntityData;
import it.hurts.sskirillss.relics.client.compat.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.PotionEffect;
import it.hurts.sskirillss.relics.entities.compat.EntityType;
import net.minecraft.entity.EntityLivingBase;
import it.hurts.sskirillss.relics.entities.compat.ModernThrowableProjectile;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import it.hurts.sskirillss.relics.entities.compat.BlockHitResult;
import it.hurts.sskirillss.relics.entities.compat.EntityHitResult;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.joml.Vector3f;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ReflectiveOrbEntity extends ModernThrowableProjectile {
    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(ReflectiveOrbEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> TARGETED = SynchedEntityData.defineId(ReflectiveOrbEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Vector3f> TARGET = SynchedEntityData.defineId(ReflectiveOrbEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> LIFETIME = SynchedEntityData.defineId(ReflectiveOrbEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PIERCINGS = SynchedEntityData.defineId(ReflectiveOrbEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> STUN = SynchedEntityData.defineId(ReflectiveOrbEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> BOUNCES = SynchedEntityData.defineId(ReflectiveOrbEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FLAWLESS = SynchedEntityData.defineId(ReflectiveOrbEntity.class, EntityDataSerializers.BOOLEAN);

    @Getter
    @Setter
    private ItemStack stack = null;

    private boolean bounced = false;
    private boolean takeBounces = false;
    private boolean spawnBounceParticles = false;

    private List<String> impactedEntities = new ArrayList<>();

    public void setTarget(Vec3 target) {
        this.entityData().set(TARGET, target.toVector3f());
    }

    public Vec3 getTarget() {
        var target = this.entityData().get(TARGET);

        return new Vec3(target.x(), target.y(), target.z());
    }

    public void setLifetime(int lifetime) {
        this.entityData().set(LIFETIME, lifetime);
    }

    public int getLifetime() {
        return this.entityData().get(LIFETIME);
    }

    public void setTargeted(boolean targeted) {
        this.entityData().set(TARGETED, targeted);
    }

    public boolean isTargeted() {
        return this.entityData().get(TARGETED);
    }

    public void setDamage(float damage) {
        this.entityData().set(DAMAGE, damage);
    }

    public float getDamage() {
        return this.entityData().get(DAMAGE);
    }

    public void setPiercings(int remainingPierces) {
        this.entityData().set(PIERCINGS, remainingPierces);
    }

    public int getPiercings() {
        return this.entityData().get(PIERCINGS);
    }

    public void setStun(float stun) {
        this.entityData().set(STUN, stun);
    }

    public float getStun() {
        return this.entityData().get(STUN);
    }

    public void setBounces(int bounces) {
        this.entityData().set(BOUNCES, bounces);
    }

    public int getBounces() {
        return this.entityData().get(BOUNCES);
    }

    public void setFlawless(boolean flawless) {
        this.entityData().set(FLAWLESS, flawless);
    }

    public boolean isFlawless() {
        return this.entityData().get(FLAWLESS);
    }

    private static final int ARC_DURATION = 10;

    public ReflectiveOrbEntity(World world) {

        this(RelicsEntities.REFLECTIVE_ORB.get(), world);

    }


    public ReflectiveOrbEntity(EntityType<? extends ModernThrowableProjectile> type, World level) {
        super(type, level);
    }

    @Override
    public void tick() {
        var cachedMotion = this.getDeltaMovement();

        super.tick();

        this.noClip = this.ticksExisted <= ARC_DURATION;

        var level = this.worldObj;
        var isTargeted = this.isTargeted();
        var target = this.getTarget();
        var position = this.position();
        var semiTarget = this.getOwner() == null ? target : Vec3.position(this.getOwner());

        var maxDistance = ReflectiveNecklaceItem.ORB_SEARCH_RADIUS;
        var normal = position.subtract(semiTarget).normalize();
        var origin = semiTarget.add(normal.scale(maxDistance));

        if (this.ticksExisted >= (this.getLifetime() + (isTargeted ? 100 : 0))) {
            this.discard();

            return;
        }

        if (target.equals(Vec3.ZERO)) {
            if (this.ticksExisted < ARC_DURATION) {
                var damp = 1D - this.ticksExisted / (double) ARC_DURATION;

                this.setDeltaMovement(new Vec3(cachedMotion.x() * damp, 0.25D + this.rand.nextFloat() * 0.25D, cachedMotion.z() * damp));
            } else
                this.setDeltaMovement(this.getDeltaMovement().scale(0.9F));
        } else if (!isTargeted) {
            this.setTargeted(true);

            this.setDeltaMovement(target.subtract(position).normalize().scale(1.5F));
        } else {
            if (!bounced)
                this.setDeltaMovement(cachedMotion);

            if (position.distanceTo(semiTarget) >= maxDistance)
                if (this.bounce(normal, origin))
                    this.spawnBounceParticles = true;
        }

        if (level.isRemote) {
            var random = level.rand;

            Particles.add(level, ParticleUtils.constructSimpleSpark(this.isFlawless() ? new Color(200 + random.nextInt(50), 150 + random.nextInt(50), 0) : new Color(50 + random.nextInt(100), random.nextInt(100), 255), 0.1F + (random.nextFloat() * 0.15F), 15, 0.9F), this.getX(), this.getY() + this.getBbHeight() / 2F, this.getZ(), MathUtils.randomFloat(random) * 0.05F, MathUtils.randomFloat(random) * 0.05F, MathUtils.randomFloat(random) * 0.05F);
        }

        if (this.takeBounces && position.distanceTo(semiTarget) < maxDistance) {
            this.setBounces(this.getBounces() - 1);

            this.takeBounces = false;

            if (stack != null && stack.getItem() instanceof ReflectiveNecklaceItem relic && this.getOwner() instanceof EntityLivingBase owner)
                relic.getRelicData(owner, stack).getAbilitiesData().getAbilityData("reflection").getStatisticData().getMetricData("total_bounces").addValue(1);

            if (this.spawnBounceParticles) {
                var up = Math.abs(normal.y) < 0.99 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0);

                var axis1 = normal.cross(up).normalize();
                var axis2 = normal.cross(axis1).normalize();

                var segments = 6;
                var radius = 1D;

                var directions = new Vec3[segments];

                for (var i = 0; i < segments; i++) {
                    var angle = 2 * Math.PI * i / segments;

                    directions[i] = axis1.scale(Math.cos(angle) * radius).add(axis2.scale(Math.sin(angle) * radius));
                }

                var fillStep = 0.25;
                var shatterSpeed = 0.075F;

                for (var i = 0; i < segments; i++) {
                    var edge1 = directions[i];
                    var edge2 = directions[(i + 1) % segments];

                    for (var t = 0.0; t <= 1.0; t += fillStep) {
                        for (var u = 0.0; u <= 1.0 - t; u += fillStep) {
                            var point = origin.add(edge1.scale(t)).add(edge2.scale(u));
                            var shardDir = point.subtract(origin).normalize();

                            var vx = (float) (shardDir.x * shatterSpeed);
                            var vy = (float) (shardDir.y * shatterSpeed);
                            var vz = (float) (shardDir.z * shatterSpeed);

                            Particles.add(this.worldObj, ParticleUtils.constructSimpleSpark(this.isFlawless() ? new Color(200 + rand.nextInt(50), 150 + rand.nextInt(50), 0) : new Color(50 + rand.nextInt(100), rand.nextInt(100), 255), 0.35F, 40, 0.9F), true, point.x, point.y, point.z, vx, vy, vz);
                        }
                    }
                }

                this.spawnBounceParticles = false;
            }
        }

        this.bounced = false;
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        var pos = result.getBlockPos();
        var level = this.worldObj;

        if (level.isRemote || this.noClip || bounced || !BlockState.of(level, pos).blocksMotion())
            return;

        var faceNormal = Vec3.atLowerCornerOf(result.getDirection().getNormal()).normalize();
        var hitLocation = result.getLocation();

        this.bounce(faceNormal, hitLocation);
    }

    public boolean bounce(Vec3 normal, Vec3 origin) {
        var bounces = this.getBounces();

        if (bounces <= 0) {
            this.discard();

            return false;
        }

        var motion = this.getDeltaMovement();
        var reflected = motion.subtract(normal.scale(2 * motion.dot(normal)));

        var halfWidth = this.getBbWidth() * 0.5D;
        var halfHeight = this.getBbHeight() * 0.5D;

        var eps = 1e-3;

        var pushDist = Math.abs(normal.x) * halfWidth + Math.abs(normal.y) * halfHeight + Math.abs(normal.z) * halfWidth + eps;

        var newPos = origin.add(normal.scale(pushDist));

        this.setPos(newPos.x, newPos.y, newPos.z);
        this.setDeltaMovement(reflected);

        this.bounced = true;
        this.takeBounces = true;

        return true;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (this.ticksExisted < ARC_DURATION || !(result.getEntity() instanceof EntityLivingBase entity) || this.impactedEntities.contains(entity.getUniqueID().toString())
                || (!(this.getOwner() instanceof EntityLivingBase owner) || entity.getUniqueID().toString().equals(owner.getUniqueID().toString()))
                || !TargetingUtils.canHarm(owner, entity, this.getStack(), "reflection"))
            return;

        entity.hurtResistantTime = 0;

        if (TargetingUtils.hurtEnemy(entity, DamageSources.thrown(owner, this), this.getDamage(), this.getStack(), "reflection")) {
            var stun = this.getStun();

            if (stun > 0)
                TargetingUtils.addHarmfulEffect(entity, Effects.instance(RelicsMobEffects.STUN, (int) (stun * 20), 0, false, false), owner, this.getStack(), "reflection");

            if (stack != null && stack.getItem() instanceof ReflectiveNecklaceItem relic) {
                relic.getRelicData(entity, stack).getAbilitiesData().getAbilityData("reflection").getStatisticData().getMetricData("total_damage").addValue(this.getDamage());

                if (stun > 0)
                    relic.getRelicData(entity, stack).getAbilitiesData().getAbilityData("reflection").getStatisticData().getMetricData("total_stun").addValue(stun);

                relic.getRelicData(entity, stack).getLevelingData().addExperience("reflection", "impact", 1);
            }
        }

        this.impactedEntities.add(entity.getUniqueID().toString());

        var remainingPierces = this.getPiercings();

        if (remainingPierces <= 0)
            this.discard();
        else
            this.setPiercings(remainingPierces - 1);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.worldObj.isRemote)
            return false;

        var owner = this.getOwner();
        var attacker = source.getEntity();

        if (owner != null && attacker != null && owner.getUniqueID().toString().equals(attacker.getUniqueID().toString()))
            return false;

        this.playSound(SoundEvents.SHULKER_BULLET_HURT, 1F, 1F);

        this.discard();

        return true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DAMAGE, 1F);
        builder.define(TARGETED, false);
        builder.define(TARGET, Vec3.ZERO.toVector3f());
        builder.define(LIFETIME, 0);
        builder.define(PIERCINGS, 0);
        builder.define(STUN, 0F);
        builder.define(BOUNCES, 0);
        builder.define(FLAWLESS, false);
    }

    @Override
    protected void addAdditionalSaveData(NBTTagCompound tag) {
        super.addAdditionalSaveData(tag);

        if (this.getStack() != null)
            tag.setTag("stack", this.getStack().writeToNBT(new NBTTagCompound()));
        tag.setFloat("damage", this.getDamage());
        tag.setBoolean("targeted", this.isTargeted());
        tag.setInteger("lifetime", this.getLifetime());
        tag.setInteger("piercings", this.getPiercings());
        tag.setInteger("bounces", this.getBounces());
        tag.setFloat("stun", this.getStun());
        tag.setBoolean("flawless", this.isFlawless());
    }

    @Override
    protected void readAdditionalSaveData(NBTTagCompound tag) {
        super.readAdditionalSaveData(tag);

        this.setStack(ItemStack.loadItemStackFromNBT(tag.getCompoundTag("stack")));
        this.setDamage(tag.getFloat("damage"));
        this.setTargeted(tag.getBoolean("targeted"));
        this.setLifetime(tag.getInteger("lifetime"));
        this.setPiercings(tag.getInteger("piercings"));
        this.setBounces(tag.getInteger("bounces"));
        this.setStun(tag.getFloat("stun"));
        this.setFlawless(tag.getBoolean("flawless"));
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isOnFire() {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    protected double getDefaultGravity() {
        return 0D;
    }

    @SideOnly(Side.CLIENT)
    public static class TrailProvider extends EntityTrailProvider<ReflectiveOrbEntity> {
        public TrailProvider(ReflectiveOrbEntity entity) {
            super(entity);
        }

        @Override
        public Vec3 getTrailPosition(float partialTicks) {
            return this.entity.getPosition(partialTicks).add(0D, this.entity.height / 2D, 0D);
        }

        @Override
        public int getTrailUpdateFrequency() {
            return 1;
        }

        @Override
        public boolean isTrailAlive() {
            return this.entity.isEntityAlive();
        }

        @Override
        public boolean isTrailGrowing() {
            return this.entity.ticksExisted > 0;
        }

        @Override
        public int getTrailMaxLength() {
            return 7;
        }

        @Override
        public int getTrailFadeInColor() {
            return entity.isFlawless() ? 0xFFFFFF00 : 0xFF8000FF;
        }

        @Override
        public int getTrailFadeOutColor() {
            return entity.isFlawless() ? 0x00FF0000 : 0x800000FF;
        }

        @Override
        public double getTrailScale() {
            return 0.15F;
        }
    }
}
