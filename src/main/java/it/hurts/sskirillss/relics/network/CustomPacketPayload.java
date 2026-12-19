package it.hurts.sskirillss.relics.network;

import net.minecraft.util.ResourceLocation;

/**
 * Upstream-shaped packet payload. Implementations declare a {@code TYPE}, a {@code STREAM_CODEC}
 * and a {@code handle(IPayloadContext)} method, and are registered in {@link NetworkHandler}.
 */
public interface CustomPacketPayload {
    Type<? extends CustomPacketPayload> type();

    record Type<T extends CustomPacketPayload>(ResourceLocation id) {
    }
}
