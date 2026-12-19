package it.hurts.sskirillss.relics.client.compat;

import it.hurts.sskirillss.relics.utils.mc.SoundEvent;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;

/**
 * Modern {@code SimpleSoundInstance.forUI(...)} factories (non-positional sounds).
 */
public final class SimpleSoundInstance {
    private SimpleSoundInstance() {
    }

    public static ISound forUI(String sound, float pitch) {
        return forUI(sound, pitch, 0.25F);
    }

    public static ISound forUI(String sound, float pitch, float volume) {
        return new UiSound(new ResourceLocation(sound), volume, pitch);
    }

    public static ISound forUI(SoundEvent sound, float pitch) {
        return forUI(sound.getName(), pitch);
    }

    public static ISound forUI(SoundEvent sound, float pitch, float volume) {
        return forUI(sound.getName(), pitch, volume);
    }

    private static final class UiSound extends PositionedSoundRecord {
        UiSound(ResourceLocation sound, float volume, float pitch) {
            super(sound, volume, pitch, 0F, 0F, 0F);

            this.field_147666_i = ISound.AttenuationType.NONE;
        }
    }
}
