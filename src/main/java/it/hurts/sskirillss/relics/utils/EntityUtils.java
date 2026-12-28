package it.hurts.sskirillss.relics.utils;

import it.hurts.sskirillss.relics.compat.etfuturum.OffHand;
import it.hurts.sskirillss.relics.init.RelicsAttributes;

import baubles.api.BaublesApi;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.api.relic_containers.RelicContainer;
import it.hurts.sskirillss.relics.init.RelicsRelicContainers;
import it.hurts.sskirillss.relics.items.relics.base.data.RelicAttributeModifier;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;

public class EntityUtils {
    /**
     * {@code EntityPlayer#getItemInUseDuration} on both sides: the vanilla method is client-only in 1.7.10.
     */
    public static int getItemInUseDuration(EntityPlayer player) {
        return player.isUsingItem() ? player.itemInUse.getMaxItemUseDuration() - player.itemInUseCount : 0;
    }

    public static void moveTowardsPosition(Entity entity, Vec3 targetPos, double speed) {
        Vec3 motion = targetPos.subtract(Vec3.position(entity)).normalize().scale(speed);

        Vec3.setDeltaMovement(entity, motion);
    }

    public static int getSlotWithItem(EntityPlayer player, Item item) {
        for (int i = 0; i < player.inventory.getSizeInventory(); ++i) {
            var stack = player.inventory.getStackInSlot(i);

            if (stack != null && stack.getItem() == item)
                return i;
        }

        return -1;
    }

    public static List<Integer> getSlotsWithItem(EntityPlayer player, Item item) {
        List<Integer> list = new ArrayList<>();

        for (int i = 0; i < player.inventory.getSizeInventory(); ++i) {
            var stack = player.inventory.getStackInSlot(i);

            if (stack != null && stack.getItem() == item)
                list.add(i);
        }

        return list;
    }

    public static List<ItemStack> findItemsInInventory(EntityPlayer player, Item item) {
        List<ItemStack> list = new ArrayList<>();

        for (int i = 0; i < player.inventory.getSizeInventory(); ++i) {
            var stack = player.inventory.getStackInSlot(i);

            if (stack != null && stack.getItem() == item)
                list.add(stack);
        }

        var offHand = OffHand.getIdleStack(player);

        if (offHand != null && offHand.getItem() == item)
            list.add(offHand);

        return list;
    }

    public static void addItem(EntityPlayer player, ItemStack stack) {
        if (player.inventory.addItemStackToInventory(stack) && stack.stackSize <= 0)
            return;

        var world = player.worldObj;
        var random = world.rand;
        var drop = new EntityItem(world, player.posX, player.boundingBox.minY, player.posZ, stack);

        drop.motionX = MathUtils.randomFloat(random) * 0.15F;
        drop.motionY = 0.1F + random.nextFloat() * 0.2F;
        drop.motionZ = MathUtils.randomFloat(random) * 0.15F;
        drop.delayBeforeCanPickup = 20;

        world.spawnEntityInWorld(drop);
    }

    /**
     * Closest entity intersected by the shooter's look ray within {@code distance} (modern {@code ProjectileUtil} logic).
     */
    @Nullable
    @SuppressWarnings("unchecked")
    public static MovingObjectPosition rayTraceEntity(Entity shooter, Predicate<? super Entity> filter, double distance) {
        var world = shooter.worldObj;
        var view = Vec3.viewVector(shooter);
        var startVec = Vec3.eyePosition(shooter);
        var endVec = startVec.add(view.scale(distance));

        double best = distance * distance;

        Entity entity = null;
        Vec3 hit = null;

        var search = shooter.boundingBox.addCoord(view.x * distance, view.y * distance, view.z * distance).expand(1D, 1D, 1D);

        for (Entity candidate : (List<Entity>) world.getEntitiesWithinAABBExcludingEntity(shooter, search)) {
            if (!candidate.canBeCollidedWith() || !filter.test(candidate))
                continue;

            float border = candidate.getCollisionBorderSize();
            AxisAlignedBB box = candidate.boundingBox.expand(border, border, border);
            MovingObjectPosition intercept = box.calculateIntercept(startVec.toVanilla(), endVec.toVanilla());

            if (box.isVecInside(startVec.toVanilla())) {
                if (best >= 0D) {
                    entity = candidate;
                    hit = intercept == null ? startVec : Vec3.of(intercept.hitVec);
                    best = 0D;
                }
            } else if (intercept != null) {
                var point = Vec3.of(intercept.hitVec);
                double sqr = startVec.distanceToSqr(point);

                if (sqr < best || best == 0D) {
                    if (candidate == shooter.ridingEntity && !candidate.canRiderInteract()) {
                        if (best == 0D) {
                            entity = candidate;
                            hit = point;
                        }
                    } else {
                        entity = candidate;
                        hit = point;
                        best = sqr;
                    }
                }
            }
        }

        if (entity == null)
            return null;

        var result = new MovingObjectPosition(entity);

        result.hitVec = hit.toVanilla();

        return result;
    }

    // ------------------------------------------------------------------------------------------ attributes

    /**
     * Stable modifier UUID derived from a modern-style modifier id (1.7.10 modifiers are keyed by UUID).
     */
    // Worn relics check their modifiers every tick; an MD5 per check adds up. The ids are a small fixed set.
    private static final Map<String, UUID> ATTRIBUTE_UUIDS = new java.util.concurrent.ConcurrentHashMap<>();

    public static UUID getAttributeUUID(ResourceLocation id) {
        return ATTRIBUTE_UUIDS.computeIfAbsent(id.toString(), key -> UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8)));
    }

    public static ResourceLocation getAttributeId(SlotContext slotContext, ItemStack stack, IAttribute attribute) {
        return new ResourceLocation(Relics.MODID, ItemUtils.getId(stack).getResourcePath()
                + "_" + attribute.getAttributeUnlocalizedName()
                + "_" + slotContext.identifier()
                + "_" + slotContext.index());
    }

    public static ResourceLocation getAttributeId(SlotContext slotContext, ItemStack stack, IAttribute attribute, String tag) {
        var id = getAttributeId(slotContext, stack, attribute);

        return new ResourceLocation(id.getResourceDomain(), id.getResourcePath() + "_" + tag);
    }

    public static boolean hasAttribute(EntityLivingBase entity, IAttribute attribute, ResourceLocation id) {
        var instance = RelicsAttributes.instance(entity, attribute);

        return instance != null && instance.getModifier(getAttributeUUID(id)) != null;
    }

    public static boolean hasAttribute(SlotContext slotContext, ItemStack stack, IAttribute attribute) {
        return hasAttribute(slotContext.entity(), attribute, getAttributeId(slotContext, stack, attribute));
    }

    public static void applyAttribute(EntityLivingBase entity, IAttribute attribute, float value, RelicAttributeModifier.Operation operation, ResourceLocation id) {
        var instance = RelicsAttributes.instance(entity, attribute);

        if (instance == null || hasAttribute(entity, attribute, id))
            return;

        instance.applyModifier(new AttributeModifier(getAttributeUUID(id), id.toString(), value, operation.getId()).setSaved(false));
    }

    public static void applyAttribute(SlotContext slotContext, ItemStack stack, IAttribute attribute, float value, RelicAttributeModifier.Operation operation) {
        applyAttribute(slotContext.entity(), attribute, value, operation, getAttributeId(slotContext, stack, attribute));
    }

    public static void removeAttribute(EntityLivingBase entity, IAttribute attribute, RelicAttributeModifier.Operation operation, ResourceLocation id) {
        var instance = RelicsAttributes.instance(entity, attribute);

        if (instance == null)
            return;

        var existing = instance.getModifier(getAttributeUUID(id));

        if (existing != null)
            instance.removeModifier(existing);
    }

    public static void removeAttribute(SlotContext slotContext, ItemStack stack, IAttribute attribute, RelicAttributeModifier.Operation operation) {
        removeAttribute(slotContext.entity(), attribute, operation, getAttributeId(slotContext, stack, attribute));
    }

    public static void resetAttribute(EntityLivingBase entity, IAttribute attribute, float value, RelicAttributeModifier.Operation operation, ResourceLocation id) {
        var instance = RelicsAttributes.instance(entity, attribute);

        if (instance == null)
            return;

        var existing = instance.getModifier(getAttributeUUID(id));

        if (existing != null && existing.getAmount() == value && existing.getOperation() == operation.getId())
            return;

        removeAttribute(entity, attribute, operation, id);
        applyAttribute(entity, attribute, value, operation, id);
    }

    public static void resetAttribute(SlotContext slotContext, ItemStack stack, IAttribute attribute, float value, RelicAttributeModifier.Operation operation) {
        resetAttribute(slotContext.entity(), attribute, value, operation, getAttributeId(slotContext, stack, attribute));
    }

    // ------------------------------------------------------------------------------------------ worn relics (Baubles)

    /**
     * @return the first worn bauble of the given item, or {@code null}
     */
    @Nullable
    public static ItemStack findEquippedCurio(Entity entity, Item item) {
        var list = findEquippedCurios(entity, item);

        return list.isEmpty() ? null : list.getFirst();
    }

    /**
     * Whether a bauble of the given item is worn, without building the list of {@link #findEquippedCurios}.
     */
    public static boolean hasEquippedCurio(Entity entity, Item item) {
        if (!(entity instanceof EntityPlayer player))
            return false;

        var baubles = BaublesApi.getBaubles(player);

        if (baubles == null)
            return false;

        for (var i = 0; i < baubles.getSizeInventory(); i++) {
            var stack = baubles.getStackInSlot(i);

            if (stack != null && stack.getItem() == item)
                return true;
        }

        return false;
    }

    public static List<ItemStack> findEquippedCurios(Entity entity, Item item) {
        return EntityUtils.findEquippedCurios(entity, item, (stack) -> true);
    }

    public static List<ItemStack> findEquippedCurios(Entity entity, Item item, Predicate<ItemStack> predicate) {
        List<ItemStack> result = new ArrayList<>();

        if (!(entity instanceof EntityPlayer player))
            return result;

        var baubles = BaublesApi.getBaubles(player);

        if (baubles == null)
            return result;

        for (var i = 0; i < baubles.getSizeInventory(); i++) {
            var stack = baubles.getStackInSlot(i);

            if (stack != null && stack.getItem() == item && predicate.test(stack))
                result.add(stack);
        }

        return result;
    }

    // ------------------------------------------------------------------------------------------ experience (1.7.10 curve)

    /**
     * Experience needed to go from {@code level} to {@code level + 1} (1.7.10 {@code EntityPlayer#xpBarCap}).
     */
    public static long getExperienceForLevel(int level) {
        return level >= 30 ? 62 + (level - 30) * 7L : level >= 15 ? 17 + (level - 15) * 3L : 17L;
    }

    public static long getTotalExperienceForLevel(int level) {
        long total = 0;

        for (int i = 0; i < level; i++)
            total += getExperienceForLevel(i);

        return total;
    }

    public static long getPlayerTotalExperience(EntityPlayer player) {
        var totalExperience = getTotalExperienceForLevel(player.experienceLevel);

        totalExperience += Math.round(player.experience * getExperienceForLevel(player.experienceLevel));

        return totalExperience;
    }

    /**
     * Fractional level for a total amount of experience, rounded to one decimal.
     */
    public static double getLevelFromTotalExperience(long totalXP) {
        if (totalXP <= 0)
            return 0D;

        int level = 0;
        long remaining = totalXP;

        while (remaining >= getExperienceForLevel(level)) {
            remaining -= getExperienceForLevel(level);
            level++;
        }

        return MathUtils.round(level + remaining / (double) getExperienceForLevel(level), 1);
    }

    public static double calculateExperienceLevelLoss(EntityPlayer player, long experience) {
        long totalExperience = getPlayerTotalExperience(player);
        long targetTotalExperience = Math.max(0, totalExperience - experience);

        double currentLevel = getLevelFromTotalExperience(totalExperience);
        double newLevel = getLevelFromTotalExperience(targetTotalExperience);

        return MathUtils.round(currentLevel - newLevel, 1);
    }

    /**
     * Adds (or, for negative amounts, removes) experience points. Unlike 1.7.10 {@code addExperience},
     * negative values correctly drop levels (modern {@code giveExperiencePoints} behaviour).
     */
    public static void giveExperiencePoints(EntityPlayer player, long amount) {
        if (amount >= 0) {
            player.addExperience((int) Math.min(Integer.MAX_VALUE, amount));

            return;
        }

        long total = Math.max(0, getPlayerTotalExperience(player) + amount);
        int level = 0;
        long remaining = total;

        while (remaining >= getExperienceForLevel(level)) {
            remaining -= getExperienceForLevel(level);
            level++;
        }

        player.experienceLevel = level;
        player.experience = remaining / (float) getExperienceForLevel(level);
        player.experienceTotal = (int) Math.min(Integer.MAX_VALUE, total);
    }

    // ------------------------------------------------------------------------------------------ misc

    public static boolean isAlliedTo(@Nullable Entity source, @Nullable Entity target) {
        return source == null || target == null || TargetingUtils.areAllied(source, target);
    }

    public static boolean hurt(EntityLivingBase entity, DamageSource source, float amount) {
        if (source.getEntity() instanceof EntityLivingBase sourceEntity && isAlliedTo(sourceEntity, entity))
            return false;

        return entity.attackEntityFrom(source, amount);
    }

    public static List<ItemStack> getEquippedRelics(EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer))
            return new ArrayList<>();

        return new ArrayList<>(RelicContainer.find(entity, List.of(RelicsRelicContainers.INVENTORY.get(), RelicsRelicContainers.BAUBLES.get()), stack -> true));
    }

    @SuppressWarnings("unchecked")
    public static <T extends EntityLivingBase> Stream<T> gatherPotentialTargets(Entity seeker, Class<T> type, double radius) {
        var seekerPos = Vec3.position(seeker);

        return ((List<T>) seeker.worldObj.getEntitiesWithinAABB(type, seeker.boundingBox.expand(radius, radius, radius))).stream()
                .filter(entity -> entity.isEntityAlive()
                        && entity.canEntityBeSeen(seeker)
                        && !(entity instanceof EntityPlayer player && player.capabilities.isCreativeMode))
                .sorted(Comparator.comparingInt((T entity) -> (entity instanceof EntityPlayer || entity instanceof IMob) ? 0 : 2)
                        .thenComparing(entity -> seekerPos.distanceTo(Vec3.position(entity))));
    }

    // ------------------------------------------------------------------------------------------ modern entity bits

    /**
     * Modern {@code mob.getTarget() == target ? mob.setTarget(null)}: 1.7.10 mobs keep their target in two places, the
     * AI target and, for creatures, the old {@code entityToAttack}. Whether the mob was after that target.
     */
    public static boolean forgetTarget(net.minecraft.entity.EntityLiving mob, net.minecraft.entity.Entity target) {
        var targeted = false;

        if (mob.getAttackTarget() == target) {
            mob.setAttackTarget(null);
            targeted = true;
        }

        if (mob instanceof net.minecraft.entity.EntityCreature creature && creature.getEntityToAttack() == target) {
            creature.setTarget(null);
            targeted = true;
        }

        return targeted;
    }

    /**
     * Modern {@code LivingEntity#getMaxAbsorption}. 1.7.10 caps absorption nowhere: the Absorption effect sets the amount
     * directly. So the cap is the relics' {@code MAX_ABSORPTION} attribute plus what an active Absorption effect gives
     * (4 per level), which keeps golden apples whole when a relic clamps absorption to it.
     */
    public static float getMaxAbsorption(net.minecraft.entity.EntityLivingBase entity) {
        var instance = it.hurts.sskirillss.relics.init.RelicsAttributes.instance(entity, it.hurts.sskirillss.relics.init.RelicsAttributes.MAX_ABSORPTION);
        var max = instance == null ? 0D : instance.getAttributeValue();
        var effect = entity.getActivePotionEffect(net.minecraft.potion.Potion.field_76444_x);

        if (effect != null)
            max += 4D * (effect.getAmplifier() + 1);

        return (float) max;
    }

    /**
     * Modern {@code Entity#isInRain}.
     */
    public static boolean isInRain(net.minecraft.entity.Entity entity) {
        // Rain falling on the entity's feet or head block (1.7.10's Entity#isWet test without the water).
        return entity.worldObj.canLightningStrikeAt(net.minecraft.util.MathHelper.floor_double(entity.posX), net.minecraft.util.MathHelper.floor_double(entity.boundingBox.minY), net.minecraft.util.MathHelper.floor_double(entity.posZ))
                || entity.worldObj.canLightningStrikeAt(net.minecraft.util.MathHelper.floor_double(entity.posX), net.minecraft.util.MathHelper.floor_double(entity.boundingBox.minY + entity.height), net.minecraft.util.MathHelper.floor_double(entity.posZ));
    }

    /**
     * Modern {@code Entity#isInLiquid}: in water or lava.
     */
    public static boolean isInLiquid(net.minecraft.entity.Entity entity) {
        return entity.isInWater() || entity.handleLavaMovement();
    }

    /**
     * Modern {@code getRemainingFireTicks}.
     */
    public static int getFireTicks(net.minecraft.entity.Entity entity) {
        return entity.fire;
    }

    /**
     * Modern {@code setRemainingFireTicks}.
     */
    public static void setFireTicks(net.minecraft.entity.Entity entity, int ticks) {
        entity.fire = ticks;
    }

    /**
     * Every stack worn in Baubles (modern Curios {@code getEquippedCurios()}), without empty slots.
     */
    public static List<ItemStack> getWornStacks(EntityLivingBase entity) {
        var result = new java.util.ArrayList<ItemStack>();

        if (entity instanceof EntityPlayer player) {
            var inventory = baubles.api.BaublesApi.getBaubles(player);

            if (inventory != null)
                for (int i = 0; i < inventory.getSizeInventory(); i++) {
                    var stack = inventory.getStackInSlot(i);

                    if (stack != null)
                        result.add(stack);
                }
        }

        return result;
    }

    /**
     * Modern {@code getHandSlots()}.
     */
    public static List<ItemStack> getHandSlots(EntityLivingBase entity) {
        return OffHand.getHandStacks(entity);
    }

    /**
     * Modern {@code getPersistentData()}: Forge 1.7.10 keeps it as the entity's custom NBT.
     */
    public static net.minecraft.nbt.NBTTagCompound persistentData(net.minecraft.entity.Entity entity) {
        return entity.getEntityData();
    }

    /**
     * Modern {@code spawnAtLocation(stack)}: drops the stack where the entity stands.
     */
    public static net.minecraft.entity.item.EntityItem spawnAtLocation(net.minecraft.entity.Entity entity, ItemStack stack) {
        return stack == null ? null : entity.entityDropItem(stack, 0F);
    }
}
