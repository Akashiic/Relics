package it.hurts.sskirillss.relics.commands;

import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.api.relics.data.AbilityData;
import it.hurts.sskirillss.relics.api.relics.data.RelicData;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;

import it.hurts.sskirillss.relics.api.relics.ResearchComponent;
import it.hurts.sskirillss.relics.handlers.RankHandler;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Upstream's {@code /relics} command (a Brigadier tree on 1.21.1) as a 1.7.10 {@link CommandBase}: the same paths,
 * arguments and effects on the relic held in the main hand. Tab completion lists the held relic's abilities, stats and
 * metrics, worked out on the server since 1.7.10 asks the server for completions.
 */
public class RelicsCommand extends CommandBase {
    private static final String ALL = "all";

    @Override
    public String getCommandName() {
        return "relics";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "command.relics.usage";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length < 2)
            throw usage();

        var player = getCommandSenderAsPlayer(sender);
        var stack = player.getHeldItem();

        if (stack == null || !(stack.getItem() instanceof IRelicItem relic)) {
            var message = new ChatComponentTranslation("command.relics.base.not_relic");

            message.getChatStyle().setColor(EnumChatFormatting.RED);
            sender.addChatMessage(message);

            return;
        }

        var relicData = relic.getRelicData(player, stack);

        switch (lower(args[0]) + " " + lower(args[1])) {
            case "relic maximize" -> maximize(relicData);
            case "relic minimize" -> minimize(relicData);
            case "relic level" -> {
                expect(args, 4);

                var leveling = relicData.getLevelingData();

                leveling.setLevel(action(args[2]).apply(leveling.getLevel(), parseInt(sender, args[3])));
            }
            case "relic experience" -> {
                expect(args, 4);

                var leveling = relicData.getLevelingData();

                leveling.setExperience(action(args[2]).apply(leveling.getExperience(), parseInt(sender, args[3])));
            }
            case "relic rank" -> {
                expect(args, 4);

                var leveling = relicData.getLevelingData();

                leveling.setRank(action(args[2]).apply(leveling.getRank(), parseInt(sender, args[3])));
            }
            case "relic statistic" -> {
                expect(args, 5);

                var action = action(args[2]);
                var value = parseDouble(sender, args[4]);
                var statistic = relicData.getStatisticData();

                for (var metric : pick(args[3], statistic.getTemplate().getMetrics().keySet())) {
                    var metricData = statistic.getMetricData(metric);

                    metricData.setValue(action.apply(metricData.getValue(), value));
                }
            }
            case "player research" -> {
                expect(args, 4);

                var researched = parseBoolean(sender, args[3]);

                for (var ability : abilities(relicData, args[2], true)) {
                    if (researched)
                        ability.getResearchData().complete();
                    else
                        ability.getResearchData().resetResearch();
                }
            }
            case "player rank_points" -> {
                expect(args, 4);

                var item = stack.getItem();
                var points = parseLong(sender, args[3]);

                if (points < 0)
                    throw usage();

                switch (action(args[2])) {
                    case SET -> RankHandler.setRankPoints(player, item, points);
                    case ADD -> RankHandler.addRankPoints(player, item, points);
                    case TAKE -> RankHandler.addRankPoints(player, item, -points);
                }
            }
            case "player lock" -> {
                expect(args, 4);

                var locked = parseBoolean(sender, args[3]);

                for (var ability : abilities(relicData, args[2], true)) {
                    var research = ability.getResearchData();

                    if (research.hasLock())
                        research.setLockOpen(!locked);
                }
            }
            case "ability statistic" -> {
                expect(args, 6);

                var action = action(args[2]);
                var value = parseDouble(sender, args[5]);

                for (var ability : abilities(relicData, args[3], false)) {
                    var statistic = ability.getStatisticData();

                    for (var metric : pick(args[4], statistic.getTemplate().getMetrics().keySet())) {
                        var metricData = statistic.getMetricData(metric);

                        metricData.setValue(action.apply(metricData.getValue(), value));
                    }
                }
            }
            case "ability stat" -> {
                expect(args, 6);

                var action = action(args[2]);
                var override = parseDouble(sender, args[5]);

                for (var ability : abilities(relicData, args[3], false))
                    for (var stat : pick(args[4], ability.getTemplate().getStats().keySet())) {
                        var statData = ability.getStatData(stat);

                        statData.setOverrideValue(action.apply(statData.getUnscaledValue(), override));
                    }
            }
            case "ability quality" -> {
                expect(args, 6);

                var action = action(args[2]);
                var quality = parseInt(sender, args[5]);

                for (var ability : abilities(relicData, args[3], false))
                    for (var stat : pick(args[4], ability.getTemplate().getStats().keySet())) {
                        var statData = ability.getStatData(stat);

                        statData.setInitialQuality(action.apply(statData.getInitialQuality(), quality));
                    }
            }
            case "ability randomize" -> {
                expect(args, 4);

                for (var ability : abilities(relicData, args[2], false))
                    for (var stat : pick(args[3], ability.getTemplate().getStats().keySet()))
                        ability.randomizeStat(stat);
            }
            default -> throw usage();
        }

        // The data writes straight into the held stack's NBT; the inventory sync carries it to the client.
        player.inventoryContainer.detectAndSendChanges();
    }

    private static void maximize(RelicData relicData) {
        var levelingTemplate = relicData.getTemplate().getLeveling();

        relicData.getLevelingData().setRank(levelingTemplate.getMaxRank());
        relicData.getLevelingData().setLevel(relicData.calculateMaxLevel());

        var abilitiesData = relicData.getAbilitiesData();

        relicData.getTemplate().getAbilities().getAbilities().forEach((abilityId, abilityTemplate) -> {
            var abilityData = abilitiesData.getAbilityData(abilityId);

            abilityData.getResearchData().complete();

            abilityTemplate.getStats().keySet().forEach(statId -> abilityData.getStatData(statId).setInitialQuality(abilityData.getStatData(statId).getMaxQuality()));
        });
    }

    private static void minimize(RelicData relicData) {
        relicData.getLevelingData().setRank(0);
        relicData.getLevelingData().setLevel(0);
        relicData.getLevelingData().setExperience(0);

        var abilitiesData = relicData.getAbilitiesData();

        relicData.getTemplate().getAbilities().getAbilities().forEach((abilityId, abilityTemplate) -> {
            var abilityData = abilitiesData.getAbilityData(abilityId);

            abilityData.getResearchData().setComponent(ResearchComponent.EMPTY);

            abilityTemplate.getStats().keySet().forEach(statId -> abilityData.getStatData(statId).setInitialQuality(0));
        });
    }

    private static List<AbilityData> abilities(RelicData relicData, String ability, boolean ignoreCase) {
        var abilitiesData = relicData.getAbilitiesData();
        var result = new ArrayList<AbilityData>();

        if (ignoreCase ? ability.equalsIgnoreCase(ALL) : ability.equals(ALL)) {
            for (var id : abilitiesData.getAbilityIDs())
                result.add(abilitiesData.getAbilityData(id));

            return result;
        }

        var data = abilitiesData.getAbilityData(ability);

        if (data == null || data.getTemplate() == null)
            throw new CommandException("command.relics.base.unknown", ability);

        result.add(data);

        return result;
    }

    private static Collection<String> pick(String entry, Set<String> known) {
        if (entry.equals(ALL))
            return known;

        if (!known.contains(entry))
            throw new CommandException("command.relics.base.unknown", entry);

        return List.of(entry);
    }

    private static void expect(String[] args, int length) {
        if (args.length != length)
            throw usage();
    }

    private static WrongUsageException usage() {
        return new WrongUsageException("command.relics.usage");
    }

    private static String lower(String value) {
        return value.toLowerCase(Locale.ROOT);
    }

    private static Action action(String value) {
        try {
            return Action.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw usage();
        }
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args.length == 1)
            return getListOfStringsMatchingLastWord(args, "relic", "player", "ability");

        var branch = lower(args[0]);

        if (args.length == 2)
            return switch (branch) {
                case "relic" -> getListOfStringsMatchingLastWord(args, "maximize", "minimize", "level", "experience", "rank", "statistic");
                case "player" -> getListOfStringsMatchingLastWord(args, "rank_points", "lock", "research");
                case "ability" -> getListOfStringsMatchingLastWord(args, "statistic", "stat", "quality", "randomize");
                default -> null;
            };

        var relicData = heldRelicData(sender);
        var path = branch + " " + lower(args[1]);
        var index = args.length - 1;

        if (path.equals("ability randomize"))
            return switch (index) {
                case 2 -> suggest(args, abilityIds(relicData));
                case 3 -> suggest(args, statIds(relicData, args[2]));
                default -> null;
            };

        if (path.equals("player research") || path.equals("player lock"))
            return switch (index) {
                case 2 -> suggest(args, abilityIds(relicData));
                case 3 -> getListOfStringsMatchingLastWord(args, "true", "false");
                default -> null;
            };

        if (index == 2 && !path.equals("relic maximize") && !path.equals("relic minimize"))
            return getListOfStringsMatchingLastWord(args, "set", "add", "take");

        return switch (path) {
            case "relic statistic" -> index == 3 ? suggest(args, relicData == null ? List.of() : relicData.getStatisticData().getTemplate().getMetrics().keySet()) : null;
            case "ability statistic" -> switch (index) {
                case 3 -> suggest(args, abilityIds(relicData));
                case 4 -> suggest(args, metricIds(relicData, args[3]));
                default -> null;
            };
            case "ability stat", "ability quality" -> switch (index) {
                case 3 -> suggest(args, abilityIds(relicData));
                case 4 -> suggest(args, statIds(relicData, args[3]));
                default -> null;
            };
            default -> null;
        };
    }

    private static RelicData heldRelicData(ICommandSender sender) {
        if (!(sender instanceof EntityPlayerMP player))
            return null;

        ItemStack stack = player.getHeldItem();

        return stack != null && stack.getItem() instanceof IRelicItem relic ? relic.getRelicData(player, stack) : null;
    }

    private static List<String> suggest(String[] args, Collection<String> ids) {
        var result = new ArrayList<>(ids);

        result.add(ALL);

        return getListOfStringsFromIterableMatchingLastWord(args, result);
    }

    private static Collection<String> abilityIds(RelicData relicData) {
        return relicData == null ? List.of() : relicData.getTemplate().getAbilities().getAbilities().keySet();
    }

    private static Collection<String> statIds(RelicData relicData, String ability) {
        if (relicData == null)
            return List.of();

        var result = new LinkedHashSet<String>();

        if (ability.equals(ALL)) {
            for (var entry : relicData.getTemplate().getAbilities().getAbilities().values())
                result.addAll(entry.getStats().keySet());
        } else {
            var data = relicData.getAbilitiesData().getAbilityData(ability);

            if (data != null && data.getTemplate() != null)
                result.addAll(data.getTemplate().getStats().keySet());
        }

        return result;
    }

    private static Collection<String> metricIds(RelicData relicData, String ability) {
        if (relicData == null)
            return List.of();

        var result = new LinkedHashSet<String>();
        var abilitiesData = relicData.getAbilitiesData();

        for (var id : ability.equals(ALL) ? abilitiesData.getAbilityIDs() : Set.of(ability)) {
            var data = abilitiesData.getAbilityData(id);

            if (data != null && data.getTemplate() != null)
                result.addAll(data.getStatisticData().getTemplate().getMetrics().keySet());
        }

        return result;
    }

    @Override
    public boolean isUsernameIndex(String[] args, int index) {
        return false;
    }

    /** Upstream's {@code CommandAction}: set the value, or add to or take from the current one. */
    private static long parseLong(ICommandSender sender, String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new net.minecraft.command.NumberInvalidException("commands.generic.num.invalid", value);
        }
    }

    public enum Action {
        SET,
        ADD,
        TAKE;

        int apply(int current, int value) {
            return switch (this) {
                case SET -> value;
                case ADD -> current + value;
                case TAKE -> current - value;
            };
        }

        double apply(double current, double value) {
            return switch (this) {
                case SET -> value;
                case ADD -> current + value;
                case TAKE -> current - value;
            };
        }
    }
}
