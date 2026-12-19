package it.hurts.sskirillss.relics.api.events.relic.base;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import cpw.mods.fml.common.eventhandler.Event;

@Data
@AllArgsConstructor
@lombok.NoArgsConstructor
public abstract class RelicEvent extends Event {
    private EntityLivingBase bearer;
    private ItemStack stack;
}