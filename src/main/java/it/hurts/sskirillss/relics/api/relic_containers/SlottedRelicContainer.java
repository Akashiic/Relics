package it.hurts.sskirillss.relics.api.relic_containers;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

public abstract class SlottedRelicContainer<R extends RelicStackReference> extends RelicContainer {
    final StreamCodec<ByteBuf, R> referenceCodec;

    protected SlottedRelicContainer(StreamCodec<ByteBuf, R> referenceCodec) {
        this.referenceCodec = referenceCodec;
    }

    protected abstract void visitSlots(EntityLivingBase entity, BiConsumer<R, ItemStack> consumer);

    /**
     * The stacks of {@link #visitSlots} without their references. Relic lookups run many times a tick and only need the
     * stacks, so containers override this to skip building a reference for every slot.
     */
    protected void visitStacks(EntityLivingBase entity, Consumer<ItemStack> consumer) {
        visitSlots(entity, (slot, stack) -> consumer.accept(stack));
    }

    @Override
    protected void visitRelics(EntityLivingBase entity, Consumer<ItemStack> consumer) {
        visitStacks(entity, stack -> {
            if (stack != null && stack.getItem() instanceof IRelicItem)
                consumer.accept(stack);
        });
    }

    @Override
    public Function<EntityLivingBase, List<ItemStack>> gatherRelics() {
        return entity -> {
            var stacks = new ArrayList<ItemStack>();

            visitRelics(entity, stacks::add);

            return stacks;
        };
    }

    @Override
    public Function<EntityPlayer, List<RelicStackReference>> gatherRelicReferences() {
        return player -> {
            var references = new ArrayList<RelicStackReference>();

            visitSlots(player, (reference, stack) -> {
                if (stack != null && stack.getItem() instanceof IRelicItem)
                    references.add(reference);
            });

            return references;
        };
    }
}
