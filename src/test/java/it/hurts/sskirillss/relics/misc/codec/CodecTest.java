package it.hurts.sskirillss.relics.misc.codec;

import io.netty.buffer.Unpooled;
import it.hurts.sskirillss.relics.api.relics.LevelingComponent;
import it.hurts.sskirillss.relics.api.relics.OptionsComponent;
import it.hurts.sskirillss.relics.api.relics.RelicComponent;
import it.hurts.sskirillss.relics.api.relics.RelicStatisticComponent;
import it.hurts.sskirillss.relics.api.relics.LockComponent;
import it.hurts.sskirillss.relics.api.relics.ResearchComponent;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilitiesComponent;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityComponent;
import it.hurts.sskirillss.relics.api.relics.abilities.activation.AbilityActivationComponent;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.StatComponent;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CodecTest {
    private static RelicComponent sample() {
        var stat = StatComponent.builder().overrideValue(Optional.of(4.5D)).initialQuality(7).build();
        var ability = AbilityComponent.EMPTY.toBuilder()
                .stat("damage", stat)
                .stat("radius", StatComponent.EMPTY)
                .lock(LockComponent.builder().unlocks(3).build())
                .mode("burst")
                .activation(AbilityActivationComponent.builder().cooldown(40).cooldownCap(60).ticking(true).charge(2).build())
                .points(5)
                .enabled(false)
                .build();

        var sources = new HashMap<String, Double>();
        sources.put("ability.kill", 12.25D);

        return RelicComponent.EMPTY.toBuilder()
                .abilities(AbilitiesComponent.EMPTY.toBuilder().ability("blast", ability).build())
                .leveling(LevelingComponent.builder().rank(2).level(14).experience(37.5D).points(3).sourceExperience(sources).build())
                .statistic(RelicStatisticComponent.EMPTY)
                .options(OptionsComponent.builder().visuallyFlawless(false).build())
                .build();
    }

    @Test
    void relicComponentRoundTrip() throws Exception {
        var component = sample();
        var tag = (NBTTagCompound) RelicComponent.CODEC.encode(component);

        // Survive real NBT serialization (what chunk/player saving does).
        var bytes = new ByteArrayOutputStream();
        CompressedStreamTools.write(tag, new DataOutputStream(bytes));
        var read = CompressedStreamTools.read(new DataInputStream(new ByteArrayInputStream(bytes.toByteArray())));

        assertEquals(component, RelicComponent.CODEC.decode(read));
    }

    @Test
    void defaultsAreOmittedAndRestored() {
        var tag = (NBTTagCompound) LevelingComponent.CODEC.encode(LevelingComponent.EMPTY);

        assertTrue(tag.hasNoTags(), "default leveling should encode to an empty compound");
        assertEquals(LevelingComponent.EMPTY, LevelingComponent.CODEC.decode(new NBTTagCompound()));
    }

    @Test
    void malformedOptionalFieldFallsBackToDefault() {
        var tag = new NBTTagCompound();
        tag.setString("level", "not a number");
        tag.setInteger("rank", 4);

        var decoded = LevelingComponent.CODEC.decode(tag);

        assertEquals(0, decoded.getLevel());
        assertEquals(4, decoded.getRank());
    }

    @Test
    void missingRequiredFieldFails() {
        assertThrows(CodecException.class, () -> LockComponent.CODEC.decode(new NBTTagCompound()));
    }

    @Test
    void researchLinksRoundTrip() {
        var links = new HashMap<String, List<Integer>>();
        links.put("0", List.of(1, 2));
        links.put("3", List.of());
        var research = new ResearchComponent(links, true);

        assertEquals(research, ResearchComponent.CODEC.decode(ResearchComponent.CODEC.encode(research)));
    }

    @Test
    void streamCodecRoundTrip() {
        var codec = StreamCodec.composite(
                ByteBufCodecs.INT, (Map.Entry<Integer, String> e) -> e.getKey(),
                ByteBufCodecs.STRING_UTF8, Map.Entry::getValue,
                Map::entry);
        var buf = Unpooled.buffer();

        codec.encode(buf, Map.entry(42, "relic"));

        assertEquals(Map.entry(42, "relic"), codec.decode(buf));
        assertFalse(buf.isReadable());
    }

    @Test
    void nbtCodecOverTheWire() {
        var codec = ByteBufCodecs.fromCodec(RelicComponent.CODEC);
        var buf = Unpooled.buffer();
        var component = sample();

        codec.encode(buf, component);

        assertEquals(component, codec.decode(buf));
    }
}
