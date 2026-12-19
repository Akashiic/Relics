package it.hurts.sskirillss.relics.items.relics.base.data;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Singular;
import net.minecraft.entity.ai.attributes.IAttribute;

import java.util.List;

@Data
@Builder
public class RelicAttributeModifier {
    @Singular("attribute")
    List<Modifier> attributes;

    @Data
    public static class Modifier {
        private final IAttribute attribute;
        private final float multiplier;
        private final Operation operation;

        public Modifier(IAttribute attribute, float multiplier, Operation operation) {
            this.attribute = attribute;
            this.multiplier = multiplier;
            this.operation = operation;
        }

        public Modifier(IAttribute attribute, float multiplier) {
            this(attribute, multiplier, Operation.ADD_MULTIPLIED_TOTAL);
        }
    }

    /**
     * Modern attribute operation names mapped to the 1.7.10 integer operations (same math).
     */
    @Getter
    public enum Operation {
        ADD_VALUE(0),
        ADD_MULTIPLIED_BASE(1),
        ADD_MULTIPLIED_TOTAL(2);

        private final int id;

        Operation(int id) {
            this.id = id;
        }
    }
}
