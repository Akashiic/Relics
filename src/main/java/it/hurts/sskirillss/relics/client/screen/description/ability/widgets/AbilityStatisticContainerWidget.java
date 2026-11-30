package it.hurts.sskirillss.relics.client.screen.description.ability.widgets;

import it.hurts.sskirillss.relics.client.compat.Font;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.api.relics.VisibilityState;
import it.hurts.sskirillss.relics.client.screen.base.ITickingWidget;
import it.hurts.sskirillss.relics.client.screen.description.ability.AbilityDescriptionScreen;
import it.hurts.sskirillss.relics.client.screen.description.base.DescriptionScreen;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import it.hurts.sskirillss.relics.client.screen.description.relic.widgets.SimpleDescriptionContainerWidget;
import it.hurts.sskirillss.relics.client.screen.utils.misc.RerollAnimation;
import it.hurts.sskirillss.relics.client.screen.utils.ScreenUtils;
import net.minecraft.util.EnumChatFormatting;
import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.utils.mc.Component.MutableComponent;
import it.hurts.sskirillss.relics.utils.mc.Style;
import it.hurts.sskirillss.relics.utils.mc.FastColor;
import it.hurts.sskirillss.relics.utils.mc.Mth;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

public class AbilityStatisticContainerWidget extends SimpleDescriptionContainerWidget implements ITickingWidget {
    private static final int GLOW_DURATION = 10;

    private final RerollAnimation rerollAnimation = new RerollAnimation();

    public AbilityStatisticContainerWidget(DescriptionScreen screen) {
        super(screen);
    }

    @Override
    public void onTick() {
        if (!(this.getScreen() instanceof AbilityDescriptionScreen screen) || minecraft.thePlayer == null || !(screen.getStack().getItem() instanceof IRelicItem relic))
            return;

        var abilityData = relic.getRelicData(minecraft.thePlayer, screen.getStack()).getAbilitiesData().getAbilityData(screen.getSelectedAbility());

        if (abilityData == null)
            return;

        rerollAnimation.observe(abilityData, screen.getSelectedAbility());
        rerollAnimation.tick();
    }

    @Override
    public List<Component> getContent() {
        if (!(this.getScreen() instanceof AbilityDescriptionScreen screen))
            return new ArrayList<>();

        var sequences = new ArrayList<Component>();

        var stack = this.getScreen().getStack();
        var relic = (IRelicItem) stack.getItem();
        var player = this.minecraft.thePlayer;
        var font = Font.get();
        var maxWidth = 320;

        var dot = ".";
        var dotWidth = Math.max(1, font.width(dot));

        var ability = screen.getSelectedAbility();
        var abilityData = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(ability);
        var template = abilityData.getTemplate();

        if (template == null)
            return new ArrayList<>();

        var group = new LinkedHashMap<String, List<List<Component>>>();
        var conditions = new HashMap<String, MutableComponent>();

        for (var metric : template.getStatistic().getMetrics().values()) {
            var state = metric.getVisibilityState().apply(player, stack, ability);

            if (state == VisibilityState.HIDDEN)
                continue;

            var condition = metric.getConditionComponent()
                    .apply(player, stack, ability)
                    .withStyle(EnumChatFormatting.BOLD);
            var key = condition.getString().trim();

            var prefix = Component.literal("● ")
                    .append(metric.getDescriptionComponent().apply(player, stack, ability))
                    .append(Component.literal(" "));

            if (state == VisibilityState.OBFUSCATED)
                prefix = ScreenUtils.randomizeAllCharacters(prefix, this.hashCode())
                        .withStyle(Style.EMPTY
                                .withFont(ScreenUtils.ILLAGER_ALT_FONT)
                                .withColor(DescriptionUtils.NEGATIVE_COLOR(true)));

            var metricLines = new ArrayList<Component>();

            if (state == VisibilityState.OBFUSCATED) {
                var lines = font.split(prefix, maxWidth);
                metricLines.addAll(lines);
            } else {
                var value = Component.literal(metric.getFormatValue()
                                .apply(abilityData.getStatisticData().getMetricData(metric.getId()).getValue()))
                        .withStyle(EnumChatFormatting.BOLD);

                if (rerollAnimation.isActive())
                    value.withColor(FastColor.ARGB32.lerp(Mth.clamp(1F - rerollAnimation.getAge() / (float) GLOW_DURATION, 0F, 1F), DescriptionUtils.TEXT_COLOR, rerollAnimation.tint()) & 0xFFFFFF);

                var suffix = Component.literal(" ").append(value);

                var suffixWidth = font.width(suffix);
                var limit = Math.max(0, maxWidth - suffixWidth);
                var lines = font.split(prefix, limit);

                for (var i = 0; i < lines.size(); i++) {
                    var line = lines.get(i);

                    if (i < lines.size() - 1)
                        metricLines.add(line);
                    else {
                        var avail = Math.max(0, maxWidth - font.width(line) - suffixWidth);
                        var dotsCount = Math.max(0, avail / dotWidth);
                        var dots = dotsCount > 0
                                ? Component.literal(dot.repeat(dotsCount)).setStyle(Style.EMPTY)
                                : Component.empty();

                        var seq = Component.empty().append(line).append(dots).append(suffix);

                        while (font.width(seq) > maxWidth && dotsCount > 0) {
                            dotsCount--;
                            dots = dotsCount > 0
                                    ? Component.literal(dot.repeat(dotsCount)).setStyle(Style.EMPTY)
                                    : Component.empty();
                            seq = Component.empty().append(line).append(dots).append(suffix);
                        }

                        metricLines.add(seq);
                    }
                }
            }

            group.computeIfAbsent(key, k -> new ArrayList<>()).add(metricLines);

            if (!key.isBlank() && !conditions.containsKey(key))
                conditions.put(key, condition);
        }

        var firstGroup = true;

        for (var entry : group.entrySet()) {
            if (!firstGroup)
                sequences.addAll(font.split(Component.literal(" "), maxWidth));

            firstGroup = false;

            var key = entry.getKey();

            if (!key.isBlank() && conditions.containsKey(key) && !conditions.get(key).equals(Component.empty()))
                sequences.addAll(font.split(conditions.get(key), maxWidth));

            for (var metricLines : entry.getValue())
                sequences.addAll(metricLines);
        }

        return sequences;
    }
}
