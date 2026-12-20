package it.hurts.sskirillss.relics.entities;

import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.utils.WorldUtils;
import it.hurts.sskirillss.relics.utils.mc.BlockState;
import it.hurts.sskirillss.relics.entities.compat.ModernEntity;
import it.hurts.sskirillss.relics.octolib.particle.trail.EntityTrailProvider;
import it.hurts.sskirillss.relics.init.RelicsItems;
import it.hurts.sskirillss.relics.items.relics.head.PiglinMaskItem;
import it.hurts.sskirillss.relics.utils.RelicStacks;
import it.hurts.sskirillss.relics.utils.mc.BlockPos;
import net.minecraft.nbt.NBTTagCompound;
import it.hurts.sskirillss.relics.entities.compat.EntityDataAccessor;
import it.hurts.sskirillss.relics.entities.compat.EntityDataSerializers;
import it.hurts.sskirillss.relics.entities.compat.SynchedEntityData;
import it.hurts.sskirillss.relics.client.compat.SoundEvents;
import net.minecraft.entity.Entity;
import it.hurts.sskirillss.relics.entities.compat.EntityType;
import net.minecraft.entity.EntityLivingBase;
import it.hurts.sskirillss.relics.entities.compat.MoverType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import java.util.List;

public class GoldenToothEntity extends ModernEntity {
    private static final EntityDataAccessor<Integer> STACKS = SynchedEntityData.defineId(GoldenToothEntity.class, EntityDataSerializers.INT);

    public GoldenToothEntity(World world) {

        this(RelicsEntities.GOLDEN_TOOTH.get(), world);

    }


    public GoldenToothEntity(EntityType<? extends GoldenToothEntity> type, World level) {
        super(type, level);
    }

    public int getStacks() {
        return this.entityData().get(GoldenToothEntity.STACKS);
    }

    public void setStacks(int experience) {
        this.entityData().set(GoldenToothEntity.STACKS, experience);
    }

    private List<ItemStack> getSuitableRelics(EntityLivingBase entity) {
        return RelicStacks.lookup(entity, RelicsItems.PIGLIN_MASK.get(), "looting").located().getStacks();
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.isNoGravity())
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.03D, 0.0D));

        // Pushed out of blocks it spawned in, as upstream's moveTowardsClosestSpace.
        this.func_145771_j(this.posX, (this.boundingBox.minY + this.boundingBox.maxY) / 2.0D, this.posZ);

        if (this.ticksExisted >= 15) {
            for (var tooth : WorldUtils.getEntitiesOfClass(this.worldObj, GoldenToothEntity.class, this.boundingBox)) {
                if (tooth.getUUID().equals(this.getUUID()) || tooth.isRemoved())
                    continue;

                this.setStacks(this.getStacks() + tooth.getStacks());

                tooth.discard();
            }

            double maxDistance = 16;

            EntityPlayer player = null;
            var closest = maxDistance * maxDistance;

            for (var entry : WorldUtils.getEntitiesOfClass(this.worldObj, EntityPlayer.class, this.boundingBox.expand(maxDistance, maxDistance, maxDistance))) {
                var distance = this.getDistanceSqToEntity(entry);

                if (distance < closest && !entry.isDead && !this.getSuitableRelics(entry).isEmpty()) {
                    closest = distance;
                    player = entry;
                }
            }

            if (player != null) {
                this.setDeltaMovement(this.getDeltaMovement().add(Vec3.position(player).add(0F, player.height / 2F, 0F).subtract(this.position()).normalize().scale((maxDistance - this.position().distanceTo(Vec3.position(player))) / (maxDistance * 10))));

                if (this.position().distanceTo(Vec3.position(player)) <= player.width * 1.25F) {
                    var suitable = this.getSuitableRelics(player);

                    for (var stack : suitable) {
                        var relic = ((PiglinMaskItem) stack.getItem());

                        if (relic.getStacks(stack) < PiglinMaskItem.getMaxStacks()) {
                            relic.addStacks(stack, this.getStacks());
                            relic.setDuration(player, stack, relic.getMaxDuration(player, stack));

                            relic.getRelicData(player, stack).getAbilitiesData().getAbilityData("looting").getStatisticData().getMetricData("teeth_picked_up").addValue(this.getStacks());
                            relic.getRelicData(player, stack).getLevelingData().addExperience("looting", "stack", this.getStacks());
                        }

                        if (!this.worldObj.isRemote && !player.inventory.addItemStackToInventory(new ItemStack(RelicsItems.GOLDEN_TOOTH.get(), this.getStacks())))
                            player.dropPlayerItemWithRandomChoice(new ItemStack(RelicsItems.GOLDEN_TOOTH.get(), this.getStacks()), false);

                        this.discard();

                        this.worldObj.playSoundAtEntity(this, "random.orb", 0.5F, 1.25F + this.rand.nextFloat() * 0.75F);

                        break;
                    }
                }
            }
        }

        this.move(MoverType.SELF, this.getDeltaMovement());

        var friction = 0.98F;

        if (this.onGround()) {
            var below = this.worldObj.getBlock(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.boundingBox.minY - 0.001D), MathHelper.floor_double(this.posZ));

            friction = below.slipperiness * 0.98F;
        }

        this.setDeltaMovement(this.getDeltaMovement().multiply(friction, 0.98D, friction));

        if (this.onGround())
            this.setDeltaMovement(this.getDeltaMovement().multiply(1D, -0.9D, 1D));

        if (this.ticksExisted >= 1000)
            this.discard();
    }

    @Override
    protected void readAdditionalSaveData(NBTTagCompound tag) {
        this.setStacks(tag.getInteger("stacks"));
    }

    @Override
    protected void addAdditionalSaveData(NBTTagCompound tag) {
        tag.setInteger("stacks", this.getStacks());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(STACKS, 0);
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @SideOnly(Side.CLIENT)
    public static class TrailProvider extends EntityTrailProvider<GoldenToothEntity> {
        public TrailProvider(GoldenToothEntity entity) {
            super(entity);
        }

        @Override
        public Vec3 getTrailPosition(float partialTicks) {
            return this.entity.getPosition(partialTicks).add(0F, 0.45F, 0F);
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
            return 0x00FF0000;
        }

        @Override
        public double getTrailScale() {
            return 0.1F;
        }
    }
}