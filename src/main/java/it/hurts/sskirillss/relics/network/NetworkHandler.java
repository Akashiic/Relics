package it.hurts.sskirillss.relics.network;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLEventChannel;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.internal.FMLProxyPacket;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.world.WorldServer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/**
 * Single FML channel carrying all Relics payloads: {@code [varint id][payload bytes]}.
 * Payload ids follow registration order, which is identical on both sides.
 */
public final class NetworkHandler {
    public static final String CHANNEL = Relics.MODID;

    private static final List<Registration<?>> BY_ID = new ArrayList<>();
    private static final Map<CustomPacketPayload.Type<?>, Registration<?>> BY_TYPE = new HashMap<>();

    private static FMLEventChannel channel;
    private static Supplier<EntityPlayer> clientPlayer = () -> null;

    private NetworkHandler() {
    }

    public static void init() {
        channel = NetworkRegistry.INSTANCE.newEventDrivenChannel(CHANNEL);
        channel.register(new NetworkHandler.Events());

        RelicsPayloads.register();
    }

    /**
     * Installed by the client proxy, so common code never references client classes.
     */
    public static void setClientPlayerSupplier(Supplier<EntityPlayer> supplier) {
        clientPlayer = supplier;
    }

    public static <T extends CustomPacketPayload> void playToClient(CustomPacketPayload.Type<T> type, StreamCodec<? super ByteBuf, T> codec, BiConsumer<T, IPayloadContext> handler) {
        register(type, codec, handler, Side.CLIENT);
    }

    public static <T extends CustomPacketPayload> void playToServer(CustomPacketPayload.Type<T> type, StreamCodec<? super ByteBuf, T> codec, BiConsumer<T, IPayloadContext> handler) {
        register(type, codec, handler, Side.SERVER);
    }

    private static <T extends CustomPacketPayload> void register(CustomPacketPayload.Type<T> type, StreamCodec<? super ByteBuf, T> codec, BiConsumer<T, IPayloadContext> handler, Side receiver) {
        if (BY_TYPE.containsKey(type))
            throw new IllegalStateException("Duplicate payload " + type.id());

        var registration = new Registration<>(BY_ID.size(), type, codec, handler, receiver);

        BY_ID.add(registration);
        BY_TYPE.put(type, registration);
    }

    @SuppressWarnings("unchecked")
    private static <T extends CustomPacketPayload> FMLProxyPacket encode(T message) {
        var registration = (Registration<T>) BY_TYPE.get(message.type());

        if (registration == null)
            throw new IllegalArgumentException("Unregistered payload " + message.type().id());

        ByteBuf buf = Unpooled.buffer();

        ByteBufUtils.writeVarInt(buf, registration.id, 5);
        registration.codec.encode(buf, message);

        return new FMLProxyPacket(buf, CHANNEL);
    }

    public static <MSG extends CustomPacketPayload> void sendToServer(MSG message) {
        channel.sendToServer(encode(message));
    }

    public static <MSG extends CustomPacketPayload> void sendToClient(MSG message, EntityPlayerMP player) {
        channel.sendTo(encode(message), player);
    }

    public static <MSG extends CustomPacketPayload> void sendToAll(MSG message) {
        channel.sendToAll(encode(message));
    }

    public static <MSG extends CustomPacketPayload> void sendToClientsTrackingEntity(MSG message, Entity entity) {
        if (entity.worldObj instanceof WorldServer world)
            world.getEntityTracker().func_151247_a(entity, encode(message));
    }

    public static <MSG extends CustomPacketPayload> void sendToClientsTrackingEntityAndSelf(MSG message, Entity entity) {
        if (entity.worldObj instanceof WorldServer world)
            world.getEntityTracker().func_151248_b(entity, encode(message));
    }

    /**
     * Modern {@code sendToPlayersTrackingChunk}: everyone close enough to see the chunk.
     */
    public static <MSG extends CustomPacketPayload> void sendToClientsTrackingChunk(MSG message, net.minecraft.world.WorldServer world, it.hurts.sskirillss.relics.utils.mc.ChunkPos chunk) {
        // A column, not a sphere: sendToAllAround measures in 3D from y 128, which left out players deep underground or
        // high up who still had the chunk loaded.
        int view = net.minecraft.server.MinecraftServer.getServer().getConfigurationManager().getViewDistance() + 1;

        for (var entry : world.playerEntities) {
            if (!(entry instanceof EntityPlayerMP player))
                continue;

            if (Math.abs(((int) Math.floor(player.posX) >> 4) - chunk.x()) > view || Math.abs(((int) Math.floor(player.posZ) >> 4) - chunk.z()) > view)
                continue;

            channel.sendTo(encode(message), player);
        }
    }

    public static <MSG extends CustomPacketPayload> void sendToAllAround(MSG message, int dimension, double x, double y, double z, double range) {
        channel.sendToAllAround(encode(message), new NetworkRegistry.TargetPoint(dimension, x, y, z, range));
    }

    private static void receive(ByteBuf buf, Side side, EntityPlayer player) {
        var id = ByteBufUtils.readVarInt(buf, 5);

        if (id < 0 || id >= BY_ID.size()) {
            Relics.LOGGER.warn("Received unknown Relics payload id {} on {}", id, side);

            return;
        }

        BY_ID.get(id).handle(buf, side, player);
    }

    private record Registration<T extends CustomPacketPayload>(int id, CustomPacketPayload.Type<T> type,
                                                               StreamCodec<? super ByteBuf, T> codec,
                                                               BiConsumer<T, IPayloadContext> handler, Side receiver) {
        void handle(ByteBuf buf, Side side, EntityPlayer player) {
            if (side != receiver) {
                Relics.LOGGER.warn("Dropping payload {} received on the wrong side ({})", type.id(), side);

                return;
            }

            final T message = codec.decode(buf);

            var context = new IPayloadContext() {
                @Override
                public EntityPlayer player() {
                    return player;
                }

                @Override
                public Side side() {
                    return side;
                }

                @Override
                public void enqueueWork(Runnable task) {
                    MainThreadExecutor.submit(side, task);
                }
            };

            handler.accept(message, context);
        }
    }

    public static class Events {
        @SubscribeEvent
        public void onServerPacket(FMLNetworkEvent.ServerCustomPacketEvent event) {
            var player = ((NetHandlerPlayServer) event.handler).playerEntity;

            receive(event.packet.payload(), Side.SERVER, player);
        }

        @SubscribeEvent
        public void onClientPacket(FMLNetworkEvent.ClientCustomPacketEvent event) {
            receive(event.packet.payload(), Side.CLIENT, clientPlayer.get());
        }
    }
}
