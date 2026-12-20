package it.hurts.sskirillss.relics.entities;

import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import it.hurts.sskirillss.relics.utils.mc.Particles;
import it.hurts.sskirillss.relics.utils.mc.DamageSources;
import it.hurts.sskirillss.relics.octolib.particle.trail.EntityTrailProvider;
import it.hurts.sskirillss.relics.entities.misc.ITargetableEntity;
import it.hurts.sskirillss.relics.init.RelicsMobEffects;
import it.hurts.sskirillss.relics.items.relics.back.LeafyMantleItem;
import it.hurts.sskirillss.relics.items.relics.necklace.ReflectiveNecklaceItem;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.sync.S2CSyncEntityTargetPacket;
import it.hurts.sskirillss.relics.utils.MathUtils;
import it.hurts.sskirillss.relics.utils.ParticleUtils;
import it.hurts.sskirillss.relics.utils.TargetingUtils;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.nbt.NBTTagCompound;
import it.hurts.sskirillss.relics.utils.mc.NbtUtils;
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
import net.minecraft.init.Blocks;
import it.hurts.sskirillss.relics.utils.mc.BlockState;
import it.hurts.sskirillss.relics.entities.compat.EntityHitResult;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class LeavesBlockEntity extends ModernThrowableProjectile implements ITargetableEntity {
    private static final EntityDataAccessor<BlockState> BLOCK_STATE = SynchedEntityData.defineId(LeavesBlockEntity.class, EntityDataSerializers.BLOCK_STATE);
    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(LeavesBlockEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> PARALYSIS = SynchedEntityData.defineId(LeavesBlockEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> FLAWLESS = SynchedEntityData.defineId(LeavesBlockEntity.class, EntityDataSerializers.BOOLEAN);

    @Getter
    @Setter
    private ItemStack stack = null;

    public BlockState getBlockState() {
        return this.entityData().get(BLOCK_STATE);
    }

    public void setBlockState(BlockState state) {
        this.entityData().set(BLOCK_STATE, state);
    }

    public void setDamage(float damage) {
        this.entityData().set(DAMAGE, damage);
    }

    public float getDamage() {
        return this.entityData().get(DAMAGE);
    }

    public void setParalysis(float paralysis) {
        this.entityData().set(PARALYSIS, paralysis);
    }

    public float getParalysis() {
        return this.entityData().get(PARALYSIS);
    }

    public void setFlawless(boolean flawless) {
        this.entityData().set(FLAWLESS, flawless);
    }

    public boolean isFlawless() {
        return this.entityData().get(FLAWLESS);
    }

    private EntityLivingBase target;

    private List<String> impactedEntities = new ArrayList<>();

    public LeavesBlockEntity(World world) {

        this(RelicsEntities.LEAVES_BLOCK.get(), world);

    }


    public LeavesBlockEntity(EntityType<? extends LeavesBlockEntity> type, World worldIn) {
        super(type, worldIn);

        this.noClip = true;
    }

    @Override
    public void tick() {
        var motion = this.getDeltaMovement();

        super.tick();

        var level = this.worldObj;
        var random = level.rand;

        for (int i = 0; i < 3; i++)
            Particles.add(level, ParticleUtils.constructSimpleSpark(this.isFlawless() ? new Color(200 + random.nextInt(50), 150 + random.nextInt(50), 0) : new Color(random.nextInt(75), 150 + random.nextInt(100), random.nextInt(25)), 0.1F + (random.nextFloat() * 0.15F), 25 + random.nextInt(10), 0.9F), this.getX() + MathUtils.randomFloat(random) * 0.25F, this.getY() + MathUtils.randomFloat(random) * 0.25F + this.getBbHeight() / 2F, this.getZ() + MathUtils.randomFloat(random) * 0.25F, MathUtils.randomFloat(random) * 0.01F, MathUtils.randomFloat(random) * 0.01F, MathUtils.randomFloat(random) * 0.01F);

        if (this.target == null || (this.target.getHealth() <= 0F) || this.ticksExisted >= 200) {
            if (!level.isRemote)
                this.discard();

            return;
        }

        var targetPos = Vec3.position(this.target).add(0F, this.target.height / 2F, 0F);

        if (this.position().distanceTo(targetPos) > 1F) {
            var factor = Math.clamp(ticksExisted * 0.035F, 0F, 1F);

            this.setDeltaMovement(motion.lerp(targetPos.subtract(this.position()).normalize().scale(factor), factor));
        } else {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!(result.getEntity() instanceof EntityLivingBase entity) || this.impactedEntities.contains(entity.getUniqueID().toString())
                || (!(this.getOwner() instanceof EntityLivingBase owner) || entity.getUniqueID().toString().equals(owner.getUniqueID().toString()))
                || !TargetingUtils.canHarm(owner, entity, this.getStack(), "revival"))
            return;

        var level = this.worldObj;

        entity.hurtResistantTime = 0;

        if (TargetingUtils.hurtEnemy(entity, DamageSources.thrown(owner, this), this.getDamage(), this.getStack(), "revival")) {
            var paralysis = this.getParalysis();

            if (paralysis > 0)
                TargetingUtils.addHarmfulEffect(entity, Effects.instance(RelicsMobEffects.PARALYSIS, (int) (paralysis * 20), 0, false, false), owner, this.getStack(), "revival");

            if (stack != null && stack.getItem() instanceof LeafyMantleItem relic) {
                relic.getRelicData(entity, stack).getAbilitiesData().getAbilityData("revival").getStatisticData().getMetricData("damage_dealt").addValue(this.getDamage());

                if (!level.isRemote)
                    relic.getRelicData(entity, stack).getLevelingData().addExperience("revival", "leaves_impact", 1);

                if (paralysis > 0)
                    relic.getRelicData(entity, stack).getAbilitiesData().getAbilityData("revival").getStatisticData().getMetricData("paralysis_duration").addValue(paralysis);
            }
        }

        this.impactedEntities.add(entity.getUniqueID().toString());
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
        builder.define(BLOCK_STATE, BlockState.defaultOf(Blocks.leaves));
        builder.define(DAMAGE, 0F);
        builder.define(PARALYSIS, 0F);
        builder.define(FLAWLESS, false);
    }

    @Override
    public void addAdditionalSaveData(NBTTagCompound tag) {
        super.addAdditionalSaveData(tag);

        if (this.getStack() != null)
            tag.setTag("stack", this.getStack().writeToNBT(new NBTTagCompound()));
        tag.setTag("block_state", NbtUtils.writeBlockState(this.getBlockState()));
        tag.setFloat("damage", this.getDamage());
        tag.setFloat("paralysis", this.getParalysis());
        tag.setBoolean("flawless", this.isFlawless());
    }

    @Override
    public void readAdditionalSaveData(NBTTagCompound tag) {
        super.readAdditionalSaveData(tag);

        this.setStack(ItemStack.loadItemStackFromNBT(tag.getCompoundTag("stack")));
        this.setBlockState(NbtUtils.readBlockState(tag.getCompoundTag("block_state")));
        this.setDamage(tag.getFloat("damage"));
        this.setParalysis(tag.getFloat("paralysis"));
        this.setFlawless(tag.getBoolean("flawless"));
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
    public static class TrailProvider extends EntityTrailProvider<LeavesBlockEntity> {
        public TrailProvider(LeavesBlockEntity entity) {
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
            return this.entity.isAlive();
        }

        @Override
        public boolean isTrailGrowing() {
            return this.entity.ticksExisted > 1;
        }

        @Override
        public int getTrailMaxLength() {
            return 10;
        }

        @Override
        public int getTrailFadeInColor() {
            return entity.isFlawless() ? 0xFFFFFF00 : 0xFF00FF00;
        }

        @Override
        public int getTrailFadeOutColor() {
            return entity.isFlawless() ? 0x00FF0000 : 0x80FFFF00;
        }

        @Override
        public double getTrailScale() {
            return 0.15F;
        }
    }
}
