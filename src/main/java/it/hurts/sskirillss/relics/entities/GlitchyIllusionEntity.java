package it.hurts.sskirillss.relics.entities;

import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.utils.WorldUtils;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import it.hurts.sskirillss.relics.utils.mc.DamageSources;
import it.hurts.sskirillss.relics.entities.compat.ModernEntity;
import it.hurts.sskirillss.relics.init.RelicsMobEffects;
import it.hurts.sskirillss.relics.init.RelicsItems;
import it.hurts.sskirillss.relics.items.relics.back.GlitchyMantleItem;
import it.hurts.sskirillss.relics.items.relics.necklace.JellyfishNecklaceItem;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.S2CSpawnParticle;
import it.hurts.sskirillss.relics.utils.EntityUtils;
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
import it.hurts.sskirillss.relics.client.compat.SoundEvents;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.PotionEffect;
import net.minecraft.entity.Entity;
import it.hurts.sskirillss.relics.entities.compat.EntityType;
import net.minecraft.entity.EntityLivingBase;
import it.hurts.sskirillss.relics.entities.compat.ModernProjectile;
import net.minecraft.item.ItemStack;
import it.hurts.sskirillss.relics.entities.compat.ProjectileCompat;
import net.minecraft.world.World;
import net.minecraft.util.AxisAlignedBB;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.awt.*;
import java.util.Comparator;
import java.util.HashSet;
import java.util.UUID;

public class GlitchyIllusionEntity extends ModernEntity {
    private static final EntityDataAccessor<Integer> OWNER_ID = SynchedEntityData.defineId(GlitchyIllusionEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LIFETIME = SynchedEntityData.defineId(GlitchyIllusionEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STUN_DURATION = SynchedEntityData.defineId(GlitchyIllusionEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> STUN_RADIUS = SynchedEntityData.defineId(GlitchyIllusionEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> IS_FLAWLESS = SynchedEntityData.defineId(GlitchyIllusionEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ECHO_ATTACK_TICKS = SynchedEntityData.defineId(GlitchyIllusionEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<ItemStack> ECHO_ATTACK_ITEM = SynchedEntityData.defineId(GlitchyIllusionEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Float> ECHO_HEAD_PITCH = SynchedEntityData.defineId(GlitchyIllusionEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> ELECTRIC_CHAIN_ACTIVE = SynchedEntityData.defineId(GlitchyIllusionEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ELECTRIC_CHAIN_FLAWLESS = SynchedEntityData.defineId(GlitchyIllusionEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> SNAPSHOT_X_ROT = SynchedEntityData.defineId(GlitchyIllusionEntity.class, EntityDataSerializers.FLOAT);

    private static final int ECHO_ATTACK_DURATION = 6;

    @Nullable
    private UUID ownerUuid;

    @Getter
    @Setter
    private ItemStack stack = null;

    public GlitchyIllusionEntity(World world) {

        this(RelicsEntities.GLITCHY_ILLUSION.get(), world);

    }


    public GlitchyIllusionEntity(EntityType<? extends GlitchyIllusionEntity> type, World level) {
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
        this.entityData().set(LIFETIME, lifetime);
    }

    public int getLifetime() {
        return this.entityData().get(LIFETIME);
    }

    public void setStunDuration(int duration) {
        this.entityData().set(STUN_DURATION, duration);
    }

    public int getStunDuration() {
        return this.entityData().get(STUN_DURATION);
    }

    public void setStunRadius(float radius) {
        this.entityData().set(STUN_RADIUS, Math.max(0F, radius));
    }

    public float getStunRadius() {
        return this.entityData().get(STUN_RADIUS);
    }

    public void setFlawless(boolean flawless) {
        this.entityData().set(IS_FLAWLESS, flawless);
    }

    public boolean isFlawless() {
        return this.entityData().get(IS_FLAWLESS);
    }

    public void startEchoAttack(EntityLivingBase target, ItemStack stack) {
        var dx = target.posX - this.getX();
        var dz = target.posZ - this.getZ();
        var rotation = (float) (Mth.atan2(dz, dx) * (180F / Math.PI)) - 90F;
        var dy = Vec3.eyePosition(target).y - this.getEyeY();
        var horizontalDistance = Math.sqrt(dx * dx + dz * dz);
        var headPitch = (float) -(Mth.atan2(dy, horizontalDistance) * (180F / Math.PI));

        this.setYRot(rotation);
        this.setRotationYawHead(rotation);
        this.setXRot(headPitch);
        this.entityData().set(ECHO_ATTACK_TICKS, ECHO_ATTACK_DURATION);
        this.entityData().set(ECHO_ATTACK_ITEM, stack.copy());
        this.entityData().set(ECHO_HEAD_PITCH, headPitch);
    }

    public int getEchoAttackTicks() {
        return this.entityData().get(ECHO_ATTACK_TICKS);
    }

    public ItemStack getEchoAttackItem() {
        return this.entityData().get(ECHO_ATTACK_ITEM);
    }

    public float getEchoHeadPitch() {
        return this.entityData().get(ECHO_HEAD_PITCH);
    }

    public float getEchoAttackProgress(float partialTicks) {
        var ticks = this.getEchoAttackTicks();

        if (ticks <= 0)
            return 0F;

        return Mth.clamp((ECHO_ATTACK_DURATION - ticks + partialTicks) / ECHO_ATTACK_DURATION, 0F, 1F);
    }

    public void setSnapshotXRot(float xRot) {
        this.entityData().set(SNAPSHOT_X_ROT, xRot);
    }

    public float getSnapshotXRot() {
        return this.entityData().get(SNAPSHOT_X_ROT);
    }

    private void setElectricChainState(boolean active, boolean flawless) {
        this.entityData().set(ELECTRIC_CHAIN_ACTIVE, active);
        this.entityData().set(ELECTRIC_CHAIN_FLAWLESS, flawless);
    }

    private boolean isElectricChainActive() {
        return this.entityData().get(ELECTRIC_CHAIN_ACTIVE);
    }

    private boolean isElectricChainFlawless() {
        return this.entityData().get(ELECTRIC_CHAIN_FLAWLESS);
    }

    @Override
    public void tick() {
        super.tick();

        this.setDeltaMovement(0D, 0D, 0D);

        if (!this.worldObj.isRemote && this.getEchoAttackTicks() > 0) {
            this.entityData().set(ECHO_ATTACK_TICKS, this.getEchoAttackTicks() - 1);

            if (this.getEchoAttackTicks() <= 0)
                this.entityData().set(ECHO_ATTACK_ITEM, null);
        }

        if (this.ticksExisted > this.getLifetime()) {
            if (!this.worldObj.isRemote)
                this.spawnGlitchDissolve();

            this.discard();

            return;
        }

        this.tickElectricSynergy();

        if (this.worldObj.isRemote)
            return;

        var owner = this.getOwner();

        if (this.checkOwnerProjectileHits(owner))
            return;

        var hitTargets = WorldUtils.getEntitiesOfClass(this.worldObj, EntityLivingBase.class, this.boundingBox, entity -> this.canAffectTarget(entity, owner));

        if (hitTargets.isEmpty())
            return;

        this.detonate(owner, false);
    }

    private void tickElectricSynergy() {
        var owner = this.getOwner();

        if (owner == null)
            return;

        ElectricSynergy synergy;

        if (this.worldObj.isRemote) {
            if (!this.isElectricChainActive())
                return;

            synergy = new ElectricSynergy(0F, this.isElectricChainFlawless());
        } else {
            synergy = resolveElectricSynergy(owner);

            this.setElectricChainState(synergy != null, synergy != null && synergy.flawless());
        }

        if (synergy == null)
            return;

        var illusions = WorldUtils.getEntitiesOfClass(this.worldObj, GlitchyIllusionEntity.class, owner.boundingBox.expand(96D, 96D, 96D),
                        illusion -> illusion.isAlive() && illusion.getOwner() == owner)
                .stream()
                .sorted(Comparator.comparingInt(GlitchyIllusionEntity::getId))
                .toList();

        if (illusions.size() < 2 || illusions.getFirst() != this)
            return;

        var damagedTargets = new HashSet<UUID>();

        for (var i = 1; i < illusions.size(); i++) {
            var previous = illusions.get(i - 1);
            var current = illusions.get(i);
            var start = Vec3.position(previous).add(0D, previous.getBbHeight() * 0.55D, 0D);
            var end = Vec3.position(current).add(0D, current.getBbHeight() * 0.55D, 0D);

            if (this.worldObj.isRemote)
                this.spawnElectricChainParticles(start, end, synergy.flawless());
            else
                this.hurtElectricChainTargets(owner, start, end, synergy.damage(), damagedTargets);
        }
    }

    @Nullable
    private static ElectricSynergy resolveElectricSynergy(EntityLivingBase owner) {
        var hasShock = EntityUtils.findEquippedCurios(owner, RelicsItems.JELLYFISH_NECKLACE.get()).stream()
                .filter(stack -> stack != null && stack.getItem() instanceof JellyfishNecklaceItem relic
                        && relic.getRelicData(owner, stack).getAbilitiesData().getAbilityData("shock").canPlayerUse(owner))
                .anyMatch(stack -> {
                    var relic = (JellyfishNecklaceItem) stack.getItem();
                    return relic.getRelicData(owner, stack).getAbilitiesData().getAbilityData("shock").getMode().equals("enabled");
                });

        if (!hasShock)
            return null;

        var damage = 0D;
        var flawless = false;

        for (var stack : EntityUtils.findEquippedCurios(owner, RelicsItems.GLITCHY_MANTLE.get())) {
            if (!(stack != null && stack.getItem() instanceof GlitchyMantleItem relic))
                continue;

            var relicData = relic.getRelicData(owner, stack);
            var illusion = relicData.getAbilitiesData().getAbilityData("illusion");
            var synergy = relicData.getAbilitiesData().getSynergyData("electricity");

            if (!illusion.canPlayerUse(owner) || !illusion.getMode().equals("enabled") || !synergy.isUnlocked() || !synergy.getMode().equals("enabled"))
                continue;

            damage = Math.max(damage, synergy.getStatData("damage").getValue());
            flawless |= relicData.isVisuallyFlawless();
        }

        return damage > 0D ? new ElectricSynergy((float) damage, flawless) : null;
    }

    private void hurtElectricChainTargets(EntityLivingBase owner, Vec3 start, Vec3 end, float damage, HashSet<UUID> damagedTargets) {
        var radius = 0.35D;
        var segmentBox = AxisAlignedBB.getBoundingBox(
                Math.min(start.x, end.x) - radius,
                Math.min(start.y, end.y) - radius,
                Math.min(start.z, end.z) - radius,
                Math.max(start.x, end.x) + radius,
                Math.max(start.y, end.y) + radius,
                Math.max(start.z, end.z) + radius
        );

        for (var target : WorldUtils.getEntitiesOfClass(this.worldObj, EntityLivingBase.class, segmentBox,
                entity -> entity != owner && entity.isEntityAlive() && TargetingUtils.canHarmSynergy(owner, entity, this.getStack(), "electricity"))) {
            if (target.boundingBox.expand(0.1D, 0.1D, 0.1D).calculateIntercept(start.toVanilla(), end.toVanilla()) == null || !damagedTargets.add(target.getUniqueID()))
                continue;

            TargetingUtils.hurtEnemyBySynergy(target, DamageSources.thrown(this, owner), damage, this.getStack(), "electricity");
        }
    }

    private void spawnElectricChainParticles(Vec3 start, Vec3 end, boolean flawless) {
        var random = this.random;
        var color = FlawlessUtils.getColor(flawless, new Color(20 + random.nextInt(50), 220 + random.nextInt(35), 80 + random.nextInt(90)));
        var particle = ParticleUtils.constructSimpleSpark(color, 0.18F + random.nextFloat() * 0.08F, 3, 0.86F);

        ParticleUtils.createLightning(this.worldObj, start, end, 3, 3.5D, 0.2D, 12D, 0.004D, particle);
    }

    private void detonate(@Nullable EntityLivingBase owner, boolean byOwner) {
        if (this.worldObj.isRemote)
            return;

        var radius = this.getStunRadius();
        var radiusSqr = radius * radius;
        var stunnedTargets = 0;

        for (var target : WorldUtils.getEntitiesOfClass(this.worldObj, EntityLivingBase.class, this.boundingBox.expand(radius, radius, radius), entity -> this.canAffectTarget(entity, owner))) {
            if (target.getDistanceSqToEntity(this) <= radiusSqr) {
                TargetingUtils.addHarmfulEffect(target, Effects.instance(RelicsMobEffects.STUN, this.getStunDuration(), 0, false, false), owner, this.getStack(), "illusion");
                TargetingUtils.addHarmfulEffect(target, Effects.instance(RelicsMobEffects.GLITCH, this.getStunDuration(), 0, false, false), owner, this.getStack(), "illusion");

                stunnedTargets++;
            }
        }

        this.addDetonationExperience(owner, byOwner, stunnedTargets);
        this.spawnGlitchBurst();
        this.discard();
    }

    private void addDetonationExperience(@Nullable EntityLivingBase owner, boolean byOwner, int stunnedTargets) {
        if (owner == null)
            return;

        for (var stack : EntityUtils.findEquippedCurios(owner, RelicsItems.GLITCHY_MANTLE.get())) {
            if (!(stack != null && stack.getItem() instanceof GlitchyMantleItem relic))
                continue;

            var relicData = relic.getRelicData(owner, stack);
            var ability = relicData.getAbilitiesData().getAbilityData("illusion");

            if (!ability.canPlayerUse(owner) || !ability.getMode().equals("enabled"))
                continue;

            relicData.getLevelingData().addExperience("illusion", "detonation", 1);
            ability.getStatisticData().getMetricData(byOwner ? "owner_detonations" : "target_detonations").addValue(1);
            ability.getStatisticData().getMetricData("stun_duration").addValue(stunnedTargets * (this.getStunDuration() / 20D));

            return;
        }
    }

    private boolean canAffectTarget(EntityLivingBase entity, @Nullable EntityLivingBase owner) {
        return entity != owner && entity.isEntityAlive() && TargetingUtils.canHarm(owner, entity, this.getStack(), "illusion");
    }

    private boolean checkOwnerProjectileHits(@Nullable EntityLivingBase owner) {
        if (owner == null)
            return false;

        var bounds = this.boundingBox.expand(0.12D, 0.12D, 0.12D);

        for (var projectile : WorldUtils.getEntitiesOfClass(this.worldObj, Entity.class, bounds.expand(1D, 1D, 1D),
                projectile -> projectile.isEntityAlive() && ProjectileCompat.isProjectile(projectile) && ProjectileCompat.getOwner(projectile) == owner)) {
            var start = new Vec3(projectile.lastTickPosX, projectile.lastTickPosY, projectile.lastTickPosZ);
            var end = Vec3.position(projectile);

            if (bounds.intersectsWith(projectile.boundingBox) || bounds.calculateIntercept(start.toVanilla(), end.toVanilla()) != null) {
                this.detonate(owner, true);

                return true;
            }
        }

        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.worldObj.isRemote)
            return false;

        var owner = this.getOwner();
        var attacker = source.getEntity();
        var direct = source.getSourceOfDamage();

        if (direct == this || owner == null || attacker == null || !owner.getUniqueID().equals(attacker.getUniqueID()))
            return false;

        this.detonate(owner, true);

        return true;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    private void spawnGlitchDissolve() {
        var random = this.random;
        var bounds = this.boundingBox;
        var particleCount = 22 + random.nextInt(14);

        for (var i = 0; i < particleCount; i++) {
            var px = bounds.minX + random.nextDouble() * (bounds.maxX - bounds.minX);
            var py = bounds.minY + random.nextDouble() * (bounds.maxY - bounds.minY);
            var pz = bounds.minZ + random.nextDouble() * (bounds.maxZ - bounds.minZ);
            var velocity = new Vector3f(
                    (random.nextFloat() - 0.5F) * 0.035F,
                    (random.nextFloat() - 0.15F) * 0.045F,
                    (random.nextFloat() - 0.5F) * 0.035F
            );
            var spark = ParticleUtils.constructSimpleSpark(this.randomGlitchColor(), 0.08F + random.nextFloat() * 0.16F, 8 + random.nextInt(8), 0.7F);

            NetworkHandler.sendToClientsTrackingEntityAndSelf(new S2CSpawnParticle(spark, new Vector3f((float) px, (float) py, (float) pz), velocity), this);
        }
    }

    private void spawnGlitchBurst() {
        var position = this.position().add(0D, this.getBbHeight() * 0.55D, 0D);
        var random = this.random;

        var ringParticleCount = 90 + random.nextInt(60);

        for (var i = 0; i < ringParticleCount; i++) {
            var angle = 2D * Math.PI * i / ringParticleCount;
            var velocity = new Vec3(Math.cos(angle), 0.05D + random.nextDouble() * 0.15D, Math.sin(angle)).normalize().scale(0.25D + random.nextDouble() * 0.35D);
            var spark = ParticleUtils.constructSimpleSpark(this.randomGlitchColor(), 0.35F + random.nextFloat() * 0.3F, 8 + random.nextInt(7), 0.78F);

            NetworkHandler.sendToClientsTrackingEntityAndSelf(new S2CSpawnParticle(spark, position.toVector3f(), velocity.toVector3f()), this);
        }

        var burstParticleCount = 120 + random.nextInt(80);

        for (var i = 0; i < burstParticleCount; i++) {
            var velocity = new Vec3(random.nextGaussian(), random.nextGaussian() * 0.75D, random.nextGaussian()).normalize().scale(0.08D + random.nextDouble() * 0.3D);
            var spark = ParticleUtils.constructSimpleSpark(this.randomGlitchColor(), 0.15F + random.nextFloat() * 0.45F, 12 + random.nextInt(12), 0.86F);

            NetworkHandler.sendToClientsTrackingEntityAndSelf(new S2CSpawnParticle(spark, position.toVector3f(), velocity.toVector3f()), this);
        }

        var traceCount = 7 + random.nextInt(5);
        var pointCount = 28 + random.nextInt(18);

        for (var i = 0; i < traceCount; i++) {
            var direction = new Vec3(random.nextGaussian(), random.nextDouble() * 0.6D - 0.15D, random.nextGaussian()).normalize();
            var maxDistance = 1.75D + random.nextDouble() * 2.25D;

            for (var j = 1; j <= pointCount; j++) {
                var t = j / (double) pointCount;
                var step = Math.pow(t, 1.35D) * maxDistance;
                var glitchOffset = (random.nextDouble() - 0.5D) * 0.12D;
                var px = position.x + direction.x * step + glitchOffset;
                var py = position.y + direction.y * step + (random.nextDouble() - 0.5D) * 0.08D;
                var pz = position.z + direction.z * step - glitchOffset;
                var spark = ParticleUtils.constructSimpleSpark(this.randomGlitchColor(), (float) (0.45D * (1D - t) + 0.08D), 10 + random.nextInt(12), 0.72F);

                NetworkHandler.sendToClientsTrackingEntityAndSelf(new S2CSpawnParticle(spark, new Vector3f((float) px, (float) py, (float) pz),
                        new Vector3f((float) (direction.x * 0.015D), (float) (direction.y * 0.015D), (float) (direction.z * 0.015D))), this);
            }
        }

        var columnCount = 18 + random.nextInt(12);

        for (var i = 0; i < columnCount; i++) {
            var px = position.x + (random.nextDouble() - 0.5D) * 1.2D;
            var pz = position.z + (random.nextDouble() - 0.5D) * 1.2D;
            var py = position.y - 0.8D + random.nextDouble() * 1.6D;
            var velocity = new Vector3f(0F, 0.08F + random.nextFloat() * 0.18F, 0F);
            var spark = ParticleUtils.constructSimpleSpark(this.randomGlitchColor(), 0.25F + random.nextFloat() * 0.25F, 6 + random.nextInt(8), 0.6F);

            NetworkHandler.sendToClientsTrackingEntityAndSelf(new S2CSpawnParticle(spark, new Vector3f((float) px, (float) py, (float) pz), velocity), this);
        }

        this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "mob.endermen.portal", 0.65F, 1.45F + random.nextFloat() * 0.35F);
    }

    private Color randomGlitchColor() {
        var random = this.random;
        var variant = random.nextInt(4);

        var color = switch (variant) {
            case 0 -> new Color(40 + random.nextInt(60), 255, 80 + random.nextInt(80));
            case 1 -> new Color(0, 200 + random.nextInt(55), 120 + random.nextInt(100));
            case 2 -> new Color(120 + random.nextInt(80), 255, 40 + random.nextInt(80));
            default -> new Color(10 + random.nextInt(30), 255, 200 + random.nextInt(55));
        };

        return FlawlessUtils.getColor(this.isFlawless(), color);
    }

    private record ElectricSynergy(float damage, boolean flawless) {
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER_ID, -1);
        builder.define(LIFETIME, 100);
        builder.define(STUN_DURATION, 20);
        builder.define(STUN_RADIUS, 3F);
        builder.define(IS_FLAWLESS, false);
        builder.define(ECHO_ATTACK_TICKS, 0);
        builder.define(ECHO_ATTACK_ITEM, null);
        builder.define(ECHO_HEAD_PITCH, 0F);
        builder.define(ELECTRIC_CHAIN_ACTIVE, false);
        builder.define(ELECTRIC_CHAIN_FLAWLESS, false);
        builder.define(SNAPSHOT_X_ROT, 0F);
    }

    @Override
    public void readAdditionalSaveData(NBTTagCompound tag) {
        this.setLifetime(tag.getInteger("lifetime"));
        this.setStunDuration(tag.getInteger("stunDuration"));
        this.setStunRadius(tag.getFloat("stunRadius"));
        this.setFlawless(tag.getBoolean("flawless"));
        this.setSnapshotXRot(tag.getFloat("snapshotXRot"));

        if (tag.hasKey("owner"))
            this.ownerUuid = UUID.fromString(tag.getString("owner"));

        this.setStack(ItemStack.loadItemStackFromNBT(tag.getCompoundTag("stack")));
    }

    @Override
    public void addAdditionalSaveData(NBTTagCompound tag) {
        tag.setInteger("lifetime", this.getLifetime());
        tag.setInteger("stunDuration", this.getStunDuration());
        tag.setFloat("stunRadius", this.getStunRadius());
        tag.setBoolean("flawless", this.isFlawless());
        tag.setFloat("snapshotXRot", this.getSnapshotXRot());

        if (this.ownerUuid != null)
            tag.setString("owner", String.valueOf(this.ownerUuid));

        if (this.getStack() != null)
            tag.setTag("stack", this.getStack().writeToNBT(new NBTTagCompound()));
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }
}
