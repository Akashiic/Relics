package it.hurts.sskirillss.relics.items.relics;

import it.hurts.sskirillss.relics.compat.etfuturum.OffHand;
import it.hurts.sskirillss.relics.utils.WorldUtils;
import it.hurts.sskirillss.relics.misc.codec.Codec;
import it.hurts.sskirillss.relics.misc.codec.RecordCodecBuilder;
import it.hurts.sskirillss.relics.Relics;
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
import it.hurts.sskirillss.relics.init.RelicsDataComponents;
import it.hurts.sskirillss.relics.init.RelicsScalingModels;
import it.hurts.sskirillss.relics.items.relics.base.RelicItem;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.LevelingTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.misc.LootEntries;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.S2CSpawnParticle;
import it.hurts.sskirillss.relics.utils.MathUtils;
import it.hurts.sskirillss.relics.utils.ParticleUtils;
import it.hurts.sskirillss.relics.utils.RelicStacks;
import it.hurts.sskirillss.relics.utils.RenderUtils;
import net.minecraft.client.Minecraft;
import it.hurts.sskirillss.relics.utils.mc.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import it.hurts.sskirillss.relics.items.compat.InteractionHand;
import it.hurts.sskirillss.relics.items.compat.InteractionResultHolder;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import it.hurts.sskirillss.relics.utils.EntityUtils;
import net.minecraft.item.EnumAction;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityCreature;
import net.minecraftforge.event.entity.living.LivingEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import it.hurts.sskirillss.relics.api.events.living.LivingIncomingDamageEvent;
import org.joml.Vector3f;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ClotOfTimeItem extends RelicItem {
    @Override
    public RelicTemplate constructDefaultRelicTemplate() {
        return RelicTemplate.builder()
                .abilities(AbilitiesTemplate.builder()
                        .ability(AbilityTemplate.builder("rewind")
                                .rankModifier(1, "invulnerability")
                                .rankModifier(3, "oblivion")
                                .rankModifier(5, "health_rewind")
                                .stat(AbilityStatTemplate.builder("time")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(3D, 5D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 30.0075D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source("rewind")
                                        .source(ExperienceSourceTemplate.builder("health_rewind")
                                                .rankModifierVisibilityState("health_rewind", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("activations")
                                                .formatValue(value -> String.valueOf(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("rewind_duration")
                                                .formatValue(value -> String.valueOf(MathUtils.round(value, 1)))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("health_restored")
                                                .formatValue(value -> String.valueOf(MathUtils.round(value, 1)))
                                                .rankModifierVisibilityState("health_rewind", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 4, 5).star(1, 6, 8).star(2, 6, 14).star(3, 12, 8).star(4, 12, 15).star(5, 14, 21).star(6, 17, 20).star(7, 18, 17)
                                        .link(0, 1).link(1, 3).link(2, 1).link(4, 3).link(4, 2).link(4, 7).link(7, 6).link(6, 5).link(5, 4)
                                        .build())
                                .build())
                        .build())
                .leveling(LevelingTemplate.builder()
                        .initialCost(100)
                        .step(100)
                        .build())
                .loot(LootTemplate.builder()
                        .entry(LootEntries.THE_END, LootEntries.END_LIKE)
                        .build())
                .build();
    }

    private int getRememberedTicks(EntityPlayer player, ItemStack stack) {
        var ability = this.getRelicData(player, stack).getAbilitiesData().getAbilityData("rewind");

        if (!ability.canPlayerUse(player))
            return 0;

        return Math.max(1, (int) Math.round(ability.getStatData("time").getValue() * 20D));
    }

    private int getCooldown(ItemStack stack) {
        return Math.max(0, RelicsDataComponents.CLOT_OF_TIME_COOLDOWN.getOrDefault(stack, 0));
    }

    private void setCooldown(ItemStack stack, int cooldown) {
        var clamped = Math.max(0, cooldown);

        if (RelicsDataComponents.CLOT_OF_TIME_COOLDOWN.getOrDefault(stack, 0) != clamped)
            RelicsDataComponents.CLOT_OF_TIME_COOLDOWN.set(stack, clamped);
    }

    private static void setRewindCursor(ItemStack stack, double cursor) {
        if (Double.compare(RelicsDataComponents.CLOT_OF_TIME_REWIND_CURSOR.getOrDefault(stack, -1D), cursor) != 0)
            RelicsDataComponents.CLOT_OF_TIME_REWIND_CURSOR.set(stack, cursor);
    }

    private static void setPath(ItemStack stack, List<PathPointData> path) {
        if (!RelicsDataComponents.CLOT_OF_TIME_PATH.getOrDefault(stack, List.<PathPointData>of()).equals(path))
            RelicsDataComponents.CLOT_OF_TIME_PATH.set(stack, path);
    }

    private static boolean shouldAppendPoint(EntityPlayer player, PathPointData lastPoint, String currentDimension) {
        var lastDimension = lastPoint.dimension().isEmpty() ? currentDimension : lastPoint.dimension();

        return !lastDimension.equals(currentDimension)
                || !BlockPos.of(player).equals(BlockPos.containing(lastPoint.x(), lastPoint.y(), lastPoint.z()));
    }

    private static List<PathPointData> buildUpdatedPath(List<PathPointData> storedPath, int rememberedTicks, PathPointData newPoint) {
        var keepFrom = Math.max(0, storedPath.size() - (rememberedTicks - 1));
        var path = new ArrayList<PathPointData>(Math.min(rememberedTicks, storedPath.size() + 1));

        for (int index = keepFrom; index < storedPath.size(); index++)
            path.add(storedPath.get(index));

        path.add(newPoint);

        return path;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(World level, EntityPlayer player, InteractionHand hand) {
        var stack = player.getHeldItem();

        if (this.getRememberedTicks(player, stack) <= 0 || RelicsDataComponents.CLOT_OF_TIME_PATH.getOrDefault(stack, List.<PathPointData>of()).size() < 2 || this.getCooldown(stack) > 0)
            return InteractionResultHolder.pass(stack);

        if (!level.isRemote) {
            setRewindCursor(stack, -1D);

            this.setCooldown(stack, 0);

            var ability = this.getRelicData(player, stack).getAbilitiesData().getAbilityData("rewind");

            if (ability.canPlayerUse(player))
                ability.getStatisticData().getMetricData("activations").addValue(1D);
        }

        player.setItemInUse(stack, this.getMaxItemUseDuration(stack));

        return InteractionResultHolder.consume(stack);
    }

    private static String dimensionOf(World level) {
        return String.valueOf(level.provider.dimensionId);
    }

    /**
     * Upstream's onUseTick. A path that crosses dimensions stops the rewind at the crossing: 1.7.10 moves a player
     * between worlds through a teleporter, so the rewind does not (upstream teleports back).
     */
    @Override
    public void onUsingTick(ItemStack stack, EntityPlayer player, int count) {
        var level = player.worldObj;

        if (player.isRiding())
            player.mountEntity(null);

        if (level.isRemote)
            return;

        var ticksUsing = this.getMaxItemUseDuration(stack) - count;
        var path = new ArrayList<>(RelicsDataComponents.CLOT_OF_TIME_PATH.getOrDefault(stack, List.<PathPointData>of()));

        if (path.size() < 2) {
            RelicsDataComponents.CLOT_OF_TIME_REWIND_CURSOR.set(stack, -1D);

            if (this.getCooldown(stack) <= 0)
                this.setCooldown(stack, Math.max(1, ticksUsing));

            player.stopUsingItem();

            return;
        }

        var lastIndex = path.size() - 1;
        var cursor = (double) RelicsDataComponents.CLOT_OF_TIME_REWIND_CURSOR.getOrDefault(stack, -1D);

        if (cursor < 0D || cursor > lastIndex)
            cursor = lastIndex;

        var speed = 1.05D + Math.min(3D, Math.max(0, ticksUsing - 1) * 0.01D);

        cursor = Math.max(0D, cursor - speed);

        var segment = MathHelper.floor_double(cursor);

        var t = (float) (cursor - segment);

        var p1 = path.get(segment);
        var p2 = path.get(Math.min(lastIndex, segment + 1));

        if (player instanceof EntityPlayerMP serverPlayer) {
            var p0 = path.get(Math.max(0, segment - 1));
            var p3 = path.get(Math.min(lastIndex, segment + 2));
            var currentDimension = dimensionOf(level);
            var p1Dimension = p1.dimension().isEmpty() ? currentDimension : p1.dimension();
            var p2Dimension = p2.dimension().isEmpty() ? currentDimension : p2.dimension();

            if (!p1Dimension.equals(currentDimension) || !p2Dimension.equals(currentDimension)) {
                // Drop what lies in the other dimension and stop here.
                path.removeIf(point -> !(point.dimension().isEmpty() ? currentDimension : point.dimension()).equals(currentDimension));

                setRewindCursor(stack, -1D);
                setPath(stack, path);

                if (this.getCooldown(stack) <= 0)
                    this.setCooldown(stack, Math.max(1, ticksUsing));

                player.stopUsingItem();

                return;
            }

            var targetX = (double) Mth.catmullrom(t, (float) p0.x(), (float) p1.x(), (float) p2.x(), (float) p3.x());
            var targetY = (double) Mth.catmullrom(t, (float) p0.y(), (float) p1.y(), (float) p2.y(), (float) p3.y());
            var targetZ = (double) Mth.catmullrom(t, (float) p0.z(), (float) p1.z(), (float) p2.z(), (float) p3.z());

            var targetRotation = this.interpolateLookRotationCatmullrom(t, p0, p1, p2, p3);
            var targetYRot = targetRotation.yRot();
            var clampedXRot = Mth.clamp(targetRotation.xRot(), -90F, 90F);

            // The client draws the rewind itself each frame (ClientEvents); the server moves the player and tells it.
            serverPlayer.playerNetServerHandler.setPlayerLocation(targetX, targetY, targetZ, targetYRot, clampedXRot);

            serverPlayer.rotationYawHead = targetYRot;
            serverPlayer.prevRotationYawHead = targetYRot;
            serverPlayer.renderYawOffset = targetYRot;
            serverPlayer.prevRenderYawOffset = targetYRot;
            serverPlayer.motionX = serverPlayer.motionY = serverPlayer.motionZ = 0D;
            serverPlayer.fallDistance = 0F;
        }

        if (level instanceof WorldServer) {
            var random = level.rand;
            var previousCenter = new Vec3(player.lastTickPosX, player.lastTickPosY + player.height * 0.55D, player.lastTickPosZ);
            var currentCenter = new Vec3(player.posX, player.boundingBox.minY + player.height * 0.55D, player.posZ);
            var movement = currentCenter.subtract(previousCenter);
            var distance = movement.length();
            var spawnCount = Mth.clamp((int) Math.ceil(distance / 0.125D), 2, 5);
            var phase = player.ticksExisted * 0.45D;

            for (int step = 0; step <= spawnCount; step++) {
                var progress = spawnCount == 0 ? 0D : (double) step / spawnCount;
                var center = previousCenter.add(movement.scale(progress));
                var subPhase = phase + progress * 0.35D;

                for (int i = 0; i < 6; i++) {
                    var angle = subPhase + i * (Math.PI * 2D / 6D);
                    var radius = 0.45D + 0.12D * Math.sin(subPhase * 1.6D + i);

                    var px = center.x + Math.cos(angle) * radius;
                    var pz = center.z + Math.sin(angle) * radius;
                    var py = center.y + Math.sin(angle * 1.7D) * 0.2D;

                    var hue = (float) ((0.58D + subPhase * 0.025D + i * 0.06D) % 1D);
                    var color = Color.getHSBColor(hue, 0.6F + random.nextFloat() * 0.25F, 1F);

                    var inward = new Vec3(center.x - px, center.y - py, center.z - pz).scale(0.1D);
                    var swirl = new Vec3(-Math.sin(angle), 0D, Math.cos(angle)).scale(0.03D);

                    var velocity = inward.add(swirl).add(0D, 0.01D + random.nextDouble() * 0.01D, 0D);

                    NetworkHandler.sendToClientsTrackingEntityAndSelf(new S2CSpawnParticle(ParticleUtils.constructSimpleSpark(color, 0.25F + random.nextFloat() * 0.15F, 20 + random.nextInt(10), 0.975F), new Vector3f((float) px, (float) py, (float) pz),
                            new Vector3f((float) velocity.x, (float) velocity.y, (float) velocity.z)), player);
                }
            }
        }

        var ability = this.getRelicData(player, stack).getAbilitiesData().getAbilityData("rewind");

        if (ability.canPlayerUse(player)) {
            this.getRelicData(player, stack).getLevelingData().addExperience("rewind", "rewind", 1D / 20D);

            ability.getStatisticData().getMetricData("rewind_duration").addValue(1D / 20D);
        }

        if (ability.canPlayerUse(player) && ability.getRankModifierData("health_rewind").isEnabled()) {
            var rewindHealth = Mth.lerp(t, p1.health(), p2.health());
            var currentHealth = player.getHealth();
            var targetHealth = Math.min(player.getMaxHealth(), Math.max(currentHealth, rewindHealth));

            if (targetHealth > currentHealth) {
                player.setHealth(targetHealth);

                this.getRelicData(player, stack).getLevelingData().addExperience("rewind", "health_rewind", targetHealth - currentHealth);
                ability.getStatisticData().getMetricData("health_restored").addValue(targetHealth - currentHealth);
            }
        }

        while (path.size() > 2 && cursor <= path.size() - 2)
            path.remove(path.size() - 1);

        if (cursor <= 0D) {
            setRewindCursor(stack, -1D);
            setPath(stack, path);

            if (this.getCooldown(stack) <= 0)
                this.setCooldown(stack, Math.max(1, ticksUsing));

            player.stopUsingItem();

            return;
        }

        setRewindCursor(stack, cursor);
        setPath(stack, path);
    }

    @SideOnly(Side.CLIENT)
    private IIcon[] stateIcons;

    /**
     * Enabled and disabled textures (upstream's {@code relics:enabled} item property): enabled while rewinding, or
     * when a rewind is ready.
     */
    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.stateIcons = new IIcon[4];

        var base = this.getIconString();

        this.stateIcons[0] = register.registerIcon(base + "_disabled");
        this.stateIcons[1] = register.registerIcon(base + "_enabled");
        this.stateIcons[2] = register.registerIcon(base + "_disabled_flawless");
        this.stateIcons[3] = register.registerIcon(base + "_enabled_flawless");

        this.itemIcon = this.stateIcons[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconIndex(ItemStack stack) {
        if (this.stateIcons == null)
            return super.getIconIndex(stack);

        var player = net.minecraft.client.Minecraft.getMinecraft().thePlayer;
        var using = player != null && player.itemInUse == stack;
        var cooldown = RelicsDataComponents.CLOT_OF_TIME_COOLDOWN.getOrDefault(stack, 0);
        var path = RelicsDataComponents.CLOT_OF_TIME_PATH.getOrDefault(stack, List.<PathPointData>of());
        var enabled = using || (cooldown <= 0 && path.size() >= 2);

        return this.stateIcons[(enabled ? 1 : 0) + (this.isRenderedFlawless(stack) ? 2 : 0)];
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.block;
    }
    @Override
    public int getBarWidth(ItemStack stack) {
        var max = (float) Math.max(1, Math.round(this.getRelicData(null, stack).getAbilitiesData().getAbilityData("rewind").getStatData("time").getValue() * 20D) - 2);
        var cur = (float) Math.max(0, RelicsDataComponents.CLOT_OF_TIME_PATH.getOrDefault(stack, List.<PathPointData>of()).size() - 2);

        var ratio = Mth.clamp(cur / max, 0F, 1F);

        return Mth.clamp(Mth.ceil(13F * ratio), 0, 13);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        var max = (float) Math.max(1, Math.round(this.getRelicData(null, stack).getAbilitiesData().getAbilityData("rewind").getStatData("time").getValue() * 20D) - 2);
        var cur = (float) Math.max(0, RelicsDataComponents.CLOT_OF_TIME_PATH.getOrDefault(stack, List.<PathPointData>of()).size() - 2);

        var ratio = Mth.clamp(cur / max, 0F, 1F);

        return Mth.hsvToRgb(ratio / 3F, 1F, 1F);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return this.getRelicData(null, stack).getAbilitiesData().getAbilityData("rewind").canPlayerUse(null) && RelicsDataComponents.CLOT_OF_TIME_PATH.getOrDefault(stack, List.<ClotOfTimeItem.PathPointData>of()).size() >= 2;
    }

    public record PathPointData(double x, double y, double z, float yRot, float xRot, float health, String dimension) {
        public static final Codec<PathPointData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.DOUBLE.fieldOf("x").forGetter(PathPointData::x),
                Codec.DOUBLE.fieldOf("y").forGetter(PathPointData::y),
                Codec.DOUBLE.fieldOf("z").forGetter(PathPointData::z),
                Codec.FLOAT.fieldOf("y_rot").forGetter(PathPointData::yRot),
                Codec.FLOAT.fieldOf("x_rot").forGetter(PathPointData::xRot),
                Codec.FLOAT.optionalFieldOf("health", 0F).forGetter(PathPointData::health),
                Codec.STRING.optionalFieldOf("dimension", "").forGetter(PathPointData::dimension)
        ).apply(instance, PathPointData::new));

        public static PathPointData fromPlayer(EntityPlayer player, String dimension) {
            return new PathPointData(player.posX, player.boundingBox.minY, player.posZ, player.rotationYaw, player.rotationPitch, player.getHealth(), dimension);
        }

        public Vec3 lookVector() {
            return Vec3.directionFromRotation(this.xRot, this.yRot);
        }
    }

    private RotationData interpolateLookRotationCatmullrom(float t, PathPointData p0, PathPointData p1, PathPointData p2, PathPointData p3) {
        var look0 = p0.lookVector();
        var look1 = p1.lookVector();
        var look2 = p2.lookVector();
        var look3 = p3.lookVector();

        var look = new Vec3(
                Mth.catmullrom(t, (float) look0.x(), (float) look1.x(), (float) look2.x(), (float) look3.x()),
                Mth.catmullrom(t, (float) look0.y(), (float) look1.y(), (float) look2.y(), (float) look3.y()),
                Mth.catmullrom(t, (float) look0.z(), (float) look1.z(), (float) look2.z(), (float) look3.z())
        );

        if (look.lengthSqr() < 1.0E-7D)
            look = look1;
        else
            look = look.normalize();

        var horizontal = Math.sqrt(look.x() * look.x() + look.z() * look.z());
        var degrees = 180F / (float) Math.PI;
        var yRot = (float) Math.atan2(look.z(), look.x()) * degrees - 90F;
        var xRot = (float) -Math.atan2(look.y(), horizontal) * degrees;

        return new RotationData(Mth.wrapDegrees(yRot), Mth.clamp(xRot, -90F, 90F));
    }

    private record RotationData(float yRot, float xRot) {
    }

    @EventBusSubscriber
    public static class CommonEvents {
        @SubscribeEvent
        public static void onLivingDamage(LivingIncomingDamageEvent event) {
            if (!(event.getEntity() instanceof EntityPlayer player) || player.worldObj.isRemote)
                return;

            if (!(player.isUsingItem() && player.itemInUse.getItem() instanceof ClotOfTimeItem relic))
                return;

            var ability = relic.getRelicData(player, player.itemInUse).getAbilitiesData().getAbilityData("rewind");

            if (!ability.canPlayerUse(player) || !ability.getRankModifierData("invulnerability").isEnabled())
                return;

            event.setCanceled(true);
        }

        @SubscribeEvent
        public static void onEntityTick(LivingEvent.LivingUpdateEvent event) {
            if (!(event.entityLiving instanceof EntityPlayerMP player) || player.worldObj.isRemote)
                return;

            var currentDimension = dimensionOf(player.worldObj);
            PathPointData pointToAppend = null;

            for (var entry : RelicStacks.lookup(player, candidate -> candidate != null && candidate.getItem() instanceof ClotOfTimeItem, "rewind").located()) {
                var stack = entry.stack();
                var relic = (ClotOfTimeItem) entry.relic();
                var rememberedTicks = relic.getRememberedTicks(player, stack);

                if (rememberedTicks <= 0) {
                    setPath(stack, List.of());
                    setRewindCursor(stack, -1D);
                    relic.setCooldown(stack, 0);

                    continue;
                }

                var cursor = RelicsDataComponents.CLOT_OF_TIME_REWIND_CURSOR.getOrDefault(stack, -1D);
                var storedPath = RelicsDataComponents.CLOT_OF_TIME_PATH.getOrDefault(stack, List.<PathPointData>of());
                var usingThisStack = player.isUsingItem() && player.itemInUse == stack;
                var justStoppedRewind = false;

                if (usingThisStack) {
                    var ability = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData("rewind");

                    if (ability.canPlayerUse(player) && ability.getRankModifierData("oblivion").isEnabled()) {
                        for (var mob : WorldUtils.getEntitiesOfClass(player.worldObj, EntityLiving.class, player.boundingBox.expand(16D, 16D, 16D)))
                            EntityUtils.forgetTarget(mob, player);
                    }
                }

                if (usingThisStack && cursor >= 0D)
                    relic.setCooldown(stack, Math.max(relic.getCooldown(stack), Math.max(1, EntityUtils.getItemInUseDuration(player))));

                if (!usingThisStack && cursor >= 0D) {
                    setRewindCursor(stack, -1D);

                    if (!storedPath.isEmpty()) {
                        var lastPoint = storedPath.get(storedPath.size() - 1);
                        var lastDimension = lastPoint.dimension().isEmpty() ? currentDimension : lastPoint.dimension();

                        if (!lastDimension.equals(currentDimension))
                            relic.setCooldown(stack, 0);
                        else if (relic.getCooldown(stack) <= 0)
                            relic.setCooldown(stack, 1);
                    } else if (relic.getCooldown(stack) <= 0)
                        relic.setCooldown(stack, 1);

                    justStoppedRewind = true;
                }

                if (usingThisStack)
                    continue;

                if (!justStoppedRewind) {
                    var cooldown = relic.getCooldown(stack);

                    if (cooldown > 0)
                        relic.setCooldown(stack, cooldown - 1);
                }

                if (!storedPath.isEmpty() && !shouldAppendPoint(player, storedPath.get(storedPath.size() - 1), currentDimension))
                    continue;

                if (pointToAppend == null)
                    pointToAppend = PathPointData.fromPlayer(player, currentDimension);

                setPath(stack, buildUpdatedPath(storedPath, rememberedTicks, pointToAppend));
            }
        }
    }

    @EventBusSubscriber(side = Side.CLIENT)
    public static class ClientEvents {
        private static boolean rewinding;

        /**
         * The server writes the path into the stack every tick of a rewind, and each change is a new stack on the
         * client, which 1.7.10 takes for another item and stops using. The client's use is put back while the use key
         * is held, and a release is sent when it is let go (else the server would rewind to the end). In the off hand
         * Et Futurum does that itself.
         */
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END)
                return;

            var mc = Minecraft.getMinecraft();
            var player = mc.thePlayer;

            if (player == null || mc.playerController == null) {
                rewinding = false;

                return;
            }

            var held = player.getHeldItem();
            var holdsClot = !OffHand.isUsing(player) && held != null && held.getItem() instanceof ClotOfTimeItem;

            if (!holdsClot) {
                rewinding = false;

                return;
            }

            if (player.isUsingItem()) {
                rewinding = true;

                return;
            }

            if (!rewinding)
                return;

            if (mc.gameSettings.keyBindUseItem.getIsKeyPressed() && mc.currentScreen == null) {
                player.setItemInUse(held, held.getMaxItemUseDuration());
            } else {
                rewinding = false;

                mc.playerController.onStoppedUsingItem(player);
            }
        }

        @SubscribeEvent
        public static void onRenderFrame(TickEvent.RenderTickEvent event) {
            if (event.phase != TickEvent.Phase.START)
                return;

            var minecraft = Minecraft.getMinecraft();
            var player = minecraft.thePlayer;

            if (player == null || minecraft.isGamePaused())
                return;

            if (!(player.isUsingItem() && player.itemInUse.getItem() instanceof ClotOfTimeItem item))
                return;

            if (player.getItemInUseDuration() <= 1)
                return;

            var stack = player.itemInUse;
            var path = RelicsDataComponents.CLOT_OF_TIME_PATH.getOrDefault(stack, List.<PathPointData>of());

            if (path.size() < 2)
                return;

            var lastIndex = path.size() - 1;
            double cursor = RelicsDataComponents.CLOT_OF_TIME_REWIND_CURSOR.getOrDefault(stack, -1D);

            if (cursor < 0D || cursor > lastIndex)
                cursor = lastIndex;

            var partial = Mth.clamp(event.renderTickTime, 0F, 1F);
            var speed = 1.05D + Math.min(3D, Math.max(0, player.getItemInUseDuration() - 1) * 0.03D);

            cursor = Math.max(0D, cursor - speed * partial);

            var segment = MathHelper.floor_double(cursor);
            var t = (float) (cursor - segment);

            var p0 = path.get(Math.max(0, segment - 1));
            var p1 = path.get(segment);
            var p2 = path.get(Math.min(lastIndex, segment + 1));
            var p3 = path.get(Math.min(lastIndex, segment + 2));

            var currentDimension = dimensionOf(player.worldObj);
            var p1Dimension = p1.dimension().isEmpty() ? currentDimension : p1.dimension();
            var p2Dimension = p2.dimension().isEmpty() ? currentDimension : p2.dimension();

            if (!p1Dimension.equals(currentDimension) || !p2Dimension.equals(currentDimension))
                return;

            var x = (double) Mth.catmullrom(t, (float) p0.x(), (float) p1.x(), (float) p2.x(), (float) p3.x());
            var y = (double) Mth.catmullrom(t, (float) p0.y(), (float) p1.y(), (float) p2.y(), (float) p3.y());
            var z = (double) Mth.catmullrom(t, (float) p0.z(), (float) p1.z(), (float) p2.z(), (float) p3.z());

            var targetRotation = item.interpolateLookRotationCatmullrom(t, p0, p1, p2, p3);

            var yRot = Mth.rotLerp(0.45F, player.rotationYaw, targetRotation.yRot());
            var xRot = Mth.lerp(0.45F, player.rotationPitch, Mth.clamp(targetRotation.xRot(), -90F, 90F));

            player.rotationYaw = yRot;
            player.rotationPitch = xRot;
            // The path holds feet heights; a 1.7.10 client player's posY is at its eyes.
            player.setPosition(x, y + player.yOffset, z);
            player.rotationYawHead = yRot;
            player.motionX = player.motionY = player.motionZ = 0D;

            player.prevRotationYaw = yRot;
            player.prevRotationPitch = xRot;
            player.renderYawOffset = yRot;
            player.prevRotationYawHead = yRot;
            player.prevRenderYawOffset = yRot;
            player.fallDistance = 0F;
        }
    }
}
