package it.hurts.sskirillss.relics.api.events.relic.leveling;

import cpw.mods.fml.common.eventhandler.Cancelable;
import it.hurts.sskirillss.relics.api.events.relic.base.RelicEvent;
import lombok.Data;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

@Cancelable
@Data
public class RelicLevelChangeEvent extends RelicEvent {
    private int delta;

    /** Required by the 1.7.10 Forge event bus (listener list bootstrap). */
    public RelicLevelChangeEvent() {
        this(null, null, 0);
    }

    public RelicLevelChangeEvent(EntityLivingBase bearer, ItemStack stack, int delta) {
        super(bearer, stack);

        this.delta = delta;
    }
}