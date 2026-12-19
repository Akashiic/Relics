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



public class ChorusStaffStyle extends RelicStyle {
    @Override
    public OctoColor getTopTooltipBorderColor(EntityLivingBase entity, ItemStack stack) {
        return new OctoColor(0xff3c1230);
    }

    @Override
    public OctoColor getBottomTooltipBorderColor(EntityLivingBase entity, ItemStack stack) {
        return new OctoColor(0xff544d20);
    }

    @Override
    public OctoColor getTopTooltipBackgroundColor(EntityLivingBase entity, ItemStack stack) {
        return new OctoColor(0xf0190312);
    }

    @Override
    public OctoColor getBottomTooltipBackgroundColor(EntityLivingBase entity, ItemStack stack) {
        return new OctoColor(0xf0130c01);
    }

    @Override
    public List<OctoColor> getItemNameColors(EntityLivingBase entity, ItemStack stack) {
        return Arrays.asList(new OctoColor(0xFFb345cb), new OctoColor(0xFFe4eb64));
    }
}