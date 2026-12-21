package it.hurts.sskirillss.relics.items;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import it.hurts.sskirillss.relics.api.events.utility.ClickType;
import it.hurts.sskirillss.relics.api.events.utility.ContainerSlotClickEvent;
import it.hurts.sskirillss.relics.api.relics.AbilityMetricTemplate;
import it.hurts.sskirillss.relics.api.relics.AbilityStatisticTemplate;
import it.hurts.sskirillss.relics.api.relics.RelicTemplate;
import it.hurts.sskirillss.relics.api.relics.VisibilityState;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilitiesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.ExperienceSourcesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.StatStackingType;
import it.hurts.sskirillss.relics.api.relics.data.AbilityData;
import it.hurts.sskirillss.relics.init.RelicsDataComponents;
import it.hurts.sskirillss.relics.init.RelicsMobEffects;
import it.hurts.sskirillss.relics.init.RelicsScalingModels;
import it.hurts.sskirillss.relics.items.relics.base.RelicItem;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.LevelingTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.misc.LootEntries;
import it.hurts.sskirillss.relics.misc.codec.Codec;
import it.hurts.sskirillss.relics.misc.codec.CodecException;
import it.hurts.sskirillss.relics.misc.codec.RecordCodecBuilder;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.item.astral_satchel.C2SManageAstralSatchel.Action;
import it.hurts.sskirillss.relics.network.packets.item.astral_satchel.S2CAstralSatchelInventoryFull;
import it.hurts.sskirillss.relics.network.packets.item.astral_satchel.S2CAstralSatchelMotion;
import it.hurts.sskirillss.relics.network.packets.item.astral_satchel.S2CCloseAstralSatchel;
import it.hurts.sskirillss.relics.utils.MathUtils;
import it.hurts.sskirillss.relics.utils.RelicStacks;
import it.hurts.sskirillss.relics.utils.mc.ChatUtils;
import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.*;

/**
 * Astral Satchel: a pocket space whose stored stacks float around the player as entries; entering it with a right
 * click hides the world and lets the player fly among the entries, push, merge and withdraw them. From rank 3 the
 * stored stacks can also be managed from an inventory screen (the storage overlay).
 *
 * <p>1.7.10 adaptations: there is no off hand, so only the main inventory (36 slots) holds a satchel that can be
 * entered, and only the hotbar takes a number key swap; the reach is the survival entity reach of 3 blocks; the
 * chime is {@code note.pling}; every drop while inside goes through {@link ItemTossEvent} (Forge routes the drop key,
 * a click outside a screen, a throw click and a creative drop through it), so upstream's client drop hooks are not
 * needed.
 *
 * <p>WIP(off hand): holding the satchel in the off hand, and a number key swap with the off hand, wait for an off hand
 * (vanilla 1.7.10 has none).
 */
public class AstralSatchelItem extends RelicItem {
    public static final int MAX_AMOUNT = 1_000_000_000;
    public static final double DEFAULT_RADIUS = 8D;
    public static final double MERGE_RANGE = 5D;
    public static final double REACH_MULTIPLIER = 2D;
    public static final double MIN_ENTRY_GAP = 1.3D;
    public static final int PUSH_BOUNCES = 3;
    /** Modern {@code Player#entityInteractionRange} in survival. */
    public static final double INTERACTION_RANGE = 3D;
    /** Modern {@code LivingEntity.MIN_MOVEMENT_DISTANCE}. */
    private static final double MIN_MOVEMENT_DISTANCE = 0.003D;
    private static final int RETURN_TIME = 30 * 20;
    /** The vanilla limit on an item's NBT read from a packet (1.7.10 {@code NBTSizeTracker} of 2 MiB). */
    private static final long MAX_STORAGE_BYTES = 2L * 1024 * 1024;
    private static final String CHIME = "note.pling";

    private static final Map<EntityPlayer, State> STATES = Collections.synchronizedMap(new WeakHashMap<>());

    @Override
    public RelicTemplate constructDefaultRelicTemplate() {
        return RelicTemplate.builder()
                .abilities(AbilitiesTemplate.builder()
                        .ability(AbilityTemplate.builder("subspace")
                                .levelContribution(10)
                                .rankModifier(1, "emergency_exit")
                                .rankModifier(3, "storage_management")
                                .rankModifier(5, "infinite_stacks")
                                .stat(AbilityStatTemplate.builder("radius")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(8D, 12D)
                                        .thresholdValue(4D, 48D)
                                        .targetValue(RelicsScalingModels.ADDITIVE.get(), 32D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("cooldown")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(60D, 60D)
                                        .targetValue(RelicsScalingModels.ADDITIVE.get(), 30D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("window_scale")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(10D, 25D)
                                        .thresholdValue(5D, Double.MAX_VALUE)
                                        .targetValue(RelicsScalingModels.ADDITIVE.get(), 100D)
                                        .rounding(value -> Math.round(value / 5D) * 5D)
                                        .build())
                                .stat(AbilityStatTemplate.builder("immortality_duration")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(1D, 3D)
                                        .targetValue(RelicsScalingModels.ADDITIVE.get(), 7.5D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source("storing")
                                        .source("movement")
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("stored_items")
                                                .formatValue(value -> String.valueOf(value.longValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("withdrawn_items")
                                                .formatValue(value -> String.valueOf(value.longValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("subspace_visits")
                                                .formatValue(value -> String.valueOf(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("subspace_duration")
                                                .formatValue(value -> MathUtils.formatTime(value.longValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("prevented_deaths")
                                                .rankModifierVisibilityState("emergency_exit", VisibilityState.OBFUSCATED)
                                                .formatValue(value -> String.valueOf(value.intValue()))
                                                .build())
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

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        // Upstream: ClientEvents#onRightClickItem; entering the space starts on the client.
        if (world.isRemote)
            it.hurts.sskirillss.relics.client.astral.AstralSatchelClient.onUse(player, stack);

        return stack;
    }

    public AbilityData getAbility(EntityPlayer entity, ItemStack stack) {
        return this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("subspace");
    }

    public boolean isRankModifierEnabled(EntityPlayer entity, ItemStack stack, String modifier) {
        var ability = this.getAbility(entity, stack);

        return ability.canPlayerUse(entity) && ability.getRankModifierData(modifier).isEnabled();
    }

    public double getRadius(EntityPlayer entity, ItemStack stack) {
        return this.getAbility(entity, stack).getStatData("radius").getValue();
    }

    public static int getMaxWindowArea(EntityPlayer player, ItemStack satchel) {
        var relic = (AstralSatchelItem) satchel.getItem();

        return (int) relic.getAbility(player, satchel).getStatData("window_scale").getValue();
    }

    // Inventory: the 36 main slots.

    private static int inventorySize(EntityPlayer player) {
        return player.inventory.mainInventory.length;
    }

    public static ItemStack find(EntityPlayer player) {
        var slot = getState(player).slot;

        if (slot >= 0) {
            var stack = slot < inventorySize(player) ? player.inventory.mainInventory[slot] : null;

            return stack != null && stack.getItem() instanceof AstralSatchelItem ? stack : null;
        }

        return RelicStacks.lookup(player, candidate -> candidate != null && candidate.getItem() instanceof AstralSatchelItem, "subspace").located().getControllerStack();
    }

    public static boolean canUse(EntityPlayer player, ItemStack stack) {
        return stack != null && stack.getItem() instanceof AstralSatchelItem relic && getCooldown(stack) == 0 && relic.getAbility(player, stack).isAvailable();
    }

    public static boolean canManage(EntityPlayer player, Slot slot) {
        if (slot == null || slot.inventory != player.inventory || slot.getStack() == null || !(slot.getStack().getItem() instanceof AstralSatchelItem relic))
            return false;

        return !isActive(player) && getCooldown(slot.getStack()) == 0 && relic.isRankModifierEnabled(player, slot.getStack(), "storage_management");
    }

    private static int getCooldown(ItemStack stack) {
        return RelicsDataComponents.ASTRAL_SATCHEL_COOLDOWN.getOrDefault(stack, 0);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getCooldown(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        var remaining = getCooldown(stack);
        var duration = RelicsDataComponents.ASTRAL_SATCHEL_COOLDOWN_DURATION.getOrDefault(stack, Math.max(1, remaining));

        return (int) Math.ceil(13F * remaining / duration);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x55AAFF;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        super.onUpdate(stack, world, entity, slot, selected);

        if (!world.isRemote && entity instanceof EntityPlayer && RelicsDataComponents.ASTRAL_SATCHEL_COOLDOWN.has(stack)) {
            var remaining = getCooldown(stack) - 1;

            if (remaining > 0)
                RelicsDataComponents.ASTRAL_SATCHEL_COOLDOWN.set(stack, remaining);
            else {
                RelicsDataComponents.ASTRAL_SATCHEL_COOLDOWN.remove(stack);
                RelicsDataComponents.ASTRAL_SATCHEL_COOLDOWN_DURATION.remove(stack);
            }
        }
    }

    /**
     * The inventory slot a use of the satchel starts from (upstream {@code getSlot(player, hand)}); 1.7.10 has only
     * the main hand.
     */
    public static int getSelectedSlot(EntityPlayer player) {
        return player.inventory.currentItem;
    }

    public static void setSlot(EntityPlayer player, int slot) {
        getState(player).slot = slot;
    }

    public static boolean isLocked(EntityPlayer player, int slot) {
        return slot >= 0 && getState(player).slot == slot;
    }

    public static boolean isLocked(EntityPlayer player, Slot slot) {
        return slot != null && slot.inventory == player.inventory && isLocked(player, slot.getSlotIndex());
    }

    public static double getRadius(EntityPlayer player) {
        var stack = find(player);

        return stack != null && stack.getItem() instanceof AstralSatchelItem relic ? relic.getRadius(player, stack) : DEFAULT_RADIUS;
    }

    /**
     * Who is inside the satchel and where (upstream: the non-persistent {@code ASTRAL_SATCHEL_STATE} attachment).
     */
    public static State getState(EntityPlayer player) {
        return STATES.computeIfAbsent(player, created -> new State());
    }

    public static boolean isActive(EntityPlayer player) {
        return getState(player).active;
    }

    public static void setOpenSlot(EntityPlayer player, int slot) {
        var state = getState(player);

        if (state.openSlot == slot)
            return;

        var now = player.worldObj.getTotalWorldTime();

        if (state.openSlot >= 0 && state.openSlot < inventorySize(player)) {
            var satchel = player.inventory.mainInventory[state.openSlot];
            var withdrawals = satchel == null ? null : RelicsDataComponents.ASTRAL_SATCHEL_WITHDRAWALS.get(satchel);

            if (withdrawals != null) {
                var remaining = new HashMap<Item, Withdrawal>();
                var elapsed = now - state.openedAt;

                withdrawals.forEach((item, withdrawal) -> {
                    if (withdrawal.expiresAt > state.openedAt)
                        remaining.put(item, new Withdrawal(withdrawal.amount, withdrawal.expiresAt + elapsed));
                });

                setWithdrawals(satchel, remaining);
            }
        }

        state.openSlot = slot;
        state.openedAt = now;
    }

    public static void setActive(EntityPlayer player, boolean active) {
        setActive(player, active, -1);
    }

    public static void setActive(EntityPlayer player, boolean active, int slot) {
        var state = getState(player);

        if (active && state.active)
            return;

        state.aimed = null;
        state.flights.clear();

        if (!active) {
            if (state.active) {
                var satchel = find(player);

                if (satchel != null)
                    RelicsDataComponents.ASTRAL_SATCHEL_RETURN_POSITION.set(satchel, state.camera);
            }

            setOpenSlot(player, -1);

            state.active = false;
            state.slot = -1;

            return;
        }

        if (slot < 0 || slot >= inventorySize(player))
            return;

        var satchel = player.inventory.mainInventory[slot];

        if (!canUse(player, satchel)) {
            if (player instanceof EntityPlayerMP serverPlayer)
                NetworkHandler.sendToClient(new S2CCloseAstralSatchel(false), serverPlayer);

            return;
        }

        setOpenSlot(player, slot);

        state.slot = slot;

        var relic = (AstralSatchelItem) satchel.getItem();
        var radius = relic.getRadius(player, satchel);

        setEntries(satchel, getEntries(satchel).stream()
                .map(entry -> entry.withPosition(clamp(entry.position(), radius)))
                .toList());

        state.camera = getReturnPosition(satchel, radius);
        state.lastCamera = state.camera;
        state.active = true;

        relic.getAbility(player, satchel).getStatisticData().getMetricData("subspace_visits").addValue(1);
    }

    public static Vec3 getReturnPosition(ItemStack satchel, double radius) {
        return clamp(RelicsDataComponents.ASTRAL_SATCHEL_RETURN_POSITION.getOrDefault(satchel, Vec3.ZERO), radius);
    }

    public static Vec3 getCamera(EntityPlayer player) {
        return getState(player).camera;
    }

    public static void syncCamera(EntityPlayer player, Vec3 camera) {
        if (!isActive(player) || !Double.isFinite(camera.x) || !Double.isFinite(camera.y) || !Double.isFinite(camera.z))
            return;

        getState(player).camera = clamp(camera, getRadius(player));
    }

    public static void setAimed(EntityPlayer player, UUID id) {
        if (isActive(player))
            getState(player).aimed = id;
    }

    public static List<Entry> getEntries(ItemStack stack) {
        if (stack == null)
            return List.of();

        var entries = RelicsDataComponents.ASTRAL_SATCHEL_ENTRIES.getOrDefault(stack, List.<Entry>of());

        // An entry whose item is no longer installed decodes to a null stack; it is dropped.
        for (var entry : entries)
            if (entry == null || entry.stack() == null)
                return entries.stream().filter(e -> e != null && e.stack() != null).toList();

        return entries;
    }

    public static void setEntries(ItemStack stack, List<Entry> entries) {
        RelicsDataComponents.ASTRAL_SATCHEL_ENTRIES.set(stack, List.copyOf(entries));
    }

    /**
     * Whether the entries still fit in an item a client can read: upstream round-trips them through an
     * {@code NbtAccounter} of 2 MiB.
     */
    private static boolean canStoreEntries(EntityPlayer player, List<Entry> entries) {
        try {
            var tag = new NBTTagCompound();

            tag.setTag("entries", Codec.list(Entry.CODEC).encode(entries));

            var bytes = new ByteArrayOutputStream();

            CompressedStreamTools.write(tag, new DataOutputStream(bytes));

            if (bytes.size() < MAX_STORAGE_BYTES) {
                CompressedStreamTools.func_152456_a(new DataInputStream(new ByteArrayInputStream(bytes.toByteArray())), new NBTSizeTracker(MAX_STORAGE_BYTES));

                return true;
            }
        } catch (Exception | StackOverflowError ignored) {
        }

        ChatUtils.send(player, Component.translatable("relics.message.astral_satchel.contents_too_large"), true);

        return false;
    }

    public static Vec3 clamp(Vec3 position, double radius) {
        return position.length() > radius - 1D ? position.normalize().scale(radius - 1D) : position;
    }

    public static boolean isSameItemSameComponents(ItemStack a, ItemStack b) {
        return a != null && b != null && a.getItem() == b.getItem() && a.getItemDamage() == b.getItemDamage() && ItemStack.areItemStackTagsEqual(a, b);
    }

    private static ItemStack copyWithCount(ItemStack stack, int count) {
        var copy = stack.copy();

        copy.stackSize = count;

        return copy;
    }

    private static int count(ItemStack stack) {
        return stack == null ? 0 : stack.stackSize;
    }

    public static int getStackLimit(EntityPlayer player, ItemStack stack) {
        return getStackLimit(player, find(player), stack);
    }

    public static int getStackLimit(EntityPlayer player, ItemStack satchel, ItemStack stack) {
        return getStackLimit(stack, hasInfiniteStacks(player, satchel));
    }

    public static boolean hasInfiniteStacks(EntityPlayer player, ItemStack satchel) {
        return satchel != null && satchel.getItem() instanceof AstralSatchelItem relic && relic.isRankModifierEnabled(player, satchel, "infinite_stacks");
    }

    public static int getStackLimit(ItemStack stack, boolean infiniteStacks) {
        return infiniteStacks ? MAX_AMOUNT : stack.getMaxStackSize();
    }

    private static int indexOf(List<Entry> entries, UUID id) {
        for (var i = 0; i < entries.size(); i++) {
            if (entries.get(i).id().equals(id))
                return i;
        }

        return -1;
    }

    private static boolean isReachable(EntityPlayer player, Entry entry) {
        var state = getState(player);

        return state.camera.distanceTo(state.positionOf(entry)) <= INTERACTION_RANGE * REACH_MULTIPLIER + 1.5D;
    }

    private static void sendMotion(EntityPlayer player, UUID id, List<Vec3> path, boolean thrown) {
        if (player instanceof EntityPlayerMP serverPlayer) {
            getState(player).flights.put(id, new Flight(path, thrown));

            NetworkHandler.sendToClient(new S2CAstralSatchelMotion(id, path, thrown), serverPlayer);
        }
    }

    private static void tickFlights(EntityPlayer player, ItemStack satchel) {
        var state = getState(player);
        var flights = state.flights;

        flights.values().removeIf(flight -> flight.progress() >= 1F);

        var entries = getEntries(satchel);

        if (flights.isEmpty() || entries.size() < 2)
            return;

        var infiniteStacks = hasInfiniteStacks(player, satchel);
        var caught = new HashMap<UUID, Vec3>();

        for (var a : entries) {
            var flight = flights.get(a.id());

            if (flight == null || caught.containsKey(a.id()))
                continue;

            var limit = getStackLimit(a.stack(), infiniteStacks);

            if (a.amount() >= limit)
                continue;

            var position = flight.position(flight.fraction());

            for (var b : entries) {
                if (a == b || (long) a.amount() + b.amount() > limit || caught.containsKey(b.id()) || !isSameItemSameComponents(a.stack(), b.stack()))
                    continue;

                var target = state.positionOf(b);

                if (position.distanceToSqr(target) > Mth.square(MIN_ENTRY_GAP))
                    continue;

                caught.put(a.id(), position);
                caught.put(b.id(), target);
                break;
            }
        }

        if (caught.isEmpty())
            return;

        flights.keySet().removeAll(caught.keySet());

        var radius = getRadius(player);

        setEntries(satchel, entries.stream().map(entry -> caught.containsKey(entry.id()) ? entry.withPosition(clamp(caught.get(entry.id()), radius)) : entry).toList());
    }

    private static List<Vec3> getDropPath(EntityPlayer player, List<Entry> entries, double radius) {
        var look = Vec3.viewVector(player);
        var yaw = Math.toRadians(player.rotationYaw);
        var side = new Vec3(-Math.cos(yaw), 0D, -Math.sin(yaw));
        var up = side.cross(look);
        var origin = getCamera(player).add(look);
        var path = trajectory(clamp(origin, radius), look, radius - 1D, 6D, PUSH_BOUNCES);

        // 1.7.10 players are always right handed.
        path.set(0, origin.add(side.scale(0.35D)).subtract(up.scale(0.3D)));
        path.set(path.size() - 1, findDropPosition(entries, path.getLast(), side, up, radius));

        return path;
    }

    private static Vec3 findDropPosition(List<Entry> entries, Vec3 center, Vec3 right, Vec3 up, double radius) {
        var best = center;
        var bestGap = 0D;
        var step = 1.4D;

        for (var ring = 0; ring * step <= 2D * (radius - 1D); ring++) {
            var samples = Math.max(1, ring * 6);

            for (var i = 0; i < samples; i++) {
                var angle = 2D * Math.PI * i / samples;
                var point = clamp(center.add(right.scale(Math.cos(angle) * ring * step)).add(up.scale(Math.sin(angle) * ring * step)), radius);
                var gap = Double.MAX_VALUE;

                for (var entry : entries) {
                    gap = Math.min(gap, point.distanceToSqr(entry.position()));

                    if (gap <= bestGap)
                        break;
                }

                if (gap >= MIN_ENTRY_GAP * MIN_ENTRY_GAP)
                    return point;

                if (gap > bestGap) {
                    bestGap = gap;
                    best = point;
                }
            }
        }

        return best;
    }

    public static void merge(EntityPlayer player, UUID firstId, UUID secondId) {
        merge(player, List.of(new MergePair(firstId, secondId)));
    }

    public static void merge(EntityPlayer player, List<MergePair> pairs) {
        var satchel = find(player);

        if (!isActive(player) || satchel == null || !(satchel.getItem() instanceof AstralSatchelItem) || pairs.isEmpty())
            return;

        var entries = getEntries(satchel);
        var merged = mergeEntries(entries, pairs, hasInfiniteStacks(player, satchel));

        if (merged.size() < entries.size())
            setEntries(satchel, merged);
    }

    private static List<Entry> mergeEntries(List<Entry> entries, List<MergePair> pairs, boolean infiniteStacks) {
        var remaining = new LinkedHashMap<UUID, Entry>();
        var merged = new HashSet<UUID>();

        for (var entry : entries)
            remaining.put(entry.id(), entry);

        for (var pair : pairs) {
            var a = remaining.get(pair.first());
            var b = remaining.get(pair.second());

            if (a == null || b == null || a == b || merged.contains(a.id()) || merged.contains(b.id()))
                continue;

            var total = (long) a.amount() + b.amount();

            if (total > getStackLimit(a.stack(), infiniteStacks) || !isSameItemSameComponents(a.stack(), b.stack()) || a.position().distanceToSqr(b.position()) > Mth.square(MERGE_RANGE + 0.5D))
                continue;

            remaining.put(a.id(), new Entry(a.id(), a.stack(), a.position().lerp(b.position(), 0.5D), (int) total));
            remaining.remove(b.id());

            merged.add(a.id());
        }

        return merged.isEmpty() ? entries : List.copyOf(remaining.values());
    }

    private static Vec3 storagePosition(EntityPlayer player, ItemStack satchel, float u, float v, double z) {
        var radius = ((AstralSatchelItem) satchel.getItem()).getRadius(player, satchel) - 1D;

        var x = Mth.clamp(u, -1D, 1D);
        var y = Mth.clamp(v, -1D, 1D);

        var depth = radius * Math.sqrt((1D - x * x) * (1D - y * y));

        return new Vec3(radius * x * Math.sqrt(1D - y * y / 2D), radius * y * Math.sqrt(1D - x * x / 2D), Mth.clamp(z, -depth, depth));
    }

    // 1.7.10 has no Slot#safeTake / Slot#safeInsert; these do the same.

    private static ItemStack safeTake(EntityPlayer player, Slot slot, int count) {
        if (!slot.canTakeStack(player) || slot.getStack() == null)
            return null;

        var taken = slot.decrStackSize(count);

        if (taken == null || taken.stackSize <= 0)
            return null;

        slot.onPickupFromSlot(player, taken);

        return taken;
    }

    private static int slotLimit(Slot slot, ItemStack stack) {
        return Math.min(slot.getSlotStackLimit(), stack.getMaxStackSize());
    }

    private static int safeInsert(Slot slot, ItemStack stack) {
        if (stack == null || stack.stackSize <= 0 || !slot.isItemValid(stack))
            return 0;

        var current = slot.getStack();

        if (current == null) {
            var moved = Math.min(stack.stackSize, slotLimit(slot, stack));

            slot.putStack(copyWithCount(stack, moved));

            return moved;
        }

        if (!isSameItemSameComponents(current, stack))
            return 0;

        var moved = Math.min(stack.stackSize, slotLimit(slot, stack) - current.stackSize);

        if (moved <= 0)
            return 0;

        current.stackSize += moved;

        slot.onSlotChanged();

        return moved;
    }

    public static void move(EntityPlayer player, ItemStack satchel, UUID id, UUID target, Set<Slot> slots, boolean split, float x, float y) {
        var contents = getEntries(satchel);
        var index = indexOf(contents, id);

        if (index < 0)
            return;

        var entry = contents.get(index);
        var stack = entry.stack();

        if (!slots.isEmpty()) {
            var moved = 0;

            for (var slot : slots) {
                var count = Math.min(entry.amount() - moved, entry.distributionCount(slot, slots.size(), split));

                if (count > 0)
                    moved += safeInsert(slot, copyWithCount(stack, count));
            }

            if (moved > 0)
                finishWithdrawal(player, satchel, new ArrayList<>(contents), index, moved);

            return;
        }

        var entries = new ArrayList<>(contents);
        var limit = stack.getMaxStackSize();
        var count = split ? (entry.amount() > limit ? limit : 1) : entry.amount();

        entries.remove(index);

        var destination = target == null ? -1 : indexOf(entries, target);

        if (destination >= 0 && isSameItemSameComponents(stack, entries.get(destination).stack())) {
            var other = entries.get(destination);

            count = Math.min(count, getStackLimit(player, satchel, stack) - other.amount());

            if (count <= 0)
                return;

            entries.set(destination, other.withAmount(other.amount() + count));
        } else {
            var position = storagePosition(player, satchel, x, y, entry.position().z);

            entries.add(count == entry.amount() ? entry.withPosition(position) : Entry.create(stack, position, count));
        }

        if (count < entry.amount())
            entries.add(index, entry.withAmount(entry.amount() - count));

        if (entries.size() <= contents.size() || canStoreEntries(player, entries))
            setEntries(satchel, entries);
    }

    public static void store(EntityPlayer player, ItemStack satchel, Slot source, UUID target, boolean single, float x, float y) {
        if (source != null && (source.inventory != player.inventory || !source.canTakeStack(player)))
            return;

        var stack = source == null ? player.inventory.getItemStack() : source.getStack();

        if (stack == null || stack.stackSize <= 0 || stack == satchel)
            return;

        var limit = getStackLimit(player, satchel, stack);
        var count = single ? 1 : Math.min(stack.stackSize, limit);
        var entries = new ArrayList<>(getEntries(satchel));

        var state = getState(player);
        var pickup = state.pickup;
        var fromSatchel = source == null && pickup != null && pickup.satchel == satchel && pickup.carried == stack;
        var returning = fromSatchel && pickup.isWhole() && count == pickup.amount;

        var position = storagePosition(player, satchel, x, y, returning ? pickup.entry.position().z : 0D);
        var nearestDistanceSqr = source == null ? Mth.square(MERGE_RANGE) : Double.POSITIVE_INFINITY;
        var index = -1;

        for (var i = 0; i < entries.size(); i++) {
            var entry = entries.get(i);

            if (!isSameItemSameComponents(entry.stack(), stack))
                continue;

            if (entry.id().equals(target)) {
                index = i;

                break;
            }

            var distanceSqr = position.distanceToSqr(entry.position());

            if (distanceSqr <= nearestDistanceSqr && count <= limit - entry.amount()) {
                nearestDistanceSqr = distanceSqr;
                index = i;
            }
        }

        if (index >= 0) {
            var entry = entries.get(index);

            count = Math.min(count, limit - entry.amount());

            if (count <= 0)
                return;

            entries.set(index, entry.withAmount(entry.amount() + count));
        } else {
            entries.add(returning ? new Entry(pickup.entry.id(), stack, position, count) : Entry.create(stack, position, count));

            if (!canStoreEntries(player, entries))
                return;
        }

        var item = stack.getItem();

        if (source == null) {
            stack.stackSize -= count;

            if (stack.stackSize <= 0)
                player.inventory.setItemStack(null);
        } else {
            var taken = safeTake(player, source, count);

            if (taken == null)
                return;

            // The slot gave less than asked (it changed under us): what came out goes back to the inventory.
            if (taken.stackSize != count) {
                giveBack(player, taken);

                return;
            }
        }

        setEntries(satchel, entries);

        var returned = fromSatchel ? Math.min(count, pickup.amount) : 0;

        if (fromSatchel)
            state.pickup = returned == pickup.amount ? null : new Pickup(satchel, stack, pickup.entry, pickup.amount - returned);

        recordTransfer(player, satchel, item, count - returned, -returned);

        if (!returning)
            playStorageSound(player);
    }

    public static boolean isDepositSlot(EntityPlayer player, Slot slot) {
        if (slot instanceof SlotCrafting)
            return true;

        return slot.inventory == player.inventory || slot.inventory instanceof InventoryCrafting;
    }

    public static boolean canDepositCreativeStack(EntityPlayer player, ItemStack stack) {
        var entries = new ArrayList<>(getEntries(find(player)));

        entries.add(Entry.create(stack, Vec3.ZERO, stack.stackSize));

        return canStoreEntries(player, entries);
    }

    /**
     * Stores a stack dropped while inside the satchel. On 1.7.10 the stack is the one {@link ItemTossEvent} carries, so
     * it is already out of the inventory or screen it came from (upstream takes it from the source slot here).
     */
    public static boolean deposit(EntityPlayer player, ItemStack stack) {
        var satchel = find(player);

        if (satchel == null || !(satchel.getItem() instanceof AstralSatchelItem relic) || stack == satchel || stack == null || stack.stackSize <= 0)
            return false;

        var entries = new ArrayList<>(getEntries(satchel));
        var count = stack.stackSize;
        var moved = count;
        var aimedId = getState(player).aimed;
        var aimed = aimedId == null ? -1 : indexOf(entries, aimedId);

        if (aimed >= 0 && isReachable(player, entries.get(aimed)) && isSameItemSameComponents(entries.get(aimed).stack(), stack)) {
            var entry = entries.get(aimed);
            var transfer = Math.min(moved, getStackLimit(player, stack) - entry.amount());

            if (transfer > 0) {
                entries.set(aimed, entry.withAmount(entry.amount() + transfer));

                moved -= transfer;
            }
        }

        Entry thrown = null;
        List<Vec3> path = List.of();

        if (moved > 0) {
            path = getDropPath(player, entries, relic.getRadius(player, satchel));
            thrown = Entry.create(stack, path.getLast(), moved);

            entries.add(thrown);

            if (!canStoreEntries(player, entries))
                return false;
        }

        var item = stack.getItem();

        stack.stackSize -= count;

        setEntries(satchel, entries);

        if (thrown != null)
            sendMotion(player, thrown.id(), path, true);

        recordTransfer(player, satchel, item, count, 0);
        playStorageSound(player);

        return true;
    }

    private static void playStorageSound(EntityPlayer player) {
        player.worldObj.playSoundAtEntity(player, CHIME, 0.6F, 1.4F);
    }

    private static void giveBack(EntityPlayer player, ItemStack stack) {
        if (stack == null || stack.stackSize <= 0)
            return;

        if (!player.inventory.addItemStackToInventory(stack) || stack.stackSize > 0)
            player.dropPlayerItemWithRandomChoice(stack, false);
    }

    public static void withdraw(EntityPlayer player, UUID id, int amount) {
        var satchel = find(player);

        if (!isActive(player) || satchel == null || !(satchel.getItem() instanceof AstralSatchelItem))
            return;

        var entries = new ArrayList<>(getEntries(satchel));
        var index = indexOf(entries, id);

        if (index < 0 || !isReachable(player, entries.get(index)))
            return;

        withdrawToInventory(player, satchel, entries, index, amount);

        player.inventoryContainer.detectAndSendChanges();
    }

    public static void collect(EntityPlayer player, ItemStack satchel, UUID id) {
        var contents = getEntries(satchel);
        var entries = new ArrayList<>(contents);
        var carried = player.inventory.getItemStack();
        var state = getState(player);
        var pickup = state.pickup;
        var unlimited = hasInfiniteStacks(player, satchel);
        var index = indexOf(entries, id);

        if (carried == null) {
            if (!unlimited || index < 0)
                return;
        } else if (index >= 0 || pickup == null || pickup.satchel != satchel || pickup.carried != carried || !pickup.isWhole()
                || !pickup.entry.id().equals(id) || !isSameItemSameComponents(pickup.entry.stack(), carried))
            return;

        var source = carried == null ? entries.remove(index) : pickup.entry;
        var limit = getStackLimit(source.stack(), unlimited);
        var total = source.amount();

        for (var pass = 0; pass < 2 && total < limit; pass++) {
            for (var i = entries.size() - 1; i >= 0 && total < limit; i--) {
                var entry = entries.get(i);

                if ((pass == 0 && entry.amount() >= limit) || !isSameItemSameComponents(entry.stack(), source.stack()))
                    continue;

                var count = Math.min(entry.amount(), limit - total);

                shrinkEntry(entries, i, count);

                total += count;
            }
        }

        if (unlimited) {
            entries.add(source.withAmount(total));

            if (entries.size() <= contents.size() || canStoreEntries(player, entries)) {
                setEntries(satchel, entries);

                if (carried != null)
                    recordTransfer(player, satchel, carried.getItem(), 0, -carried.stackSize);

                player.inventory.setItemStack(null);
                state.pickup = null;
            }
        } else if (total > source.amount()) {
            carried.stackSize = total;
            state.pickup = new Pickup(satchel, carried, source.withAmount(total), total);

            setEntries(satchel, entries);
            recordTransfer(player, satchel, carried.getItem(), 0, total - source.amount());
        }
    }

    public static void swap(EntityPlayer player, ItemStack satchel, UUID id, int button, float x, float y) {
        // WIP(off hand): upstream also swaps with the off hand slot.
        if (button < 0 || button >= 9)
            return;

        var inventory = player.inventory;
        var other = inventory.mainInventory[button];

        if (other == satchel || other != null && other.stackSize > other.getMaxStackSize())
            return;

        var entries = new ArrayList<>(getEntries(satchel));
        var index = indexOf(entries, id);

        if (index < 0)
            return;

        var entry = entries.get(index);
        var count = Math.min(entry.amount(), entry.stack().getMaxStackSize());

        if (isSameItemSameComponents(entry.stack(), other)) {
            if (count == other.stackSize)
                return;

            entries.set(index, entry.withAmount(entry.amount() - count + other.stackSize));
        } else {
            shrinkEntry(entries, index, count);

            if (other != null) {
                var position = count == entry.amount() ? entry.position() : storagePosition(player, satchel, x, y, 0D);

                entries.add(Entry.create(other, position, other.stackSize));

                if (!canStoreEntries(player, entries))
                    return;
            }
        }

        inventory.setInventorySlotContents(button, copyWithCount(entry.stack(), count));

        setEntries(satchel, entries);
        recordTransfer(player, satchel, entry.stack().getItem(), 0, count);

        if (other != null)
            recordTransfer(player, satchel, other.getItem(), other.stackSize, 0);
    }

    public static void take(EntityPlayer player, ItemStack satchel, UUID id, Action action) {
        var contents = getEntries(satchel);
        var index = indexOf(contents, id);

        if (index < 0)
            return;

        var entry = contents.get(index);

        if (action == Action.CLONE) {
            if (player.capabilities.isCreativeMode)
                player.inventory.setItemStack(copyWithCount(entry.stack(), entry.stack().getMaxStackSize()));

            return;
        }

        var entries = new ArrayList<>(contents);

        if (action == Action.QUICK_MOVE) {
            withdrawToInventory(player, satchel, entries, index, 0);

            return;
        }

        var count = action == Action.PICKUP_ONE || action == Action.THROW_ONE ? 1 : Math.min(entry.amount(), entry.stack().getMaxStackSize());
        var stack = copyWithCount(entry.stack(), count);

        if (action == Action.THROW_ONE || action == Action.THROW_STACK) {
            if (player.dropPlayerItemWithRandomChoice(stack, true) != null)
                finishWithdrawal(player, satchel, entries, index, count);

            return;
        }

        player.inventory.setItemStack(stack);

        getState(player).pickup = new Pickup(satchel, stack, entry, count);

        finishWithdrawal(player, satchel, entries, index, count);
    }

    private static void withdrawToInventory(EntityPlayer player, ItemStack satchel, List<Entry> entries, int index, int amount) {
        var entry = entries.get(index);
        var limit = entry.stack().getMaxStackSize();
        var wanted = amount < 0 ? entry.amount() : Math.min(entry.amount(), amount == 0 ? limit : amount);
        var withdrawn = 0;

        while (withdrawn < wanted) {
            var chunk = Math.min(wanted - withdrawn, limit);
            var given = copyWithCount(entry.stack(), chunk);

            player.inventory.addItemStackToInventory(given);

            var moved = chunk - given.stackSize;

            if (moved <= 0)
                break;

            withdrawn += moved;
        }

        if (withdrawn <= 0) {
            if (player instanceof EntityPlayerMP serverPlayer)
                NetworkHandler.sendToClient(new S2CAstralSatchelInventoryFull(entry.id()), serverPlayer);

            return;
        }

        finishWithdrawal(player, satchel, entries, index, withdrawn);
    }

    private static void shrinkEntry(List<Entry> entries, int index, int count) {
        var entry = entries.get(index);

        if (count >= entry.amount())
            entries.remove(index);
        else
            entries.set(index, entry.withAmount(entry.amount() - count));
    }

    private static void finishWithdrawal(EntityPlayer player, ItemStack satchel, List<Entry> entries, int index, int withdrawn) {
        var item = entries.get(index).stack().getItem();

        shrinkEntry(entries, index, withdrawn);
        setEntries(satchel, entries);
        recordTransfer(player, satchel, item, 0, withdrawn);
    }

    private static void setWithdrawals(ItemStack satchel, Map<Item, Withdrawal> withdrawals) {
        if (withdrawals.isEmpty())
            RelicsDataComponents.ASTRAL_SATCHEL_WITHDRAWALS.remove(satchel);
        else
            RelicsDataComponents.ASTRAL_SATCHEL_WITHDRAWALS.set(satchel, withdrawals);
    }

    private static long updateWithdrawals(ItemStack satchel, Item item, int stored, int withdrawn, long openedAt) {
        var withdrawals = RelicsDataComponents.ASTRAL_SATCHEL_WITHDRAWALS.getOrDefault(satchel, Map.<Item, Withdrawal>of());
        var previous = withdrawals.get(item);

        if (previous == null && withdrawn <= 0)
            return stored;

        var amount = previous != null && previous.expiresAt > openedAt ? previous.amount : 0L;
        var balance = Math.max(0L, amount + withdrawn);
        var updated = new HashMap<>(withdrawals);

        if (balance > stored)
            updated.put(item, new Withdrawal(balance - stored, withdrawn > 0 ? openedAt + RETURN_TIME : previous.expiresAt));
        else
            updated.remove(item);

        setWithdrawals(satchel, updated);

        return Math.max(0L, stored - balance);
    }

    private static void recordTransfer(EntityPlayer player, ItemStack satchel, Item item, int stored, int withdrawn) {
        var relic = (AstralSatchelItem) satchel.getItem();
        var ability = relic.getAbility(player, satchel);

        if (ability.canPlayerUse(player)) {
            var stats = ability.getStatisticData();
            var added = updateWithdrawals(satchel, item, stored, withdrawn, getState(player).openedAt);

            if (stored > 0)
                stats.getMetricData("stored_items").addValue(stored);

            if (withdrawn != 0)
                stats.getMetricData("withdrawn_items").addValue(withdrawn);

            if (added > 0)
                relic.getRelicData(player, satchel).getLevelingData().addExperience("subspace", "storing", added * 0.1D);
        }

        if (withdrawn > 0)
            player.worldObj.playSoundAtEntity(player, CHIME, 0.6F, 0.8F);
    }

    public static List<Vec3> trajectory(Vec3 origin, Vec3 heading, double limit) {
        return trajectory(origin, heading, limit, 7D, PUSH_BOUNCES);
    }

    /**
     * A straight flight from {@code origin} along {@code heading}, bouncing off the inside of the sphere of radius
     * {@code limit} and losing speed at each bounce.
     */
    public static List<Vec3> trajectory(Vec3 origin, Vec3 heading, double limit, double distance, int bounces) {
        var points = new ArrayList<Vec3>();
        var position = origin;
        var direction = heading.normalize();
        var remaining = distance;

        points.add(position);

        for (var bounce = 0; bounce <= bounces && remaining > 0.05D; bounce++) {
            var along = position.dot(direction);
            var exit = -along + Math.sqrt(Math.max(along * along - (position.lengthSqr() - limit * limit), 0D));

            if (exit >= remaining) {
                points.add(position.add(direction.scale(remaining)));

                break;
            }

            position = position.add(direction.scale(exit));

            points.add(position);

            var normal = position.normalize();

            direction = direction.subtract(normal.scale(2D * direction.dot(normal)));
            remaining = (remaining - exit) * 0.6D;
        }

        return points;
    }

    public static void push(EntityPlayer player, UUID id, Vec3 direction) {
        var satchel = find(player);
        var lengthSqr = direction.lengthSqr();

        if (!isActive(player) || satchel == null || !(satchel.getItem() instanceof AstralSatchelItem relic) || !Double.isFinite(lengthSqr) || lengthSqr < 1.0E-6D)
            return;

        var entries = new ArrayList<>(getEntries(satchel));
        var index = indexOf(entries, id);

        if (index < 0 || !isReachable(player, entries.get(index)))
            return;

        var entry = entries.get(index);
        var radius = relic.getRadius(player, satchel);
        var path = trajectory(clamp(getState(player).positionOf(entry), radius), direction, radius - 1D);

        if (path.getLast().distanceToSqr(path.getFirst()) < 0.01D)
            return;

        entries.set(index, entry.withPosition(path.getLast()));

        setEntries(satchel, entries);

        sendMotion(player, id, path, false);
    }

    public record MergePair(UUID first, UUID second) {
    }

    public static class Flight {
        protected static final float SLIDE_SHARPNESS = 6F;

        public final List<Vec3> path;
        public final long born = System.nanoTime();
        protected final boolean thrown;
        protected final double length;

        public Flight(List<Vec3> path, boolean thrown) {
            this.path = path;
            this.thrown = thrown;

            var length = 0D;

            for (var i = 1; i < path.size(); i++)
                length += path.get(i - 1).distanceTo(path.get(i));

            this.length = length;
        }

        public float progress() {
            return Mth.clamp((System.nanoTime() - born) / 1.0E9F / (thrown ? 0.9F : 1.25F), 0F, 1F);
        }

        public double fraction() {
            var progress = progress();

            if (thrown) {
                var remaining = 1D - progress;

                return 1D - remaining * remaining * remaining;
            }

            return (1D - Math.exp(-progress * SLIDE_SHARPNESS) * (1D + progress * SLIDE_SHARPNESS)) / (1D - Math.exp(-SLIDE_SHARPNESS) * (1D + SLIDE_SHARPNESS));
        }

        public Vec3 position(double fraction) {
            var remaining = length * fraction;

            for (var i = 1; i < path.size(); i++) {
                var from = path.get(i - 1);
                var to = path.get(i);
                var segment = from.distanceTo(to);

                if (segment > 0D && remaining <= segment) {
                    var t = remaining / segment;
                    var point = from.lerp(to, t);

                    if (thrown && i == 1)
                        point = point.add(0D, Math.min(segment, 4D) * 0.45D * t * (1D - t), 0D);

                    return point;
                }

                remaining -= segment;
            }

            return path.getLast();
        }
    }

    /**
     * The storage window's size in slots. Saved as a scale of the base 11x6 window, either one number or a
     * {@code width}/{@code height} pair (upstream {@code Codec.withAlternative}).
     */
    public record WindowScale(float width, float height) {
        private static final int BASE_COLUMNS = 11;
        private static final int BASE_ROWS = 6;

        public static final Codec<WindowScale> CODEC = Codec.of(
                size -> {
                    var tag = new NBTTagCompound();

                    tag.setFloat("width", size.width / BASE_COLUMNS);
                    tag.setFloat("height", size.height / BASE_ROWS);

                    return tag;
                },
                tag -> {
                    if (tag instanceof NBTTagCompound compound)
                        return new WindowScale(compound.getFloat("width") * BASE_COLUMNS, compound.getFloat("height") * BASE_ROWS);

                    if (tag instanceof NBTBase.NBTPrimitive primitive) {
                        var scale = primitive.func_150288_h();

                        return new WindowScale(scale * BASE_COLUMNS, scale * BASE_ROWS);
                    }

                    throw new CodecException("Expected a window scale, got " + tag);
                });

        public static WindowScale fit(float width, float height, int area) {
            width = Mth.clamp(width, 1F, area);

            return new WindowScale(width, Mth.clamp(height, 1F, area / width));
        }
    }

    public record Withdrawal(long amount, long expiresAt) {
        public static final Codec<Withdrawal> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.LONG.fieldOf("amount").forGetter(Withdrawal::amount),
                Codec.LONG.fieldOf("expires_at").forGetter(Withdrawal::expiresAt)
        ).apply(instance, Withdrawal::new));

        /** Items by registry name; an item that is no longer installed is dropped. */
        private static final Codec<Item> ITEM_CODEC = Codec.STRING.xmap(name -> (Item) Item.itemRegistry.getObject(name), item -> String.valueOf(Item.itemRegistry.getNameForObject(item)));

        public static final Codec<Map<Item, Withdrawal>> MAP_CODEC = Codec.unboundedMap(ITEM_CODEC, CODEC).xmap(map -> {
            var known = new HashMap<>(map);

            known.remove(null);

            return known;
        }, map -> map);
    }

    private record Pickup(ItemStack satchel, ItemStack carried, Entry entry, int amount) {
        boolean isWhole() {
            return amount == entry.amount() && amount == carried.stackSize;
        }
    }

    public static class State {
        private final Map<UUID, Flight> flights = new HashMap<>();

        private Pickup pickup;
        private int openSlot = -1;
        private long openedAt;
        private boolean active;
        private Vec3 camera = Vec3.ZERO;
        private Vec3 lastCamera = Vec3.ZERO;
        private UUID aimed;
        private int slot = -1;

        private Vec3 positionOf(Entry entry) {
            var flight = flights.get(entry.id());

            return flight == null ? entry.position() : flight.position(flight.fraction());
        }
    }

    public record Entry(UUID id, ItemStack stack, Vec3 position, int amount) {
        private static final Codec<ItemStack> STACK_CODEC = Codec.COMPOUND_TAG.xmap(ItemStack::loadItemStackFromNBT, stack -> stack.writeToNBT(new NBTTagCompound()));

        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.UUID.fieldOf("id").forGetter(Entry::id),
                STACK_CODEC.fieldOf("stack").forGetter(Entry::stack),
                Vec3.CODEC.fieldOf("position").forGetter(Entry::position),
                Codec.intRange(1, MAX_AMOUNT).fieldOf("amount").forGetter(Entry::amount)
        ).apply(instance, Entry::new));

        public Entry {
            if (stack != null)
                stack = copyWithCount(stack, 1);
        }

        public static Entry create(ItemStack stack, Vec3 position, int amount) {
            return new Entry(UUID.randomUUID(), stack, position, amount);
        }

        public Entry withPosition(Vec3 position) {
            return new Entry(id, stack, position, amount);
        }

        public Entry withAmount(int amount) {
            return new Entry(id, stack, position, amount);
        }

        public int distributionCount(Slot slot, int slots, boolean single) {
            var current = slot.getStack();

            if (!slot.isItemValid(stack) || current != null && !isSameItemSameComponents(current, stack))
                return 0;

            return Math.min(single ? 1 : amount / slots, slotLimit(slot, stack) - count(current));
        }
    }

    @EventBusSubscriber
    public static class CommonEvents {
        @SubscribeEvent
        public static void onItemToss(ItemTossEvent event) {
            var player = event.player;

            if (!(player instanceof EntityPlayerMP) || !isActive(player))
                return;

            var stack = event.entityItem.getEntityItem();

            // 1.7.10 removed the stack from the inventory already; a cancelled toss loses it unless given back.
            event.setCanceled(true);

            if (deposit(player, stack) && stack.stackSize <= 0)
                return;

            if (stack.getItem() instanceof AstralSatchelItem) {
                var slot = getState(player).slot;

                if (slot >= 0 && slot < inventorySize(player) && player.inventory.mainInventory[slot] == null) {
                    player.inventory.mainInventory[slot] = stack.copy();

                    return;
                }
            }

            giveBack(player, stack.copy());
        }

        @SubscribeEvent
        public static void onSlotClick(ContainerSlotClickEvent event) {
            var player = event.entityPlayer;

            if (isLocked(player, event.getSlot()) || event.getType() == ClickType.SWAP && isLocked(player, event.getButton()))
                event.setCanceled(true);
        }

        @SubscribeEvent
        public static void onInteract(PlayerInteractEvent event) {
            if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_AIR && isActive(event.entityPlayer))
                event.setCanceled(true);
        }

        @SubscribeEvent
        public static void onEntityInteract(EntityInteractEvent event) {
            if (isActive(event.entityPlayer))
                event.setCanceled(true);
        }

        @SubscribeEvent
        public static void onAttackEntity(AttackEntityEvent event) {
            if (isActive(event.entityPlayer))
                event.setCanceled(true);
        }

        @SubscribeEvent
        public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
            var player = event.player;

            if (event.phase != TickEvent.Phase.END)
                return;

            var state = getState(player);
            var pickup = state.pickup;

            if (pickup != null) {
                if (pickup.carried != player.inventory.getItemStack())
                    state.pickup = null;
                else if (pickup.carried.stackSize < pickup.amount)
                    state.pickup = new Pickup(pickup.satchel, pickup.carried, pickup.entry, pickup.carried.stackSize);
            }

            if (!(player instanceof EntityPlayerMP) || !state.active)
                return;

            var flying = !state.flights.isEmpty();

            if (!flying && player.ticksExisted % 2 != 0)
                return;

            var satchel = find(player);

            if (satchel == null || !(satchel.getItem() instanceof AstralSatchelItem relic)) {
                setActive(player, false);

                return;
            }

            if (player.ticksExisted % 20 == 0) {
                relic.getAbility(player, satchel).getStatisticData().getMetricData("subspace_duration").addValue(1);

                if (state.camera.distanceToSqr(state.lastCamera) >= Mth.square(MIN_MOVEMENT_DISTANCE))
                    relic.getRelicData(player, satchel).getLevelingData().addExperience("subspace", "movement", 1);

                state.lastCamera = state.camera;
            }

            if (flying)
                tickFlights(player, satchel);
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void onPlayerDeath(LivingDeathEvent event) {
            if (!(event.entityLiving instanceof EntityPlayerMP player) || !isActive(player))
                return;

            var satchel = find(player);

            setActive(player, false);

            if (satchel == null || !(satchel.getItem() instanceof AstralSatchelItem relic) || !relic.isRankModifierEnabled(player, satchel, "emergency_exit") || getCooldown(satchel) > 0)
                return;

            event.setCanceled(true);
            player.setHealth(1F);

            player.deathTime = 0;

            var ability = relic.getAbility(player, satchel);
            var cooldown = Math.max(1, (int) Math.round(ability.getStatData("cooldown").getValue() * 20D));
            var duration = Math.max(1, (int) Math.round(ability.getStatData("immortality_duration").getValue() * 20D));

            ability.getStatisticData().getMetricData("prevented_deaths").addValue(1);

            RelicsDataComponents.ASTRAL_SATCHEL_COOLDOWN.set(satchel, cooldown);
            RelicsDataComponents.ASTRAL_SATCHEL_COOLDOWN_DURATION.set(satchel, cooldown);

            player.addPotionEffect(Effects.instance(RelicsMobEffects.IMMORTALITY, duration, 0, false, false));

            NetworkHandler.sendToClient(new S2CCloseAstralSatchel(true), player);
        }

        @SubscribeEvent
        public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
            setActive(event.player, false);
        }

        @SubscribeEvent
        public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
            setActive(event.player, false);
        }

        @SubscribeEvent
        public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
            setActive(event.player, false);
        }

        @SubscribeEvent
        public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
            setActive(event.player, false);
        }
    }
}
