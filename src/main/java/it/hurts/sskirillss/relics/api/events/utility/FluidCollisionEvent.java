package it.hurts.sskirillss.relics.api.events.utility;

import cpw.mods.fml.common.eventhandler.Cancelable;
import lombok.Getter;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.event.entity.living.LivingEvent;

/**
 * Fired when a living entity touches a fluid block from above. Cancel to let it stand on the fluid.
 */
@Cancelable
@Getter
public class FluidCollisionEvent extends LivingEvent {
    private final Block fluid;

    public FluidCollisionEvent() {
        this(null, null);
    }

    public FluidCollisionEvent(EntityLivingBase entity, Block fluid) {
        super(entity);

        this.fluid = fluid;
    }

    public net.minecraft.entity.EntityLivingBase getEntity() {
        return entityLiving;
    }
}
