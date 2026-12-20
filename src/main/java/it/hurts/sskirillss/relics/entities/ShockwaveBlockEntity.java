package it.hurts.sskirillss.relics.entities;

import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.utils.WorldUtils;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import it.hurts.sskirillss.relics.utils.mc.DamageSources;
import it.hurts.sskirillss.relics.init.RelicsMobEffects;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.S2CSetEntityMotion;
import it.hurts.sskirillss.relics.utils.TargetingUtils;
import lombok.Getter;
import lombok.Setter;
import it.hurts.sskirillss.relics.utils.mc.BlockPos;
import net.minecraft.nbt.NBTTagCompound;
import it.hurts.sskirillss.relics.utils.mc.NbtUtils;
import it.hurts.sskirillss.relics.entities.compat.EntityDataAccessor;
import it.hurts.sskirillss.relics.entities.compat.EntityDataSerializers;
import it.hurts.sskirillss.relics.entities.compat.SynchedEntityData;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.potion.PotionEffect;
import net.minecraft.entity.Entity;
import it.hurts.sskirillss.relics.entities.compat.EntityType;
import net.minecraft.entity.EntityLivingBase;
import it.hurts.sskirillss.relics.entities.compat.MoverType;
import it.hurts.sskirillss.relics.entities.compat.ModernProjectile;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.init.Blocks;
import it.hurts.sskirillss.relics.utils.mc.BlockState;
import it.hurts.sskirillss.relics.utils.mc.Vec3;

public class ShockwaveBlockEntity extends ModernProjectile {
    private static final EntityDataAccessor<BlockState> BLOCK_STATE = SynchedEntityData.defineId(ShockwaveBlockEntity.class, EntityDataSerializers.BLOCK_STATE);
    private static final EntityDataAccessor<BlockPos> CENTER = SynchedEntityData.defineId(ShockwaveBlockEntity.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(ShockwaveBlockEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> STUN = SynchedEntityData.defineId(ShockwaveBlockEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> KNOCKBACK = SynchedEntityData.defineId(ShockwaveBlockEntity.class, EntityDataSerializers.FLOAT);

    @Getter
    @Setter
    private ItemStack stack = null;

    public BlockState getBlockState() {
        return this.entityData().get(BLOCK_STATE);
    }

    public void setBlockState(BlockState state) {
        this.entityData().set(BLOCK_STATE, state);
    }

    public BlockPos getCenter() {
        return this.entityData().get(CENTER);
    }

    public void setCenter(BlockPos center) {
        this.entityData().set(CENTER, center);
    }

    public float getDamage() {
        return this.entityData().get(DAMAGE);
    }

    public void setDamage(float damage) {
        this.entityData().set(DAMAGE, damage);
    }

    public int getStun() {
        return this.entityData().get(STUN);
    }

    public void setStun(int stun) {
        this.entityData().set(STUN, stun);
    }

    public float getKnockback() {
        return this.entityData().get(KNOCKBACK);
    }

    public void setKnockback(float knockback) {
        this.entityData().set(KNOCKBACK, knockback);
    }

    public ShockwaveBlockEntity(World world) {

        this(RelicsEntities.SHOCKWAVE_BLOCK.get(), world);

    }


    public ShockwaveBlockEntity(EntityType<? extends ShockwaveBlockEntity> pEntityType, World level) {
        super(pEntityType, level);

        this.noClip = true;
    }

    @Override
    public void tick() {
        super.tick();

        this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.075D, 0.0D));

        this.move(MoverType.SELF, this.getDeltaMovement());

        if (this.ticksExisted >= 20)
            this.discard();

        if (!this.worldObj.isRemote)
            processTargets();
    }

    public void processTargets() {
        var level = this.worldObj;
        var center = this.getCenter().getCenter();

        var owner = this.getOwner();

        for (var entity : WorldUtils.getEntitiesOfClass(level, Entity.class, this.getBoundingBox(), entity -> !(entity instanceof ShockwaveBlockEntity) && (owner == null || !owner.getUniqueID().toString().equals(entity.getUniqueID().toString())))) {
            var motion = Vec3.position(entity).add(0F, 1F, 0F).subtract(center).normalize().scale(this.getKnockback());

            if (entity instanceof EntityLivingBase livingEntity) {
                if (!(owner instanceof EntityLivingBase livingOwner) || !TargetingUtils.canHarm(livingOwner, livingEntity, this.getStack(), "bounce"))
                    continue;

                if (entity instanceof EntityPlayerMP player)
                    NetworkHandler.sendToClient(new S2CSetEntityMotion(entity.getEntityId(), motion.toVector3f()), player);
                else
                    Vec3.setDeltaMovement(entity, motion);

                var damage = this.getDamage();

                if (TargetingUtils.hurtEnemy(livingEntity, DamageSources.explosion(livingOwner, this), damage, this.getStack(), "bounce")) {
                    var stun = this.getStun();

                    if (stun > 0)
                        TargetingUtils.addHarmfulEffect(livingEntity, Effects.instance(RelicsMobEffects.STUN, stun, 0, false, false), livingOwner, this.getStack(), "bounce");
                }
            } else {
                Vec3.setDeltaMovement(entity, motion);
            }
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(BLOCK_STATE, BlockState.defaultOf(Blocks.air));
        builder.define(CENTER, BlockPos.ZERO);
        builder.define(DAMAGE, 0F);
        builder.define(STUN, 0);
        builder.define(KNOCKBACK, 0F);
    }

    @Override
    protected void readAdditionalSaveData(NBTTagCompound tag) {
        super.readAdditionalSaveData(tag);

        this.setStack(ItemStack.loadItemStackFromNBT(tag.getCompoundTag("stack")));
        this.setBlockState(NbtUtils.readBlockState(tag.getCompoundTag("block_state")));
        this.setCenter(NbtUtils.readBlockPos(tag, "center").orElse(BlockPos.ZERO));
        this.setDamage(tag.getFloat("damage"));
        this.setStun(tag.getInteger("stun"));
        this.setKnockback(tag.getFloat("knockback"));
    }

    @Override
    protected void addAdditionalSaveData(NBTTagCompound tag) {
        super.addAdditionalSaveData(tag);

        if (this.getStack() != null)
            tag.setTag("stack", this.getStack().writeToNBT(new NBTTagCompound()));
        tag.setTag("block_state", NbtUtils.writeBlockState(this.getBlockState()));
        tag.setTag("center", NbtUtils.writeBlockPos(this.getCenter()));
        tag.setFloat("damage", this.getDamage());
        tag.setInteger("stun", this.getStun());
        tag.setFloat("knockback", this.getKnockback());
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean isOnFire() {
        return false;
    }
}
