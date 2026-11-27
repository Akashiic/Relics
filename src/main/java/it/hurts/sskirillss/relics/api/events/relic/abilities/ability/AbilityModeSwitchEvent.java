package it.hurts.sskirillss.relics.api.events.relic.abilities.ability;

import cpw.mods.fml.common.eventhandler.Cancelable;
import it.hurts.sskirillss.relics.api.events.relic.abilities.ability.base.AbilityEvent;
import lombok.Data;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

@Cancelable
@Data
public class AbilityModeSwitchEvent extends AbilityEvent {
    private final String fromMode;
    private final String toMode;

    /** Required by the 1.7.10 Forge event bus (listener list bootstrap). */
    public AbilityModeSwitchEvent() {
        this(null, null, null, null, null);
    }

    public AbilityModeSwitchEvent(EntityLivingBase bearer, ItemStack stack, String ability, String fromMode, String toMode) {
        super(bearer, stack, ability);

        this.fromMode = fromMode;
        this.toMode = toMode;
    }
}