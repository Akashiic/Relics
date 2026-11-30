package it.hurts.sskirillss.relics.entities;

import it.hurts.sskirillss.relics.entities.compat.EntityType;
import it.hurts.sskirillss.relics.entities.compat.HitResult;
import it.hurts.sskirillss.relics.entities.compat.ModernThrowableProjectile;
import it.hurts.sskirillss.relics.init.RelicsEntities;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class ThrownRelicExperienceBottle extends ModernThrowableProjectile {
    /** The splash color: 1.7.10 has no luck potion, poison's green is the closest. */
    private static final int SPLASH_POTION = 8196;

    public ThrownRelicExperienceBottle(World world) {
        this(RelicsEntities.THROWN_RELIC_EXPERIENCE_BOTTLE.get(), world);
    }

    public ThrownRelicExperienceBottle(EntityType<? extends ThrownRelicExperienceBottle> type, World world) {
        super(type, world);
    }

    public ThrownRelicExperienceBottle(World world, EntityLivingBase thrower) {
        this(world);

        this.setOwner(thrower);
        this.setPosition(thrower.posX, thrower.posY + thrower.getEyeHeight() - 0.1D, thrower.posZ);
    }

    public ThrownRelicExperienceBottle(World world, double x, double y, double z) {
        this(world);

        this.setPosition(x, y, z);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.07D;
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);

        if (this.worldObj.isRemote)
            return;

        var x = MathHelper.floor_double(this.posX);
        var y = MathHelper.floor_double(this.posY);
        var z = MathHelper.floor_double(this.posZ);

        this.worldObj.playAuxSFX(2002, x, y, z, SPLASH_POTION);

        var steps = 10 + this.random.nextInt(10);

        for (var i = 0; i < steps; i++) {
            var orb = new RelicExperienceOrbEntity(this.worldObj);

            orb.setExperience(1 + this.random.nextInt(3));
            orb.setPosition(x + 0.5D, y + 0.5D, z + 0.5D);
            orb.motionX = (-1 + 2 * this.random.nextFloat()) * 0.15F;
            orb.motionY = 0.1F + this.random.nextFloat() * 0.2F;
            orb.motionZ = (-1 + 2 * this.random.nextFloat()) * 0.15F;

            this.worldObj.spawnEntityInWorld(orb);
        }

        this.setDead();
    }
}
