package it.hurts.sskirillss.relics.api.relics;

import it.hurts.sskirillss.relics.misc.codec.Codec;
import it.hurts.sskirillss.relics.misc.codec.RecordCodecBuilder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder(toBuilder = true)
@EqualsAndHashCode
public class AbilityMetricComponent {
    private final double value;

    public static final AbilityMetricComponent EMPTY = new AbilityMetricComponent(0D);

    public static final Codec<AbilityMetricComponent> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.DOUBLE.optionalFieldOf("value", 0D).forGetter(AbilityMetricComponent::getValue)
            ).apply(instance, AbilityMetricComponent::new)
    );
}
