package it.hurts.sskirillss.relics.api.relics.data;

import it.hurts.sskirillss.relics.utils.ItemUtils;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.MultimapBuilder;
import it.hurts.sskirillss.relics.api.relics.ResearchComponent;
import it.hurts.sskirillss.relics.handlers.PlayerResearchHandler;
import it.hurts.sskirillss.relics.init.RelicsAttachments;
import net.minecraft.entity.player.EntityPlayer;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ResearchData {
    private final AbilityData abilityData;

    public ResearchData(AbilityData abilityData) {
        this.abilityData = abilityData;
    }

    public AbilityData getAbilityData() {
        return this.abilityData;
    }

    public ResearchComponent getComponent() {
        var entity = this.getAbilityData().getAbilitiesData().getRelicData().getEntity();

        if (!(entity instanceof EntityPlayer player))
            return ResearchComponent.EMPTY;

        return RelicsAttachments.PLAYER_RESEARCH.get(player)
                .getResearch()
                .getOrDefault(this.getResearchKey(), ResearchComponent.EMPTY);
    }

    public void setComponent(ResearchComponent component) {
        var entity = this.getAbilityData().getAbilitiesData().getRelicData().getEntity();

        if (!(entity instanceof net.minecraft.entity.player.EntityPlayerMP player))
            return;

        var playerResearch = RelicsAttachments.PLAYER_RESEARCH.get(player);
        var map = new java.util.HashMap<>(playerResearch.getResearch());
        map.put(this.getResearchKey(), component);

        PlayerResearchHandler.set(player, playerResearch.toBuilder().research(map).build());
    }

    public Multimap<Integer, Integer> getLinks() {
        return getComponent().getLinks().entrySet().stream()
                .collect(MultimapBuilder.hashKeys().arrayListValues()::build, (multimap, entry) -> multimap.putAll(Integer.parseInt(entry.getKey()), entry.getValue()), Multimap::putAll);
    }

    public void setLinks(Map<String, java.util.List<Integer>> links) {
        setComponent(getComponent().toBuilder()
                .links(links)
                .build());
    }

    public void setLinks(Multimap<Integer, Integer> links) {
        setLinks(links.asMap().entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> String.valueOf(entry.getKey()),
                        entry -> new ArrayList<>(entry.getValue())
                )));
    }

    public void addLink(int from, int to) {
        var links = getLinks();
        var stars = this.getAbilityData().getTemplate().getResearchTemplate().getStars();

        // Links come from the client: only between two different stars of this research, once each way, and no more
        // than the stars allow. Duplicates would count again toward completion.
        if (from == to || stars == null || !stars.containsKey(from) || !stars.containsKey(to)
                || links.containsEntry(from, to) || links.containsEntry(to, from) || links.size() >= stars.size() * stars.size())
            return;

        links.put(from, to);

        setLinks(links);
    }

    public void removeLink(int from, int to) {
        var links = getLinks();

        links.remove(from, to);

        setComponent(getComponent().toBuilder()
                .links(links.asMap().entrySet().stream()
                        .collect(Collectors.toMap(
                                entry -> String.valueOf(entry.getKey()),
                                entry -> new ArrayList<>(entry.getValue())
                        )))
                .build());
    }

    public boolean isResearched() {
        if (this.getAbilityData().getTemplate().getResearchTemplate().getStars().isEmpty())
            return true;

        var entity = this.getAbilityData().getAbilitiesData().getRelicData().getEntity();

        if (!(entity instanceof EntityPlayer player))
            return false;

        return RelicsAttachments.PLAYER_RESEARCH.get(player)
                .getResearch()
                .getOrDefault(this.getResearchKey(), ResearchComponent.EMPTY)
                .isResearched();
    }

    public void setResearched(boolean researched) {
        var entity = this.getAbilityData().getAbilitiesData().getRelicData().getEntity();

        if (entity instanceof net.minecraft.entity.player.EntityPlayerMP player) {
            var key = this.getResearchKey();
            var playerResearch = RelicsAttachments.PLAYER_RESEARCH.get(player);
            var map = new java.util.HashMap<>(playerResearch.getResearch());
            var research = map.getOrDefault(key, ResearchComponent.EMPTY);

            map.put(key, research.toBuilder().researched(researched).build());

            PlayerResearchHandler.set(player, playerResearch.toBuilder().research(map).build());
        }
    }

    public void complete() {
        var template = this.getAbilityData().getTemplate();

        if (template == null)
            return;

        this.setLinks(template.getResearchTemplate().getLinks());
        this.setResearched(true);
    }

    private String getResearchKey() {
        var stack = this.getAbilityData().getAbilitiesData().getRelicData().getStack();
        var itemId = ItemUtils.getId(stack.getItem()).toString();

        return itemId + "#" + this.getAbilityData().getId();
    }

    public Multimap<Integer, Integer> getCorrectLinks() {
        Multimap<Integer, Integer> schema = this.getAbilityData().getTemplate().getResearchTemplate().getLinks();
        Multimap<Integer, Integer> links = this.getLinks();

        if (schema.isEmpty())
            return LinkedHashMultimap.create();

        Set<Pair<Integer, Integer>> bidirectionalSchema = schema.entries().stream()
                .flatMap(entry -> Stream.of(Pair.of(entry.getKey(), entry.getValue()), Pair.of(entry.getValue(), entry.getKey())))
                .collect(Collectors.toSet());

        return links.entries().stream()
                .filter(entry -> bidirectionalSchema.contains(Pair.of(entry.getKey(), entry.getValue()))
                        || bidirectionalSchema.contains(Pair.of(entry.getValue(), entry.getKey())))
                .collect(LinkedHashMultimap::create, (map, entry) -> map.put(entry.getKey(), entry.getValue()), Multimap::putAll);
    }

    public Multimap<Integer, Integer> getIncorrectLinks() {
        Multimap<Integer, Integer> schema = this.getAbilityData().getTemplate().getResearchTemplate().getLinks();
        Multimap<Integer, Integer> links = this.getLinks();

        if (schema.isEmpty())
            return LinkedHashMultimap.create();

        Set<Pair<Integer, Integer>> bidirectionalSchema = schema.entries().stream()
                .flatMap(entry -> Stream.of(Pair.of(entry.getKey(), entry.getValue()), Pair.of(entry.getValue(), entry.getKey())))
                .collect(Collectors.toSet());

        return links.entries().stream()
                .filter(entry -> !bidirectionalSchema.contains(Pair.of(entry.getKey(), entry.getValue()))
                        && !bidirectionalSchema.contains(Pair.of(entry.getValue(), entry.getKey())))
                .collect(LinkedHashMultimap::create, (map, entry) -> map.put(entry.getKey(), entry.getValue()), Multimap::putAll);
    }

    public double getResearchPercentage() {
        Multimap<Integer, Integer> schema = this.getAbilityData().getTemplate().getResearchTemplate().getLinks();
        Multimap<Integer, Integer> links = this.getLinks();

        if (schema.isEmpty())
            return 0D;

        Set<Pair<Integer, Integer>> bidirectionalSchema = schema.entries().stream()
                .flatMap(entry -> Stream.of(Pair.of(entry.getKey(), entry.getValue()), Pair.of(entry.getValue(), entry.getKey())))
                .collect(Collectors.toSet());

        long matchingLinks = links.entries().stream()
                .filter(entry -> bidirectionalSchema.contains(Pair.of(entry.getKey(), entry.getValue()))
                        || bidirectionalSchema.contains(Pair.of(entry.getValue(), entry.getKey())))
                .count();

        return (double) matchingLinks / schema.size();
    }

    public boolean isComplete() {
        return getResearchPercentage() >= 1D;
    }

    public int getHintPlayerExperienceCost() {
        return 50;
    }
}
