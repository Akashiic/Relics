package it.hurts.sskirillss.relics.misc.codec;

@FunctionalInterface
public interface StreamDecoder<B, V> {
    V decode(B buf);
}
