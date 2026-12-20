package it.hurts.sskirillss.relics.entities;

import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.utils.KnownMovement;
import it.hurts.sskirillss.relics.utils.mc.DamageSources;
import it.hurts.sskirillss.relics.octolib.particle.trail.EntityTrailProvider;
import it.hurts.sskirillss.relics.entities.misc.ITargetableEntity;
import it.hurts.sskirillss.relics.items.relics.SphereOfSelfSacrifice;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.sync.S2CSyncEntityTargetPacket;
import it.hurts.sskirillss.relics.utils.TargetingUtils;
import it.hurts.sskirillss.relics.utils.FlawlessUtils;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.nbt.NBTTagCompound;
import it.hurts.sskirillss.relics.entities.compat.EntityDataAccessor;
import it.hurts.sskirillss.relics.entities.compat.EntityDataSerializers;
import it.hurts.sskirillss.relics.entities.compat.SynchedEntityData;
import it.hurts.sskirillss.relics.entities.compat.EntityType;
import net.minecraft.entity.EntityLivingBase;
import it.hurts.sskirillss.relics.entities.compat.ModernThrowableProjectile;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.jetbrains.annotations.Nullable;

public class SelfSacrificeProjectileEntity extends ModernThrowableProjectile implements ITargetableEntity {
    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(SelfSacrificeProjectileEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> FLAWLESS = SynchedEntityData.defineId(SelfSacrificeProjectileEntity.class, EntityDataSerializers.BOOLEAN);

    @Nullable
    private EntityLivingBase target;

    @Getter
    @Setter
    private ItemStack stack = null;

    public SelfSacrificeProjectileEntity(World world) {

        this(RelicsEntities.SELF_SACRIFICE_PROJECTILE.get(), world);

    }


    public SelfSacrificeProjectileEntity(EntityType<? extends SelfSacrificeProjectileEntity> type, World level) {
        super(type, level);
    }

    public void setDamage(float damage) {
        this.entityData().set(DAMAGE, damage);
    }

    public float getDamage() {
        return this.entityData().get(DAMAGE);
    }

    public void setFlawless(boolean flawless) {
        this.entityData().set(FLAWLESS, flawless);
    }

    public boolean isFlawless() {
        return this.entityData().get(FLAWLESS);
    }

    @Override
    public void tick() {
        super.tick();

        var level = this.worldObj;
        var target = this.getTarget();

        if (target == null || (target.getHealth() <= 0F) || this.ticksExisted >= 200 || this.position().distanceTo(Vec3.position(target)) > 64) {
            if (!level.isRemote)
                this.discard();

            return;
        }

        if (Vec3.eyePosition(target).distanceTo(this.position()) <= 1F) {
            var source = DamageSources.thrown(this, this.getOwner());
            var damage = this.getDamage();

            target.hurtResistantTime = 0;

            TargetingUtils.hurtEnemy(target, source, damage, this.getStack(), "sacrifice");

            // The stack lives on the server only: the client's copy of the projectile reaches the target too.
            if (!level.isRemote && this.getStack() != null && this.getStack().getItem() instanceof SphereOfSelfSacrifice relic && this.getOwner() instanceof EntityLivingBase owner)
                relic.getRelicData(owner, this.getStack()).getAbilitiesData().getAbilityData("sacrifice").getStatisticData().getMetricData("blood_projectile_damage").addValue(damage);

            if (!level.isRemote)
                this.discard();
        } else {
            var motion = this.getDeltaMovement();
            var toTarget = Vec3.eyePosition(target).subtract(this.getEyePosition());

            var speed = 0.75F;

            var distance = (float) toTarget.length();

            var minTurn = 0.025F;
            var maxTurn = 0.35F;
            var maxDistance = 24F;

            var t = 1F - Math.min(distance / maxDistance, 1F);
            var turn = minTurn + (maxTurn - minTurn) * t;

            var desired = toTarget.normalize().scale(speed);
            var newMotion = motion.add(desired.subtract(motion).scale(turn));

            var len = newMotion.length();

            if (len > 0.0001F)
                newMotion = newMotion.scale(speed / (float) len);
            else
                newMotion = desired;

            this.setDeltaMovement(newMotion);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DAMAGE, 1F);
        builder.define(FLAWLESS, false);
    }

    @Override
    public void addAdditionalSaveData(NBTTagCompound tag) {
        super.addAdditionalSaveData(tag);

        if (this.getStack() != null)
            tag.setTag("stack", this.getStack().writeToNBT(new NBTTagCompound()));
        tag.setFloat("damage", this.getDamage());
        tag.setBoolean("flawless", this.isFlawless());
    }

    @Override
    public void readAdditionalSaveData(NBTTagCompound tag) {
        super.readAdditionalSaveData(tag);

        this.setStack(ItemStack.loadItemStackFromNBT(tag.getCompoundTag("stack")));
        this.setDamage(tag.getFloat("damage"));
        this.setFlawless(tag.getBoolean("flawless"));
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    protected double getDefaultGravity() {
        return 0D;
    }

    @Nullable
    @Override
    public EntityLivingBase getTarget() {
        return target;
    }

    @Override
    public void setTarget(EntityLivingBase target) {
        this.target = target;

        if (!level().isRemote && target != null)
            NetworkHandler.sendToClientsTrackingEntity(new S2CSyncEntityTargetPacket(this.getId(), target.getEntityId()), this);
    }

    @SideOnly(Side.CLIENT)
    public static class TrailProvider extends EntityTrailProvider<SelfSacrificeProjectileEntity> {
        public TrailProvider(SelfSacrificeProjectileEntity entity) {
            super(entity);
        }

        @Override
        public Vec3 getTrailPosition(float partialTicks) {
            return this.entity.getPosition(partialTicks).add(this.entity.getDeltaMovement().scale(-1));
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
            return KnownMovement.of(this.entity).length() >= 0.05F;
        }

        @Override
        public int getTrailMaxLength() {
            return 5;
        }

        @Override
        public int getTrailFadeInColor() {
            return FlawlessUtils.getColor(entity.isFlawless(), 0xFFFF0000);
        }

        @Override
        public int getTrailFadeOutColor() {
            return FlawlessUtils.getColor(entity.isFlawless(), 0x60AA0000);
        }

        @Override
        public double getTrailScale() {
            return 0.08F;
        }
    }
}
