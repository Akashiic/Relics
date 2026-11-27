package it.hurts.sskirillss.relics.api.relics;

import it.hurts.sskirillss.relics.utils.ItemUtils;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;

public interface IDocsEntry {
    @Nullable
    default String getURI(EntityLivingBase entity, ItemStack stack) {
        var key = ItemUtils.getId(stack.getItem());

        return "https://shatterbyte.com/docs/mods/" + key.getResourceDomain() + "/relics/" + key.getResourcePath() + "/";
    }
}
