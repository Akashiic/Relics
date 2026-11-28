package it.hurts.sskirillss.relics.entities;

import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.utils.WorldUtils;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import it.hurts.sskirillss.relics.utils.mc.DamageSources;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import it.hurts.sskirillss.relics.init.RelicsMobEffects;
import it.hurts.sskirillss.relics.items.relics.feet.SpringyBootItem;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.S2CSetEntityMotion;
import it.hurts.sskirillss.relics.utils.TargetingUtils;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.potion.PotionEffect;
import net.minecraft.entity.Entity;
import it.hurts.sskirillss.relics.entities.compat.EntityType;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

public class SpringyBootShockwaveBlockEntity extends ShockwaveBlockEntity {
    public SpringyBootShockwaveBlockEntity(World world) {
        this(RelicsEntities.SPRINGY_BOOT_SHOCKWAVE_BLOCK.get(), world);
    }

    public SpringyBootShockwaveBlockEntity(EntityType<? extends ShockwaveBlockEntity> pEntityType, World level) {
        super(pEntityType, level);
    }

    @Override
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

                    var stack = this.getStack();

                    if (stack != null && stack.getItem() instanceof SpringyBootItem relic) {
                        relic.getRelicData(livingOwner, stack).getAbilitiesData().getAbilityData("bounce").getStatisticData().getMetricData("shockwave_targets").addValue(1);

                        relic.getRelicData(livingOwner, stack).getLevelingData().addExperience("bounce", "shockwave_hit", 1);

                        relic.getRelicData(livingOwner, stack).getAbilitiesData().getAbilityData("bounce").getStatisticData().getMetricData("shockwave_damage").addValue(damage);

                        if (stun > 0)
                            relic.getRelicData(livingOwner, stack).getAbilitiesData().getAbilityData("bounce").getStatisticData().getMetricData("shockwave_stun").addValue(stun / 20D);
                    }
                }
            } else {
                Vec3.setDeltaMovement(entity, motion);
            }
        }
    }
}
