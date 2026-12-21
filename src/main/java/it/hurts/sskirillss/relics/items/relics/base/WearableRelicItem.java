package it.hurts.sskirillss.relics.items.relics.base;

import baubles.api.BaubleType;
import baubles.api.BaublesApi;
import baubles.api.expanded.BaubleItemHelper;
import baubles.api.expanded.IBaubleExpanded;
import it.hurts.sskirillss.relics.items.relics.base.data.RelicAttributeModifier;
import it.hurts.sskirillss.relics.items.relics.base.data.RelicSlotModifier;
import it.hurts.sskirillss.relics.utils.EntityUtils;
import it.hurts.sskirillss.relics.utils.SlotContext;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * A relic worn in a Baubles Expanded slot. Baubles callbacks are routed to the upstream Curios-style
 * hooks ({@link #curioTick}, {@link #onEquip}, {@link #onUnequip}, {@link #canEquip}) with a
 * {@link SlotContext}, and {@link #getRelicAttributeModifiers} is kept applied while worn.
 */
public abstract class WearableRelicItem extends RelicItem implements IBaubleExpanded {
    /**
     * Upstream Curios slot id of this relic ({@code back}, {@code belt}, {@code feet}, ...).
     */
    public String getCurioSlot() {
        // Asked every tick per worn relic; the registry name, and so the slot, never changes once registered.
        var slot = curioSlot;

        if (slot != null)
            return slot;

        slot = RelicSlots.curioSlotOf(it.hurts.sskirillss.relics.utils.ItemUtils.getId(this).getResourcePath());

        if (slot == null)
            throw new IllegalStateException(it.hurts.sskirillss.relics.utils.ItemUtils.getId(this) + " has no Curios slot in RelicSlots");

        return curioSlot = slot;
    }

    private String curioSlot;

    @Override
    public String[] getBaubleTypes(ItemStack stack) {
        return new String[]{RelicSlots.fromCurio(getCurioSlot())};
    }

    @Override
    public BaubleType getBaubleType(ItemStack stack) {
        return switch (getCurioSlot()) {
            case "ring" -> BaubleType.RING;
            case "necklace" -> BaubleType.AMULET;
            case "belt" -> BaubleType.BELT;
            default -> null;
        };
    }

    // ------------------------------------------------------------------------------------------ upstream hooks

    public void curioTick(SlotContext slotContext, ItemStack stack) {
    }

    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
    }

    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
    }

    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return true;
    }

    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return true;
    }

    public RelicAttributeModifier getRelicAttributeModifiers(EntityLivingBase entity, ItemStack stack) {
        return RelicAttributeModifier.builder().build();
    }

    /**
     * Extra bauble slots granted while worn. Baubles Expanded slots are fixed at startup, so this is
     * informational only on 1.7.10.
     *
     * <p>WIP(dynamic bauble slots): nothing calls this yet (upstream's {@code CuriosApi.addSlotModifier}).
     */
    public RelicSlotModifier getSlotModifiers(EntityLivingBase entity, ItemStack stack) {
        return RelicSlotModifier.builder().build();
    }

    // ------------------------------------------------------------------------------------------ Baubles bridge

    @Override
    public void onWornTick(ItemStack stack, EntityLivingBase entity) {
        var context = context(stack, entity);

        if (!entity.worldObj.isRemote) {
            RelicUpkeep.tick(this, stack, entity);
            applyAttributes(context, stack);

            if (entity.ticksExisted % 20 == 0)
                this.getRelicData(entity, stack).getStatisticData().getMetricData("retention_time").addValue(1);
        }

        curioTick(context, stack);
    }

    @Override
    public void onEquipped(ItemStack stack, EntityLivingBase entity) {
        var context = context(stack, entity);

        if (!entity.worldObj.isRemote)
            applyAttributes(context, stack);

        onEquip(context, null, stack);
    }

    @Override
    public void onUnequipped(ItemStack stack, EntityLivingBase entity) {
        var context = context(stack, entity);

        if (!entity.worldObj.isRemote)
            removeAttributes(context, stack);

        onUnequip(context, null, stack);
    }

    @Override
    public boolean canEquip(ItemStack stack, EntityLivingBase entity) {
        return canEquip(context(stack, entity), stack);
    }

    @Override
    public boolean canUnequip(ItemStack stack, EntityLivingBase entity) {
        return true;
    }

    /**
     * Right click equips into a free matching bauble slot (Curios "equip from use").
     */
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (canEquipFromUse(new SlotContext(RelicSlots.fromCurio(getCurioSlot()), player, -1), stack))
            return BaubleItemHelper.onBaubleRightClick(stack, world, player);

        return super.onItemRightClick(stack, world, player);
    }

    private void applyAttributes(SlotContext context, ItemStack stack) {
        var modifiers = getRelicAttributeModifiers(context.entity(), stack);

        if (modifiers == null)
            return;

        for (var modifier : modifiers.getAttributes())
            EntityUtils.resetAttribute(context, stack, modifier.getAttribute(), modifier.getMultiplier(), modifier.getOperation());
    }

    /**
     * Removes this relic's modifiers from every slot index of its type. The slot index may already be
     * unknown when Baubles reports the unequip; any identical relic still worn re-applies its own
     * modifiers on its next tick.
     */
    @SuppressWarnings("unchecked")
    private void removeAttributes(SlotContext context, ItemStack stack) {
        var modifiers = getRelicAttributeModifiers(context.entity(), stack);

        if (modifiers == null)
            return;

        for (var modifier : modifiers.getAttributes()) {
            var instance = it.hurts.sskirillss.relics.init.RelicsAttributes.instance(context.entity(), modifier.getAttribute());

            if (instance == null)
                continue;

            var id = EntityUtils.getAttributeId(context, stack, modifier.getAttribute()).toString();
            var prefix = id.substring(0, id.lastIndexOf('_') + 1);

            for (var existing : new java.util.ArrayList<net.minecraft.entity.ai.attributes.AttributeModifier>(instance.func_111122_c()))
                if (existing.getName().startsWith(prefix))
                    instance.removeModifier(existing);
        }
    }

    /**
     * Builds the slot context by locating the stack instance in the wearer's bauble inventory.
     */
    public SlotContext context(ItemStack stack, EntityLivingBase entity) {
        var type = RelicSlots.fromCurio(getCurioSlot());

        if (entity instanceof EntityPlayer player) {
            var baubles = BaublesApi.getBaubles(player);

            if (baubles != null)
                for (int i = 0; i < baubles.getSizeInventory(); i++)
                    if (baubles.getStackInSlot(i) == stack)
                        return new SlotContext(type, entity, i);
        }

        return new SlotContext(type, entity, 0);
    }
}
