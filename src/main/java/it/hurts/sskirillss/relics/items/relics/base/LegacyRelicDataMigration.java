package it.hurts.sskirillss.relics.items.relics.base;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.init.RelicsDataComponents;
import it.hurts.sskirillss.relics.utils.component.DataComponentType;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Upgrades relic stacks saved before the 0.12.14 leveling rework.
 * <p>
 * Older stacks keep three things the new format no longer has:
 * <ul>
 *     <li>{@code leveling.points}: unspent leveling points. Abilities no longer have upgrade levels, so they are dropped.</li>
 *     <li>{@code abilities.<id>.points}: the ability's upgrade level. Dropped for the same reason.</li>
 *     <li>{@code abilities.<id>.lock.breaks}: lock progress on the stack. Locks now live in the player's research,
 *     so a fully broken lock ({@value #LEGACY_MAX_UNLOCKS} breaks) opens that ability's lock for the player holding
 *     the relic. Partial progress is dropped, as upstream does.</li>
 * </ul>
 * The new codecs already ignore these keys, so the migration only has to carry the lock over and then strip the
 * keys, which also keeps the check below to a few map lookups on already migrated stacks.
 */
public final class LegacyRelicDataMigration {
    public static final int LEGACY_MAX_UNLOCKS = 5;

    private static final int TAG_COMPOUND = 10;

    private LegacyRelicDataMigration() {
    }

    /**
     * Migrates the stack in place. Server side only. Lock progress is only carried over when a player holds the
     * stack, because it is stored on that player; other holders keep the stack untouched until a player gets it.
     */
    public static void migrate(IRelicItem relic, ItemStack stack, @Nullable EntityLivingBase holder) {
        var data = getRelicTag(stack);

        if (data == null || !isLegacy(data))
            return;

        if (!(holder instanceof EntityPlayer player))
            return;

        var abilities = getAbilitiesTag(data);
        var opened = new ArrayList<String>();

        if (abilities != null)
            for (var id : abilityIds(abilities)) {
                var ability = abilities.getCompoundTag(id);

                if (ability.hasKey("lock", TAG_COMPOUND) && ability.getCompoundTag("lock").getInteger("breaks") >= LEGACY_MAX_UNLOCKS)
                    opened.add(id);
            }

        var abilitiesData = relic.getRelicData(player, stack).getAbilitiesData();

        for (var id : opened) {
            var ability = abilitiesData.getAbilityData(id);

            if (ability != null && ability.getResearchData().hasLock())
                ability.getResearchData().setLockOpen(true);
        }

        strip(data);

        Relics.LOGGER.debug("Migrated legacy relic data on {} for {} (opened locks: {})", stack, player.getCommandSenderName(), opened);
    }

    public static boolean isLegacy(NBTTagCompound data) {
        if (data.hasKey("leveling", TAG_COMPOUND) && data.getCompoundTag("leveling").hasKey("points"))
            return true;

        var abilities = getAbilitiesTag(data);

        if (abilities == null)
            return false;

        for (var id : abilityIds(abilities)) {
            var ability = abilities.getCompoundTag(id);

            if (ability.hasKey("lock") || ability.hasKey("points"))
                return true;
        }

        return false;
    }

    /**
     * Removes the legacy keys from the relic data tag. Package visible for tests.
     */
    static void strip(NBTTagCompound data) {
        if (data.hasKey("leveling", TAG_COMPOUND))
            data.getCompoundTag("leveling").removeTag("points");

        var abilities = getAbilitiesTag(data);

        if (abilities == null)
            return;

        for (var id : abilityIds(abilities)) {
            var ability = abilities.getCompoundTag(id);

            ability.removeTag("lock");
            ability.removeTag("points");
        }
    }

    @Nullable
    static NBTTagCompound getRelicTag(@Nullable ItemStack stack) {
        if (stack == null || stack.stackTagCompound == null || !stack.stackTagCompound.hasKey(DataComponentType.ROOT, TAG_COMPOUND))
            return null;

        var root = stack.stackTagCompound.getCompoundTag(DataComponentType.ROOT);
        var id = RelicsDataComponents.RELIC.getId();

        return root.hasKey(id, TAG_COMPOUND) ? root.getCompoundTag(id) : null;
    }

    @Nullable
    private static NBTTagCompound getAbilitiesTag(NBTTagCompound data) {
        if (!data.hasKey("abilities", TAG_COMPOUND))
            return null;

        var abilities = data.getCompoundTag("abilities");

        return abilities.hasKey("abilities", TAG_COMPOUND) ? abilities.getCompoundTag("abilities") : null;
    }

    @SuppressWarnings("unchecked")
    private static List<String> abilityIds(NBTTagCompound abilities) {
        var ids = new ArrayList<String>();

        for (var key : (Iterable<String>) abilities.func_150296_c())
            if (abilities.hasKey(key, TAG_COMPOUND))
                ids.add(key);

        return ids;
    }
}
