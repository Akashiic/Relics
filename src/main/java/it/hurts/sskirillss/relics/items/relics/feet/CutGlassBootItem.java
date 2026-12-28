package it.hurts.sskirillss.relics.items.relics.feet;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.util.ResourceLocation;
import cpw.mods.fml.relauncher.SideOnly;
import it.hurts.sskirillss.relics.compat.etfuturum.OffHand;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.events.utility.FluidCollisionEvent;
import it.hurts.sskirillss.relics.api.relics.AbilityMetricTemplate;
import it.hurts.sskirillss.relics.api.relics.AbilityStatisticTemplate;
import it.hurts.sskirillss.relics.api.relics.RelicTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilitiesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.ExperienceSourceTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.ExperienceSourcesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.StatStacking;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.StatStackingType;
import it.hurts.sskirillss.relics.init.RelicsAttributes;
import it.hurts.sskirillss.relics.init.RelicsDataComponents;
import it.hurts.sskirillss.relics.init.RelicsItems;
import it.hurts.sskirillss.relics.init.RelicsRelicContainers;
import it.hurts.sskirillss.relics.init.RelicsScalingModels;
import it.hurts.sskirillss.relics.items.compat.InteractionHand;
import it.hurts.sskirillss.relics.items.compat.InteractionResultHolder;
import it.hurts.sskirillss.relics.items.relics.base.WearableRelicItem;
import it.hurts.sskirillss.relics.items.relics.base.data.RelicAttributeModifier;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.LevelingTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.misc.LootEntries;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;
import it.hurts.sskirillss.relics.misc.codec.Codec;
import it.hurts.sskirillss.relics.misc.codec.RecordCodecBuilder;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.item.cut_glass_boot.C2SCycleFluid;
import it.hurts.sskirillss.relics.utils.EntityUtils;
import it.hurts.sskirillss.relics.utils.ItemUtils;
import it.hurts.sskirillss.relics.utils.KnownMovement;
import it.hurts.sskirillss.relics.utils.MathUtils;
import it.hurts.sskirillss.relics.utils.RelicStacks;
import it.hurts.sskirillss.relics.utils.SlotContext;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import it.hurts.sskirillss.relics.utils.mc.fluid.FluidState;
import it.hurts.sskirillss.relics.utils.mc.fluid.Fluids;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidBlock;
import net.minecraftforge.fluids.IFluidContainerItem;

import it.hurts.sskirillss.relics.api.tooltip.TooltipImages;
import it.hurts.sskirillss.relics.client.tooltip.FluidFlaskImage;
import javax.annotation.Nullable;
import java.util.*;
import javax.annotation.Nullable;

/**
 * Cut Glass Boot: stores fluids picked up from source blocks, places them back, walks on the fluids it holds and gets
 * faster over them. On 1.7.10 its tank is a Forge {@link IFluidContainerItem}; the stored list is drawn as tooltip text.
 */
public class CutGlassBootItem extends WearableRelicItem implements IFluidContainerItem, TooltipImages.Provider {
    private static final ResourceLocation SPEED_ATTRIBUTE = new ResourceLocation(Relics.MODID, "cut_glass_boot_speed");
    @Override
    public RelicTemplate constructDefaultRelicTemplate() {
        return RelicTemplate.builder()
                .abilities(AbilitiesTemplate.builder()
                        .ability(AbilityTemplate.builder("glass")
                                .stat(AbilityStatTemplate.builder("capacity")
                                        .activeContainers(RelicsRelicContainers.HANDS.get())
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(1D, 5D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 50D)
                                        .rounding(Math::round)
                                        .formatValue(value -> value.intValue() * 1000)
                                        .build())
                                .stat(AbilityStatTemplate.builder("max_fluids")
                                        .activeContainers(RelicsRelicContainers.HANDS.get())
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(1D, 2D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 10D)
                                        .rounding(Math::round)
                                        .build())
                                .stat(AbilityStatTemplate.builder("speed")
                                        .stacking(StatStackingType.MULTIPLICATIVE)
                                        .initialValue(0.01D, 0.05D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.1D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100, 0))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("standing")
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("duration")
                                                .formatValue((value) -> MathUtils.formatTime(value.intValue()))
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 8, 3).star(1, 16, 5).star(2, 5, 10).star(3, 11, 10).star(4, 3, 16).star(5, 19, 20).star(6, 10, 21).star(7, 2, 23).star(8, 20, 26).star(9, 11, 27)
                                        .link(4, 6).link(6, 5).link(5, 8).link(8, 9).link(9, 7).link(7, 4).link(6, 9).link(4, 2).link(2, 0).link(0, 1).link(1, 3).link(3, 5)
                                        .build())
                                .build())
                        .build())
                .leveling(LevelingTemplate.builder()
                        .initialCost(100)
                        .maxRank(0)
                        .step(200)
                        .build())
                .loot(LootTemplate.builder()
                        .entry(LootEntries.AQUATIC)
                        .build())
                .build();
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        super.curioTick(slotContext, stack);

        var entity = slotContext.entity();

        if (entity.worldObj.isRemote)
            return;

        var boots = EntityUtils.findEquippedCurios(entity, this);

        if (boots.isEmpty() || boots.get(0) != stack)
            return;

        // Before 0.12.14 each boot had its own modifier: take off what an older version may have left on the player.
        EntityUtils.removeAttribute(entity, RelicsAttributes.MOVEMENT_SPEED, RelicAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, EntityUtils.getAttributeId(slotContext, stack, RelicsAttributes.MOVEMENT_SPEED, "glass"));

        var copies = RelicStacks.lookup(entity, this, "glass");
        var active = copies.active(ability -> true);
        var speedCopies = copies.forStat("speed");
        var level = entity.worldObj;
        var state = scanBelow(level, entity);
        var fluid = state.getFluidKey();
        var bonuses = new IdentityHashMap<ItemStack, Double>();
        var walking = false;
        var previousFluidBlend = 0F;

        for (var entry : active) {
            var boot = entry.stack();

            if (!boots.contains(boot))
                continue;

            var stored = state.isEmpty() ? null : RelicsDataComponents.CUT_GLASS_BOOT_FLUIDS.getOrDefault(boot, Map.<String, FluidEntry>of()).get(fluid);

            if (stored != null && entity.ticksExisted % 20 == 0) {
                if (KnownMovement.of(entity).multiply(1, 0, 1).length() > 0)
                    entry.addExperience("standing", 1);

                entry.addMetric("duration", 1);
            }

            if (!speedCopies.contains(boot))
                continue;

            var speed = entry.ability().getStatData("speed");
            var sharedPenalty = sharesWalkingPenalty(speed.getTemplate().getStacking().getType());

            if (stored != null) {
                bonuses.put(boot, stored.getAmount() / 1000D * speed.getValue());

                walking |= sharedPenalty;
            } else if (sharedPenalty)
                previousFluidBlend = Math.max(previousFluidBlend, this.getSpeedBlend(boot));
        }

        var rankedCopies = speedCopies.filter(entry -> entry.ability().getStatData("speed").getTemplate().getStacking().getType().ranksCopiesByStat());
        var ranking = StatStacking.fromParticipants(rankedCopies, "speed");
        var multiplier = 1D;
        var perSlotMultiplier = 1D;
        var longestBlend = 0F;

        for (var boot : boots) {
            var bonus = bonuses.get(boot);
            var speed = this.getRelicData(entity, boot).getAbilitiesData().getAbilityData("glass").getStatData("speed");
            var template = speed.getTemplate();
            var type = template == null ? null : template.getStacking().getType();
            var sharedPenalty = sharesWalkingPenalty(type);
            var progress = this.getSpeedBlend(boot);

            if (!active.contains(boot) || !speedCopies.contains(boot) || bonus == null && sharedPenalty && walking)
                progress = 0F;
            else if (bonus == null)
                progress = Math.max(0F, progress - 1F);
            else
                progress = Math.min(20F, (sharedPenalty ? Math.max(progress, previousFluidBlend) : progress) + 1F);

            this.setSpeedBlend(boot, progress);

            if (progress == 0F) {
                RelicsDataComponents.CUT_GLASS_BOOT_SPEED_BONUS.remove(boot);
                continue;
            }

            var efficiency = type == StatStackingType.PARALLEL ? 1D : ranking.efficiency(boot).orElseGet(speed::getStackingEfficiency);
            var blend = progress / 20F;

            if (bonus == null)
                bonus = RelicsDataComponents.CUT_GLASS_BOOT_SPEED_BONUS.getOrDefault(boot, 0D);
            else
                RelicsDataComponents.CUT_GLASS_BOOT_SPEED_BONUS.set(boot, bonus);

            if (sharedPenalty) {
                multiplier *= 1D + bonus * efficiency * blend;
                longestBlend = Math.max(longestBlend, progress);
            } else
                perSlotMultiplier *= 1D + (-0.5D + bonus) * efficiency * blend;
        }

        var modifier = (float) ((multiplier - 0.5D * longestBlend / 20D) * perSlotMultiplier - 1D);

        if (modifier == 0F)
            EntityUtils.removeAttribute(entity, RelicsAttributes.MOVEMENT_SPEED, RelicAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, SPEED_ATTRIBUTE);
        else
            EntityUtils.resetAttribute(entity, RelicsAttributes.MOVEMENT_SPEED, modifier, RelicAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, SPEED_ATTRIBUTE);
    }

    private static boolean sharesWalkingPenalty(StatStackingType type) {
        return type == StatStackingType.MULTIPLICATIVE || type == StatStackingType.PARALLEL;
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        super.onUnequip(slotContext, newStack, stack);

        var entity = slotContext.entity();

        // The boot taken off may still be listed while Baubles unequips it.
        if (ItemUtils.item(stack) != ItemUtils.item(newStack) && EntityUtils.findEquippedCurios(entity, this).stream().allMatch(other -> other == stack))
            EntityUtils.removeAttribute(entity, RelicsAttributes.MOVEMENT_SPEED, RelicAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, SPEED_ATTRIBUTE);
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        if (!(slotContext.entity() instanceof EntityPlayer player))
            return false;

        var hit = this.getMovingObjectPositionFromPlayer(player.worldObj, player, true);

        return hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK;
    }

    /**
     * Upstream clips 2 blocks down from the feet (outline shapes, any fluid): the first block with a fluid or a solid
     * shape decides.
     */
    private static FluidState scanBelow(World level, EntityLivingBase entity) {
        int x = MathHelper.floor_double(entity.posX);
        int z = MathHelper.floor_double(entity.posZ);
        double feet = entity.boundingBox.minY;

        for (int y = MathHelper.floor_double(feet); y >= MathHelper.floor_double(feet - 2D); y--) {
            var block = level.getBlock(x, y, z);
            var fluid = FluidState.of(level, x, y, z);

            if (!fluid.isEmpty())
                return fluid;

            if (block.getMaterial() != Material.air && block.canCollideCheck(level.getBlockMetadata(x, y, z), false))
                break;
        }

        return FluidState.EMPTY;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public int getMaxCapacity(EntityLivingBase entity, ItemStack stack) {
        var amount = 0;

        for (var fluid : this.getFluidEntries(entity, stack).values())
            amount += fluid.getAmount();

        var capacity = (int) this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("glass").getStatData("capacity").getValue() * 1000;

        return Math.max(amount, capacity);
    }

    public int getMaxFluidEntries(EntityLivingBase entity, ItemStack stack) {
        var maxFluids = (int) this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("glass").getStatData("max_fluids").getValue();

        return Math.max(this.getFluidEntries(entity, stack).size(), maxFluids);
    }

    public int getSelectedFluidIndex(EntityLivingBase entity, ItemStack stack) {
        return clamp(RelicsDataComponents.CUT_GLASS_BOOT_SELECTED_FLUID_INDEX.getOrDefault(stack, 0), 0, this.getFluidEntries(entity, stack).size());
    }

    public void setSelectedFluidIndex(EntityLivingBase entity, ItemStack stack, int index) {
        RelicsDataComponents.CUT_GLASS_BOOT_SELECTED_FLUID_INDEX.set(stack, clamp(index, 0, this.getFluidEntries(entity, stack).size()));
    }

    public Fluid getSelectedFluid(EntityLivingBase entity, ItemStack stack) {
        var vals = new ArrayList<>(this.getFluidEntries(entity, stack).values());

        if (vals.isEmpty())
            return Fluids.EMPTY;

        var idx = Math.max(0, Math.min(vals.size() - 1, this.getSelectedFluidIndex(entity, stack)));

        return Fluids.byName(vals.get(idx).getFluid());
    }

    public Map<String, FluidEntry> getFluidEntries(EntityLivingBase entity, ItemStack stack) {
        var stored = RelicsDataComponents.CUT_GLASS_BOOT_FLUIDS.getOrDefault(stack, Map.<String, FluidEntry>of());

        return new LinkedHashMap<>(stored);
    }

    public void setFluidEntries(EntityLivingBase entity, ItemStack stack, Map<String, FluidEntry> entries) {
        var copy = new LinkedHashMap<>(entries);

        RelicsDataComponents.CUT_GLASS_BOOT_FLUIDS.set(stack, copy);
    }

    public float getSpeedBlend(ItemStack stack) {
        return Math.max(0F, Math.min(20F, RelicsDataComponents.CUT_GLASS_BOOT_SPEED_BLEND.getOrDefault(stack, 0F)));
    }

    public void setSpeedBlend(ItemStack stack, float value) {
        RelicsDataComponents.CUT_GLASS_BOOT_SPEED_BLEND.set(stack, Math.max(0F, Math.min(20F, value)));
    }

    public void setFluidEntry(EntityLivingBase entity, ItemStack stack, FluidEntry entry) {
        var entries = this.getFluidEntries(entity, stack);

        entries.put(entry.getFluid(), entry);

        this.setFluidEntries(entity, stack, entries);
    }

    public void removeFluidEntry(EntityLivingBase entity, ItemStack stack, FluidEntry entry) {
        var entries = this.getFluidEntries(entity, stack);

        entries.remove(entry.getFluid());

        this.setFluidEntries(entity, stack, entries);
    }

    public int getTotalAmount(EntityLivingBase entity, ItemStack stack) {
        var total = 0;
        for (var e : this.getFluidEntries(entity, stack).values()) total += e.getAmount();
        return total;
    }

    public boolean canAdd(EntityLivingBase entity, ItemStack stack, String fluidKey, int amount) {
        var entries = this.getFluidEntries(entity, stack);
        var total = getTotalAmount(entity, stack);

        if (total + amount > getMaxCapacity(entity, stack))
            return false;

        return entries.containsKey(fluidKey) || entries.size() < getMaxFluidEntries(entity, stack);
    }

    public void addAmount(EntityLivingBase entity, ItemStack stack, String fluidKey, int amount) {
        var entries = this.getFluidEntries(entity, stack);
        var cur = entries.getOrDefault(fluidKey, FluidEntry.EMPTY.toBuilder().fluid(fluidKey).build());
        var updated = cur.toBuilder().amount(cur.getAmount() + amount).build();

        entries.put(fluidKey, updated);

        this.setFluidEntries(entity, stack, entries);
    }

    public void consumeSelected(EntityLivingBase entity, ItemStack stack, int amount) {
        var entries = this.getFluidEntries(entity, stack);

        if (entries.isEmpty())
            return;

        var list = new ArrayList<>(entries.values());
        var idx = Math.max(0, Math.min(list.size() - 1, this.getSelectedFluidIndex(entity, stack)));
        var entry = list.get(idx);
        var key = entry.getFluid();
        var left = entry.getAmount() - amount;

        if (left > 0)
            entries.put(key, entry.toBuilder().amount(left).build());
        else
            entries.remove(key);

        this.setFluidEntries(entity, stack, entries);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(World level, EntityPlayer player, InteractionHand hand) {
        var stack = player.getHeldItem();

        var ability = this.getRelicData(player, stack).getAbilitiesData().getAbilityData("glass");

        if (!ability.getStatData("capacity").isAvailable())
            return InteractionResultHolder.pass(stack);

        // Source blocks only, as upstream's ClipContext.Fluid.SOURCE_ONLY (1.7.10's liquid raytrace stops at meta 0).
        var hit = this.getMovingObjectPositionFromPlayer(level, player, true);

        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK)
            return InteractionResultHolder.pass(stack);

        int x = hit.blockX, y = hit.blockY, z = hit.blockZ;
        var face = hit.sideHit;

        if (!level.canMineBlock(player, x, y, z))
            return InteractionResultHolder.fail(stack);

        var fluidState = FluidState.of(level, x, y, z);
        var type = fluidState.getType();
        var perUse = 1000;

        if (fluidState.isSource()) {
            var fluidKey = fluidState.getFluidKey();

            if (!this.canAdd(player, stack, fluidKey, perUse))
                return InteractionResultHolder.pass(stack);

            if (!player.canPlayerEdit(x, y, z, face, stack))
                return InteractionResultHolder.fail(stack);

            if (level.isRemote)
                return InteractionResultHolder.sidedSuccess(stack, true);

            var block = level.getBlock(x, y, z);

            if (block instanceof IFluidBlock fluidBlock && !(block instanceof BlockLiquid)) {
                var drained = fluidBlock.drain(level, x, y, z, true);

                if (drained == null || drained.amount <= 0)
                    return InteractionResultHolder.fail(stack);
            } else {
                level.setBlockToAir(x, y, z);
            }

            this.addAmount(player, stack, fluidKey, perUse);

            playFluidSound(type, level, x, y, z, false);

            return InteractionResultHolder.sidedSuccess(stack, false);
        }

        var selectedFluid = this.getSelectedFluid(player, stack);
        var totalAmount = this.getTotalAmount(player, stack);

        if (selectedFluid == Fluids.EMPTY || totalAmount < perUse)
            return InteractionResultHolder.pass(stack);

        var block = selectedFluid == Fluids.WATER ? Blocks.flowing_water : selectedFluid == Fluids.LAVA ? Blocks.flowing_lava : selectedFluid.getBlock();

        if (block == null)
            return InteractionResultHolder.pass(stack);

        // The block clicked is replaced when it is replaceable (tall grass, snow...), as a bucket does; else its neighbour.
        if (!level.getBlock(x, y, z).isReplaceable(level, x, y, z)) {
            switch (face) {
                case 0 -> y--;
                case 1 -> y++;
                case 2 -> z--;
                case 3 -> z++;
                case 4 -> x--;
                case 5 -> x++;
                default -> {
                }
            }
        }

        if (!player.canPlayerEdit(x, y, z, face, stack))
            return InteractionResultHolder.fail(stack);

        var target = level.getBlock(x, y, z);
        var material = target.getMaterial();

        if (!level.isAirBlock(x, y, z) && material.isSolid() && FluidState.fluidOf(target) != selectedFluid)
            return InteractionResultHolder.fail(stack);

        if (level.isRemote)
            return InteractionResultHolder.sidedSuccess(stack, true);

        // Vanilla's rule for water in the Nether (FluidType#isVaporizedOnPlacement upstream).
        if (level.provider.isHellWorld && block.getMaterial() == Material.water) {
            this.consumeSelected(player, stack, perUse);

            level.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.fizz", 0.5F, 2.6F + (level.rand.nextFloat() - level.rand.nextFloat()) * 0.8F);

            for (int i = 0; i < 8; i++)
                level.spawnParticle("largesmoke", x + Math.random(), y + Math.random(), z + Math.random(), 0D, 0D, 0D);

            return InteractionResultHolder.sidedSuccess(stack, false);
        }

        if (!level.isRemote && !material.isSolid() && !material.isLiquid() && material != Material.air)
            level.func_147480_a(x, y, z, true);

        level.setBlock(x, y, z, block, 0, 3);

        this.consumeSelected(player, stack, perUse);

        playFluidSound(selectedFluid, level, x, y, z, true);

        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    /**
     * 1.7.10 has no bucket sounds: lava pops, everything else splashes.
     */
    private static void playFluidSound(Fluid fluid, World level, int x, int y, int z, boolean empty) {
        if (level.isRemote)
            return;

        var pitch = empty ? 0.8F : 1.1F;

        if (fluid == Fluids.LAVA || (fluid.getBlock() != null && fluid.getBlock().getMaterial() == Material.lava))
            level.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "liquid.lavapop", 0.6F, pitch);
        else
            level.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "game.neutral.swim.splash", 0.5F, pitch);
    }

    public static String fluidName(Fluid fluid) {
        return fluid.getLocalizedName(new FluidStack(fluid, 1000));
    }

    /** Upstream's tooltip image: the flask, then a line per stored fluid. */
    @Override
    @SideOnly(Side.CLIENT)
    public List<String> getTooltipImageLines(ItemStack stack, @Nullable EntityPlayer player) {
        var lines = new ArrayList<String>();
        var list = new ArrayList<>(this.getFluidEntries(player, stack).values());
        var selected = this.getSelectedFluidIndex(player, stack);
        var ticks = player == null ? 0 : player.ticksExisted;

        lines.add(TooltipImages.MARKER);

        for (int i = 0; i < list.size(); i++) {
            var entry = list.get(i);
            var fluid = Fluids.byName(entry.getFluid());

            if (fluid == Fluids.EMPTY)
                continue;

            var line = EnumChatFormatting.GRAY + "" + EnumChatFormatting.BOLD + (i == list.size() - 1 ? "\u2517\u2501" : "\u2523\u2501") + EnumChatFormatting.RESET + EnumChatFormatting.GRAY + fluidName(fluid) + ": " + entry.getAmount() + " mB";

            if (i == selected)
                line += (ticks % 30 <= 15 ? EnumChatFormatting.WHITE : EnumChatFormatting.GOLD) + " \u25c0";

            lines.add(line);
        }

        return lines;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public TooltipImages.Image getTooltipImage(ItemStack stack) {
        var entries = new ArrayList<FluidFlaskImage.Entry>();

        for (var entry : this.getFluidEntries(null, stack).values()) {
            var fluid = Fluids.byName(entry.getFluid());

            if (fluid != Fluids.EMPTY && entry.getAmount() > 0)
                entries.add(new FluidFlaskImage.Entry(fluid, entry.getAmount()));
        }

        return new FluidFlaskImage(entries, this.getMaxCapacity(null, stack));
    }

    // IFluidContainerItem: the Forge 1.7.10 tank (upstream's CutGlassBootFluidHandler). The selected fluid is the tank.

    private boolean tankUsable(ItemStack container) {
        return this.getRelicData(null, container).getAbilitiesData().getAbilityData("glass").canPlayerUse(null);
    }

    @Override
    public FluidStack getFluid(ItemStack container) {
        if (!tankUsable(container))
            return null;

        var fluid = this.getSelectedFluid(null, container);

        if (fluid == Fluids.EMPTY)
            return null;

        var list = new ArrayList<>(this.getFluidEntries(null, container).values());

        if (list.isEmpty())
            return null;

        var entry = list.get(clamp(this.getSelectedFluidIndex(null, container), 0, list.size() - 1));

        return new FluidStack(fluid, entry.getAmount());
    }

    @Override
    public int getCapacity(ItemStack container) {
        return this.getMaxCapacity(null, container);
    }

    @Override
    public int fill(ItemStack container, FluidStack resource, boolean doFill) {
        if (resource == null || resource.amount <= 0 || resource.getFluid() == null || !tankUsable(container))
            return 0;

        var entries = this.getFluidEntries(null, container);
        var fluidKey = resource.getFluid().getName();

        if (!entries.containsKey(fluidKey) && entries.size() >= this.getMaxFluidEntries(null, container))
            return 0;

        var space = this.getMaxCapacity(null, container) - this.getTotalAmount(null, container);

        if (space <= 0)
            return 0;

        var toFill = clamp(resource.amount, 0, Math.min(space, 1000));

        if (toFill <= 0)
            return 0;

        if (doFill)
            this.addAmount(null, container, fluidKey, toFill);

        return toFill;
    }

    @Override
    public FluidStack drain(ItemStack container, int maxDrain, boolean doDrain) {
        if (maxDrain <= 0)
            return null;

        var inTank = this.getFluid(container);

        if (inTank == null || inTank.amount <= 0)
            return null;

        var toDrain = Math.min(inTank.amount, maxDrain);

        if (doDrain)
            this.consumeSelected(null, container, toDrain);

        return new FluidStack(inTank.getFluid(), toDrain);
    }

    @EventBusSubscriber
    public static class CommonEvents {
        @SubscribeEvent
        public static void onFluidCollision(FluidCollisionEvent event) {
            var entity = event.getEntity();

            if (entity.isSneaking() || EntityUtils.isInLiquid(entity))
                return;

            var key = FluidState.fluidOf(event.getFluid()).getName();

            for (var entry : RelicStacks.of(entity, RelicsItems.CUT_GLASS_BOOT.get(), "glass")) {
                var fluids = ((CutGlassBootItem) entry.relic()).getFluidEntries(entity, entry.stack());

                if (!fluids.containsKey(key))
                    continue;

                event.setCanceled(true);

                return;
            }
        }
    }

    @EventBusSubscriber(side = Side.CLIENT)
    public static class ClientEvents {
        /**
         * Sneak and scroll with the boot in either hand to pick the fluid to place.
         */
        @SubscribeEvent
        public static void onMouseScroll(MouseEvent event) {
            if (event.dwheel == 0)
                return;

            var mc = Minecraft.getMinecraft();
            var player = mc.thePlayer;

            if (player == null || mc.currentScreen != null || !player.isSneaking())
                return;

            if (OffHand.getHandStacks(player).stream().noneMatch(stack -> stack.getItem() instanceof CutGlassBootItem))
                return;

            NetworkHandler.sendToServer(new C2SCycleFluid(event.dwheel > 0 ? 1 : -1));

            event.setCanceled(true);
        }
    }

    @Getter
    @AllArgsConstructor
    @Builder(toBuilder = true)
    public static class FluidEntry {
        private String fluid;
        private int amount;

        public static final FluidEntry EMPTY = new FluidEntry("", 0);

        public static final Codec<FluidEntry> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        Codec.STRING.fieldOf("fluid").forGetter(FluidEntry::getFluid),
                        Codec.INT.fieldOf("amount").forGetter(FluidEntry::getAmount)
                ).apply(instance, FluidEntry::new)
        );
    }

}
