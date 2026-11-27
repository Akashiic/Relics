package it.hurts.sskirillss.relics.client.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;

/**
 * Modern {@code SoundManager#play} over the 1.7.10 sound handler.
 */
public final class SoundManager {
    private static final SoundManager INSTANCE = new SoundManager();

    private SoundManager() {
    }

    public static SoundManager get() {
        return INSTANCE;
    }

    public void play(ISound sound) {
        Minecraft.getMinecraft().getSoundHandler().playSound(sound);
    }

    public void stop(ISound sound) {
        Minecraft.getMinecraft().getSoundHandler().stopSound(sound);
    }
}
