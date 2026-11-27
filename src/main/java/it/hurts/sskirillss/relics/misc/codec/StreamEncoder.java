package it.hurts.sskirillss.relics.misc.codec;

@FunctionalInterface
public interface StreamEncoder<B, V> {
    void encode(B buf, V value);
}
