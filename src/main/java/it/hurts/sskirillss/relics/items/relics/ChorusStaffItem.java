package it.hurts.sskirillss.relics.items.relics;

import it.hurts.sskirillss.relics.utils.KnownMovement;
import it.hurts.sskirillss.relics.utils.WorldUtils;
import it.hurts.sskirillss.relics.utils.mc.Particles;
import it.hurts.sskirillss.relics.utils.mc.BlockState;
import it.hurts.sskirillss.relics.api.relics.AbilityMetricTemplate;
import it.hurts.sskirillss.relics.api.relics.AbilityStatisticTemplate;
import it.hurts.sskirillss.relics.api.relics.RelicTemplate;
import it.hurts.sskirillss.relics.api.relics.VisibilityState;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilitiesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.ExperienceSourceTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.ExperienceSourcesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.StatStackingType;
import it.hurts.sskirillss.relics.dev.chromatic_aberration.ChromaticAberration;
import it.hurts.sskirillss.relics.dev.chromatic_aberration.ChromaticAberrationManager;
import it.hurts.sskirillss.relics.dev.shake.Shake;
import it.hurts.sskirillss.relics.dev.shake.ShakeManager;
import it.hurts.sskirillss.relics.init.RelicsDataComponents;
import it.hurts.sskirillss.relics.init.RelicsRelicContainers;
import it.hurts.sskirillss.relics.init.RelicsScalingModels;
import it.hurts.sskirillss.relics.items.relics.base.RelicItem;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.LevelingTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.misc.LootEntries;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.S2CSetEntityMotion;
import it.hurts.sskirillss.relics.utils.FlawlessUtils;
import it.hurts.sskirillss.relics.utils.MathUtils;
import it.hurts.sskirillss.relics.utils.ParticleUtils;
import it.hurts.sskirillss.relics.utils.RelicStacks;
import it.hurts.sskirillss.relics.utils.ServerScheduler;
import it.hurts.sskirillss.relics.utils.mc.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import it.hurts.sskirillss.relics.client.compat.SoundEvents;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import it.hurts.sskirillss.relics.items.compat.InteractionHand;
import it.hurts.sskirillss.relics.items.compat.InteractionResultHolder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.MovingObjectPosition;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.world.World;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import net.minecraftforge.event.entity.living.LivingFallEvent;

import java.awt.*;

public class ChorusStaffItem extends RelicItem {
    @Override
    public RelicTemplate constructDefaultRelicTemplate() {
        return RelicTemplate.builder()
                .abilities(AbilitiesTemplate.builder()
                        .ability(AbilityTemplate.builder("blink")
                                .rankModifier(1, "flicker")
                                .rankModifier(3, "safe_fall")
                                .rankModifier(5, "ascent")
                                .levelContribution(10)
                                .stat(AbilityStatTemplate.builder("distance")
                                        .activeContainers(RelicsRelicContainers.HANDS.get())
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(10D, 15D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 30D)
                                        .formatValue(value -> (int) MathUtils.round(value, 0))
                                        .build())
                                .stat(AbilityStatTemplate.builder("max_charge")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(3D, 5D)
                                        .targetValue(RelicsScalingModels.ADDITIVE.get(), 40D)
                                        .rounding(Math::round)
                                        .build())
                                .stat(AbilityStatTemplate.builder("cooldown")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(30D, 15D)
                                        .thresholdValue(1D, Double.MAX_VALUE)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 5D)
                                        .formatValue(value -> (int) MathUtils.round(value, 0))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source("blink")
                                        .source(ExperienceSourceTemplate.builder("flicker")
                                                .rankModifierVisibilityState("flicker", VisibilityState.OBFUSCATED)
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("safe_fall")
                                                .rankModifierVisibilityState("safe_fall", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("blinks_amount")
                                                .formatValue((value) -> String.valueOf(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("distance_traveled")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("targets")
                                                .formatValue((value) -> String.valueOf(value.intValue()))
                                                .rankModifierVisibilityState("flicker", VisibilityState.OBFUSCATED)
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("safe_falls")
                                                .formatValue((value) -> String.valueOf(value.intValue()))
                                                .rankModifierVisibilityState("safe_fall", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 14, 4).star(1, 8, 6).star(2, 19, 13).star(3, 12, 14).star(4, 3, 15).star(5, 7, 22).star(6, 14, 22).star(7, 7, 28)
                                        .link(7, 5).link(5, 4).link(5, 6).link(5, 3).link(3, 2).link(3, 1).link(3, 0)
                                        .build())
                                .build())
                        .build())
                .leveling(LevelingTemplate.builder()
                        .initialCost(100)
                        .step(200)
                        .build())
                .loot(LootTemplate.builder()
                        .entry(LootEntries.END_LIKE, LootEntries.THE_END)
                        .build())
                .build();
    }

    public int getMaxCharge(EntityLivingBase entity, ItemStack stack) {
        return (int) this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("blink").getStatData("max_charge").getValue();
    }

    public int getCharge(EntityLivingBase entity, ItemStack stack) {
        return Math.clamp(RelicsDataComponents.CHORUS_STAFF_CHARGE.getOrDefault(stack, 0), 0, this.getMaxCharge(entity, stack));
    }

    public void setCharge(EntityLivingBase entity, ItemStack stack, int charge) {
        RelicsDataComponents.CHORUS_STAFF_CHARGE.set(stack, Math.clamp(charge, 0, this.getMaxCharge(entity, stack)));
    }

    public void addCharge(EntityLivingBase entity, ItemStack stack, int charge) {
        this.setCharge(entity, stack, this.getCharge(entity, stack) + charge);
    }

    public void setSafeFall(ItemStack stack, boolean state) {
        RelicsDataComponents.CHORUS_STAFF_SAFE_FALL.set(stack, state);
    }

    public boolean shouldSafeFall(ItemStack stack) {
        return RelicsDataComponents.CHORUS_STAFF_SAFE_FALL.getOrDefault(stack, false);
    }

    private static RelicStacks getArmedStaffs(EntityPlayer player) {
        return RelicStacks.lookup(player, stack -> stack != null && stack.getItem() instanceof ChorusStaffItem, "blink").located()
                .filter(entry -> ((ChorusStaffItem) entry.relic()).shouldSafeFall(entry.stack()));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(World level, EntityPlayer player, InteractionHand hand) {
        var stack = player.getHeldItem();

        var ability = this.getRelicData(player, stack).getAbilitiesData().getAbilityData("blink");

        if (!ability.getStatData("distance").isAvailable())
            return InteractionResultHolder.pass(stack);

        var radius = this.getRelicData(player, stack).getAbilitiesData().getAbilityData("blink").getStatData("distance").getValue();

        var eyePos = Vec3.eyePosition(player);
        var lookAngle = Vec3.viewVector(player).normalize();

        var destination = eyePos.add(lookAngle.scale(radius));

        // Upstream: ClipContext.Block.COLLIDER, Fluid.NONE. Blocks without a collision box are passed through.
        var hit = level.func_147447_a(eyePos.toVanilla(), destination.toVanilla(), false, true, false);
        var hitBlock = hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK;
        var hitLocation = hitBlock ? new Vec3(hit.hitVec.xCoord, hit.hitVec.yCoord, hit.hitVec.zCoord) : destination;

        var impulse = Vec3.ZERO;

        var charge = this.getCharge(player, stack);

        if (charge <= 0)
            return InteractionResultHolder.pass(stack);

        if (this.getRelicData(player, stack).getAbilitiesData().getAbilityData("blink").getRankModifierData("ascent").isEnabled()
                && hitBlock && hitLocation.distanceTo(eyePos) <= radius) {
            var maxUp = (int) Math.floor(radius - eyePos.distanceTo(hitLocation));

            Vec3 feetPos = null;

            for (int i = 1; i <= maxUp && hit.blockY + i < level.getHeight(); i++) {
                var y = hit.blockY + i;

                if (level.isAirBlock(hit.blockX, y, hit.blockZ) && level.isAirBlock(hit.blockX, y + 1, hit.blockZ)) {
                    feetPos = new Vec3(hit.blockX + 0.5D, y, hit.blockZ + 0.5D);

                    break;
                }
            }

            if (feetPos != null)
                destination = feetPos;
            else
                destination = hitLocation.subtract(lookAngle.scale(0.5));
        } else {
            destination = hitLocation;

            var below = BlockPos.containing(destination).below();

            if (!BlockState.of(level, below).blocksMotion())
                destination = destination.add(0, -1, 0);

            var extra = Math.min(KnownMovement.of(player).length(), 5);

            impulse = lookAngle.scale(1.25 + extra);
        }

        var random = level.rand;

        var shift = player.height / 2F;
        var from = Vec3.position(player).add(0F, shift, 0F);
        var to = destination.add(0F, shift, 0F);

        if (!level.isRemote) {
            level.playSoundEffect(from.x, from.y, from.z, "mob.endermen.portal", 1F, 1F);
            level.playSoundEffect(to.x, to.y, to.z, "mob.endermen.portal", 1F, 1F);

            ServerScheduler.schedule(1, () -> {
                var direction = to.subtract(from);
                var dist = Math.max(0.001, direction.length());

                var forward = direction.scale(1.0 / dist);
                var up = Math.abs(forward.y) < 0.99 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0);
                var right = forward.cross(up).normalize();
                var binormal = forward.cross(right).normalize();

                var pointCount = Math.max(2, (int) Math.round(dist));
                var points = new Vec3[pointCount];

                for (int i = 0; i < pointCount; i++) {
                    var t = i / (float) (pointCount - 1);

                    var base = new Vec3(Mth.lerp(t, from.x, to.x), Mth.lerp(t, from.y, to.y), Mth.lerp(t, from.z, to.z));
                    var wobble = 1F + 0.5F * (float) Math.sin(t * Math.PI);

                    var ox = (random.nextFloat() - 0.5F) * wobble;
                    var oy = (random.nextFloat() - 0.5F) * wobble;

                    points[i] = base.add(right.scale(ox)).add(binormal.scale(oy));
                }

                var segments = 12;

                for (int i = 0; i < pointCount - 1; i++) {
                    var p0 = points[i];
                    var p1 = points[i + 1];

                    for (int s = 0; s <= segments; s++) {
                        var t = s / (float) segments;

                        var px = Mth.lerp(t, p0.x, p1.x);
                        var py = Mth.lerp(t, p0.y, p1.y);
                        var pz = Mth.lerp(t, p0.z, p1.z);

                        if (level instanceof WorldServer serverLevel)
                            Particles.send(serverLevel, ParticleUtils.constructSimpleSpark(FlawlessUtils.getColor(player, stack, new Color(155 + random.nextInt(100), 80, 255)), 1F, 3, 0.5F), px, py, pz, 1, 0, 0, 0, 0);
                    }
                }
            });

            if (player instanceof EntityPlayerMP serverPlayer) {
                if (serverPlayer.isRiding())
                    serverPlayer.mountEntity(null);

                serverPlayer.playerNetServerHandler.setPlayerLocation(destination.x, destination.y, destination.z, player.rotationYaw, player.rotationPitch);

                serverPlayer.fallDistance = 0;

                NetworkHandler.sendToClient(new S2CSetEntityMotion(player.getEntityId(), impulse.toVector3f()), serverPlayer);

                var finalImpulse = impulse;

                ServerScheduler.schedule(1, () -> NetworkHandler.sendToClient(new S2CSetEntityMotion(player.getEntityId(), finalImpulse.toVector3f()), serverPlayer));

                this.addCharge(player, stack, -1);

                this.getRelicData(player, stack).getLevelingData().addExperience("blink", "blink", 1);

                this.getRelicData(player, stack).getAbilitiesData().getAbilityData("blink").getStatisticData().getMetricData("blinks_amount").addValue(1);
                this.getRelicData(player, stack).getAbilitiesData().getAbilityData("blink").getStatisticData().getMetricData("distance_traveled").addValue(from.distanceTo(to));

                if (this.getRelicData(player, stack).getAbilitiesData().getAbilityData("blink").getRankModifierData("safe_fall").isEnabled()) {
                    for (var entry : getArmedStaffs(player))
                        ((ChorusStaffItem) entry.relic()).setSafeFall(entry.stack(), false);

                    this.setSafeFall(stack, true);
                }

                if (this.getRelicData(player, stack).getAbilitiesData().getAbilityData("blink").getRankModifierData("flicker").isEnabled()) {
                    for (var mob : WorldUtils.getEntitiesOfClass(level, EntityLiving.class, player.boundingBox.expand(32D, 32D, 32D))) {
                        var targeted = mob.getAttackTarget() == player;

                        if (mob instanceof EntityCreature creature && creature.getEntityToAttack() == player) {
                            creature.setTarget(null);

                            targeted = true;
                        }

                        if (!targeted)
                            continue;

                        mob.setAttackTarget(null);

                        this.getRelicData(player, stack).getLevelingData().addExperience("blink", "flicker", 1);

                        this.getRelicData(player, stack).getAbilitiesData().getAbilityData("blink").getStatisticData().getMetricData("targets").addValue(1);
                    }
                }
            }
        } else {
            if (impulse == Vec3.ZERO)
                ShakeManager.add(level, Shake.builder(player)
                        .radius(Integer.MAX_VALUE)
                        .amplitude(0.2F)
                        .duration(5)
                        .build());
            else
                ShakeManager.add(level, Shake.builder(player)
                        .radius(Integer.MAX_VALUE)
                        .amplitude(0)
                        .fovAmplitude(0.35F)
                        .duration(10)
                        .speed(2)
                        .build());

            ChromaticAberrationManager.add(level, ChromaticAberration.builder(player)
                    .radius(Integer.MAX_VALUE)
                    .strength(0.075F)
                    .duration(10)
                    .build());
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isRemote);
    }

    @Override
    public void onUpdate(ItemStack stack, World level, Entity entity, int slotId, boolean isSelected) {
        super.onUpdate(stack, level, entity, slotId, isSelected);

        if (level.isRemote || !(entity instanceof EntityLivingBase livingEntity))
            return;

        var cooldown = this.getRelicData(livingEntity, stack).getAbilitiesData().getAbilityData("blink").getStatData("cooldown");

        if (!cooldown.isInActiveContainer() || livingEntity.ticksExisted % ((int) cooldown.getValue() * 20) != 0
                || this.getCharge(livingEntity, stack) >= this.getMaxCharge(livingEntity, stack))
            return;

        this.addCharge(livingEntity, stack, 1);
    }

    /**
     * The creative tab gets a fully charged staff (upstream's gatherCreativeTabContent).
     */
    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        var stack = new ItemStack(item);

        this.setCharge(null, stack, this.getMaxCharge(null, stack));

        list.add(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb(Math.max(0F, (float) this.getCharge(null, stack) / this.getMaxCharge(null, stack)) / 3F, 1F, 1F);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return (int) Math.ceil((13F * this.getCharge(null, stack)) / this.getMaxCharge(null, stack));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return this.getCharge(null, stack) < this.getMaxCharge(null, stack);
    }

    @EventBusSubscriber
    public static class CommonEvents {
        @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
        public static void onLivingFall(LivingFallEvent event) {
            if (!(event.entityLiving instanceof EntityPlayer player))
                return;

            var staffs = getArmedStaffs(player);
            var source = staffs.withRank("safe_fall").getController();

            for (var entry : staffs)
                ((ChorusStaffItem) entry.relic()).setSafeFall(entry.stack(), false);

            if (source == null || event.isCanceled() || event.distance <= 0F)
                return;

            event.distance = 0F; // 1.7.10's LivingFallEvent has no damage multiplier

            if (!player.worldObj.isRemote) {
                source.addExperience("safe_fall", 1);
                source.addMetric("safe_falls", 1);
            }
        }
    }
}
