package it.hurts.sskirillss.relics.entities;

import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.utils.mc.DamageSources;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import it.hurts.sskirillss.relics.entities.misc.ITargetableEntity;
import it.hurts.sskirillss.relics.items.relics.necklace.JellyfishNecklaceItem;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.sync.S2CSyncEntityTargetPacket;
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
import it.hurts.sskirillss.relics.entities.compat.EntityType;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import it.hurts.sskirillss.relics.entities.compat.ModernThrowableProjectile;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.awt.Color;

public class ElectricSparkEntity extends ModernThrowableProjectile implements ITargetableEntity {
    private static final EntityDataAccessor<Integer> BOUNCES = SynchedEntityData.defineId(ElectricSparkEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(ElectricSparkEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DISTANCE = SynchedEntityData.defineId(ElectricSparkEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DAMAGE_MODIFIER = SynchedEntityData.defineId(ElectricSparkEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> FLAWLESS = SynchedEntityData.defineId(ElectricSparkEntity.class, EntityDataSerializers.BOOLEAN);

    @Getter
    @Setter
    private ItemStack stack = null;
    @Setter
    @Nullable
    private ItemStack damageStack;
    @Setter
    @Nullable
    private ItemStack bounceStack;

    private Set<String> bouncedTargets = new HashSet<>();

    private List<String> blacklistedTargets = new ArrayList<>();

    @Nullable
    private EntityLivingBase currentTarget = null;
    @Nullable
    private EntityLivingBase lastTarget = null;

    public ElectricSparkEntity(World world) {

        this(RelicsEntities.ELECTRIC_SPARK.get(), world);

    }


    public ElectricSparkEntity(EntityType<? extends ElectricSparkEntity> type, World level) {
        super(type, level);
    }

    public void setBounces(int bounces) {
        this.entityData().set(BOUNCES, bounces);
    }

    public int getBounces() {
        return this.entityData().get(BOUNCES);
    }

    public void setDamage(float damage) {
        this.entityData().set(DAMAGE, damage);
    }

    public float getDamage() {
        return this.entityData().get(DAMAGE);
    }

    public void setDistance(float distance) {
        this.entityData().set(DISTANCE, distance);
    }

    public float getDistance() {
        return this.entityData().get(DISTANCE);
    }

    public void setDamageModifier(float damage) {
        this.entityData().set(DAMAGE_MODIFIER, damage);
    }

    public float getDamageModifier() {
        return this.entityData().get(DAMAGE_MODIFIER);
    }

    public void setFlawless(boolean flawless) {
        this.entityData().set(FLAWLESS, flawless);
    }

    public boolean isFlawless() {
        return this.entityData().get(FLAWLESS);
    }

    public List<EntityLivingBase> locateNearestTargets() {
        return EntityUtils.gatherPotentialTargets(this, EntityLivingBase.class, this.getDistance())
                .filter(entity -> !this.ownedBy(entity)
                        && (lastTarget == null || !lastTarget.getUniqueID().toString().equals(entity.getUniqueID().toString()))
                        && TargetingUtils.canHarm(this.getOwner(), entity, this.getStack(), "shock")
                        && !this.blacklistedTargets.contains(entity.getUniqueID().toString())
                        && !this.bouncedTargets.contains(entity.getUniqueID().toString()))
                .collect(Collectors.toList());
    }

    @Override
    public void tick() {
        super.tick();

        var level = this.worldObj;
        var currentTarget = this.getTarget();
        var distance = this.getDistance();

        if (currentTarget != null) {
            if (this.ownedBy(currentTarget) || this.position().distanceTo(Vec3.position(currentTarget)) >= distance || (currentTarget.getHealth() <= 0F))
                currentTarget = null;
        } else if (!level.isRemote) {
            var selectedTarget = (EntityLivingBase) null;
            var nearbyTargets = this.locateNearestTargets();

            if (nearbyTargets.isEmpty()) {
                this.bouncedTargets.clear();

                nearbyTargets = this.locateNearestTargets();
            }

            if (!nearbyTargets.isEmpty()) {
                var totalWeight = 0.0;
                var weightList = new ArrayList<Double>();

                for (var targetCandidate : nearbyTargets) {
                    var distanceToCandidate = this.position().distanceTo(Vec3.position(targetCandidate));
                    var candidateWeight = distance - distanceToCandidate;

                    weightList.add(candidateWeight);

                    totalWeight += candidateWeight;
                }

                var randomPoint = this.rand.nextDouble() * totalWeight;
                var cumulativeWeight = 0.0;

                for (var i = 0; i < nearbyTargets.size(); i++) {
                    cumulativeWeight += weightList.get(i);

                    if (randomPoint <= cumulativeWeight) {
                        selectedTarget = nearbyTargets.get(i);

                        break;
                    }
                }
            }

            if (selectedTarget != null) {
                this.setTarget(selectedTarget);

                currentTarget = selectedTarget;
            }
        }

        if (currentTarget == null || (currentTarget.getHealth() <= 0F) || this.ticksExisted >= 250 || this.getBounces() <= 0) {
            if (!level.isRemote)
                this.discard();

            return;
        }

        if (level.isRemote)
            this.spawnArcParticles(level, currentTarget);

        if (this.getEyePosition().distanceTo(Vec3.eyePosition(currentTarget)) <= 1.5F) {
            currentTarget.hurtResistantTime = 0;

            var damage = this.getDamage();
            var owner = this.getOwner();

            if (TargetingUtils.hurtEnemy(currentTarget, DamageSources.thrown(this, owner), damage + (EntityUtils.isInLiquid(currentTarget) || EntityUtils.isInRain(currentTarget) ? damage * this.getDamageModifier() : 0F), this.getStack(), "shock")) {
                this.bouncedTargets.add(currentTarget.getUniqueID().toString());
                this.lastTarget = currentTarget;

                this.setTarget(null);
                this.setBounces(this.getBounces() - 1);

                if (!level.isRemote && owner instanceof EntityLivingBase entity) {
                    var damageStack = this.damageStack != null ? this.damageStack : this.stack;

                    if (damageStack != null && damageStack.getItem() instanceof JellyfishNecklaceItem relic)
                        relic.getRelicData(entity, damageStack).getAbilitiesData().getAbilityData("shock").getStatisticData().getMetricData("arcs_damage").addValue(damage);

                    var bounceStack = this.bounceStack != null ? this.bounceStack : this.stack;

                    if (bounceStack != null && bounceStack.getItem() instanceof JellyfishNecklaceItem relic) {
                        var relicData = relic.getRelicData(entity, bounceStack);

                        relicData.getAbilitiesData().getAbilityData("shock").getStatisticData().getMetricData("arcs_bounces").addValue(1);
                        relicData.getLevelingData().addExperience("shock", "arcs_bouncing", 1);
                    }
                }
            } else {
                this.blacklistedTargets.add(currentTarget.getUniqueID().toString());

                this.setTarget(null);
            }
        } else {
            var targetEye = Vec3.eyePosition(currentTarget);

            this.setPos(targetEye.x, targetEye.y - this.getBbHeight() * 0.5F, targetEye.z);
            this.setDeltaMovement(0D, 0D, 0D);
        }
    }

    private void spawnArcParticles(World level, EntityLivingBase target) {
        var random = level.rand;
        var start = this.position().add(0, this.getBbHeight() * 0.5F, 0);
        var end = Vec3.position(target).add(0, target.height * 0.5F, 0);
        var color = FlawlessUtils.getColor(this.isFlawless(), new Color(120 + random.nextInt(50), 190 + random.nextInt(50), 255));
        var particle = ParticleUtils.constructSimpleSpark(color, 0.18F + random.nextFloat() * 0.08F, 3, 0.85F);

        ParticleUtils.createLightning(level, start, end, 2, 2.5D, 0.2D, 10D, 0.005D, particle);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(BOUNCES, 0);
        builder.define(DAMAGE, 1F);
        builder.define(DISTANCE, 1F);
        builder.define(DAMAGE_MODIFIER, 0F);
        builder.define(FLAWLESS, false);
    }

    @Override
    public void addAdditionalSaveData(NBTTagCompound tag) {
        super.addAdditionalSaveData(tag);

        if (this.getStack() != null)
            tag.setTag("stack", this.getStack().writeToNBT(new NBTTagCompound()));

        if (this.damageStack != null)
            tag.setTag("damage_stack", this.damageStack.writeToNBT(new NBTTagCompound()));

        if (this.bounceStack != null)
            tag.setTag("bounce_stack", this.bounceStack.writeToNBT(new NBTTagCompound()));

        tag.setInteger("bounces", this.getBounces());
        tag.setFloat("damage", this.getDamage());
        tag.setFloat("distance", this.getDistance());
        tag.setFloat("damage_modifier", this.getDamageModifier());
        tag.setBoolean("flawless", this.isFlawless());
    }

    @Override
    public void readAdditionalSaveData(NBTTagCompound tag) {
        super.readAdditionalSaveData(tag);

        this.setStack(ItemStack.loadItemStackFromNBT(tag.getCompoundTag("stack")));
        this.damageStack = tag.hasKey("damage_stack") ? ItemStack.loadItemStackFromNBT(tag.getCompoundTag("damage_stack")) : null;
        this.bounceStack = tag.hasKey("bounce_stack") ? ItemStack.loadItemStackFromNBT(tag.getCompoundTag("bounce_stack")) : null;
        this.setBounces(tag.getInteger("bounces"));
        this.setDamage(tag.getFloat("damage"));
        this.setDistance(tag.getFloat("distance"));
        this.setDamageModifier(tag.getFloat("damage_modifier"));
        this.setFlawless(tag.getBoolean("flawless"));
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

    @Override
    public @Nullable EntityLivingBase getTarget() {
        return currentTarget;
    }

    @Override
    public void setTarget(EntityLivingBase target) {
        if (target != null && !target.worldObj.isRemote)
            NetworkHandler.sendToClientsTrackingEntity(new S2CSyncEntityTargetPacket(this.getId(), target.getEntityId()), this);

        this.currentTarget = target;
    }
}
