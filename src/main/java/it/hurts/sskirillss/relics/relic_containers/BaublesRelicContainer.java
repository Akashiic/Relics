package it.hurts.sskirillss.relics.relic_containers;

import baubles.api.BaublesApi;
import it.hurts.sskirillss.relics.api.relic_containers.RelicContainer;
import it.hurts.sskirillss.relics.api.relic_containers.RelicStackReference;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Relics worn in Baubles Expanded slots (replaces the upstream Curios container). Players only.
 */
public class BaublesRelicContainer extends RelicContainer {
    @Override
    public Function<EntityLivingBase, List<ItemStack>> gatherRelics() {
        return entity -> {
            List<ItemStack> relics = new ArrayList<>();

            if (!(entity instanceof EntityPlayer player))
                return relics;

            var baubles = BaublesApi.getBaubles(player);

            if (baubles == null)
                return relics;

            for (int slot = 0; slot < baubles.getSizeInventory(); slot++) {
                var stack = baubles.getStackInSlot(slot);

                if (stack != null && stack.getItem() instanceof IRelicItem)
                    relics.add(stack);
            }

            return relics;
        };
    }

    @Override
    public Function<EntityPlayer, List<RelicStackReference>> gatherRelicReferences() {
        return player -> {
            List<RelicStackReference> references = new ArrayList<>();
            var baubles = BaublesApi.getBaubles(player);

            if (baubles == null)
                return references;

            for (int slot = 0; slot < baubles.getSizeInventory(); slot++) {
                var stack = baubles.getStackInSlot(slot);

                if (stack != null && stack.getItem() instanceof IRelicItem)
                    references.add(new BaublesRelicStackReference(slot));
            }

            return references;
        };
    }
}
