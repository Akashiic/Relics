package it.hurts.sskirillss.relics.utils.mc;

import cpw.mods.fml.common.FMLCommonHandler;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.S2CSpawnParticles;
import it.hurts.sskirillss.relics.particles.ParticleOptions;
import it.hurts.sskirillss.relics.particles.VanillaParticleOptions;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.function.Consumer;

/**
 * Particle spawning (modern {@code level.addParticle} / {@code serverLevel.sendParticles}).
 */
public final class Particles {
    private static final double SEND_RANGE_SQR = 64D * 64D;

    /**
     * Installed by the client proxy: adds an {@code EntityFX} to the effect renderer.
     */
    private static Consumer<Object> clientSink = particle -> {
    };

    private Particles() {
    }

    public static void setClientSink(Consumer<Object> sink) {
        clientSink = sink;
    }

    /**
     * Modern {@code addParticle(options, force, ...)}: 1.7.10 has no distance override, so the same as {@link #add}.
     */
    public static <T extends ParticleOptions> void add(World world, T options, boolean force, double x, double y, double z, double vx, double vy, double vz) {
        add(world, options, x, y, z, vx, vy, vz);
    }

    /**
     * Spawns one particle locally. Does nothing on the server (use {@link #send}).
     */
    @SuppressWarnings("unchecked")
    public static <T extends ParticleOptions> void add(World world, T options, double x, double y, double z, double vx, double vy, double vz) {
        if (world == null || !world.isRemote || FMLCommonHandler.instance().getEffectiveSide().isServer())
            return;

        if (options instanceof VanillaParticleOptions vanilla) {
            world.spawnParticle(vanilla.name(), x, y, z, vx, vy, vz);

            return;
        }

        var type = (it.hurts.sskirillss.relics.particles.ParticleType<T>) options.getType();
        var factory = type.getFactory();

        if (factory == null)
            return;

        var particle = factory.create(options, world, x, y, z, vx, vy, vz);

        if (particle != null)
            clientSink.accept(particle);
    }

    /**
     * Server: sends particles to every player of the dimension within 64 blocks. Returns the number of receivers.
     */
    public static int send(WorldServer world, ParticleOptions options, double x, double y, double z, int count, double offsetX, double offsetY, double offsetZ, double speed) {
        var packet = new S2CSpawnParticles(options, x, y, z, count, offsetX, offsetY, offsetZ, speed);
        var receivers = 0;

        for (var entry : world.playerEntities) {
            if (!(entry instanceof EntityPlayerMP player))
                continue;

            if (player.getDistanceSq(x, y, z) > SEND_RANGE_SQR)
                continue;

            NetworkHandler.sendToClient(packet, player);

            receivers++;
        }

        return receivers;
    }

    /**
     * Modern {@code level.addParticle} that also works when called on the server side (sends instead).
     */
    public static void spawn(World world, ParticleOptions options, double x, double y, double z, double vx, double vy, double vz) {
        if (world instanceof WorldServer server)
            send(server, options, x, y, z, 0, vx, vy, vz, 1D);
        else
            add(world, options, x, y, z, vx, vy, vz);
    }
}
