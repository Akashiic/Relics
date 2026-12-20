package it.hurts.sskirillss.relics.client.style.base;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.octolib.util.OctoColor;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;



public class RelicStyle {
    @Nullable
    public OctoColor getTopTooltipBorderColor(EntityLivingBase entity, ItemStack stack) {
        return null;
    }

    @Nullable
    public OctoColor getBottomTooltipBorderColor(EntityLivingBase entity, ItemStack stack) {
        return null;
    }

    @Nullable
    public OctoColor getTopTooltipBackgroundColor(EntityLivingBase entity, ItemStack stack) {
        return null;
    }

    @Nullable
    public OctoColor getBottomTooltipBackgroundColor(EntityLivingBase entity, ItemStack stack) {
        return null;
    }

    public List<OctoColor> getItemNameColors(EntityLivingBase entity, ItemStack stack) {
        return new ArrayList<>();
    }

    @Nullable
    public List<OctoColor> getAuraColors(EntityLivingBase entity, ItemStack stack) {
        return null;
    }

    public List<OctoColor> getFlawlessAuraColors(EntityLivingBase entity, ItemStack stack) {
        return List.of(new OctoColor(0xffff6410), new OctoColor(0xffffbe13), new OctoColor(0xfffff6a3));
    }

    @Nullable
    public ResourceLocation getTooltipFrameTexture(EntityLivingBase entity, ItemStack stack) {
        return new ResourceLocation(Relics.MODID, "textures/gui/tooltip/frame/" + itemPath(stack) + "/frame.png");
    }

    @Nullable
    public ResourceLocation getTooltipStarTexture(EntityLivingBase entity, ItemStack stack) {
        return new ResourceLocation(Relics.MODID, "textures/gui/tooltip/frame/" + itemPath(stack) + "/star.png");
    }

    @Nullable
    public OctoColor getFlawlessStartColor(EntityLivingBase entity, ItemStack stack) {
        return new OctoColor(0xFFFFFF00);
    }

    @Nullable
    public OctoColor getFlawlessEndColor(EntityLivingBase entity, ItemStack stack) {
        return new OctoColor(0x00FF0000);
    }

    /** The item's registry path ({@code chorus_staff} for {@code relics:chorus_staff}). */
    protected static String itemPath(ItemStack stack) {
        var name = String.valueOf(Item.itemRegistry.getNameForObject(stack.getItem()));

        return name.substring(name.indexOf(':') + 1);
    }
}
