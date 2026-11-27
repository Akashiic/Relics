package it.hurts.sskirillss.relics.api.relics.abilities.stats;

import it.hurts.sskirillss.relics.misc.codec.Codec;
import it.hurts.sskirillss.relics.misc.codec.RecordCodecBuilder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.Optional;

@Getter
@AllArgsConstructor
@Builder(toBuilder = true)
@EqualsAndHashCode
public class StatComponent {
    private final Optional<Double> overrideValue;
    private final int initialQuality;

    public static final StatComponent EMPTY = new StatComponent(Optional.empty(), 0);

    public static final Codec<StatComponent> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.DOUBLE.lenientOptionalFieldOf("overrideValue").forGetter(StatComponent::getOverrideValue),
                    Codec.INT.optionalFieldOf("initialQuality", 0).forGetter(StatComponent::getInitialQuality)
            ).apply(instance, StatComponent::new)
    );
}
