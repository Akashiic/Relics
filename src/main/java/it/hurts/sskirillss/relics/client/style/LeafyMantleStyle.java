package it.hurts.sskirillss.relics.client.style;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.client.style.base.RelicStyle;
import it.hurts.sskirillss.relics.octolib.util.OctoColor;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;



public class LeafyMantleStyle extends RelicStyle {
    @Override
    public OctoColor getTopTooltipBorderColor(EntityLivingBase entity, ItemStack stack) {
        return new OctoColor(0xff4e7a34);
    }

    @Override
    public OctoColor getBottomTooltipBorderColor(EntityLivingBase entity, ItemStack stack) {
        return new OctoColor(0xff34502f);
    }

    @Override
    public OctoColor getTopTooltipBackgroundColor(EntityLivingBase entity, ItemStack stack) {
        return new OctoColor(0xf00a1007);
    }

    @Override
    public OctoColor getBottomTooltipBackgroundColor(EntityLivingBase entity, ItemStack stack) {
        return new OctoColor(0xf0131406);
    }

    @Override
    public List<OctoColor> getItemNameColors(EntityLivingBase entity, ItemStack stack) {
        return Arrays.asList(new OctoColor(0xFF0d9c2f), new OctoColor(0xFF9ad931));
    }
}