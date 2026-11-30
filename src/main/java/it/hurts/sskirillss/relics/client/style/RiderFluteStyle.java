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



public class RiderFluteStyle extends RelicStyle {
    @Override
    public OctoColor getTopTooltipBorderColor(EntityLivingBase entity, ItemStack stack) {
        return new OctoColor(0xffd36f22);
    }

    @Override
    public OctoColor getBottomTooltipBorderColor(EntityLivingBase entity, ItemStack stack) {
        return new OctoColor(0xffb84005);
    }

    @Override
    public OctoColor getTopTooltipBackgroundColor(EntityLivingBase entity, ItemStack stack) {
        return new OctoColor(0xf0320c03);
    }

    @Override
    public OctoColor getBottomTooltipBackgroundColor(EntityLivingBase entity, ItemStack stack) {
        return new OctoColor(0xf01d0503);
    }

    @Override
    public List<OctoColor> getItemNameColors(EntityLivingBase entity, ItemStack stack) {
        return Arrays.asList(new OctoColor(0xFFf8a432), new OctoColor(0xFFe63604));
    }
}