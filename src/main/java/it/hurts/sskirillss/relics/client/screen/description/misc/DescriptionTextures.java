package it.hurts.sskirillss.relics.client.screen.description.misc;

import it.hurts.sskirillss.relics.utils.ItemUtils;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class DescriptionTextures {
    public static final ResourceLocation PLATE_BACKGROUND = new ResourceLocation(Relics.MODID, "textures/gui/description/general/plate_background.png");
    public static final ResourceLocation PLATE_OUTLINE = new ResourceLocation(Relics.MODID, "textures/gui/description/general/plate_outline.png");

    public static final ResourceLocation SPACE_BACKGROUND = new ResourceLocation(Relics.MODID, "textures/gui/description/general/background.png");

    public static final ResourceLocation TOP_BACKGROUND = new ResourceLocation(Relics.MODID, "textures/gui/description/general/top_background.png");
    public static final ResourceLocation BOTTOM_BACKGROUND = new ResourceLocation(Relics.MODID, "textures/gui/description/general/bottom_background.png");

    public static final ResourceLocation ACTION_BUTTON_OUTLINE = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/action_button_outline.png");
    public static final ResourceLocation STAT_DELIMITER = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/stat_delimiter.png");

    public static final ResourceLocation TAB = new ResourceLocation(Relics.MODID, "textures/gui/description/general/bookmarks/tab.png");
    public static final ResourceLocation TAB_OUTLINE = new ResourceLocation(Relics.MODID, "textures/gui/description/general/bookmarks/tab_outline.png");
    public static final ResourceLocation PAGE = new ResourceLocation(Relics.MODID, "textures/gui/description/general/bookmarks/page.png");
    public static final ResourceLocation PAGE_OUTLINE = new ResourceLocation(Relics.MODID, "textures/gui/description/general/bookmarks/page_outline.png");

    public static final ResourceLocation BIG_STAR_HOLE = new ResourceLocation(Relics.MODID, "textures/gui/description/general/big_star_hole.png");
    public static final ResourceLocation BIG_STAR_ACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/general/big_star_active.png");
    public static final ResourceLocation BIG_STAR_INACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/general/big_star_inactive.png");

    public static final ResourceLocation ABILITY_SMALL_CARD_LOCK_BACKGROUND = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/small_card_lock_background.png");
    public static final ResourceLocation ABILITY_SMALL_CARD_RESEARCH_BACKGROUND = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/small_card_research_background.png");
    public static final ResourceLocation ABILITY_SMALL_CARD_FRAME_ACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/small_card_frame_active.png");
    public static final ResourceLocation ABILITY_SMALL_CARD_FRAME_INACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/small_card_frame_inactive.png");
    public static final ResourceLocation ABILITY_SMALL_CARD_FRAME_LOCKED_ACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/small_card_frame_locked_active.png");
    public static final ResourceLocation ABILITY_SMALL_CARD_FRAME_LOCKED_INACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/small_card_frame_locked_inactive.png");
    public static final ResourceLocation ABILITY_SMALL_CARD_FRAME_SELECTION = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/small_card_frame_selection.png");
    public static final ResourceLocation ABILITY_SMALL_CARD_LEVEL_SLUG_ACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/small_card_frame_level_slug_active.png");
    public static final ResourceLocation ABILITY_SMALL_CARD_LEVEL_SLUG_INACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/small_card_frame_level_slug_inactive.png");
    public static final ResourceLocation ABILITY_SMALL_CARD_PROGRESS_SLUG_ACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/small_card_frame_progress_slug_active.png");
    public static final ResourceLocation ABILITY_SMALL_CARD_PROGRESS_SLUG_INACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/small_card_frame_progress_slug_inactive.png");
    public static final ResourceLocation ABILITY_SMALL_CARD_QUALITY_SLUG_ACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/small_card_frame_quality_slug_active.png");
    public static final ResourceLocation ABILITY_SMALL_CARD_QUALITY_SLUG_INACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/small_card_frame_quality_slug_inactive.png");

    public static final ResourceLocation SYNERGY_SMALL_CARD_LOCK_BACKGROUND = new ResourceLocation(Relics.MODID, "textures/gui/description/synergy/small_card_lock_background.png");
    public static final ResourceLocation SYNERGY_SMALL_CARD_FRAME_ACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/synergy/small_card_frame_active.png");
    public static final ResourceLocation SYNERGY_SMALL_CARD_FRAME_INACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/synergy/small_card_frame_inactive.png");
    public static final ResourceLocation SYNERGY_SMALL_CARD_FRAME_SELECTION = new ResourceLocation(Relics.MODID, "textures/gui/description/synergy/small_card_frame_selection.png");

    public static final ResourceLocation RESEARCH_BACKGROUND = new ResourceLocation(Relics.MODID, "textures/gui/description/research/research_background.png");
    public static final ResourceLocation RESEARCH_FOG = new ResourceLocation(Relics.MODID, "textures/gui/description/research/research_fog.png");

    public static final ResourceLocation BIG_CARD_BACKGROUND = new ResourceLocation(Relics.MODID, "textures/gui/description/general/big_card_background.png");
    public static final ResourceLocation BIG_CARD_FRAME_ACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/general/big_card_frame_active.png");
    public static final ResourceLocation BIG_CARD_FRAME_INACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/general/big_card_frame_inactive.png");
    public static final ResourceLocation BIG_CARD_LEVEL_SLUG_ACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/general/big_card_frame_level_slug_active.png");
    public static final ResourceLocation BIG_CARD_LEVEL_SLUG_INACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/general/big_card_frame_level_slug_inactive.png");

    public static final ResourceLocation ABILITY_CHAINS_INACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/chains_inactive.png");

    public static final ResourceLocation SMALL_STAR_HOLE = new ResourceLocation(Relics.MODID, "textures/gui/description/general/small_star_hole.png");
    public static final ResourceLocation SMALL_STAR_ACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/general/small_star_active.png");
    public static final ResourceLocation SMALL_STAR_INACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/general/small_star_inactive.png");

    public static final ResourceLocation PAGE_ARROW_UP = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/page_arrow_up.png");
    public static final ResourceLocation PAGE_ARROW_DOWN = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/page_arrow_down.png");
    public static final ResourceLocation PAGE_COUNTER = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/page_counter.png");

    public static final ResourceLocation LOCK_INACTIVE = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/icons/lock_inactive.png");
    public static final ResourceLocation RESEARCH = new ResourceLocation(Relics.MODID, "textures/gui/description/ability/icons/research.png");

    public static final ResourceLocation RELIC_EXPERIENCE_BACKGROUND = new ResourceLocation(Relics.MODID, "textures/gui/description/relic/relic_experience_background.png");
    public static final ResourceLocation RELIC_EXPERIENCE_FILLER = new ResourceLocation(Relics.MODID, "textures/gui/description/relic/relic_experience_filler.png");
    public static final ResourceLocation RELIC_EXPERIENCE_OUTLINE = new ResourceLocation(Relics.MODID, "textures/gui/description/relic/relic_experience_outline.png");

    public static final ResourceLocation PLATE_PLAYER_EXPERIENCE_BACKGROUND = new ResourceLocation(Relics.MODID, "textures/gui/description/general/plate_player_experience_background.png");
    public static final ResourceLocation PLATE_PLAYER_EXPERIENCE_FILLER = new ResourceLocation(Relics.MODID, "textures/gui/description/general/plate_player_experience_filler.png");

    public static final ResourceLocation LOGO = new ResourceLocation(Relics.MODID, "textures/gui/description/general/logo.png");

    public static final ResourceLocation HINT_BACKGROUND = new ResourceLocation(Relics.MODID, "textures/gui/description/research/hint_background.png");
    public static final ResourceLocation HINT_OUTLINE = new ResourceLocation(Relics.MODID, "textures/gui/description/research/hint_outline.png");

    public static final ResourceLocation TIP_BACKGROUND = new ResourceLocation(Relics.MODID, "textures/gui/description/research/tip_background.png");
    public static final ResourceLocation TIP_OUTLINE = new ResourceLocation(Relics.MODID, "textures/gui/description/research/tip_outline.png");

    public static final ResourceLocation BULB = new ResourceLocation(Relics.MODID, "textures/gui/description/research/bulb.png");
    public static final ResourceLocation BULB_BROKEN = new ResourceLocation(Relics.MODID, "textures/gui/description/research/bulb_broken.png");
    public static final ResourceLocation BULB_GLOWING = new ResourceLocation(Relics.MODID, "textures/gui/description/research/bulb_glowing.png");
    public static final ResourceLocation BULB_BURNING = new ResourceLocation(Relics.MODID, "textures/gui/description/research/bulb_burning.png");

    private static final ResourceLocation SMALL_CARD_MISSING = new ResourceLocation(Relics.MODID, "textures/abilities/missing.png");

    @SideOnly(Side.CLIENT)
    public static ResourceLocation getAbilityCardTexture(ItemStack stack, String ability) {
        var item = stack.getItem();

        if (!(item instanceof IRelicItem relic))
            return SMALL_CARD_MISSING;

        var minecraft = Minecraft.getMinecraft();

        var texture = new ResourceLocation(Relics.MODID, "textures/abilities/" + ItemUtils.getId(item).getResourcePath() + "/" + relic.getRelicData(minecraft.thePlayer, stack).getAbilitiesData().getAbilityData(ability).getTemplate().getIcon().apply(minecraft.thePlayer, stack, ability) + ".png");

        return exists(texture) ? texture : SMALL_CARD_MISSING;
    }

    @SideOnly(Side.CLIENT)
    public static ResourceLocation getSynergyCardTexture(ItemStack stack, String ability) {
        var item = stack.getItem();

        if (!(item instanceof IRelicItem relic))
            return SMALL_CARD_MISSING;

        var minecraft = Minecraft.getMinecraft();

        var texture = new ResourceLocation(Relics.MODID, "textures/synergies/" + ItemUtils.getId(item).getResourcePath() + "/" + relic.getRelicData(minecraft.thePlayer, stack).getAbilitiesData().getSynergyData(ability).getTemplate().getIcon().apply(minecraft.thePlayer, stack, ability) + ".png");

        return exists(texture) ? texture : SMALL_CARD_MISSING;
    }

    private static final java.util.Map<ResourceLocation, Boolean> EXISTS = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * 1.7.10 resource lookups throw when a file is missing; ask once per texture and remember the answer.
     */
    @SideOnly(Side.CLIENT)
    private static boolean exists(ResourceLocation texture) {
        return EXISTS.computeIfAbsent(texture, key -> {
            try {
                Minecraft.getMinecraft().getResourceManager().getResource(key);

                return true;
            } catch (java.io.IOException e) {
                return false;
            }
        });
    }
}
