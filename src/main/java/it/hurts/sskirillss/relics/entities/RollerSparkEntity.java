package it.hurts.sskirillss.relics.entities;

import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.utils.mc.BlockState;
import it.hurts.sskirillss.relics.utils.mc.DamageSources;
import it.hurts.sskirillss.relics.utils.EntityUtils;
import it.hurts.sskirillss.relics.octolib.particle.trail.EntityTrailProvider;
import it.hurts.sskirillss.relics.items.relics.feet.RollerSkateItem;
import it.hurts.sskirillss.relics.utils.TargetingUtils;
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
import it.hurts.sskirillss.relics.entities.compat.BlockHitResult;
import it.hurts.sskirillss.relics.entities.compat.EntityHitResult;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class RollerSparkEntity extends ModernThrowableProjectile {
    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(RollerSparkEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> IGNITE = SynchedEntityData.defineId(RollerSparkEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> FLAWLESS = SynchedEntityData.defineId(RollerSparkEntity.class, EntityDataSerializers.BOOLEAN);

    @Getter
    @Setter
    private ItemStack stack = null;

    public void setDamage(float damage) {
        this.entityData().set(DAMAGE, damage);
    }

    public float getDamage() {
        return this.entityData().get(DAMAGE);
    }

    public void setIgnite(float ignite) {
        this.entityData().set(IGNITE, ignite);
    }

    public float getIgnite() {
        return this.entityData().get(IGNITE);
    }

    public void setFlawless(boolean flawless) {
        this.entityData().set(FLAWLESS, flawless);
    }

    public boolean isFlawless() {
        return this.entityData().get(FLAWLESS);
    }

    private boolean bounced = false;

    public RollerSparkEntity(World world) {

        this(RelicsEntities.ROLLER_SPARK.get(), world);

    }


    public RollerSparkEntity(EntityType<? extends RollerSparkEntity> type, World worldIn) {
        super(type, worldIn);
    }

    @Override
    public void tick() {
        var motion = this.getDeltaMovement();

        super.tick();

        if (this.ticksExisted > 100 || motion.length() < 0.1F || EntityUtils.isInLiquid(this))
            this.discard();

        this.bounced = false;
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        var pos = result.getBlockPos();
        var level = this.worldObj;

        if (level.isRemote || this.noClip || bounced || !BlockState.of(level, pos).blocksMotion())
            return;

        var normal = Vec3.atLowerCornerOf(result.getDirection().getNormal()).normalize();

        var restitution = 0.7D;

        var motion = this.getDeltaMovement();
        var reflected = motion.subtract(normal.scale(2 * motion.dot(normal))).scale(restitution);

        this.setDeltaMovement(reflected);

        this.bounced = true;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!(result.getEntity() instanceof EntityLivingBase entity) || (!(this.getOwner() instanceof EntityLivingBase owner) || entity.getUniqueID().toString().equals(owner.getUniqueID().toString()))
                || !TargetingUtils.canHarm(owner, entity, this.getStack(), "skating"))
            return;

        entity.hurtResistantTime = 0;

        var damage = this.getDamage();

        if (TargetingUtils.hurtEnemy(entity, DamageSources.thrown(owner, this), this.getDamage(), this.getStack(), "skating")) {
            var ignite = this.getIgnite();
            var toApply = (int) (ignite * 20);
            var current = EntityUtils.getFireTicks(entity);
            var diff = toApply - current;

            if (ignite > 0)
                EntityUtils.setFireTicks(entity, Math.max(toApply, current));

            this.discard();

            if (stack != null && stack.getItem() instanceof RollerSkateItem relic) {
                relic.getRelicData(owner, stack).getAbilitiesData().getAbilityData("skating").getStatisticData().getMetricData("damage_dealt").addValue(damage);

                relic.getRelicData(owner, stack).getLevelingData().addExperience("skating", "spark_hit", 1);

                if (diff > 0)
                    relic.getRelicData(owner, stack).getAbilitiesData().getAbilityData("skating").getStatisticData().getMetricData("ignite_duration").addValue(diff / 20F);
            }
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DAMAGE, 0F);
        builder.define(IGNITE, 0F);
        builder.define(FLAWLESS, false);
    }

    @Override
    public void addAdditionalSaveData(NBTTagCompound tag) {
        super.addAdditionalSaveData(tag);

        if (this.getStack() != null)
            tag.setTag("stack", this.getStack().writeToNBT(new NBTTagCompound()));
        tag.setFloat("damage", this.getDamage());
        tag.setFloat("ignite", this.getIgnite());
        tag.setBoolean("flawless", this.isFlawless());
    }

    @Override
    public void readAdditionalSaveData(NBTTagCompound tag) {
        super.readAdditionalSaveData(tag);

        this.setStack(ItemStack.loadItemStackFromNBT(tag.getCompoundTag("stack")));
        this.setDamage(tag.getFloat("damage"));
        this.setIgnite(tag.getFloat("ignite"));
        this.setFlawless(tag.getBoolean("flawless"));
    }

    @Override
    protected double getDefaultGravity() {
        return 0.03D;
    }

    @SideOnly(Side.CLIENT)
    public static class TrailProvider extends EntityTrailProvider<RollerSparkEntity> {
        public TrailProvider(RollerSparkEntity entity) {
            super(entity);
        }

        @Override
        public Vec3 getTrailPosition(float partialTicks) {
            return this.entity.getPosition(partialTicks).add(0F, 0.35F, 0F);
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
            return this.entity.ticksExisted > 1;
        }

        @Override
        public int getTrailMaxLength() {
            return 3;
        }

        @Override
        public int getTrailFadeInColor() {
            return 0xFFFFFF00;
        }

        @Override
        public int getTrailFadeOutColor() {
            return entity.isFlawless() ? 0x00FF0000 : 0x80FF0000;
        }

        @Override
        public double getTrailScale() {
            return 0.01F;
        }
    }
}
