package it.hurts.sskirillss.relics.api.events.relic;

import it.hurts.sskirillss.relics.api.events.relic.base.RelicEvent;
import it.hurts.sskirillss.relics.api.relics.RelicTemplate;
import lombok.Data;
import lombok.EqualsAndHashCode;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

@Data
@EqualsAndHashCode(callSuper = false)
public class ModifyRelicTemplateEvent extends RelicEvent {
    private RelicTemplate template;

    /** Required by the 1.7.10 Forge event bus (listener list bootstrap). */
    public ModifyRelicTemplateEvent() {
        this(null, null, null);
    }

    public ModifyRelicTemplateEvent(EntityLivingBase bearer, ItemStack stack, RelicTemplate template) {
        super(bearer, stack);

        this.template = template;
    }
}
