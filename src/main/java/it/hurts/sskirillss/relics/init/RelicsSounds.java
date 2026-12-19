package it.hurts.sskirillss.relics.init;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.utils.mc.SoundEvent;

/**
 * Relics sounds ({@code relics:<name>}, declared in assets/relics/sounds.json).
 */
public class RelicsSounds {
    public static final SoundEvent RICOCHET = new SoundEvent(Relics.MODID, "ricochet");
    public static final SoundEvent THROW = new SoundEvent(Relics.MODID, "throw");
    public static final SoundEvent ARROW_RAIN = new SoundEvent(Relics.MODID, "arrow_rain");
    public static final SoundEvent SPURT = new SoundEvent(Relics.MODID, "spurt");
    public static final SoundEvent POWERED_ARROW = new SoundEvent(Relics.MODID, "powered_arrow");
    public static final SoundEvent LEAP = new SoundEvent(Relics.MODID, "leap");
    public static final SoundEvent SPRING_BOING = new SoundEvent(Relics.MODID, "spring_boing");
    public static final SoundEvent FALLING_STAR_FALL = new SoundEvent(Relics.MODID, "falling_star_fall");
    public static final SoundEvent TABLE_UPGRADE = new SoundEvent(Relics.MODID, "table_upgrade");
    public static final SoundEvent TABLE_REROLL = new SoundEvent(Relics.MODID, "table_reroll");
    public static final SoundEvent TABLE_RESET = new SoundEvent(Relics.MODID, "table_reset");
    public static final SoundEvent ABILITY_LOCKED = new SoundEvent(Relics.MODID, "ability_locked");
    public static final SoundEvent ABILITY_COOLDOWN = new SoundEvent(Relics.MODID, "ability_cooldown");
    public static final SoundEvent ABILITY_CAST = new SoundEvent(Relics.MODID, "ability_cast");
    public static final SoundEvent CONNECT_STARS = new SoundEvent(Relics.MODID, "connect_stars");
    public static final SoundEvent DISCONNECT_STARS = new SoundEvent(Relics.MODID, "disconnect_stars");
    public static final SoundEvent FINISH_RESEARCH = new SoundEvent(Relics.MODID, "finish_research");
    public static final SoundEvent LOGO_INFLATE = new SoundEvent(Relics.MODID, "logo_inflate");
    public static final SoundEvent LOGO_EXPLOSION = new SoundEvent(Relics.MODID, "logo_explosion");
    public static final SoundEvent SHIELD_OF_RETALIATION_DEFLECT = new SoundEvent(Relics.MODID, "shield_of_retaliation_deflect");
    public static final SoundEvent SHIELD_OF_RETALIATION_PROJECTILE = new SoundEvent(Relics.MODID, "shield_of_retaliation_projectile");
    public static final SoundEvent SHIELD_OF_RETALIATION_RELEASE = new SoundEvent(Relics.MODID, "shield_of_retaliation_release");

    public static void register() {
        // Sounds are resolved by name; nothing to register on 1.7.10.
    }
}
