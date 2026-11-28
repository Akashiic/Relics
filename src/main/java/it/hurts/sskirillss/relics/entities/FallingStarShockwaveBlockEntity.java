package it.hurts.sskirillss.relics.entities;

import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.utils.WorldUtils;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import it.hurts.sskirillss.relics.utils.mc.DamageSources;
import it.hurts.sskirillss.relics.init.RelicsMobEffects;
import it.hurts.sskirillss.relics.items.relics.back.MidnightMantleItem;
import it.hurts.sskirillss.relics.utils.TargetingUtils;
import net.minecraft.potion.PotionEffect;
import net.minecraft.entity.Entity;
import it.hurts.sskirillss.relics.entities.compat.EntityType;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

public class FallingStarShockwaveBlockEntity extends ShockwaveBlockEntity {
    public FallingStarShockwaveBlockEntity(World world) {
        this(RelicsEntities.FALLING_STAR_SHOCKWAVE_BLOCK.get(), world);
    }

    public FallingStarShockwaveBlockEntity(EntityType<? extends ShockwaveBlockEntity> pEntityType, World level) {
        super(pEntityType, level);
    }

    @Override
    public void processTargets() {
        var level = this.worldObj;
        var owner = this.getOwner();

        for (var entity : WorldUtils.getEntitiesOfClass(level, Entity.class, this.boundingBox, entity -> !(entity instanceof ShockwaveBlockEntity) && (owner == null || !owner.getUniqueID().toString().equals(entity.getUniqueID().toString())))) {
            if (entity instanceof EntityLivingBase livingEntity) {
                if (!TargetingUtils.canHarm(owner, livingEntity, this.getStack(), "starfall"))
                    continue;

                var damage = this.getDamage();

                if (TargetingUtils.hurtEnemy(livingEntity, DamageSources.explosion(owner, this), damage, this.getStack(), "starfall")) {
                    var stun = this.getStun();

                    if (stun > 0)
                        TargetingUtils.addHarmfulEffect(livingEntity, Effects.instance(RelicsMobEffects.STUN, stun, 0, false, false), owner, this.getStack(), "starfall");

                    var stack = this.getStack();

                    if (stack != null && stack.getItem() instanceof MidnightMantleItem relic && owner instanceof EntityLivingBase livingOwner) {
                        relic.getRelicData(livingOwner, stack).getAbilitiesData().getAbilityData("starfall").getStatisticData().getMetricData("shockwave_targets").addValue(1);

                        relic.getRelicData(livingOwner, stack).getLevelingData().addExperience("starfall", "shockwave_hit", 1);

                        relic.getRelicData(livingOwner, stack).getAbilitiesData().getAbilityData("starfall").getStatisticData().getMetricData("shockwave_damage").addValue(damage);

                        if (stun > 0)
                            relic.getRelicData(livingOwner, stack).getAbilitiesData().getAbilityData("starfall").getStatisticData().getMetricData("shockwave_stun").addValue(stun / 20F);
                    }
                }
            }
        }
    }
}
