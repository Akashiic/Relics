package it.hurts.sskirillss.relics.entities.relic.midnight_mantle;

import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.utils.WorldUtils;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import it.hurts.sskirillss.relics.utils.mc.Particles;
import it.hurts.sskirillss.relics.utils.mc.DamageSources;
import it.hurts.sskirillss.relics.init.RelicsMobEffects;
import it.hurts.sskirillss.relics.items.relics.back.MidnightMantleItem;
import it.hurts.sskirillss.relics.utils.MathUtils;
import it.hurts.sskirillss.relics.utils.ParticleUtils;
import it.hurts.sskirillss.relics.utils.TargetingUtils;
import lombok.AllArgsConstructor;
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
import net.minecraft.util.AxisAlignedBB;
import it.hurts.sskirillss.relics.entities.compat.BlockHitResult;
import it.hurts.sskirillss.relics.utils.mc.Vec3;

import java.awt.*;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;

public class ConstellationStarEntity extends ModernThrowableProjectile {
    private static final EntityDataAccessor<Integer> LIFETIME = SynchedEntityData.defineId(ConstellationStarEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> TREMOR = SynchedEntityData.defineId(ConstellationStarEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> STUN = SynchedEntityData.defineId(ConstellationStarEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> CONSTELLATION_RADIUS = SynchedEntityData.defineId(ConstellationStarEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> EXPLOSION_RADIUS = SynchedEntityData.defineId(ConstellationStarEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(ConstellationStarEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<String> CONSTELLATION = SynchedEntityData.defineId(ConstellationStarEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> STUCK = SynchedEntityData.defineId(ConstellationStarEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> FLAWLESS = SynchedEntityData.defineId(ConstellationStarEntity.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<ItemStack> STACK = SynchedEntityData.defineId(ConstellationStarEntity.class, EntityDataSerializers.ITEM_STACK);

    public ItemStack getStack() {
        return this.entityData().get(STACK);
    }

    public void setStack(ItemStack stack) {
        this.entityData().set(STACK, stack);
    }

    public void setLifetime(int lifetime) {
        this.entityData().set(LIFETIME, lifetime);
    }

    public int getLifetime() {
        return this.entityData().get(LIFETIME);
    }

    public void setTremor(float tremor) {
        this.entityData().set(TREMOR, tremor);
    }

    public float getTremor() {
        return this.entityData().get(TREMOR);
    }

    public void setStun(float stun) {
        this.entityData().set(STUN, stun);
    }

    public float getStun() {
        return this.entityData().get(STUN);
    }

    public void setConstellationRadius(float radius) {
        this.entityData().set(CONSTELLATION_RADIUS, radius);
    }

    public float getConstellationRadius() {
        return this.entityData().get(CONSTELLATION_RADIUS);
    }

    public void setExplosionRadius(float radius) {
        this.entityData().set(EXPLOSION_RADIUS, radius);
    }

    public float getExplosionRadius() {
        return this.entityData().get(EXPLOSION_RADIUS);
    }

    public void setDamage(float damage) {
        this.entityData().set(DAMAGE, damage);
    }

    public float getDamage() {
        return this.entityData().get(DAMAGE);
    }

    public void setRawConstellation(String constellation) {
        this.entityData().set(CONSTELLATION, constellation);
    }

    public void setConstellation(List<UUID> constellation) {
        this.setRawConstellation(constellation.stream().map(UUID::toString).collect(Collectors.joining("+")));
    }

    public void setFlawless(boolean flawless) {
        this.entityData().set(FLAWLESS, flawless);
    }

    public boolean isStuck() {
        return this.entityData().get(STUCK);
    }

    public void setStuck(boolean stuck) {
        this.entityData().set(STUCK, stuck);
    }

    public boolean isFlawless() {
        return this.entityData().get(FLAWLESS);
    }

    public ConstellationStarEntity(World world) {

        this(RelicsEntities.CONSTELLATION_STAR.get(), world);

    }


    public ConstellationStarEntity(EntityType<? extends ConstellationStarEntity> type, World worldIn) {
        super(type, worldIn);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.isStuck())
            this.setDeltaMovement(Vec3.ZERO);

        var level = this.worldObj;

        if (this.isStuck()) {
            if (!level.isRemote) {
                var owner = this.getOwner();

                if (owner instanceof EntityLivingBase livingOwner && !WorldUtils.getEntitiesOfClass(level, EntityLivingBase.class, this.boundingBox,
                        entity -> entity != livingOwner && TargetingUtils.canHarm(livingOwner, entity, this.getStack(), "constellation")).isEmpty())
                    this.discard();

                if (this.ticksExisted % 5 == 0 && this.ticksExisted >= this.getLifetime() * 20 && random.nextInt(20) == 0)
                    this.discard();
            }

            if (level.isRemote) {
                var color = isFlawless() ? new Color(200 + random.nextInt(50), 150 + random.nextInt(50), 0) : new Color(50 + random.nextInt(50), 50 + random.nextInt(150), 255);
                var data = ParticleUtils.constructSimpleSpark(color, 0.2F + random.nextFloat() * 0.1F, 30 + random.nextInt(20), 0.95F);

                Particles.add(level, data, this.getX() + MathUtils.randomFloat(random) * this.getBbWidth() / 2F, this.getY(), this.getZ() + MathUtils.randomFloat(random) * this.getBbWidth() / 2F, 0, 0.1F + random.nextFloat() * 0.1F, 0);
            }

            var origin = this;
            var queue = new ArrayDeque<ConstellationStarEntity>();
            var visited = new HashSet<ConstellationStarEntity>();

            queue.add(origin);
            visited.add(origin);

            while (!queue.isEmpty()) {
                var current = queue.removeFirst();

                var neighbors = WorldUtils.getEntitiesOfClass(level, ConstellationStarEntity.class, current.boundingBox.expand(this.getConstellationRadius(), this.getConstellationRadius(), this.getConstellationRadius()));

                for (var star : neighbors) {
                    if (visited.add(star))
                        queue.add(star);
                }
            }

            if (visited.size() < 2)
                return;

            var sortedIds = new ArrayList<>(visited);

            var originIndex = sortedIds.indexOf(origin);

            var totalStars = sortedIds.size();
            var starEntities = new ConstellationStarEntity[totalStars];
            var starCenters = new Vec3[totalStars];
            var midYs = new double[totalStars];

            for (var i = 0; i < totalStars; i++) {
                var e = sortedIds.get(i);

                starEntities[i] = e;

                if (e != null) {
                    var c = Vec3.center(e.boundingBox);

                    starCenters[i] = c;
                    midYs[i] = c.y;
                }
            }

            var edges = new ArrayList<int[]>();
            var exists = new boolean[totalStars][totalStars];

            for (var i = 0; i < totalStars; i++) {
                var a = starCenters[i];

                if (a == null || !starEntities[i].isStuck())
                    continue;

                var neighbors = new ArrayList<EdgeCandidate>();

                for (var j = 0; j < totalStars; j++) {
                    if (i == j)
                        continue;

                    var b = starCenters[j];

                    if (b == null || !starEntities[j].isStuck())
                        continue;

                    var dx = a.x - b.x;
                    var dy = a.y - b.y;
                    var dz = a.z - b.z;

                    neighbors.add(new EdgeCandidate(i, j, dx * dx + dy * dy + dz * dz));
                }

                neighbors.sort(Comparator.comparingDouble(e -> e.weightSquared));

                var connections = 0;

                for (var candidate : neighbors) {
                    if (connections >= 2)
                        break;

                    var u = candidate.indexU;
                    var v = candidate.indexV;

                    if (exists[u][v])
                        continue;

                    edges.add(new int[]{u, v});
                    exists[u][v] = exists[v][u] = true;

                    connections++;
                }
            }

            for (var edge : edges) {
                if (edge[0] != originIndex)
                    continue;

                var a = starCenters[edge[0]];
                var b = starCenters[edge[1]];

                if (a == null || b == null)
                    continue;

                var dir = b.subtract(a);
                var length = dir.length();
                var dirNorm = dir.scale(1 / length);

                var proximityThreshold = 0.5;

                var segmentBox = AxisAlignedBB.getBoundingBox(
                        Math.min(a.x(), b.x()) - proximityThreshold,
                        Math.min(a.y(), b.y()) - proximityThreshold,
                        Math.min(a.z(), b.z()) - proximityThreshold,
                        Math.max(a.x(), b.x()) + proximityThreshold,
                        Math.max(a.y(), b.y()) + proximityThreshold,
                        Math.max(a.z(), b.z()) + proximityThreshold
                );

                var crossed = false;
                var owner = this.getOwner();
                var stack = this.getStack();

                for (var entity : WorldUtils.getEntitiesOfClass(level, EntityLivingBase.class, segmentBox,
                        entity -> owner instanceof EntityLivingBase livingOwner && entity != livingOwner && TargetingUtils.canHarm(livingOwner, entity, stack, "constellation"))) {
                    if (entity.boundingBox.calculateIntercept(a.toVanilla(), b.toVanilla()) != null) {
                        crossed = true;

                        if (!level.isRemote && owner instanceof EntityLivingBase livingOwner)
                            TargetingUtils.addHarmfulEffect(entity, Effects.instance(RelicsMobEffects.TREMOR, (int) (this.getTremor() * 20), 0), livingOwner, this.getStack(), "constellation");

                        if (!level.isRemote && entity.ticksExisted % 20 == 0 && stack != null && stack.getItem() instanceof MidnightMantleItem relic && owner instanceof EntityLivingBase livingOwner)
                            relic.getRelicData(livingOwner, stack).getLevelingData().addExperience("constellation", "star_tremor", 1);
                    }
                }

                if (level.isRemote) {
                    var particleSpacing = 0.15;

                    var up = new Vec3(0, 1, 0);
                    var u = dirNorm.cross(up);

                    if (u.length() < 1e-4)
                        u = dirNorm.cross(new Vec3(1, 0, 0));

                    u = u.normalize();

                    var v = dirNorm.cross(u).normalize();

                    var stepCount = Math.max(1, (int) Math.ceil(length / particleSpacing));

                    var amplitude = 0.05D;
                    var wavelength = 2D;
                    var speed = 0.05D;

                    var time = (level.getTotalWorldTime() + this.getId()) * speed;

                    for (var step = 0; step <= stepCount; step++) {
                        var f = step / (double) stepCount;
                        var basePos = a.add(dir.scale(f));
                        var phase = (f * length) / wavelength * 2 * Math.PI + time;
                        var offset = u.scale(Math.cos(phase) * amplitude).add(v.scale(Math.sin(phase) * amplitude));
                        var pos = basePos.add(offset);

                        if (crossed) {
                            var color = new Color(255, random.nextInt(50), 0);
                            var data = ParticleUtils.constructSimpleSpark(color, 0.25F, 5, 0.9F);

                            var motion = 0.05F;

                            Particles.add(level, data, true, pos.x, pos.y, pos.z, MathUtils.randomFloat(random) * motion, MathUtils.randomFloat(random) * motion, MathUtils.randomFloat(random) * motion);
                        } else {
                            var color = isFlawless() ? new Color(200 + random.nextInt(50), 150 + random.nextInt(50), 0) : new Color(50 + random.nextInt(50), 50 + random.nextInt(150), 255);
                            var data = ParticleUtils.constructSimpleSpark(color, 0.25F, 0, 1F);

                            Particles.add(level, data, true, pos.x, pos.y, pos.z, 0, 0, 0);
                        }
                    }
                }
            }
        }
    }

    @AllArgsConstructor
    private static class EdgeCandidate {
        final int indexU, indexV;
        final double weightSquared;
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);

        if (this.worldObj.isRemote || this.noClip)
            return;

        var vec = result.getLocation();
        var face = result.getDirection();

        var pushBack = -0.1;

        var x = vec.x() - face.getStepX() * pushBack;
        var y = vec.y() - face.getStepY() * pushBack;
        var z = vec.z() - face.getStepZ() * pushBack;

        this.setDeltaMovement(Vec3.ZERO);
        this.setNoGravity(true);
        this.setPos(x, y, z);
        this.setStuck(true);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.worldObj.isRemote)
            return false;

        this.playSound(SoundEvents.SHULKER_BULLET_HURT, 1F, 1F);

        this.discard();

        return true;
    }

    @Override
    protected void onDestroyed() {
        var level = this.worldObj;
        var random = level.rand;
        var position = this.position();

        for (var target : WorldUtils.getEntitiesOfClass(level, EntityLivingBase.class, this.boundingBox.expand(this.getExplosionRadius(), this.getExplosionRadius(), this.getExplosionRadius()),
                entity -> (this.getOwner() == null || !this.getOwner().getUniqueID().toString().equals(entity.getUniqueID().toString()))
                        && TargetingUtils.canHarm(this.getOwner(), entity, this.getStack(), "constellation"))) {
            target.hurtResistantTime = 0;

            var damage = this.getDamage();

            if (TargetingUtils.hurtEnemy(target, DamageSources.thrown(this.getOwner() instanceof EntityLivingBase owner ? owner : this, this), damage, this.getStack(), "constellation")) {
                var stun = this.getStun();

                TargetingUtils.addHarmfulEffect(target, Effects.instance(RelicsMobEffects.STUN, (int) (stun * 20), 0), this.getOwner(), this.getStack(), "constellation");

                var stack = this.getStack();

                if (stack != null && stack.getItem() instanceof MidnightMantleItem relic && this.getOwner() instanceof EntityLivingBase owner) {
                    relic.getRelicData(owner, stack).getAbilitiesData().getAbilityData("constellation").getStatisticData().getMetricData("star_damage").addValue(damage);

                    relic.getRelicData(owner, stack).getLevelingData().addExperience("constellation", "star_damage", damage);

                    if (stun > 0)
                        relic.getRelicData(owner, stack).getAbilitiesData().getAbilityData("constellation").getStatisticData().getMetricData("star_stun").addValue(stun);
                }
            }
        }

        var ringParticleCount = 100 + random.nextInt(50);

        for (var i = 0; i < ringParticleCount; i++) {
            var angle = 2 * Math.PI * i / ringParticleCount;
            var velocity = new Vec3(Math.cos(angle), 0.15D + random.nextDouble() * 0.1D, Math.sin(angle)).normalize().scale(0.05D + random.nextDouble() * 0.05D);

            var color = this.isFlawless() ? new Color(255, 215, 0) : new Color(50 + random.nextInt(150), 50 + random.nextInt(150), 255);

            Particles.add(level, ParticleUtils.constructSimpleSpark(color, 0.75F + random.nextFloat() * 0.25F, 50 + random.nextInt(25), 0.95F), true, position.x, position.y, position.z, velocity.x, velocity.y, velocity.z);
        }

        var burstParticleCount = 250 + random.nextInt(100);

        for (var i = 0; i < burstParticleCount; i++) {
            var velocity = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).normalize().scale(0.1 + random.nextDouble() * 0.1);
            var color = this.isFlawless() ? new Color(255, 235, 100) : new Color(100 + random.nextInt(155), 100 + random.nextInt(155), 255);

            var spark = ParticleUtils.constructSimpleSpark(color, 0.25F + random.nextFloat(), 20 + random.nextInt(10), 0.9F);

            Particles.add(level, spark, true, position.x, position.y, position.z, velocity.x, velocity.y, velocity.z);
        }

        var trailCount = 10;
        var pointCount = 25;
        var maxDistance = 2.5;

        for (var i = 0; i < trailCount; i++) {
            var direction = new Vec3(random.nextGaussian(), random.nextDouble(), random.nextGaussian()).normalize();

            for (var j = 1; j <= pointCount; j++) {
                var t = j / (double) pointCount;

                var spacedT = Math.pow(t, 1.5);

                var px = position.x + direction.x * spacedT * maxDistance;
                var py = position.y + direction.y * spacedT * maxDistance;
                var pz = position.z + direction.z * spacedT * maxDistance;

                var color = this.isFlawless() ? new Color(255, 200, 50) : new Color(80 + random.nextInt(100), 80 + random.nextInt(100), 255);
                var spark = ParticleUtils.constructSimpleSpark(color, (float) (1F * (1 - t) + 0.1F), 15 + random.nextInt(15), 0.5F);

                Particles.add(level, spark, true, px, py, pz, direction.x * 0.02, direction.y * 0.02, direction.z * 0.02);
            }
        }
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
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(LIFETIME, 0);
        builder.define(CONSTELLATION, "");
        builder.define(STUCK, false);
        builder.define(FLAWLESS, false);
        builder.define(TREMOR, 0F);
        builder.define(STUN, 0F);
        builder.define(CONSTELLATION_RADIUS, 0F);
        builder.define(EXPLOSION_RADIUS, 0F);
        builder.define(DAMAGE, 0F);
        builder.define(STACK, null);
    }

    @Override
    public void addAdditionalSaveData(NBTTagCompound tag) {
        super.addAdditionalSaveData(tag);

        if (this.getStack() != null)
            tag.setTag("stack", this.getStack().writeToNBT(new NBTTagCompound()));
        tag.setInteger("lifetime", this.getLifetime());
        tag.setBoolean("stuck", this.isStuck());
        tag.setBoolean("flawless", this.isFlawless());
        tag.setFloat("tremor", this.getTremor());
        tag.setFloat("stun", this.getStun());
        tag.setFloat("constellation_radius", this.getConstellationRadius());
        tag.setFloat("explosion_radius", this.getExplosionRadius());
        tag.setFloat("damage", this.getDamage());
    }

    @Override
    public void readAdditionalSaveData(NBTTagCompound tag) {
        super.readAdditionalSaveData(tag);

        this.setStack(ItemStack.loadItemStackFromNBT(tag.getCompoundTag("stack")));
        this.setLifetime(tag.getInteger("lifetime"));
        this.setStuck(tag.getBoolean("stuck"));
        this.setFlawless(tag.getBoolean("flawless"));
        this.setTremor(tag.getFloat("tremor"));
        this.setStun(tag.getFloat("stun"));
        this.setConstellationRadius(tag.getFloat("constellation_radius"));
        this.setExplosionRadius(tag.getFloat("explosion_radius"));
        this.setDamage(tag.getFloat("damage"));
    }

    @Override
    protected double getDefaultGravity() {
        return 0.03D;
    }
}
