package it.hurts.sskirillss.relics.items.relics.feet;

import it.hurts.sskirillss.relics.utils.KnownMovement;
import it.hurts.sskirillss.relics.utils.mc.DamageSources;
import it.hurts.sskirillss.relics.client.particles.GhostlyFogParticle;
import it.hurts.sskirillss.relics.entities.SpringyBootShockwaveBlockEntity;
import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.init.RelicsItems;
import it.hurts.sskirillss.relics.init.RelicsSounds;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.S2CSpawnParticle;
import it.hurts.sskirillss.relics.network.packets.item.springy_boot.S2CBounceFromSurface;
import it.hurts.sskirillss.relics.utils.EntityUtils;
import it.hurts.sskirillss.relics.utils.ServerScheduler;
import it.hurts.sskirillss.relics.utils.WorldUtils;
import it.hurts.sskirillss.relics.utils.mc.BlockPos;
import net.minecraft.world.WorldServer;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import it.hurts.sskirillss.relics.utils.mc.ChunkPos;
import net.minecraft.world.World;
import it.hurts.sskirillss.relics.utils.mc.BlockState;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import org.joml.Vector3f;
import java.util.ArrayList;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;

/**
 * The Springy Boot's landing. Upstream hooks {@code Block#fallOn} and {@code Block#updateEntityAfterFallOn} with a
 * mixin; 1.7.10 fires {@link LivingFallEvent} on landing, before the vertical motion is cleared, so both parts run
 * here in the same order: first the fall (no damage while leaping), then the bounce or the shockwave.
 */
@EventBusSubscriber
public class SpringyBootLanding {
    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        EntityLivingBase livingEntity = event.entityLiving;

        fallOn(event, livingEntity);
        afterFallOn(livingEntity);
    }

    private static void fallOn(LivingFallEvent event, EntityLivingBase livingEntity) {
        

        var mayContinue = false;

        for (var stack : EntityUtils.findEquippedCurios(livingEntity, RelicsItems.SPRINGY_BOOT.get())) {
            if (!(stack != null && stack.getItem() instanceof SpringyBootItem relic))
                continue;

            if (relic.isLeaped(stack)) {
                if (!livingEntity.worldObj.isRemote) {
                    if (KnownMovement.of(livingEntity).y() > -0.75D) {
                        relic.setLeaped(stack, false);
                        relic.setLeaps(stack, 0);
                    } else {
                        if (livingEntity.isSneaking()) {
                            relic.setLeaped(stack, false);
                            relic.setLeaps(stack, 0);
                        }
                    }
                }

                mayContinue = true;
            }
        }

        // Upstream calls causeFallDamage with a multiplier of 0: the landing hurts nothing.
        if (mayContinue)
            event.distance = 0F;
    }

    private static void afterFallOn(EntityLivingBase livingEntity) {
        

        var level = livingEntity.worldObj;

        var waveIndex = 0;

        for (var stack : EntityUtils.findEquippedCurios(livingEntity, RelicsItems.SPRINGY_BOOT.get())) {
            if (!(stack != null && stack.getItem() instanceof SpringyBootItem relic))
                continue;

            if (relic.isLeaped(stack)) {
                if (relic.getBounceCooldown(stack) <= 0) {
                    if (!livingEntity.worldObj.isRemote) {
                        var motion = KnownMovement.of(livingEntity);
                        var speed = motion.y();

                        if (speed <= -0.75D) {
                            relic.addBounceCooldown(stack, 5);
                            relic.addLeaps(stack, 1);

                            speed = Math.abs(speed);

                            if (!livingEntity.isSneaking()) {
                                if (!level.isRemote) {
                                    relic.getRelicData(livingEntity, stack).getLevelingData().addExperience("bounce", "bounce", 1);

                                    relic.getRelicData(livingEntity, stack).getAbilitiesData().getAbilityData("bounce").getStatisticData().getMetricData("secondary_bounces").addValue(1);
                                }

                                WorldUtils.playSound(level, BlockPos.of(livingEntity), RelicsSounds.SPRING_BOING.get(), (float) Math.clamp(0.5F + speed * 0.5F, 0.5F, 2F), (float) Math.max(0.1F, 2F - speed * 0.75F));

                                NetworkHandler.sendToClientsTrackingEntityAndSelf(new S2CBounceFromSurface(livingEntity.getEntityId(), motion.multiply(1F, -1F, 1F).toVector3f()), livingEntity);

                                SpringyBootItem.spawnBounceFog(level, livingEntity, Math.max(1.1D, speed * 0.85D), 12 + Mth.ceil(speed * 2.5D));
                            } else {
                                if (relic.getRelicData(livingEntity, stack).getAbilitiesData().getAbilityData("bounce").getRankModifierData("shockwave").isEnabled()) {
                                    var delayTicks = waveIndex * 20;

                                    var center = BlockPos.of(livingEntity);
                                    var verticalSpeed = Math.abs(KnownMovement.of(livingEntity).y());
                                    var radius = (int) Math.min(25, Math.round((1 + relic.getRelicData(livingEntity, stack).getAbilitiesData().getAbilityData("bounce").getStatData("radius").getValue()) * verticalSpeed));
                                    var damage = (float) relic.getRelicData(livingEntity, stack).getAbilitiesData().getAbilityData("bounce").getStatData("damage").getValue();
                                    var stun = (int) relic.getRelicData(livingEntity, stack).getAbilitiesData().getAbilityData("bounce").getStatData("stun").getValue() * 20;
                                    var serverLevel = (WorldServer) level;

                                    relic.getRelicData(livingEntity, stack).getLevelingData().addExperience("bounce", "create_shockwave", radius);

                                    ServerScheduler.schedule(delayTicks, () -> {
                                        relic.getRelicData(livingEntity, stack).getAbilitiesData().getAbilityData("bounce").getStatisticData().getMetricData("shockwaves_amount").addValue(1);

                                        var poses = new ArrayList<BlockPos>();

                                        for (var i = -radius; i <= radius; i++) {
                                            var r1 = (int) Mth.sqrt(radius * radius - i * i);

                                            for (var j = -r1; j <= r1; j++)
                                                poses.add(center.offset(i, 0, j));
                                        }

                                        for (var step = 0; step <= radius; step++) {
                                            var finalStep = step;

                                            ServerScheduler.schedule(finalStep, () -> {
                                                var height = 0.25F;

                                                poses.stream().filter(pos -> {
                                                    var dx = pos.getX() - center.getX();
                                                    var dz = pos.getZ() - center.getZ();

                                                    var dist = Math.hypot(dx, dz);

                                                    return dist >= finalStep && dist < finalStep + 1;
                                                }).forEach(entryPos -> {
                                                    var centerY = center.getY();
                                                    var maxOffset = 8;

                                                    var groundY = WorldUtils.findSurfaceY(level, entryPos.getX(), entryPos.getZ(), centerY, maxOffset);

                                                    var minAllowedY = Math.max(0, centerY - maxOffset);
                                                    var maxAllowedY = Math.min(level.getHeight(), centerY + maxOffset);

                                                    if (groundY < minAllowedY || groundY > maxAllowedY)
                                                        return;

                                                    var surfacePos = new BlockPos(entryPos.getX(), groundY, entryPos.getZ());
                                                    var shockwave = new SpringyBootShockwaveBlockEntity(RelicsEntities.SHOCKWAVE_BLOCK.get(), level);

                                                    shockwave.setDamage(damage);
                                                    shockwave.setStun(stun);
                                                    shockwave.setPos(surfacePos.getX() + 0.5F, surfacePos.getY(), surfacePos.getZ() + 0.5F);
                                                    shockwave.setBlockState(BlockState.of(level, surfacePos));
                                                    shockwave.setDeltaMovement(0, height, 0);
                                                    shockwave.setOwner(livingEntity);
                                                    shockwave.setCenter(surfacePos);
                                                    shockwave.setKnockback(1F);
                                                    shockwave.setStack(stack);

                                                    level.spawnEntityInWorld(shockwave);

                                                    var px = surfacePos.getX() + 0.15D + level.rand.nextDouble() * 0.7D;
                                                    var pz = surfacePos.getZ() + 0.15D + level.rand.nextDouble() * 0.7D;

                                                    var direction = new Vec3(px - (center.getX() + 0.5D), 0D, pz - (center.getZ() + 0.5D));

                                                    if (direction.lengthSqr() < 0.001D)
                                                        direction = new Vec3(level.rand.nextDouble() - 0.5D, 0D, level.rand.nextDouble() - 0.5D);

                                                    direction = direction.normalize();

                                                    var particleSpeed = 0.008D + level.rand.nextDouble() * 0.012D;
                                                    var lifetime = 10 + level.rand.nextInt(25);
                                                    var fogPosition = new Vector3f((float) px, surfacePos.getY() + 0.04F, (float) pz);
                                                    var fogMotion = new Vector3f((float) (direction.x * particleSpeed), height / 2F, (float) (direction.z * particleSpeed));

                                                    NetworkHandler.sendToClientsTrackingChunk(new S2CSpawnParticle(new GhostlyFogParticle.Options(lifetime), fogPosition, fogMotion), serverLevel, new ChunkPos(surfacePos));
                                                });
                                            });
                                        }
                                    });

                                    waveIndex++;
                                }
                            }
                        }
                    }
                }

            }
        }
    }
}
