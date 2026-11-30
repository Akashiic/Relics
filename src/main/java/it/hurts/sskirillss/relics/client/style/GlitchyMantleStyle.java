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



public class GlitchyMantleStyle extends RelicStyle {
    @Override
    public OctoColor getTopTooltipBorderColor(EntityLivingBase entity, ItemStack stack) {
        return new OctoColor(0xff334152);
    }

    @Override
    public OctoColor getBottomTooltipBorderColor(EntityLivingBase entity, ItemStack stack) {
        return new OctoColor(0xff17222f);
    }

    @Override
    public OctoColor getTopTooltipBackgroundColor(EntityLivingBase entity, ItemStack stack) {
        return new OctoColor(0xf009150a);
    }

    @Override
    public OctoColor getBottomTooltipBackgroundColor(EntityLivingBase entity, ItemStack stack) {
        return new OctoColor(0xf0060708);
    }

    @Override
    public List<OctoColor> getItemNameColors(EntityLivingBase entity, ItemStack stack) {
        return Arrays.asList(new OctoColor(0xFF7bf20b), new OctoColor(0xFF488f05));
    }
}