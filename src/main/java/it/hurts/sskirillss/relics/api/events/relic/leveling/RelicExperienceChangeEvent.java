package it.hurts.sskirillss.relics.api.events.relic.leveling;

import cpw.mods.fml.common.eventhandler.Cancelable;
import it.hurts.sskirillss.relics.api.events.relic.abilities.ability.base.AbilityEvent;
import lombok.Data;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;

@Cancelable
@Data
public class RelicExperienceChangeEvent extends AbilityEvent {
    @Nullable
    private String experienceSource;

    private double delta;

    /** Required by the 1.7.10 Forge event bus (listener list bootstrap). */
    public RelicExperienceChangeEvent() {
        this(null, null, null, null, 0D);
    }

    public RelicExperienceChangeEvent(EntityLivingBase bearer, ItemStack stack, @Nullable String ability, @Nullable String experienceSource, double delta) {
        super(bearer, stack, ability);

        this.experienceSource = experienceSource;
        this.delta = delta;
    }
}