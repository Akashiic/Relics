package it.hurts.sskirillss.relics.items;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.events.utility.ClickAction;
import it.hurts.sskirillss.relics.api.events.utility.ClickType;
import it.hurts.sskirillss.relics.api.events.utility.ContainerSlotClickEvent;
import it.hurts.sskirillss.relics.api.relics.AbilityMetricTemplate;
import it.hurts.sskirillss.relics.api.relics.AbilityStatisticTemplate;
import it.hurts.sskirillss.relics.api.relics.RelicTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilitiesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.ExperienceSourcesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.api.relics.data.AbilityData;
import it.hurts.sskirillss.relics.init.RelicsDataComponents;
import it.hurts.sskirillss.relics.init.RelicsMobEffects;
import it.hurts.sskirillss.relics.init.RelicsScalingModels;
import it.hurts.sskirillss.relics.items.relics.base.RelicItem;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.LevelingTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.misc.LootEntries;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;
import it.hurts.sskirillss.relics.misc.codec.Codec;
import it.hurts.sskirillss.relics.misc.codec.RecordCodecBuilder;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.item.astral_satchel.S2CAstralSatchelMotion;
import it.hurts.sskirillss.relics.utils.MathUtils;
import it.hurts.sskirillss.relics.utils.mc.ChatUtils;
import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Astral Satchel: a pocket space whose stored stacks float around the player as entries; entering it with a right
 * click hides the world and lets the player fly among the entries, push, merge and withdraw them.
 *
 * <p>1.7.10 adaptations: there is no off hand, so only the main inventory (36 slots) holds a satchel that can be
 * entered; the reach is the survival entity reach of 3 blocks; the chime is {@code note.pling}.
 *
 * <p>WIP(off hand): holding the satchel in the off hand, and quick-storing a dropped item with it there, wait for an
 * off hand (vanilla 1.7.10 has none).
 */
public class AstralSatchelItem extends RelicItem {
    public static final int MAX_ENTRIES = 64;
    public static final int MAX_AMOUNT = 1_000_000_000;
    public static final double DEFAULT_RADIUS = 8D;
    public static final double MERGE_RANGE = 5D;
    public static final double REACH_MARGIN = 1.5D;
    public static final double REACH_MULTIPLIER = 2D;
    public static final double DROP_DISTANCE = 6D;
    public static final double DROP_OFFSET = 1D;
    public static final double DROP_HAND_SIDE = 0.35D;
    public static final double DROP_HAND_DROP = 0.3D;
    public static final double MIN_ENTRY_GAP_SQR = 0.36D;
    public static final double PUSH_DISTANCE = 7D;
    public static final double PUSH_RESTITUTION = 0.6D;
    public static final int PUSH_BOUNCES = 3;
    public static final double DROP_PICK_RADIUS = 0.3D;
    /** Modern {@code Player#entityInteractionRange} in survival. */
    public static final double INTERACTION_RANGE = 3D;
    /** The vanilla limit on an item's NBT read from a packet (1.7.10 {@code NBTSizeTracker} of 2 MiB). */
    private static final long MAX_STORAGE_BYTES = 2L * 1024 * 1024;
    private static final String CHIME = "note.pling";

    private static final Map<EntityPlayer, State> STATES = Collections.synchronizedMap(new WeakHashMap<>());

    @Override
    public RelicTemplate constructDefaultRelicTemplate() {
        return RelicTemplate.builder()
                .abilities(AbilitiesTemplate.builder()
                        .ability(AbilityTemplate.builder("subspace")
                                .initialMaxLevel(10)
                                .rankModifier(1, "quick_storage")
                                .rankModifier(3, "immortality")
                                .rankModifier(5, "infinite_stacks")
                                .stat(AbilityStatTemplate.builder("radius")
                                        .initialValue(8D, 12D)
                                        .thresholdValue(4D, 48D)
                                        .targetValue(RelicsScalingModels.ADDITIVE.get(), 32D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source("storing")
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("stored_items")
                                                .formatValue(value -> String.valueOf(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("withdrawn_items")
                                                .formatValue(value -> String.valueOf(value.intValue()))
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
                        .step(100)
                        .build())
                .loot(LootTemplate.builder()
                        .entry(LootEntries.END_LIKE, LootEntries.SCULK)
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

    // Inventory: the 36 main slots.

    private static int inventorySize(EntityPlayer player) {
        return player.inventory.mainInventory.length;
    }

    public static ItemStack find(EntityPlayer player) {
        var inventory = player.inventory;
        var slot = getState(player).slot;

        if (slot >= 0) {
            var stack = slot < inventorySize(player) ? inventory.mainInventory[slot] : null;

            return stack != null && stack.getItem() instanceof AstralSatchelItem ? stack : null;
        }

        for (var stack : inventory.mainInventory)
            if (stack != null && stack.getItem() instanceof AstralSatchelItem)
                return stack;

        return null;
    }

    public static boolean canUse(EntityPlayer player, ItemStack stack) {
        return stack != null && stack.getItem() instanceof AstralSatchelItem relic && relic.getAbility(player, stack).canPlayerUse(player);
    }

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

    public static State getState(EntityPlayer player) {
        return STATES.computeIfAbsent(player, created -> new State());
    }

    public static boolean isActive(EntityPlayer player) {
        return getState(player).active;
    }

    public static void setActive(EntityPlayer player, boolean active) {
        setActive(player, active, -1);
    }

    public static void setActive(EntityPlayer player, boolean active, int slot) {
        var state = getState(player);

        state.aimed = null;

        if (!active) {
            state.active = false;
            state.slot = -1;

            return;
        }

        if (slot < 0 || slot >= inventorySize(player))
            return;

        var satchel = player.inventory.mainInventory[slot];

        if (!canUse(player, satchel))
            return;

        state.slot = slot;

        var radius = getRadius(player);
        var entries = new ArrayList<Entry>();

        for (var entry : getEntries(satchel))
            entries.add(entry.withPosition(clamp(entry.position(), radius)));

        setEntries(satchel, entries);

        state.camera = Vec3.ZERO;
        state.active = true;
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

    public static int getStackLimit(EntityPlayer player, ItemStack stack) {
        return getStackLimit(player, find(player), stack);
    }

    public static int getStackLimit(EntityPlayer player, ItemStack satchel, ItemStack stack) {
        if (satchel != null && satchel.getItem() instanceof AstralSatchelItem relic && relic.isRankModifierEnabled(player, satchel, "infinite_stacks"))
            return MAX_AMOUNT;

        return stack.getMaxStackSize();
    }

    private static int indexOf(List<Entry> entries, UUID id) {
        for (var i = 0; i < entries.size(); i++)
            if (entries.get(i).id().equals(id))
                return i;

        return -1;
    }

    private static boolean isReachable(EntityPlayer player, Entry entry) {
        return getCamera(player).distanceTo(entry.position()) <= INTERACTION_RANGE * REACH_MULTIPLIER + REACH_MARGIN;
    }

    private static void sendMotion(EntityPlayer player, UUID id, List<Vec3> path, boolean thrown) {
        if (player instanceof EntityPlayerMP serverPlayer)
            NetworkHandler.sendToClient(new S2CAstralSatchelMotion(id, path, thrown), serverPlayer);
    }

    private static List<Vec3> getDropPath(EntityPlayer player, List<Entry> entries, double radius) {
        var look = Vec3.viewVector(player);
        var camera = getCamera(player);
        var side = look.cross(new Vec3(0D, 1D, 0D)).normalize();
        var path = new ArrayList<Vec3>();

        path.add(camera.add(look.scale(DROP_OFFSET)).add(side.scale(DROP_HAND_SIDE)).add(0D, -DROP_HAND_DROP, 0D));
        path.addAll(trajectory(clamp(camera.add(look.scale(DROP_OFFSET)), radius), look, radius - 1D, DROP_DISTANCE, PUSH_BOUNCES));

        var base = path.get(path.size() - 1);
        var point = base;
        var random = player.getRNG();

        for (var attempt = 0; attempt < 12; attempt++) {
            var candidate = point;

            if (entries.stream().noneMatch(entry -> entry.position().distanceToSqr(candidate) < MIN_ENTRY_GAP_SQR))
                break;

            point = clamp(base.add(random.nextGaussian() * 0.6D, random.nextGaussian() * 0.6D, random.nextGaussian() * 0.6D), radius);
        }

        path.set(path.size() - 1, point);

        return path;
    }

    public static void merge(EntityPlayer player, UUID firstId, UUID secondId) {
        var satchel = find(player);

        if (!isActive(player) || satchel == null || firstId.equals(secondId))
            return;

        var entries = new ArrayList<>(getEntries(satchel));
        var first = indexOf(entries, firstId);
        var second = indexOf(entries, secondId);

        if (first < 0 || second < 0)
            return;

        var a = entries.get(first);
        var b = entries.get(second);

        if (!isSameItemSameComponents(a.stack(), b.stack()) || a.position().distanceTo(b.position()) > MERGE_RANGE + 0.5D)
            return;

        var total = (long) a.amount() + b.amount();

        if (total > getStackLimit(player, a.stack()))
            return;

        entries.set(first, new Entry(a.id(), a.stack(), a.position().add(b.position()).scale(0.5D), (int) total));
        entries.remove(second);

        setEntries(satchel, entries);
    }

    public static boolean deposit(EntityPlayer player, ItemStack stack) {
        var satchel = find(player);

        if (satchel == null || !(satchel.getItem() instanceof AstralSatchelItem relic) || stack == null || stack.stackSize <= 0)
            return false;

        var entries = new ArrayList<>(getEntries(satchel));
        var moved = stack.stackSize;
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
            if (entries.size() >= MAX_ENTRIES) {
                ChatUtils.send(player, Component.translatable("relics.message.astral_satchel.full"), true);

                return false;
            }

            path = getDropPath(player, entries, relic.getRadius(player, satchel));
            thrown = Entry.create(stack, path.get(path.size() - 1), moved);

            entries.add(thrown);
        }

        if (!canStoreEntries(player, entries))
            return false;

        setEntries(satchel, entries);

        if (thrown != null)
            sendMotion(player, thrown.id(), path, true);

        reward(player, satchel, relic, stack.stackSize);

        return true;
    }

    private static void reward(EntityPlayer player, ItemStack satchel, AstralSatchelItem relic, int count) {
        var ability = relic.getAbility(player, satchel);

        if (ability.canPlayerUse(player)) {
            relic.getRelicData(player, satchel).getLevelingData().addExperience("subspace", "storing", count);

            ability.getStatisticData().getMetricData("stored_items").addValue(count);
        }

        player.worldObj.playSoundAtEntity(player, CHIME, 0.6F, 1.4F);
    }

    public static boolean canQuickStore(EntityPlayer player, ItemStack satchel) {
        return satchel != null && satchel.getItem() instanceof AstralSatchelItem relic && relic.isRankModifierEnabled(player, satchel, "quick_storage");
    }

    public static boolean quickStore(EntityPlayer player, ItemStack satchel, ItemStack stack) {
        if (stack == null || stack.stackSize <= 0 || stack == satchel || !canQuickStore(player, satchel))
            return false;

        var moved = addQuickStoreEntries(player, satchel, stack);

        if (moved == 0)
            return false;

        stack.stackSize -= moved;

        reward(player, satchel, (AstralSatchelItem) satchel.getItem(), moved);

        return true;
    }

    private static int addQuickStoreEntries(EntityPlayer player, ItemStack satchel, ItemStack stack) {
        var relic = (AstralSatchelItem) satchel.getItem();
        var entries = new ArrayList<>(getEntries(satchel));
        var limit = getStackLimit(player, satchel, stack);
        var radius = relic.getRadius(player, satchel);
        var random = player.getRNG();
        var remaining = stack.stackSize;

        for (var i = 0; i < entries.size() && remaining > 0; i++) {
            var entry = entries.get(i);
            var transfer = Math.min(remaining, limit - entry.amount());

            if (transfer <= 0 || !isSameItemSameComponents(entry.stack(), stack))
                continue;

            entries.set(i, entry.withAmount(entry.amount() + transfer));

            remaining -= transfer;
        }

        while (remaining > 0 && entries.size() < MAX_ENTRIES) {
            var amount = Math.min(remaining, limit);
            var position = clamp(new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).scale(radius * 0.3D), radius);

            entries.add(Entry.create(stack, position, amount));

            remaining -= amount;
        }

        var moved = stack.stackSize - remaining;

        if (moved <= 0) {
            ChatUtils.send(player, Component.translatable("relics.message.astral_satchel.full"), true);

            return 0;
        }

        if (!canStoreEntries(player, entries))
            return 0;

        setEntries(satchel, entries);

        return moved;
    }

    private static void giveBack(EntityPlayer player, ItemStack stack) {
        if (stack == null || stack.stackSize <= 0)
            return;

        if (!player.inventory.addItemStackToInventory(stack) || stack.stackSize > 0)
            player.dropPlayerItemWithRandomChoice(stack, false);
    }

    private static void quickStoreFromSlot(EntityPlayer player, ItemStack satchel, Slot slot, ItemStack stack) {
        var updated = satchel.copy();
        var source = stack.copy();
        var moved = addQuickStoreEntries(player, updated, source);

        if (moved == 0)
            return;

        var extracted = slot.decrStackSize(moved);

        if (extracted == null || extracted.stackSize <= 0)
            return;

        slot.onPickupFromSlot(player, extracted.copy());

        if (extracted.stackSize != moved || !isSameItemSameComponents(source, extracted)) {
            quickStore(player, satchel, extracted);

            giveBack(player, extracted);

            return;
        }

        setEntries(satchel, getEntries(updated));
        reward(player, satchel, (AstralSatchelItem) satchel.getItem(), moved);
    }

    private static void quickStoreIntoSlot(EntityPlayer player, Slot slot, ItemStack updated, ItemStack source) {
        var moved = addQuickStoreEntries(player, updated, source);

        if (moved == 0)
            return;

        updateQuickStoreSlot(slot, updated);

        var stored = slot.getStack();

        if (stored == null || !(stored.getItem() instanceof AstralSatchelItem relic) || !matchesStoredEntries(getEntries(updated), getEntries(stored)))
            return;

        source.stackSize -= moved;

        if (source.stackSize <= 0 && player.inventory.getItemStack() == source)
            player.inventory.setItemStack(null);

        var rewarded = stored.copy();

        reward(player, rewarded, relic, moved);

        if (!ItemStack.areItemStacksEqual(stored, rewarded))
            updateQuickStoreSlot(slot, rewarded);
    }

    private static void updateQuickStoreSlot(Slot slot, ItemStack stack) {
        if (!slot.isItemValid(stack))
            return;

        try {
            slot.putStack(stack);
        } catch (RuntimeException exception) {
            Relics.LOGGER.debug("Could not update astral satchel in slot {}", slot.slotNumber, exception);
        }
    }

    private static boolean matchesStoredEntries(List<Entry> expected, List<Entry> stored) {
        if (expected.size() != stored.size())
            return false;

        for (var i = 0; i < expected.size(); i++) {
            var entry = expected.get(i);
            var actual = stored.get(i);

            if (!entry.id().equals(actual.id()) || entry.amount() != actual.amount())
                return false;
        }

        return true;
    }

    /**
     * A right click with a satchel on the cursor over a stack, or a left click with a stack over a satchel, stores
     * the stack (the "quick storage" rank). Returns whether the click is one; {@code apply} does it.
     */
    public static boolean quickClick(EntityPlayer player, Container menu, Slot slot, ClickAction action, boolean apply) {
        var carried = player.inventory.getItemStack();

        if (slot instanceof SlotCrafting || !slot.canTakeStack(player) || !menu.func_94530_a(carried, slot))
            return false;

        var stored = slot.getStack();
        ItemStack satchel = null;
        ItemStack source = null;

        if (action == ClickAction.SECONDARY && carried != null && carried.getItem() instanceof AstralSatchelItem && stored != null) {
            satchel = carried;
            source = stored;
        } else if (action == ClickAction.PRIMARY && stored != null && stored.getItem() instanceof AstralSatchelItem && carried != null) {
            satchel = stored;
            source = carried;
        }

        if (satchel == null || source == satchel || isLocked(player, slot))
            return false;

        if (satchel == stored)
            satchel = stored.copy();

        if (!canQuickStore(player, satchel))
            return false;

        if (apply) {
            if (satchel == carried)
                quickStoreFromSlot(player, satchel, slot, source);
            else
                quickStoreIntoSlot(player, slot, satchel, source);

            slot.onSlotChanged();
            menu.detectAndSendChanges();

            // The cursor stack changed outside a vanilla click: send it (modern broadcastChanges does).
            if (player instanceof EntityPlayerMP serverPlayer)
                serverPlayer.updateHeldItem();
        }

        return true;
    }

    public static void quickStoreDrop(EntityPlayer player, int id) {
        var satchel = player.getHeldItem();

        if (isActive(player) || !canQuickStore(player, satchel) || !(player.worldObj.getEntityByID(id) instanceof EntityItem drop) || drop.isDead)
            return;

        if (drop.delayBeforeCanPickup > 0)
            return;

        var reach = INTERACTION_RANGE + DROP_PICK_RADIUS + drop.width;

        if (player.getDistanceSqToEntity(drop) > reach * reach || !player.canEntityBeSeen(drop))
            return;

        var stack = drop.getEntityItem().copy();

        if (!quickStore(player, satchel, stack))
            return;

        if (stack.stackSize <= 0)
            drop.setDead();
        else
            drop.setEntityItemStack(stack);
    }

    public static void withdraw(EntityPlayer player, UUID id, int amount) {
        var satchel = find(player);

        if (!isActive(player) || satchel == null || !(satchel.getItem() instanceof AstralSatchelItem relic))
            return;

        var entries = new ArrayList<>(getEntries(satchel));
        var index = indexOf(entries, id);

        if (index < 0 || !isReachable(player, entries.get(index)))
            return;

        var entry = entries.get(index);
        var limit = entry.stack().getMaxStackSize();
        var wanted = amount < 0 ? entry.amount() : Math.min(entry.amount(), amount == 0 ? limit : amount);
        var withdrawn = 0;

        while (withdrawn < wanted) {
            var chunk = Math.min(wanted - withdrawn, limit);
            var given = entry.stack().copy();

            given.stackSize = chunk;

            player.inventory.addItemStackToInventory(given);

            var moved = chunk - given.stackSize;

            if (moved <= 0)
                break;

            withdrawn += moved;
        }

        if (withdrawn <= 0)
            return;

        if (withdrawn >= entry.amount())
            entries.remove(index);
        else
            entries.set(index, entry.withAmount(entry.amount() - withdrawn));

        setEntries(satchel, entries);

        player.inventoryContainer.detectAndSendChanges();

        var ability = relic.getAbility(player, satchel);

        if (ability.canPlayerUse(player))
            ability.getStatisticData().getMetricData("withdrawn_items").addValue(withdrawn);

        player.worldObj.playSoundAtEntity(player, CHIME, 0.6F, 0.8F);
    }

    public static List<Vec3> trajectory(Vec3 origin, Vec3 heading, double limit) {
        return trajectory(origin, heading, limit, PUSH_DISTANCE, PUSH_BOUNCES);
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
            remaining = (remaining - exit) * PUSH_RESTITUTION;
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
        var path = trajectory(entry.position(), direction, relic.getRadius(player, satchel) - 1D);
        var end = path.get(path.size() - 1);

        if (end.distanceToSqr(entry.position()) < 0.01D)
            return;

        entries.set(index, entry.withPosition(end));

        setEntries(satchel, entries);

        sendMotion(player, id, path, false);
    }

    /**
     * Who is inside the satchel and where (upstream: the non-persistent {@code ASTRAL_SATCHEL_STATE} attachment).
     */
    public static class State {
        private boolean active;
        private Vec3 camera = Vec3.ZERO;
        private UUID aimed;
        private int slot = -1;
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
            if (stack != null) {
                stack = stack.copy();
                stack.stackSize = 1;
            }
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

            if (deposit(player, stack))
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

            if (isLocked(player, event.getSlot()) || event.getType() == ClickType.SWAP && isLocked(player, event.getButton())) {
                event.setCanceled(true);

                return;
            }

            if (player.worldObj.isRemote || event.getType() != ClickType.PICKUP || !quickClick(player, event.getContainer(), event.getSlot(), event.getAction(), true))
                return;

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

            if (event.phase != TickEvent.Phase.END || !(player instanceof EntityPlayerMP) || player.ticksExisted % 2 != 0 || !isActive(player))
                return;

            var satchel = find(player);

            if (satchel == null || !(satchel.getItem() instanceof AstralSatchelItem relic)) {
                setActive(player, false);

                return;
            }

            if (relic.isRankModifierEnabled(player, satchel, "immortality"))
                player.addPotionEffect(Effects.instance(RelicsMobEffects.IMMORTALITY, 5, 0, false, false));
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
