package it.hurts.sskirillss.relics.items.relics;

import net.minecraft.entity.EntityList;
import java.util.UUID;
import it.hurts.sskirillss.relics.compat.etfuturum.OffHand;
import it.hurts.sskirillss.relics.utils.KnownMovement;
import it.hurts.sskirillss.relics.utils.WorldUtils;
import it.hurts.sskirillss.relics.utils.mc.BlockPos;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import it.hurts.sskirillss.relics.utils.mc.ChatUtils;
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
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatStackingTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.StatStackingType;
import it.hurts.sskirillss.relics.init.RelicsDataComponents;
import it.hurts.sskirillss.relics.init.RelicsRelicContainers;
import it.hurts.sskirillss.relics.init.RelicsScalingModels;
import it.hurts.sskirillss.relics.items.relics.base.RelicItem;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.LevelingTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.misc.LootEntries;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.item.rider_flute.C2SCycleRiderFluteSlot;
import it.hurts.sskirillss.relics.utils.MathUtils;
import it.hurts.sskirillss.relics.utils.RelicStacks;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.client.Minecraft;
import it.hurts.sskirillss.relics.client.compat.Font;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTBase;
import it.hurts.sskirillss.relics.utils.mc.Component;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;
import it.hurts.sskirillss.relics.client.compat.SoundEvents;
import it.hurts.sskirillss.relics.items.compat.InteractionHand;
import it.hurts.sskirillss.relics.items.compat.InteractionResult;
import it.hurts.sskirillss.relics.items.compat.InteractionResultHolder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import it.hurts.sskirillss.relics.init.RelicsAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import it.hurts.sskirillss.relics.api.events.living.LivingDamageEvent;

import it.hurts.sskirillss.relics.api.tooltip.TooltipImages;
import javax.annotation.Nullable;
import java.util.*;

public class RiderFluteItem extends RelicItem implements TooltipImages.Provider {
    @Override
    public RelicTemplate constructDefaultRelicTemplate() {
        return RelicTemplate.builder()
                .abilities(AbilitiesTemplate.builder()
                        .ability(AbilityTemplate.builder("stable")
                                .levelContribution(5)
                                .levelContributionRankModifier(0.1)
                                .rankModifier(1, "regeneration")
                                .rankModifier(3, "recall")
                                .rankModifier(5, "resistance")
                                .stat(AbilityStatTemplate.builder("max_slots")
                                        .activeContainers(RelicsRelicContainers.HANDS.get())
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(1D, 2D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 4.286D)
                                        .rounding(Math::round)
                                        .build())
                                .stat(AbilityStatTemplate.builder("heal")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(0.05D, 0.1D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.5D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("resistance")
                                        .stacking(AbilityStatStackingTemplate.builder(StatStackingType.PARALLEL)
                                                .condition(ability -> ability.getRankModifierData("resistance").isEnabled())
                                                .build())
                                        .activeContainers(RelicsRelicContainers.INVENTORY.get(), RelicsRelicContainers.BAUBLES.get())
                                        .initialValue(0.05D, 0.1D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.5D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100D, 0))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source("riding")
                                        .source(ExperienceSourceTemplate.builder("healing")
                                                .rankModifierVisibilityState("regeneration", VisibilityState.OBFUSCATED)
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("recall")
                                                .rankModifierVisibilityState("recall", VisibilityState.OBFUSCATED)
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("resistance")
                                                .rankModifierVisibilityState("resistance", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("distance_traveled")
                                                .formatValue(value -> String.valueOf(MathUtils.round(value, 1)))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("captured_mounts")
                                                .formatValue(value -> String.valueOf(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("released_mounts")
                                                .formatValue(value -> String.valueOf(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("healed_health")
                                                .formatValue(value -> String.valueOf(MathUtils.round(value, 1)))
                                                .rankModifierVisibilityState("regeneration", VisibilityState.OBFUSCATED)
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("damage_resisted")
                                                .formatValue(value -> String.valueOf(MathUtils.round(value, 1)))
                                                .rankModifierVisibilityState("resistance", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 11, 22).star(1, 13, 4).star(2, 13, 8).star(3, 8, 4).star(4, 8, 7).star(5, 3, 13).star(6, 5, 17).star(7, 17, 14).star(8, 12, 19).star(9, 12, 13).star(10, 11, 26)
                                        .link(4, 3).link(4, 2).link(2, 1).link(6, 5).link(5, 4).link(8, 6).link(7, 2).link(8, 7).link(8, 0).link(6, 9).link(9, 2).link(10, 0)
                                        .build())
                                .build())
                        .build())
                .leveling(LevelingTemplate.builder()
                        .initialCost(100)
                        .step(100)
                        .build())
                .loot(LootTemplate.builder()
                        .entry(LootEntries.VILLAGE, LootEntries.CAVE)
                        .build())
                .build();
    }

    public List<HorseSlotData> getHorseSlots(ItemStack stack) {
        var stored = RelicsDataComponents.RIDER_FLUTE_SLOTS.getOrDefault(stack, List.<HorseSlotData>of());
        var copy = new ArrayList<HorseSlotData>(stored.size());

        for (var slot : stored)
            copy.add(slot.copy());

        return copy;
    }

    public void setHorseSlots(ItemStack stack, List<HorseSlotData> slots) {
        var copy = new ArrayList<HorseSlotData>();

        for (var slot : slots) {
            if (slot.isEmpty())
                continue;

            copy.add(slot.copy());
        }

        RelicsDataComponents.RIDER_FLUTE_SLOTS.set(stack, copy);
        this.setSelectedHorseSlotIndex(stack, RelicsDataComponents.RIDER_FLUTE_SELECTED_SLOT_INDEX.getOrDefault(stack, 0));
    }

    public int getSelectedHorseSlotIndex(ItemStack stack) {
        var size = this.getHorseSlots(stack).size();

        if (size <= 0)
            return 0;

        return Math.clamp(RelicsDataComponents.RIDER_FLUTE_SELECTED_SLOT_INDEX.getOrDefault(stack, 0), 0, size - 1);
    }

    public void setSelectedHorseSlotIndex(ItemStack stack, int index) {
        var size = this.getHorseSlots(stack).size();

        if (size <= 0) {
            RelicsDataComponents.RIDER_FLUTE_SELECTED_SLOT_INDEX.set(stack, 0);

            return;
        }

        RelicsDataComponents.RIDER_FLUTE_SELECTED_SLOT_INDEX.set(stack, Math.clamp(index, 0, size - 1));
    }

    public int getMaxHorseSlots(EntityLivingBase entity, ItemStack stack) {
        var currentSlots = this.getHorseSlots(stack).size();
        var configuredSlots = (int) this.getRelicData(entity, stack)
                .getAbilitiesData()
                .getAbilityData("stable")
                .getStatData("max_slots")
                .getValue();

        return Math.max(currentSlots, Math.max(1, configuredSlots));
    }

    private void tickStoredHorseRegeneration(EntityLivingBase entity, ItemStack stack) {
        var level = entity.worldObj;

        if (level.isRemote || entity.ticksExisted % 20 != 0)
            return;

        var ability = this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("stable");

        if (!ability.getStatData("heal").isAvailable() || !ability.getRankModifierData("regeneration").isEnabled())
            return;

        var amount = (float) ability.getStatData("heal").getValue();
        var slots = this.getHorseSlots(stack);
        var changed = false;
        var healedTotal = 0D;

        for (int i = 0; i < slots.size(); i++) {
            var slot = slots.get(i);

            if (!slot.isStored())
                continue;

            var horse = this.decodeHorse(slot, level);

            if (horse == null)
                continue;

            var current = horse.getHealth();
            var max = horse.getMaxHealth();
            var healed = Math.min(max, current + amount);
            var difference = healed - current;

            if (difference <= 0F)
                continue;

            horse.setHealth(healed);
            slots.set(i, HorseSlotData.fromEntity(horse));

            changed = true;
            healedTotal += difference;
        }

        if (changed)
            this.setHorseSlots(stack, slots);

        if (healedTotal > 0D && ability.canPlayerUse(entity) && ability.getRankModifierData("regeneration").isEnabled()) {
            this.getRelicData(entity, stack).getLevelingData().addExperience("stable", "healing", healedTotal);
            ability.getStatisticData().getMetricData("healed_health").addValue(healedTotal);
        }
    }

    private void tickAutoRecall(EntityPlayer player, ItemStack stack) {
        var level = player.worldObj;

        if (level.isRemote || player.ticksExisted % 20 != 0)
            return;

        if (!(level instanceof WorldServer serverLevel))
            return;

        var ability = this.getRelicData(player, stack).getAbilitiesData().getAbilityData("stable");

        if (!ability.canPlayerUse(player) || !ability.getRankModifierData("recall").isEnabled())
            return;

        var slots = this.getHorseSlots(stack);
        var changed = false;
        var maxDistanceSqr = 16D * 16D;
        var recalled = 0D;

        for (int i = 0; i < slots.size(); i++) {
            var slot = slots.get(i);

            if (!slot.isDeployed())
                continue;

            var entity = WorldUtils.getEntityByUUID(serverLevel, slot.deployedUuid());

            if (!(entity instanceof EntityLivingBase horse) || (horse.getHealth() <= 0F))
                continue;

            if (!this.isSupportedMount(horse))
                continue;

            if (horse.getDistanceSqToEntity(player) <= maxDistanceSqr)
                continue;

            if (!this.canStoreHorse(player, horse))
                continue;

            slots.set(i, HorseSlotData.fromEntity(horse));
            horse.setDead();
            level.playSoundEffect(horse.posX, horse.posY, horse.posZ, "random.pop", 0.9F, 1F);

            changed = true;
            recalled += 1D;
        }

        if (changed)
            this.setHorseSlots(stack, slots);

        if (recalled > 0D && ability.canPlayerUse(player) && ability.getRankModifierData("recall").isEnabled()) {
            this.getRelicData(player, stack).getLevelingData().addExperience("stable", "recall", recalled);
            ability.getStatisticData().getMetricData("captured_mounts").addValue(recalled);
        }
    }

    public boolean cycleSelectedHorseSlot(ItemStack stack, int delta) {
        var slots = this.getHorseSlots(stack);

        if (slots.isEmpty())
            return false;

        this.setSelectedHorseSlotIndex(stack, Math.floorMod(this.getSelectedHorseSlotIndex(stack) + delta, slots.size()));

        return true;
    }

    public Component getSelectedHorseSlotMessage(World level, ItemStack stack) {
        var slots = this.getHorseSlots(stack);

        if (slots.isEmpty())
            return Component.empty();

        var selected = this.getSelectedHorseSlotIndex(stack);
        var horse = slots.get(selected);

        return Component.translatable("relics.message.rider_flute.slot", selected + 1, slots.size(), this.getSlotName(level, horse));
    }

    public void notifySelectedHorseSlot(EntityPlayer player, ItemStack stack) {
        ChatUtils.send(player, this.getSelectedHorseSlotMessage(player.worldObj, stack), true);
    }

    private Component getSlotName(World level, HorseSlotData slot) {
        var key = "entity." + slot.entityType() + ".name";
        var typeName = StatCollector.canTranslate(key) ? StatCollector.translateToLocal(key) : slot.entityType();
        var customName = slot.entityData().getString("CustomName");
        var result = Component.literal(typeName);

        if (!customName.isEmpty())
            result.append(" ").append(Component.literal(customName));

        if (slot.isDeployed())
            return result.append(Component.translatable("relics.message.rider_flute.deployed_suffix"));

        return result;
    }

    private void setHorseSlot(ItemStack stack, int index, HorseSlotData slotData) {
        var slots = this.getHorseSlots(stack);

        if (slotData.isEmpty()) {
            if (index >= 0 && index < slots.size())
                slots.remove(index);
        } else if (index >= 0 && index < slots.size())
            slots.set(index, slotData.copy());
        else if (index == slots.size() && slots.size() < this.getMaxHorseSlots(null, stack))
            slots.add(slotData.copy());

        this.setHorseSlots(stack, slots);
    }

    private int getHorseSlotByEntityUUID(ItemStack stack, UUID uuid) {
        var slots = this.getHorseSlots(stack);

        for (int i = 0; i < slots.size(); i++) {
            if (slots.get(i).isDeployed() && slots.get(i).deployedUuid().equals(uuid))
                return i;
        }

        return -1;
    }

    private boolean isSupportedMount(EntityLivingBase entity) {
        // Upstream: any horse or saddleable. In 1.7.10: horses, donkeys, mules (EntityHorse) and saddled pigs.
        return entity instanceof EntityHorse || entity instanceof EntityPig;
    }

    private boolean canStoreHorse(EntityPlayer player, EntityLivingBase horse) {
        if ((horse.getHealth() <= 0F) || !this.isSupportedMount(horse))
            return false;

        if (horse instanceof EntityHorse entityHorse) {
            var owner = entityHorse.func_152119_ch();

            if (owner != null && !owner.isEmpty())
                return owner.equals(player.getUniqueID().toString());

            return entityHorse.isTame();
        }

        if (horse instanceof EntityPig pig)
            return pig.getSaddled();

        return false;
    }

    private boolean catchHorse(EntityPlayer player, ItemStack stack, EntityLivingBase horse, int slotIndex) {
        if (!this.canStoreHorse(player, horse))
            return false;

        var slots = this.getHorseSlots(stack);

        if (slotIndex >= slots.size() && slots.size() >= this.getMaxHorseSlots(player, stack))
            return false;

        var slot = HorseSlotData.fromEntity(horse);

        this.setHorseSlot(stack, slotIndex, slot);
        this.setSelectedHorseSlotIndex(stack, slotIndex);

        var ability = this.getRelicData(player, stack).getAbilitiesData().getAbilityData("stable");

        if (ability.canPlayerUse(player))
            ability.getStatisticData().getMetricData("captured_mounts").addValue(1);

        horse.setDead();
        player.worldObj.playSoundEffect(horse.posX, horse.posY, horse.posZ, "random.pop", 0.9F, 1F);

        return true;
    }

    private EntityLivingBase decodeHorse(HorseSlotData slot, World level) {
        var entity = EntityList.createEntityByName(slot.entityType(), level);

        if (!(entity instanceof EntityLivingBase horse))
            return null;

        var data = (NBTTagCompound) slot.entityData().copy();

        data.removeTag("UUIDMost");
        data.removeTag("UUIDLeast");
        data.removeTag("Pos");
        data.removeTag("Motion");
        data.removeTag("Rotation");
        // 1.7.10 saves the dimension too: a mount stored in the Nether and called in the Overworld kept "-1" (the Pet
        // Bone had the same bug).
        data.removeTag("Dimension");

        horse.readFromNBT(data);

        if (!this.isSupportedMount(horse))
            return null;

        return horse;
    }

    private boolean releaseHorse(WorldServer level, EntityPlayer player, ItemStack stack, int slotIndex, HorseSlotData slot, boolean removeFromFlute) {
        if (!slot.isStored())
            return false;

        var horse = this.decodeHorse(slot, level);

        if (horse == null)
            return false;

        horse.setLocationAndAngles(player.posX, player.boundingBox.minY, player.posZ, player.rotationYaw, player.rotationPitch);

        if (!level.spawnEntityInWorld(horse))
            return false;

        Vec3.setDeltaMovement(horse, Vec3.viewVector(player).normalize());
        horse.fallDistance = 0F;

        if (removeFromFlute)
            this.setHorseSlot(stack, slotIndex, HorseSlotData.EMPTY);
        else
            this.setHorseSlot(stack, slotIndex, slot.withDeployedUuid(horse.getUniqueID()));

        var ability = this.getRelicData(player, stack).getAbilitiesData().getAbilityData("stable");

        if (ability.canPlayerUse(player))
            ability.getStatisticData().getMetricData("released_mounts").addValue(1);

        level.playSoundEffect(horse.posX, horse.posY, horse.posZ, "mob.horse.idle", 0.9F, 1F);

        return true;
    }

    private boolean catchReleasedHorse(WorldServer level, EntityPlayer player, ItemStack stack, int slotIndex, HorseSlotData slot) {
        if (!slot.isDeployed())
            return false;

        var entity = WorldUtils.getEntityByUUID(level, slot.deployedUuid());

        if (!(entity instanceof EntityLivingBase horse))
            return false;

        if (!this.isSupportedMount(horse))
            return false;

        return this.catchHorse(player, stack, horse, slotIndex);
    }

    private boolean toggleSelectedHorse(WorldServer level, EntityPlayer player, ItemStack stack) {
        var slots = this.getHorseSlots(stack);

        if (slots.isEmpty())
            return false;

        var slotIndex = this.getSelectedHorseSlotIndex(stack);

        if (slotIndex < 0 || slotIndex >= slots.size())
            return false;

        var selected = slots.get(slotIndex);
        var removeFromFlute = player.isSneaking();

        if (selected.isStored())
            return this.releaseHorse(level, player, stack, slotIndex, selected, removeFromFlute);

        if (selected.isDeployed()) {
            if (removeFromFlute) {
                this.setHorseSlot(stack, slotIndex, HorseSlotData.EMPTY);

                return true;
            }

            return this.catchReleasedHorse(level, player, stack, slotIndex, selected);
        }

        return false;
    }

    /**
     * Upstream's interactLivingEntity, reached through PlayerMixin#interactOn before the mount's own interaction. Here
     * {@link CommonEvents#onEntityInteract} calls it first, so right-clicking a horse with the flute does not mount it.
     */
    public InteractionResult interactLivingEntity(ItemStack stack, EntityPlayer player, EntityLivingBase entity, InteractionHand hand) {
        if (!this.getRelicData(player, stack).getAbilitiesData().getAbilityData("stable").getStatData("max_slots").isAvailable())
            return InteractionResult.PASS;

        if (!this.isSupportedMount(entity))
            return InteractionResult.PASS;

        var slotIndex = this.getHorseSlotByEntityUUID(stack, entity.getUniqueID());

        if (slotIndex < 0)
            slotIndex = this.getHorseSlots(stack).size();

        var slots = this.getHorseSlots(stack);

        if (!this.canStoreHorse(player, entity))
            return InteractionResult.PASS;

        if (slotIndex >= slots.size() && slots.size() >= this.getMaxHorseSlots(player, stack))
            return InteractionResult.PASS;

        if (player.worldObj.isRemote)
            return InteractionResult.SUCCESS;

        return this.catchHorse(player, stack, entity, slotIndex) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(World level, EntityPlayer player, InteractionHand hand) {
        var stack = player.getHeldItem();

        if (!this.getRelicData(player, stack).getAbilitiesData().getAbilityData("stable").getStatData("max_slots").isAvailable())
            return InteractionResultHolder.pass(stack);

        if (level.isRemote)
            return InteractionResultHolder.sidedSuccess(stack, true);

        var handled = this.toggleSelectedHorse((WorldServer) level, player, stack);

        if (!handled && player.ridingEntity instanceof EntityLivingBase horse && this.isSupportedMount(horse)) {
            var slotIndex = this.getHorseSlotByEntityUUID(stack, horse.getUniqueID());

            if (slotIndex < 0)
                slotIndex = this.getHorseSlots(stack).size();

            handled = this.catchHorse(player, stack, horse, slotIndex);
        }

        return handled ? InteractionResultHolder.sidedSuccess(stack, false) : InteractionResultHolder.pass(stack);
    }

    /** Upstream's tooltip image: a line per mount slot. */
    @Override
    @SideOnly(Side.CLIENT)
    public List<String> getTooltipImageLines(ItemStack stack, @Nullable EntityPlayer player) {
        var tooltip = new java.util.ArrayList<String>();
        var slots = this.getHorseSlots(stack);

        if (slots.isEmpty() || player == null)
            return tooltip;

        // Upstream's tooltip image (ClientRiderFluteTooltip): "[health/max ❤] - name", the heart flashing while the
        // stored mount regenerates, and a pointer on the selected slot.
        var ability = this.getRelicData(player, stack).getAbilitiesData().getAbilityData("stable");
        var regenerationActive = ability.canPlayerUse(player) && ability.getRankModifierData("regeneration").isEnabled();
        var selected = Math.max(0, Math.min(slots.size() - 1, this.getSelectedHorseSlotIndex(stack)));
        var ticks = player.ticksExisted;

        for (int i = 0; i < slots.size(); i++) {
            var slot = slots.get(i);
            var data = slot.entityData();
            var current = Math.max(0F, data.hasKey("HealF") ? data.getFloat("HealF") : data.getShort("Health"));
            var max = storedMaxHealth(data);

            if (max <= 0F)
                max = current > 0F ? current : 1F;

            max = Math.max(1F, max);

            var animate = regenerationActive && !slot.isDeployed() && current < max;
            var heart = animate && ticks % 30 <= 15 ? EnumChatFormatting.RED : animate ? EnumChatFormatting.DARK_RED : EnumChatFormatting.RED;
            var line = new StringBuilder();

            line.append(EnumChatFormatting.RED).append('[').append(formatHealth(current)).append('/').append(formatHealth(max)).append(' ');
            line.append(heart).append('\u2764');
            line.append(EnumChatFormatting.RED).append("] ");
            line.append(EnumChatFormatting.GRAY).append("- ").append(this.getSlotName(player.worldObj, slot).getString());

            if (i == selected)
                line.append(ticks % 30 <= 15 ? EnumChatFormatting.WHITE : EnumChatFormatting.GOLD).append(" \u25c0");

            tooltip.add(line.toString());
        }

        return tooltip;
    }

    /** The stored mount's base max health, from its saved attributes; 0 when they do not say. */
    private static float storedMaxHealth(NBTTagCompound data) {
        var attributes = data.getTagList("Attributes", 10);

        for (var i = 0; i < attributes.tagCount(); i++) {
            var attribute = attributes.getCompoundTagAt(i);

            if ("generic.maxHealth".equals(attribute.getString("Name")))
                return (float) attribute.getDouble("Base");
        }

        return 0F;
    }

    private static String formatHealth(float value) {
        if (Math.abs(value - Math.round(value)) < 0.05F)
            return String.valueOf(Math.round(value));

        return String.format(java.util.Locale.ROOT, "%.1f", value);
    }

    @Override
    public void onUpdate(ItemStack stack, World level, Entity entity, int slotId, boolean isSelected) {
        super.onUpdate(stack, level, entity, slotId, isSelected);

        if (!(entity instanceof EntityLivingBase livingEntity))
            return;

        this.tickStoredHorseRegeneration(livingEntity, stack);

        if (livingEntity instanceof EntityPlayer player) {
            this.tickAutoRecall(player, stack);

            if (!level.isRemote && player.ridingEntity instanceof EntityLivingBase horse && this.getHorseSlotByEntityUUID(stack, horse.getUniqueID()) >= 0) {
                var ability = this.getRelicData(player, stack).getAbilitiesData().getAbilityData("stable");
                var movement = KnownMovement.of(horse).multiply(1D, 0D, 1D).length();

                if (ability.canPlayerUse(player) && movement > 0D) {
                    this.getRelicData(player, stack).getLevelingData().addExperience("stable", "riding", movement * 0.025D);

                    ability.getStatisticData().getMetricData("distance_traveled").addValue(movement);
                }
            }
        }
    }

    @EventBusSubscriber
    public static class CommonEvents {
        @SubscribeEvent
        public static void onEntityInteract(EntityInteractEvent event) {
            var player = event.entityPlayer;
            var stack = player.getHeldItem();

            if (!(stack != null && stack.getItem() instanceof RiderFluteItem item) || !(event.target instanceof EntityLivingBase living))
                return;

            var hand = OffHand.isActing(player) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;

            if (item.interactLivingEntity(stack, player, living, hand) != InteractionResult.PASS) {
                OffHand.markActed(player);

                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onLivingDamage(LivingDamageEvent.Pre event) {
            var original = event.getNewDamage();

            if (original <= 0F)
                return;

            EntityPlayer player;
            EntityLivingBase horse;

            if (event.getEntity() instanceof EntityPlayer damagedPlayer && damagedPlayer.ridingEntity instanceof EntityLivingBase riddenHorse) {
                player = damagedPlayer;
                horse = riddenHorse;
            } else if (event.getEntity() instanceof EntityLivingBase damagedHorse && damagedHorse.riddenByEntity instanceof EntityPlayer rider) {
                player = rider;
                horse = damagedHorse;
            } else
                return;

            if (!(horse instanceof EntityHorse || horse instanceof EntityPig))
                return;

            var boundFlute = RelicStacks.lookup(player, stack -> stack != null && stack.getItem() instanceof RiderFluteItem, "stable")
                    .forStat("resistance")
                    .filter(entry -> ((RiderFluteItem) entry.relic()).getHorseSlotByEntityUUID(entry.stack(), horse.getUniqueID()) >= 0)
                    .getController();

            if (boundFlute == null)
                return;

            var resistance = Math.clamp(boundFlute.stat("resistance"), 0D, 1D);

            if (resistance <= 0D)
                return;

            event.setNewDamage((float) (original * (1D - resistance)));

            var blocked = original - event.getNewDamage();

            if (blocked <= 0F)
                return;

            boundFlute.addExperience("resistance", blocked);
            boundFlute.addMetric("damage_resisted", blocked);
        }
    }

    @EventBusSubscriber(side = Side.CLIENT)
    public static class ClientEvents {
        /**
         * Sneak and scroll with the flute in either hand to pick the mount.
         */
        @SubscribeEvent
        public static void onMouseScroll(MouseEvent event) {
            var mc = Minecraft.getMinecraft();
            var player = mc.thePlayer;

            if (event.dwheel == 0 || player == null || mc.currentScreen != null || !player.isSneaking())
                return;

            for (var stack : OffHand.getHandStacks(player)) {
                if (!(stack.getItem() instanceof RiderFluteItem item) || item.getHorseSlots(stack).isEmpty())
                    continue;

                NetworkHandler.sendToServer(new C2SCycleRiderFluteSlot(event.dwheel > 0 ? 1 : -1));

                event.setCanceled(true);

                break;
            }
        }
    }

    public record HorseSlotData(String entityType, NBTTagCompound entityData, UUID deployedUuid) {
        public static final Codec<HorseSlotData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("entity_type").forGetter(HorseSlotData::entityType),
                Codec.COMPOUND_TAG.fieldOf("entity_data").forGetter(HorseSlotData::entityData),
                Codec.UUID.fieldOf("deployed_uuid").forGetter(HorseSlotData::deployedUuid)
        ).apply(instance, HorseSlotData::new));

        public static final HorseSlotData EMPTY = new HorseSlotData("", new NBTTagCompound(), new UUID(0L, 0L));

        public static HorseSlotData fromEntity(EntityLivingBase horse) {
            var data = new NBTTagCompound();

            horse.writeToNBT(data);

            data.removeTag("UUIDMost");
            data.removeTag("UUIDLeast");
            data.removeTag("Pos");
            data.removeTag("Motion");
            data.removeTag("Rotation");

            var typeId = EntityList.getEntityString(horse);

            return new HorseSlotData(typeId, data, new UUID(0L, 0L));
        }

        public boolean isStored() {
            return !this.entityType().isEmpty() && !this.isDeployed();
        }

        public boolean isDeployed() {
            return !this.deployedUuid().equals(new UUID(0L, 0L));
        }

        public boolean isEmpty() {
            return this.entityType().isEmpty() && !this.isDeployed();
        }

        public HorseSlotData withDeployedUuid(UUID uuid) {
            return new HorseSlotData(this.entityType(), (NBTTagCompound) this.entityData().copy(), uuid);
        }

        public HorseSlotData copy() {
            return new HorseSlotData(this.entityType(), (NBTTagCompound) this.entityData().copy(), this.deployedUuid());
        }
    }

    @SideOnly(Side.CLIENT)
    private IIcon[] fullnessIcons;

    /**
     * Empty and full textures (upstream's {@code relics:full} item property: the selected slot holds a mount).
     */
    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        var base = this.getIconString();

        this.fullnessIcons = new IIcon[]{
                register.registerIcon(base + "_empty"), register.registerIcon(base + "_full"),
                register.registerIcon(base + "_empty_flawless"), register.registerIcon(base + "_full_flawless")};

        this.itemIcon = this.fullnessIcons[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconIndex(ItemStack stack) {
        if (this.fullnessIcons == null)
            return super.getIconIndex(stack);

        var slots = this.getHorseSlots(stack);
        var full = !slots.isEmpty() && slots.get(Math.min(slots.size() - 1, this.getSelectedHorseSlotIndex(stack))).isStored();

        return this.fullnessIcons[(full ? 1 : 0) + (this.isRenderedFlawless(stack) ? 2 : 0)];
    }
}
