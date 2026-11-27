package it.hurts.sskirillss.relics.api.events.utility;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.event.entity.living.LivingEvent;

/**
 * Block friction ("slipperiness") applied to a living entity's ground movement.
 */
@Getter
public class LivingSlippingEvent extends LivingEvent {
    private final Block block;

    @Setter
    private float friction;

    public LivingSlippingEvent() {
        this(null, null, 0.6F);
    }

    public LivingSlippingEvent(EntityLivingBase entity, Block block, float friction) {
        super(entity);

        this.block = block;
        this.friction = friction;
    }

    public net.minecraft.entity.EntityLivingBase getEntity() {
        return entityLiving;
    }
}
