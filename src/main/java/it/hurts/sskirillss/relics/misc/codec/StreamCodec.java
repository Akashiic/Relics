package it.hurts.sskirillss.relics.misc.codec;

import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Network codec over a buffer type {@code B} (normally {@link io.netty.buffer.ByteBuf}).
 * Mirrors the modern {@code StreamCodec}, including the generated {@code composite} overloads (arity 1..17).
 */
public interface StreamCodec<B, V> extends StreamDecoder<B, V>, StreamEncoder<B, V> {
    static <B, V> StreamCodec<B, V> of(StreamEncoder<B, V> encoder, StreamDecoder<B, V> decoder) {
        return new StreamCodec<>() {
            @Override
            public V decode(B buf) {
                return decoder.decode(buf);
            }

            @Override
            public void encode(B buf, V value) {
                encoder.encode(buf, value);
            }
        };
    }

    static <B, V> StreamCodec<B, V> ofMember(BiConsumer<V, B> encoder, StreamDecoder<B, V> decoder) {
        return of((buf, value) -> encoder.accept(value, buf), decoder);
    }

    static <B, V> StreamCodec<B, V> unit(V value) {
        return of((buf, ignored) -> {
        }, buf -> value);
    }

    default <O> StreamCodec<B, O> map(Function<? super V, ? extends O> to, Function<? super O, ? extends V> from) {
        var self = this;

        return of((buf, value) -> self.encode(buf, from.apply(value)), buf -> to.apply(self.decode(buf)));
    }

    default <O> StreamCodec<B, O> dispatch(Function<? super O, ? extends V> keyGetter, Function<? super V, ? extends StreamCodec<? super B, ? extends O>> codecGetter) {
        var self = this;

        return new StreamCodec<>() {
            @Override
            @SuppressWarnings("unchecked")
            public O decode(B buf) {
                var key = self.decode(buf);

                return codecGetter.apply(key).decode(buf);
            }

            @Override
            @SuppressWarnings("unchecked")
            public void encode(B buf, O value) {
                var key = keyGetter.apply(value);

                self.encode(buf, key);

                ((StreamCodec<B, O>) codecGetter.apply(key)).encode(buf, value);
            }
        };
    }
    // <generated-composites>

    static <B, C, T1> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> codec1, final java.util.function.Function<C, T1> getter1,
            final java.util.function.Function<T1, C> factory
    ) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                T1 t1 = codec1.decode(buf);
                return factory.apply(t1);
            }

            @Override
            public void encode(B buf, C value) {
                codec1.encode(buf, getter1.apply(value));
            }
        };
    }

    static <B, C, T1, T2> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> codec1, final java.util.function.Function<C, T1> getter1,
            final StreamCodec<? super B, T2> codec2, final java.util.function.Function<C, T2> getter2,
            final java.util.function.BiFunction<T1, T2, C> factory
    ) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                T1 t1 = codec1.decode(buf);
                T2 t2 = codec2.decode(buf);
                return factory.apply(t1, t2);
            }

            @Override
            public void encode(B buf, C value) {
                codec1.encode(buf, getter1.apply(value));
                codec2.encode(buf, getter2.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> codec1, final java.util.function.Function<C, T1> getter1,
            final StreamCodec<? super B, T2> codec2, final java.util.function.Function<C, T2> getter2,
            final StreamCodec<? super B, T3> codec3, final java.util.function.Function<C, T3> getter3,
            final it.hurts.sskirillss.relics.misc.function.Function3<T1, T2, T3, C> factory
    ) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                T1 t1 = codec1.decode(buf);
                T2 t2 = codec2.decode(buf);
                T3 t3 = codec3.decode(buf);
                return factory.apply(t1, t2, t3);
            }

            @Override
            public void encode(B buf, C value) {
                codec1.encode(buf, getter1.apply(value));
                codec2.encode(buf, getter2.apply(value));
                codec3.encode(buf, getter3.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> codec1, final java.util.function.Function<C, T1> getter1,
            final StreamCodec<? super B, T2> codec2, final java.util.function.Function<C, T2> getter2,
            final StreamCodec<? super B, T3> codec3, final java.util.function.Function<C, T3> getter3,
            final StreamCodec<? super B, T4> codec4, final java.util.function.Function<C, T4> getter4,
            final it.hurts.sskirillss.relics.misc.function.Function4<T1, T2, T3, T4, C> factory
    ) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                T1 t1 = codec1.decode(buf);
                T2 t2 = codec2.decode(buf);
                T3 t3 = codec3.decode(buf);
                T4 t4 = codec4.decode(buf);
                return factory.apply(t1, t2, t3, t4);
            }

            @Override
            public void encode(B buf, C value) {
                codec1.encode(buf, getter1.apply(value));
                codec2.encode(buf, getter2.apply(value));
                codec3.encode(buf, getter3.apply(value));
                codec4.encode(buf, getter4.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> codec1, final java.util.function.Function<C, T1> getter1,
            final StreamCodec<? super B, T2> codec2, final java.util.function.Function<C, T2> getter2,
            final StreamCodec<? super B, T3> codec3, final java.util.function.Function<C, T3> getter3,
            final StreamCodec<? super B, T4> codec4, final java.util.function.Function<C, T4> getter4,
            final StreamCodec<? super B, T5> codec5, final java.util.function.Function<C, T5> getter5,
            final it.hurts.sskirillss.relics.misc.function.Function5<T1, T2, T3, T4, T5, C> factory
    ) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                T1 t1 = codec1.decode(buf);
                T2 t2 = codec2.decode(buf);
                T3 t3 = codec3.decode(buf);
                T4 t4 = codec4.decode(buf);
                T5 t5 = codec5.decode(buf);
                return factory.apply(t1, t2, t3, t4, t5);
            }

            @Override
            public void encode(B buf, C value) {
                codec1.encode(buf, getter1.apply(value));
                codec2.encode(buf, getter2.apply(value));
                codec3.encode(buf, getter3.apply(value));
                codec4.encode(buf, getter4.apply(value));
                codec5.encode(buf, getter5.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> codec1, final java.util.function.Function<C, T1> getter1,
            final StreamCodec<? super B, T2> codec2, final java.util.function.Function<C, T2> getter2,
            final StreamCodec<? super B, T3> codec3, final java.util.function.Function<C, T3> getter3,
            final StreamCodec<? super B, T4> codec4, final java.util.function.Function<C, T4> getter4,
            final StreamCodec<? super B, T5> codec5, final java.util.function.Function<C, T5> getter5,
            final StreamCodec<? super B, T6> codec6, final java.util.function.Function<C, T6> getter6,
            final it.hurts.sskirillss.relics.misc.function.Function6<T1, T2, T3, T4, T5, T6, C> factory
    ) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                T1 t1 = codec1.decode(buf);
                T2 t2 = codec2.decode(buf);
                T3 t3 = codec3.decode(buf);
                T4 t4 = codec4.decode(buf);
                T5 t5 = codec5.decode(buf);
                T6 t6 = codec6.decode(buf);
                return factory.apply(t1, t2, t3, t4, t5, t6);
            }

            @Override
            public void encode(B buf, C value) {
                codec1.encode(buf, getter1.apply(value));
                codec2.encode(buf, getter2.apply(value));
                codec3.encode(buf, getter3.apply(value));
                codec4.encode(buf, getter4.apply(value));
                codec5.encode(buf, getter5.apply(value));
                codec6.encode(buf, getter6.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> codec1, final java.util.function.Function<C, T1> getter1,
            final StreamCodec<? super B, T2> codec2, final java.util.function.Function<C, T2> getter2,
            final StreamCodec<? super B, T3> codec3, final java.util.function.Function<C, T3> getter3,
            final StreamCodec<? super B, T4> codec4, final java.util.function.Function<C, T4> getter4,
            final StreamCodec<? super B, T5> codec5, final java.util.function.Function<C, T5> getter5,
            final StreamCodec<? super B, T6> codec6, final java.util.function.Function<C, T6> getter6,
            final StreamCodec<? super B, T7> codec7, final java.util.function.Function<C, T7> getter7,
            final it.hurts.sskirillss.relics.misc.function.Function7<T1, T2, T3, T4, T5, T6, T7, C> factory
    ) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                T1 t1 = codec1.decode(buf);
                T2 t2 = codec2.decode(buf);
                T3 t3 = codec3.decode(buf);
                T4 t4 = codec4.decode(buf);
                T5 t5 = codec5.decode(buf);
                T6 t6 = codec6.decode(buf);
                T7 t7 = codec7.decode(buf);
                return factory.apply(t1, t2, t3, t4, t5, t6, t7);
            }

            @Override
            public void encode(B buf, C value) {
                codec1.encode(buf, getter1.apply(value));
                codec2.encode(buf, getter2.apply(value));
                codec3.encode(buf, getter3.apply(value));
                codec4.encode(buf, getter4.apply(value));
                codec5.encode(buf, getter5.apply(value));
                codec6.encode(buf, getter6.apply(value));
                codec7.encode(buf, getter7.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> codec1, final java.util.function.Function<C, T1> getter1,
            final StreamCodec<? super B, T2> codec2, final java.util.function.Function<C, T2> getter2,
            final StreamCodec<? super B, T3> codec3, final java.util.function.Function<C, T3> getter3,
            final StreamCodec<? super B, T4> codec4, final java.util.function.Function<C, T4> getter4,
            final StreamCodec<? super B, T5> codec5, final java.util.function.Function<C, T5> getter5,
            final StreamCodec<? super B, T6> codec6, final java.util.function.Function<C, T6> getter6,
            final StreamCodec<? super B, T7> codec7, final java.util.function.Function<C, T7> getter7,
            final StreamCodec<? super B, T8> codec8, final java.util.function.Function<C, T8> getter8,
            final it.hurts.sskirillss.relics.misc.function.Function8<T1, T2, T3, T4, T5, T6, T7, T8, C> factory
    ) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                T1 t1 = codec1.decode(buf);
                T2 t2 = codec2.decode(buf);
                T3 t3 = codec3.decode(buf);
                T4 t4 = codec4.decode(buf);
                T5 t5 = codec5.decode(buf);
                T6 t6 = codec6.decode(buf);
                T7 t7 = codec7.decode(buf);
                T8 t8 = codec8.decode(buf);
                return factory.apply(t1, t2, t3, t4, t5, t6, t7, t8);
            }

            @Override
            public void encode(B buf, C value) {
                codec1.encode(buf, getter1.apply(value));
                codec2.encode(buf, getter2.apply(value));
                codec3.encode(buf, getter3.apply(value));
                codec4.encode(buf, getter4.apply(value));
                codec5.encode(buf, getter5.apply(value));
                codec6.encode(buf, getter6.apply(value));
                codec7.encode(buf, getter7.apply(value));
                codec8.encode(buf, getter8.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> codec1, final java.util.function.Function<C, T1> getter1,
            final StreamCodec<? super B, T2> codec2, final java.util.function.Function<C, T2> getter2,
            final StreamCodec<? super B, T3> codec3, final java.util.function.Function<C, T3> getter3,
            final StreamCodec<? super B, T4> codec4, final java.util.function.Function<C, T4> getter4,
            final StreamCodec<? super B, T5> codec5, final java.util.function.Function<C, T5> getter5,
            final StreamCodec<? super B, T6> codec6, final java.util.function.Function<C, T6> getter6,
            final StreamCodec<? super B, T7> codec7, final java.util.function.Function<C, T7> getter7,
            final StreamCodec<? super B, T8> codec8, final java.util.function.Function<C, T8> getter8,
            final StreamCodec<? super B, T9> codec9, final java.util.function.Function<C, T9> getter9,
            final it.hurts.sskirillss.relics.misc.function.Function9<T1, T2, T3, T4, T5, T6, T7, T8, T9, C> factory
    ) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                T1 t1 = codec1.decode(buf);
                T2 t2 = codec2.decode(buf);
                T3 t3 = codec3.decode(buf);
                T4 t4 = codec4.decode(buf);
                T5 t5 = codec5.decode(buf);
                T6 t6 = codec6.decode(buf);
                T7 t7 = codec7.decode(buf);
                T8 t8 = codec8.decode(buf);
                T9 t9 = codec9.decode(buf);
                return factory.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9);
            }

            @Override
            public void encode(B buf, C value) {
                codec1.encode(buf, getter1.apply(value));
                codec2.encode(buf, getter2.apply(value));
                codec3.encode(buf, getter3.apply(value));
                codec4.encode(buf, getter4.apply(value));
                codec5.encode(buf, getter5.apply(value));
                codec6.encode(buf, getter6.apply(value));
                codec7.encode(buf, getter7.apply(value));
                codec8.encode(buf, getter8.apply(value));
                codec9.encode(buf, getter9.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> codec1, final java.util.function.Function<C, T1> getter1,
            final StreamCodec<? super B, T2> codec2, final java.util.function.Function<C, T2> getter2,
            final StreamCodec<? super B, T3> codec3, final java.util.function.Function<C, T3> getter3,
            final StreamCodec<? super B, T4> codec4, final java.util.function.Function<C, T4> getter4,
            final StreamCodec<? super B, T5> codec5, final java.util.function.Function<C, T5> getter5,
            final StreamCodec<? super B, T6> codec6, final java.util.function.Function<C, T6> getter6,
            final StreamCodec<? super B, T7> codec7, final java.util.function.Function<C, T7> getter7,
            final StreamCodec<? super B, T8> codec8, final java.util.function.Function<C, T8> getter8,
            final StreamCodec<? super B, T9> codec9, final java.util.function.Function<C, T9> getter9,
            final StreamCodec<? super B, T10> codec10, final java.util.function.Function<C, T10> getter10,
            final it.hurts.sskirillss.relics.misc.function.Function10<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, C> factory
    ) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                T1 t1 = codec1.decode(buf);
                T2 t2 = codec2.decode(buf);
                T3 t3 = codec3.decode(buf);
                T4 t4 = codec4.decode(buf);
                T5 t5 = codec5.decode(buf);
                T6 t6 = codec6.decode(buf);
                T7 t7 = codec7.decode(buf);
                T8 t8 = codec8.decode(buf);
                T9 t9 = codec9.decode(buf);
                T10 t10 = codec10.decode(buf);
                return factory.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10);
            }

            @Override
            public void encode(B buf, C value) {
                codec1.encode(buf, getter1.apply(value));
                codec2.encode(buf, getter2.apply(value));
                codec3.encode(buf, getter3.apply(value));
                codec4.encode(buf, getter4.apply(value));
                codec5.encode(buf, getter5.apply(value));
                codec6.encode(buf, getter6.apply(value));
                codec7.encode(buf, getter7.apply(value));
                codec8.encode(buf, getter8.apply(value));
                codec9.encode(buf, getter9.apply(value));
                codec10.encode(buf, getter10.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> codec1, final java.util.function.Function<C, T1> getter1,
            final StreamCodec<? super B, T2> codec2, final java.util.function.Function<C, T2> getter2,
            final StreamCodec<? super B, T3> codec3, final java.util.function.Function<C, T3> getter3,
            final StreamCodec<? super B, T4> codec4, final java.util.function.Function<C, T4> getter4,
            final StreamCodec<? super B, T5> codec5, final java.util.function.Function<C, T5> getter5,
            final StreamCodec<? super B, T6> codec6, final java.util.function.Function<C, T6> getter6,
            final StreamCodec<? super B, T7> codec7, final java.util.function.Function<C, T7> getter7,
            final StreamCodec<? super B, T8> codec8, final java.util.function.Function<C, T8> getter8,
            final StreamCodec<? super B, T9> codec9, final java.util.function.Function<C, T9> getter9,
            final StreamCodec<? super B, T10> codec10, final java.util.function.Function<C, T10> getter10,
            final StreamCodec<? super B, T11> codec11, final java.util.function.Function<C, T11> getter11,
            final it.hurts.sskirillss.relics.misc.function.Function11<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, C> factory
    ) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                T1 t1 = codec1.decode(buf);
                T2 t2 = codec2.decode(buf);
                T3 t3 = codec3.decode(buf);
                T4 t4 = codec4.decode(buf);
                T5 t5 = codec5.decode(buf);
                T6 t6 = codec6.decode(buf);
                T7 t7 = codec7.decode(buf);
                T8 t8 = codec8.decode(buf);
                T9 t9 = codec9.decode(buf);
                T10 t10 = codec10.decode(buf);
                T11 t11 = codec11.decode(buf);
                return factory.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11);
            }

            @Override
            public void encode(B buf, C value) {
                codec1.encode(buf, getter1.apply(value));
                codec2.encode(buf, getter2.apply(value));
                codec3.encode(buf, getter3.apply(value));
                codec4.encode(buf, getter4.apply(value));
                codec5.encode(buf, getter5.apply(value));
                codec6.encode(buf, getter6.apply(value));
                codec7.encode(buf, getter7.apply(value));
                codec8.encode(buf, getter8.apply(value));
                codec9.encode(buf, getter9.apply(value));
                codec10.encode(buf, getter10.apply(value));
                codec11.encode(buf, getter11.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> codec1, final java.util.function.Function<C, T1> getter1,
            final StreamCodec<? super B, T2> codec2, final java.util.function.Function<C, T2> getter2,
            final StreamCodec<? super B, T3> codec3, final java.util.function.Function<C, T3> getter3,
            final StreamCodec<? super B, T4> codec4, final java.util.function.Function<C, T4> getter4,
            final StreamCodec<? super B, T5> codec5, final java.util.function.Function<C, T5> getter5,
            final StreamCodec<? super B, T6> codec6, final java.util.function.Function<C, T6> getter6,
            final StreamCodec<? super B, T7> codec7, final java.util.function.Function<C, T7> getter7,
            final StreamCodec<? super B, T8> codec8, final java.util.function.Function<C, T8> getter8,
            final StreamCodec<? super B, T9> codec9, final java.util.function.Function<C, T9> getter9,
            final StreamCodec<? super B, T10> codec10, final java.util.function.Function<C, T10> getter10,
            final StreamCodec<? super B, T11> codec11, final java.util.function.Function<C, T11> getter11,
            final StreamCodec<? super B, T12> codec12, final java.util.function.Function<C, T12> getter12,
            final it.hurts.sskirillss.relics.misc.function.Function12<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, C> factory
    ) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                T1 t1 = codec1.decode(buf);
                T2 t2 = codec2.decode(buf);
                T3 t3 = codec3.decode(buf);
                T4 t4 = codec4.decode(buf);
                T5 t5 = codec5.decode(buf);
                T6 t6 = codec6.decode(buf);
                T7 t7 = codec7.decode(buf);
                T8 t8 = codec8.decode(buf);
                T9 t9 = codec9.decode(buf);
                T10 t10 = codec10.decode(buf);
                T11 t11 = codec11.decode(buf);
                T12 t12 = codec12.decode(buf);
                return factory.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11, t12);
            }

            @Override
            public void encode(B buf, C value) {
                codec1.encode(buf, getter1.apply(value));
                codec2.encode(buf, getter2.apply(value));
                codec3.encode(buf, getter3.apply(value));
                codec4.encode(buf, getter4.apply(value));
                codec5.encode(buf, getter5.apply(value));
                codec6.encode(buf, getter6.apply(value));
                codec7.encode(buf, getter7.apply(value));
                codec8.encode(buf, getter8.apply(value));
                codec9.encode(buf, getter9.apply(value));
                codec10.encode(buf, getter10.apply(value));
                codec11.encode(buf, getter11.apply(value));
                codec12.encode(buf, getter12.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> codec1, final java.util.function.Function<C, T1> getter1,
            final StreamCodec<? super B, T2> codec2, final java.util.function.Function<C, T2> getter2,
            final StreamCodec<? super B, T3> codec3, final java.util.function.Function<C, T3> getter3,
            final StreamCodec<? super B, T4> codec4, final java.util.function.Function<C, T4> getter4,
            final StreamCodec<? super B, T5> codec5, final java.util.function.Function<C, T5> getter5,
            final StreamCodec<? super B, T6> codec6, final java.util.function.Function<C, T6> getter6,
            final StreamCodec<? super B, T7> codec7, final java.util.function.Function<C, T7> getter7,
            final StreamCodec<? super B, T8> codec8, final java.util.function.Function<C, T8> getter8,
            final StreamCodec<? super B, T9> codec9, final java.util.function.Function<C, T9> getter9,
            final StreamCodec<? super B, T10> codec10, final java.util.function.Function<C, T10> getter10,
            final StreamCodec<? super B, T11> codec11, final java.util.function.Function<C, T11> getter11,
            final StreamCodec<? super B, T12> codec12, final java.util.function.Function<C, T12> getter12,
            final StreamCodec<? super B, T13> codec13, final java.util.function.Function<C, T13> getter13,
            final it.hurts.sskirillss.relics.misc.function.Function13<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, C> factory
    ) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                T1 t1 = codec1.decode(buf);
                T2 t2 = codec2.decode(buf);
                T3 t3 = codec3.decode(buf);
                T4 t4 = codec4.decode(buf);
                T5 t5 = codec5.decode(buf);
                T6 t6 = codec6.decode(buf);
                T7 t7 = codec7.decode(buf);
                T8 t8 = codec8.decode(buf);
                T9 t9 = codec9.decode(buf);
                T10 t10 = codec10.decode(buf);
                T11 t11 = codec11.decode(buf);
                T12 t12 = codec12.decode(buf);
                T13 t13 = codec13.decode(buf);
                return factory.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11, t12, t13);
            }

            @Override
            public void encode(B buf, C value) {
                codec1.encode(buf, getter1.apply(value));
                codec2.encode(buf, getter2.apply(value));
                codec3.encode(buf, getter3.apply(value));
                codec4.encode(buf, getter4.apply(value));
                codec5.encode(buf, getter5.apply(value));
                codec6.encode(buf, getter6.apply(value));
                codec7.encode(buf, getter7.apply(value));
                codec8.encode(buf, getter8.apply(value));
                codec9.encode(buf, getter9.apply(value));
                codec10.encode(buf, getter10.apply(value));
                codec11.encode(buf, getter11.apply(value));
                codec12.encode(buf, getter12.apply(value));
                codec13.encode(buf, getter13.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> codec1, final java.util.function.Function<C, T1> getter1,
            final StreamCodec<? super B, T2> codec2, final java.util.function.Function<C, T2> getter2,
            final StreamCodec<? super B, T3> codec3, final java.util.function.Function<C, T3> getter3,
            final StreamCodec<? super B, T4> codec4, final java.util.function.Function<C, T4> getter4,
            final StreamCodec<? super B, T5> codec5, final java.util.function.Function<C, T5> getter5,
            final StreamCodec<? super B, T6> codec6, final java.util.function.Function<C, T6> getter6,
            final StreamCodec<? super B, T7> codec7, final java.util.function.Function<C, T7> getter7,
            final StreamCodec<? super B, T8> codec8, final java.util.function.Function<C, T8> getter8,
            final StreamCodec<? super B, T9> codec9, final java.util.function.Function<C, T9> getter9,
            final StreamCodec<? super B, T10> codec10, final java.util.function.Function<C, T10> getter10,
            final StreamCodec<? super B, T11> codec11, final java.util.function.Function<C, T11> getter11,
            final StreamCodec<? super B, T12> codec12, final java.util.function.Function<C, T12> getter12,
            final StreamCodec<? super B, T13> codec13, final java.util.function.Function<C, T13> getter13,
            final StreamCodec<? super B, T14> codec14, final java.util.function.Function<C, T14> getter14,
            final it.hurts.sskirillss.relics.misc.function.Function14<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14, C> factory
    ) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                T1 t1 = codec1.decode(buf);
                T2 t2 = codec2.decode(buf);
                T3 t3 = codec3.decode(buf);
                T4 t4 = codec4.decode(buf);
                T5 t5 = codec5.decode(buf);
                T6 t6 = codec6.decode(buf);
                T7 t7 = codec7.decode(buf);
                T8 t8 = codec8.decode(buf);
                T9 t9 = codec9.decode(buf);
                T10 t10 = codec10.decode(buf);
                T11 t11 = codec11.decode(buf);
                T12 t12 = codec12.decode(buf);
                T13 t13 = codec13.decode(buf);
                T14 t14 = codec14.decode(buf);
                return factory.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11, t12, t13, t14);
            }

            @Override
            public void encode(B buf, C value) {
                codec1.encode(buf, getter1.apply(value));
                codec2.encode(buf, getter2.apply(value));
                codec3.encode(buf, getter3.apply(value));
                codec4.encode(buf, getter4.apply(value));
                codec5.encode(buf, getter5.apply(value));
                codec6.encode(buf, getter6.apply(value));
                codec7.encode(buf, getter7.apply(value));
                codec8.encode(buf, getter8.apply(value));
                codec9.encode(buf, getter9.apply(value));
                codec10.encode(buf, getter10.apply(value));
                codec11.encode(buf, getter11.apply(value));
                codec12.encode(buf, getter12.apply(value));
                codec13.encode(buf, getter13.apply(value));
                codec14.encode(buf, getter14.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14, T15> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> codec1, final java.util.function.Function<C, T1> getter1,
            final StreamCodec<? super B, T2> codec2, final java.util.function.Function<C, T2> getter2,
            final StreamCodec<? super B, T3> codec3, final java.util.function.Function<C, T3> getter3,
            final StreamCodec<? super B, T4> codec4, final java.util.function.Function<C, T4> getter4,
            final StreamCodec<? super B, T5> codec5, final java.util.function.Function<C, T5> getter5,
            final StreamCodec<? super B, T6> codec6, final java.util.function.Function<C, T6> getter6,
            final StreamCodec<? super B, T7> codec7, final java.util.function.Function<C, T7> getter7,
            final StreamCodec<? super B, T8> codec8, final java.util.function.Function<C, T8> getter8,
            final StreamCodec<? super B, T9> codec9, final java.util.function.Function<C, T9> getter9,
            final StreamCodec<? super B, T10> codec10, final java.util.function.Function<C, T10> getter10,
            final StreamCodec<? super B, T11> codec11, final java.util.function.Function<C, T11> getter11,
            final StreamCodec<? super B, T12> codec12, final java.util.function.Function<C, T12> getter12,
            final StreamCodec<? super B, T13> codec13, final java.util.function.Function<C, T13> getter13,
            final StreamCodec<? super B, T14> codec14, final java.util.function.Function<C, T14> getter14,
            final StreamCodec<? super B, T15> codec15, final java.util.function.Function<C, T15> getter15,
            final it.hurts.sskirillss.relics.misc.function.Function15<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14, T15, C> factory
    ) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                T1 t1 = codec1.decode(buf);
                T2 t2 = codec2.decode(buf);
                T3 t3 = codec3.decode(buf);
                T4 t4 = codec4.decode(buf);
                T5 t5 = codec5.decode(buf);
                T6 t6 = codec6.decode(buf);
                T7 t7 = codec7.decode(buf);
                T8 t8 = codec8.decode(buf);
                T9 t9 = codec9.decode(buf);
                T10 t10 = codec10.decode(buf);
                T11 t11 = codec11.decode(buf);
                T12 t12 = codec12.decode(buf);
                T13 t13 = codec13.decode(buf);
                T14 t14 = codec14.decode(buf);
                T15 t15 = codec15.decode(buf);
                return factory.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11, t12, t13, t14, t15);
            }

            @Override
            public void encode(B buf, C value) {
                codec1.encode(buf, getter1.apply(value));
                codec2.encode(buf, getter2.apply(value));
                codec3.encode(buf, getter3.apply(value));
                codec4.encode(buf, getter4.apply(value));
                codec5.encode(buf, getter5.apply(value));
                codec6.encode(buf, getter6.apply(value));
                codec7.encode(buf, getter7.apply(value));
                codec8.encode(buf, getter8.apply(value));
                codec9.encode(buf, getter9.apply(value));
                codec10.encode(buf, getter10.apply(value));
                codec11.encode(buf, getter11.apply(value));
                codec12.encode(buf, getter12.apply(value));
                codec13.encode(buf, getter13.apply(value));
                codec14.encode(buf, getter14.apply(value));
                codec15.encode(buf, getter15.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14, T15, T16> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> codec1, final java.util.function.Function<C, T1> getter1,
            final StreamCodec<? super B, T2> codec2, final java.util.function.Function<C, T2> getter2,
            final StreamCodec<? super B, T3> codec3, final java.util.function.Function<C, T3> getter3,
            final StreamCodec<? super B, T4> codec4, final java.util.function.Function<C, T4> getter4,
            final StreamCodec<? super B, T5> codec5, final java.util.function.Function<C, T5> getter5,
            final StreamCodec<? super B, T6> codec6, final java.util.function.Function<C, T6> getter6,
            final StreamCodec<? super B, T7> codec7, final java.util.function.Function<C, T7> getter7,
            final StreamCodec<? super B, T8> codec8, final java.util.function.Function<C, T8> getter8,
            final StreamCodec<? super B, T9> codec9, final java.util.function.Function<C, T9> getter9,
            final StreamCodec<? super B, T10> codec10, final java.util.function.Function<C, T10> getter10,
            final StreamCodec<? super B, T11> codec11, final java.util.function.Function<C, T11> getter11,
            final StreamCodec<? super B, T12> codec12, final java.util.function.Function<C, T12> getter12,
            final StreamCodec<? super B, T13> codec13, final java.util.function.Function<C, T13> getter13,
            final StreamCodec<? super B, T14> codec14, final java.util.function.Function<C, T14> getter14,
            final StreamCodec<? super B, T15> codec15, final java.util.function.Function<C, T15> getter15,
            final StreamCodec<? super B, T16> codec16, final java.util.function.Function<C, T16> getter16,
            final it.hurts.sskirillss.relics.misc.function.Function16<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14, T15, T16, C> factory
    ) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                T1 t1 = codec1.decode(buf);
                T2 t2 = codec2.decode(buf);
                T3 t3 = codec3.decode(buf);
                T4 t4 = codec4.decode(buf);
                T5 t5 = codec5.decode(buf);
                T6 t6 = codec6.decode(buf);
                T7 t7 = codec7.decode(buf);
                T8 t8 = codec8.decode(buf);
                T9 t9 = codec9.decode(buf);
                T10 t10 = codec10.decode(buf);
                T11 t11 = codec11.decode(buf);
                T12 t12 = codec12.decode(buf);
                T13 t13 = codec13.decode(buf);
                T14 t14 = codec14.decode(buf);
                T15 t15 = codec15.decode(buf);
                T16 t16 = codec16.decode(buf);
                return factory.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11, t12, t13, t14, t15, t16);
            }

            @Override
            public void encode(B buf, C value) {
                codec1.encode(buf, getter1.apply(value));
                codec2.encode(buf, getter2.apply(value));
                codec3.encode(buf, getter3.apply(value));
                codec4.encode(buf, getter4.apply(value));
                codec5.encode(buf, getter5.apply(value));
                codec6.encode(buf, getter6.apply(value));
                codec7.encode(buf, getter7.apply(value));
                codec8.encode(buf, getter8.apply(value));
                codec9.encode(buf, getter9.apply(value));
                codec10.encode(buf, getter10.apply(value));
                codec11.encode(buf, getter11.apply(value));
                codec12.encode(buf, getter12.apply(value));
                codec13.encode(buf, getter13.apply(value));
                codec14.encode(buf, getter14.apply(value));
                codec15.encode(buf, getter15.apply(value));
                codec16.encode(buf, getter16.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14, T15, T16, T17> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> codec1, final java.util.function.Function<C, T1> getter1,
            final StreamCodec<? super B, T2> codec2, final java.util.function.Function<C, T2> getter2,
            final StreamCodec<? super B, T3> codec3, final java.util.function.Function<C, T3> getter3,
            final StreamCodec<? super B, T4> codec4, final java.util.function.Function<C, T4> getter4,
            final StreamCodec<? super B, T5> codec5, final java.util.function.Function<C, T5> getter5,
            final StreamCodec<? super B, T6> codec6, final java.util.function.Function<C, T6> getter6,
            final StreamCodec<? super B, T7> codec7, final java.util.function.Function<C, T7> getter7,
            final StreamCodec<? super B, T8> codec8, final java.util.function.Function<C, T8> getter8,
            final StreamCodec<? super B, T9> codec9, final java.util.function.Function<C, T9> getter9,
            final StreamCodec<? super B, T10> codec10, final java.util.function.Function<C, T10> getter10,
            final StreamCodec<? super B, T11> codec11, final java.util.function.Function<C, T11> getter11,
            final StreamCodec<? super B, T12> codec12, final java.util.function.Function<C, T12> getter12,
            final StreamCodec<? super B, T13> codec13, final java.util.function.Function<C, T13> getter13,
            final StreamCodec<? super B, T14> codec14, final java.util.function.Function<C, T14> getter14,
            final StreamCodec<? super B, T15> codec15, final java.util.function.Function<C, T15> getter15,
            final StreamCodec<? super B, T16> codec16, final java.util.function.Function<C, T16> getter16,
            final StreamCodec<? super B, T17> codec17, final java.util.function.Function<C, T17> getter17,
            final it.hurts.sskirillss.relics.misc.function.Function17<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14, T15, T16, T17, C> factory
    ) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                T1 t1 = codec1.decode(buf);
                T2 t2 = codec2.decode(buf);
                T3 t3 = codec3.decode(buf);
                T4 t4 = codec4.decode(buf);
                T5 t5 = codec5.decode(buf);
                T6 t6 = codec6.decode(buf);
                T7 t7 = codec7.decode(buf);
                T8 t8 = codec8.decode(buf);
                T9 t9 = codec9.decode(buf);
                T10 t10 = codec10.decode(buf);
                T11 t11 = codec11.decode(buf);
                T12 t12 = codec12.decode(buf);
                T13 t13 = codec13.decode(buf);
                T14 t14 = codec14.decode(buf);
                T15 t15 = codec15.decode(buf);
                T16 t16 = codec16.decode(buf);
                T17 t17 = codec17.decode(buf);
                return factory.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11, t12, t13, t14, t15, t16, t17);
            }

            @Override
            public void encode(B buf, C value) {
                codec1.encode(buf, getter1.apply(value));
                codec2.encode(buf, getter2.apply(value));
                codec3.encode(buf, getter3.apply(value));
                codec4.encode(buf, getter4.apply(value));
                codec5.encode(buf, getter5.apply(value));
                codec6.encode(buf, getter6.apply(value));
                codec7.encode(buf, getter7.apply(value));
                codec8.encode(buf, getter8.apply(value));
                codec9.encode(buf, getter9.apply(value));
                codec10.encode(buf, getter10.apply(value));
                codec11.encode(buf, getter11.apply(value));
                codec12.encode(buf, getter12.apply(value));
                codec13.encode(buf, getter13.apply(value));
                codec14.encode(buf, getter14.apply(value));
                codec15.encode(buf, getter15.apply(value));
                codec16.encode(buf, getter16.apply(value));
                codec17.encode(buf, getter17.apply(value));
            }
        };
    }
    // </generated-composites>
}
