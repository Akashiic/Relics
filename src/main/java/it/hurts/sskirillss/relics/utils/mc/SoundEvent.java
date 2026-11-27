package it.hurts.sskirillss.relics.utils.mc;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/**
 * A named sound ({@code domain:path} as in sounds.json). {@link #get()} keeps upstream
 * {@code RelicsSounds.X.get()} call sites intact.
 */
public final class SoundEvent {
    private final String name;

    public SoundEvent(String domain, String path) {
        this.name = domain + ":" + path;
    }

    public SoundEvent get() {
        return this;
    }

    public String getName() {
        return name;
    }

    /**
     * Plays at a position for everyone nearby (server) or locally (client).
     */
    public void play(World world, double x, double y, double z, float volume, float pitch) {
        world.playSoundEffect(x, y, z, name, volume, pitch);
    }

    /**
     * Modern {@code level.playSound(except, ...)}: with an excluded player 1.7.10 can only play at that
     * player's own position ({@code World#playSoundToNearExcept}); the given coordinates are then ignored.
     */
    public void playAt(World world, EntityPlayer except, double x, double y, double z, float volume, float pitch) {
        if (except == null) {
            play(world, x, y, z, volume, pitch);

            return;
        }

        world.playSoundToNearExcept(except, name, volume, pitch);
    }

    public void playAt(Entity entity, float volume, float pitch) {
        entity.worldObj.playSoundAtEntity(entity, name, volume, pitch);
    }

    @Override
    public String toString() {
        return name;
    }
}
