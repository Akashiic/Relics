package it.hurts.sskirillss.relics.compat.etfuturum;

import it.hurts.sskirillss.relics.Relics;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * The off hand Et Futurum Chrono adds to players. Without that mod, or with its off hand turned off, every method
 * answers as if the off hand was always empty.
 *
 * <p>While an item in the off hand is used or ticked, Chrono puts it in the selected hotbar slot: until then
 * {@code getHeldItem} is that item, {@link #isActing} is true, and the main hand's stack is in no slot at all. Items
 * therefore work from either hand with {@code getHeldItem}; only code that looks for a relic from outside, or that
 * remembers a slot, needs this class.
 *
 * <p>The API is looked up by name, so Relics neither compiles against Chrono nor needs it, and a method an older
 * Chrono lacks only turns off what depends on it.
 */
public final class OffHand {
    /** Modern {@code Inventory.SLOT_OFFHAND}: the index Chrono gives it in the inventory and in swap clicks. */
    public static final int SLOT = 40;

    private static final Class<?> API = findApi();

    private static final MethodHandle HAS = find("hasOffhand", boolean.class, EntityPlayer.class);
    private static final MethodHandle GET = find("getOffhandItem", ItemStack.class, EntityPlayer.class);
    private static final MethodHandle SET = find("setOffhandItem", void.class, EntityPlayer.class, ItemStack.class);
    private static final MethodHandle IS_USING = find("isUsingOffhand", boolean.class, EntityPlayer.class);
    private static final MethodHandle IS_ACTING = find("isOffhandActing", boolean.class, EntityPlayer.class);
    private static final MethodHandle MARK_ACTED = find("markHandActed", void.class, EntityPlayer.class);
    private static final MethodHandle ADD_NOT_SWORD = find("addItemNotSword", void.class, Class.class);
    private static final MethodHandle ADD_SWAP_CONDITION = find("addSwapCondition", void.class, Predicate.class);

    private OffHand() {
    }

    @Nullable
    private static Class<?> findApi() {
        try {
            return Class.forName("ganymedes01.etfuturum.api.OffhandAPI", true, OffHand.class.getClassLoader());
        } catch (ClassNotFoundException | LinkageError exception) {
            return null;
        }
    }

    @Nullable
    private static MethodHandle find(String name, Class<?> result, Class<?>... parameters) {
        if (API == null)
            return null;

        try {
            return MethodHandles.publicLookup().findStatic(API, name, MethodType.methodType(result, parameters));
        } catch (ReflectiveOperationException exception) {
            Relics.LOGGER.warn("Et Futurum's off hand has no {}, update it for relics to fully work in that hand", name);

            return null;
        }
    }

    private static RuntimeException rethrow(Throwable throwable) {
        if (throwable instanceof Error error)
            throw error;

        return throwable instanceof RuntimeException exception ? exception : new IllegalStateException(throwable);
    }

    /** Whether there is a mod that gives players an off hand (it can still be turned off in its config). */
    public static boolean isInstalled() {
        return GET != null && SET != null && IS_ACTING != null && HAS != null && IS_USING != null;
    }

    public static boolean exists(EntityPlayer player) {
        if (!isInstalled())
            return false;

        try {
            return (boolean) HAS.invokeExact(player);
        } catch (Throwable throwable) {
            throw rethrow(throwable);
        }
    }

    @Nullable
    public static ItemStack getStack(EntityPlayer player) {
        if (!isInstalled())
            return null;

        try {
            return (ItemStack) GET.invokeExact(player);
        } catch (Throwable throwable) {
            throw rethrow(throwable);
        }
    }

    public static void setStack(EntityPlayer player, @Nullable ItemStack stack) {
        if (!isInstalled())
            return;

        try {
            SET.invokeExact(player, stack);
        } catch (Throwable throwable) {
            throw rethrow(throwable);
        }
    }

    /** Whether {@code getHeldItem} is the off hand's stack right now. */
    public static boolean isActing(EntityPlayer player) {
        if (!isInstalled())
            return false;

        try {
            return (boolean) IS_ACTING.invokeExact(player);
        } catch (Throwable throwable) {
            throw rethrow(throwable);
        }
    }

    /** Whether the item in use ({@code isUsingItem}) is the off hand's. */
    public static boolean isUsing(EntityPlayer player) {
        if (!isInstalled())
            return false;

        try {
            return (boolean) IS_USING.invokeExact(player);
        } catch (Throwable throwable) {
            throw rethrow(throwable);
        }
    }

    /**
     * The off hand's stack, or {@code null} while it is in the selected slot, so that a walk over the inventory which
     * ends here meets it once.
     */
    @Nullable
    public static ItemStack getIdleStack(EntityPlayer player) {
        return isActing(player) ? null : getStack(player);
    }

    /** Modern {@code getHandSlots()}, main hand first, without empty hands. */
    public static List<ItemStack> getHandStacks(EntityLivingBase entity) {
        var stacks = new ArrayList<ItemStack>(2);
        var held = entity.getHeldItem();

        if (held != null)
            stacks.add(held);

        var other = entity instanceof EntityPlayer player ? getIdleStack(player) : null;

        if (other != null)
            stacks.add(other);

        return stacks;
    }

    /** The inventory index of the hand that acts now: the selected slot, or {@link #SLOT}. */
    public static int getActingSlot(EntityPlayer player) {
        return isActing(player) ? SLOT : player.inventory.currentItem;
    }

    /** Whether the index is one of the main inventory's slots, or the off hand's when there is one. */
    public static boolean isCarrySlot(EntityPlayer player, int slot) {
        return slot >= 0 && slot < player.inventory.mainInventory.length || slot == SLOT && exists(player);
    }

    /** The stack in a slot {@link #isCarrySlot} accepts, {@code null} in any other. */
    @Nullable
    public static ItemStack getCarried(EntityPlayer player, int slot) {
        if (slot == SLOT)
            return getStack(player);

        return isCarrySlot(player, slot) ? player.inventory.mainInventory[slot] : null;
    }

    public static void setCarried(EntityPlayer player, int slot, @Nullable ItemStack stack) {
        if (slot == SLOT)
            setStack(player, stack);
        else if (isCarrySlot(player, slot))
            player.inventory.setInventorySlotContents(slot, stack);
    }

    /**
     * To be called on both sides when an item did something on a right click that the game does not see, as 1.7.10's
     * item use answers with a stack only: the same click would use the other hand too.
     */
    public static void markActed(EntityPlayer player) {
        if (MARK_ACTED == null)
            return;

        try {
            MARK_ACTED.invokeExact(player);
        } catch (Throwable throwable) {
            throw rethrow(throwable);
        }
    }

    /**
     * Items held up with the blocking animation are taken for swords, which let the off hand go first. These are used
     * from the main hand first, as in newer versions.
     */
    public static void addNotSword(Class<? extends Item> itemClass) {
        if (ADD_NOT_SWORD == null)
            return;

        try {
            ADD_NOT_SWORD.invokeExact((Class<?>) itemClass);
        } catch (Throwable throwable) {
            throw rethrow(throwable);
        }
    }

    /** The key that swaps the hands does nothing for a player the condition is false for. */
    public static void addSwapCondition(Predicate<EntityPlayer> condition) {
        if (ADD_SWAP_CONDITION == null)
            return;

        try {
            ADD_SWAP_CONDITION.invokeExact(condition);
        } catch (Throwable throwable) {
            throw rethrow(throwable);
        }
    }
}
