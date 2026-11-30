package it.hurts.sskirillss.relics.entities;

import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.entities.compat.EntityDataAccessor;
import it.hurts.sskirillss.relics.entities.compat.EntityDataSerializers;
import it.hurts.sskirillss.relics.entities.compat.EntityType;
import it.hurts.sskirillss.relics.entities.compat.ModernEntity;
import it.hurts.sskirillss.relics.entities.compat.MoverType;
import it.hurts.sskirillss.relics.entities.compat.SynchedEntityData;
import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.init.RelicsRegistries;
import it.hurts.sskirillss.relics.utils.WorldUtils;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * An orb of relic experience: drifts to the nearest player with a relic that is not at its maximum level, merges with
 * other orbs up to 10 points, and gives its experience to one such relic (a quarter more to another).
 *
 * <p>1.7.10 adaptation: the bounding box keeps one size; upstream grows it with the stage.
 */
public class RelicExperienceOrbEntity extends ModernEntity {
    private static final EntityDataAccessor<Integer> EXPERIENCE = SynchedEntityData.defineId(RelicExperienceOrbEntity.class, EntityDataSerializers.INT);

    public RelicExperienceOrbEntity(World world) {
        this(RelicsEntities.RELIC_EXPERIENCE_ORB.get(), world);
    }

    public RelicExperienceOrbEntity(EntityType<? extends RelicExperienceOrbEntity> type, World world) {
        super(type, world);
    }

    public static int getMaxExperience() {
        return 10;
    }

    public int getExperience() {
        return this.entityData().get(EXPERIENCE);
    }

    public void setExperience(int experience) {
        this.entityData().set(EXPERIENCE, experience);
    }

    public int getStage() {
        int stages = 5;

        return Mth.clamp(getExperience() <= 1 ? 1 : Math.min((getExperience() / (getMaxExperience() / Math.max(1, stages - 1))) + 1, stages), 1, stages);
    }

    private static List<ItemStack> gatherRelics(EntityPlayer player) {
        var relics = new ArrayList<ItemStack>();

        for (var source : RelicsRegistries.RELIC_CONTAINER_REGISTRY)
            for (var stack : source.gatherRelics().apply(player))
                if (stack != null && stack.getItem() instanceof IRelicItem)
                    relics.add(stack);

        return relics;
    }

    private static List<ItemStack> getUpgradeableRelics(EntityPlayer player) {
        return gatherRelics(player).stream().filter(entry -> !((IRelicItem) entry.getItem()).getRelicData(player, entry).isMaxLevel()).toList();
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.isNoGravity())
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.03D, 0.0D));

        // Pushed out of blocks it spawned in, as upstream's moveTowardsClosestSpace.
        this.func_145771_j(this.posX, (this.boundingBox.minY + this.boundingBox.maxY) / 2.0D, this.posZ);

        if (this.ticksExisted >= 15 && !this.worldObj.isRemote) {
            if (this.getExperience() < getMaxExperience()) {
                for (var orb : WorldUtils.getEntitiesOfClass(this.worldObj, RelicExperienceOrbEntity.class, this.boundingBox)) {
                    if (orb == this || orb.isDead || orb.getExperience() >= getMaxExperience())
                        continue;

                    int diff = getMaxExperience() - this.getExperience();

                    if (orb.getExperience() < diff) {
                        this.setExperience(this.getExperience() + orb.getExperience());

                        orb.setDead();
                    } else {
                        orb.setExperience(orb.getExperience() - diff);

                        this.setExperience(getMaxExperience());
                    }
                }
            }

            double maxDistance = 16;

            EntityPlayer player = null;
            var closest = maxDistance * maxDistance;

            for (var entry : WorldUtils.getEntitiesOfClass(this.worldObj, EntityPlayer.class, this.boundingBox.expand(maxDistance, maxDistance, maxDistance))) {
                var distance = this.getDistanceSqToEntity(entry);

                if (distance < closest && !entry.isDead && !getUpgradeableRelics(entry).isEmpty()) {
                    closest = distance;
                    player = entry;
                }
            }

            if (player != null) {
                var target = Vec3.position(player).add(0F, player.height / 2F, 0F);

                this.setDeltaMovement(this.getDeltaMovement().add(target.subtract(this.position()).normalize().scale((maxDistance - this.position().distanceTo(Vec3.position(player))) / (maxDistance * 10))));

                if (this.position().distanceTo(Vec3.position(player)) <= player.width * 1.25F)
                    this.giveTo(player);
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
            this.setDead();
    }

    private void giveTo(EntityPlayer player) {
        var upgradeable = getUpgradeableRelics(player);

        if (upgradeable.isEmpty())
            return;

        var stack = upgradeable.get(this.random.nextInt(upgradeable.size()));
        var relic = (IRelicItem) stack.getItem();

        relic.getRelicData(player, stack).getLevelingData().addExperience(this.getExperience());

        var toSpread = this.getExperience() * 0.25D;

        if (toSpread > 0) {
            var others = gatherRelics(player).stream()
                    .filter(entry -> entry != stack && !((IRelicItem) entry.getItem()).getRelicData(player, entry).isMaxLevel())
                    .toList();

            if (!others.isEmpty()) {
                var other = others.get(this.random.nextInt(others.size()));

                ((IRelicItem) other.getItem()).getRelicData(player, other).getLevelingData().addExperience(toSpread);
            }
        }

        this.setDead();

        this.worldObj.playSoundAtEntity(this, "random.orb", 0.5F, 1.25F + this.random.nextFloat() * 0.75F);
    }

    @Override
    protected void readAdditionalSaveData(NBTTagCompound tag) {
        this.setExperience(tag.getInteger("experience"));
    }

    @Override
    protected void addAdditionalSaveData(NBTTagCompound tag) {
        tag.setInteger("experience", this.getExperience());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(EXPERIENCE, 0);
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }
}
