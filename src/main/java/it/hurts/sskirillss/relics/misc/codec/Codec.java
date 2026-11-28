package it.hurts.sskirillss.relics.misc.codec;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagString;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Minimal NBT codec, API-compatible with the subset of Mojang's DataFixerUpper {@code Codec}
 * that Relics uses (primitives, lists, string-keyed maps, record builders, field codecs).
 * <p>
 * Encoding produces vanilla 1.7.10 NBT; decoding throws {@link CodecException} on malformed input.
 */
public interface Codec<A> {
    NBTBase encode(A value);

    A decode(NBTBase tag);

    /**
     * Decodes without throwing.
     */
    default Optional<A> parse(NBTBase tag) {
        try {
            return Optional.ofNullable(decode(tag));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    // ---------------------------------------------------------------- primitives

    Codec<Integer> INT = primitive("int", NBTTagInt::new, NBTBase.NBTPrimitive::func_150287_d);
    Codec<Long> LONG = primitive("long", NBTTagLong::new, NBTBase.NBTPrimitive::func_150291_c);
    Codec<Float> FLOAT = primitive("float", NBTTagFloat::new, NBTBase.NBTPrimitive::func_150288_h);
    Codec<Double> DOUBLE = primitive("double", NBTTagDouble::new, NBTBase.NBTPrimitive::func_150286_g);
    Codec<Boolean> BOOL = primitive("bool", value -> new NBTTagByte((byte) (value ? 1 : 0)), tag -> tag.func_150290_f() != 0);

    Codec<String> STRING = new Codec<>() {
        @Override
        public NBTBase encode(String value) {
            return new NBTTagString(value);
        }

        @Override
        public String decode(NBTBase tag) {
            if (tag instanceof NBTTagString string)
                return string.func_150285_a_();

            throw new CodecException("Expected string, got " + tag);
        }
    };

    /**
     * A compound tag as it is (modern {@code CompoundTag.CODEC}); decoded as a copy.
     */
    Codec<net.minecraft.nbt.NBTTagCompound> COMPOUND_TAG = new Codec<>() {
        @Override
        public NBTBase encode(net.minecraft.nbt.NBTTagCompound value) {
            return value.copy();
        }

        @Override
        public net.minecraft.nbt.NBTTagCompound decode(NBTBase tag) {
            if (tag instanceof net.minecraft.nbt.NBTTagCompound compound)
                return (net.minecraft.nbt.NBTTagCompound) compound.copy();

            throw new CodecException("Expected compound, got " + tag);
        }
    };

    /**
     * A UUID as four ints, like modern {@code UUIDUtil.CODEC}.
     */
    Codec<java.util.UUID> UUID = new Codec<>() {
        @Override
        public NBTBase encode(java.util.UUID value) {
            long most = value.getMostSignificantBits();
            long least = value.getLeastSignificantBits();

            return new net.minecraft.nbt.NBTTagIntArray(new int[]{(int) (most >> 32), (int) most, (int) (least >> 32), (int) least});
        }

        @Override
        public java.util.UUID decode(NBTBase tag) {
            if (tag instanceof net.minecraft.nbt.NBTTagIntArray array && array.func_150302_c().length == 4) {
                int[] ints = array.func_150302_c();

                return new java.util.UUID((long) ints[0] << 32 | ints[1] & 0xFFFFFFFFL, (long) ints[2] << 32 | ints[3] & 0xFFFFFFFFL);
            }

            if (tag instanceof NBTTagString string)
                return java.util.UUID.fromString(string.func_150285_a_());

            throw new CodecException("Expected UUID, got " + tag);
        }
    };

    private static <T> Codec<T> primitive(String name, Function<T, NBTBase> encoder, Function<NBTBase.NBTPrimitive, T> decoder) {
        return new Codec<>() {
            @Override
            public NBTBase encode(T value) {
                return encoder.apply(value);
            }

            @Override
            public T decode(NBTBase tag) {
                if (tag instanceof NBTBase.NBTPrimitive primitive)
                    return decoder.apply(primitive);

                throw new CodecException("Expected " + name + ", got " + tag);
            }
        };
    }

    static Codec<Integer> intRange(int min, int max) {
        return INT.validate(value -> value >= min && value <= max, value -> "Value " + value + " outside of range [" + min + ":" + max + "]");
    }

    static Codec<Double> doubleRange(double min, double max) {
        return DOUBLE.validate(value -> value >= min && value <= max, value -> "Value " + value + " outside of range [" + min + ":" + max + "]");
    }

    static <A> Codec<A> of(Function<A, NBTBase> encoder, Function<NBTBase, A> decoder) {
        return new Codec<>() {
            @Override
            public NBTBase encode(A value) {
                return encoder.apply(value);
            }

            @Override
            public A decode(NBTBase tag) {
                return decoder.apply(tag);
            }
        };
    }

    // ---------------------------------------------------------------- collections

    static <E> Codec<List<E>> list(Codec<E> element) {
        return new Codec<>() {
            @Override
            public NBTBase encode(List<E> value) {
                var list = new NBTTagList();

                for (var entry : value)
                    list.appendTag(element.encode(entry));

                return list;
            }

            @Override
            @SuppressWarnings("unchecked")
            public List<E> decode(NBTBase tag) {
                if (!(tag instanceof NBTTagList list))
                    throw new CodecException("Expected list, got " + tag);

                var result = new ArrayList<E>(list.tagCount());

                for (var entry : (List<NBTBase>) list.tagList)
                    result.add(element.decode(entry));

                return result;
            }
        };
    }

    /**
     * String-keyed map stored as an {@link NBTTagCompound}. The key codec must encode to a string tag.
     * Iteration order is preserved on decode.
     */
    static <K, V> Codec<Map<K, V>> unboundedMap(Codec<K> key, Codec<V> value) {
        return new Codec<>() {
            @Override
            public NBTBase encode(Map<K, V> map) {
                var compound = new NBTTagCompound();

                for (var entry : map.entrySet()) {
                    if (!(key.encode(entry.getKey()) instanceof NBTTagString string))
                        throw new CodecException("Map keys must encode to strings: " + entry.getKey());

                    compound.setTag(string.func_150285_a_(), value.encode(entry.getValue()));
                }

                return compound;
            }

            @Override
            public Map<K, V> decode(NBTBase tag) {
                if (!(tag instanceof NBTTagCompound compound))
                    throw new CodecException("Expected compound, got " + tag);

                var result = new LinkedHashMap<K, V>();

                for (var name : NbtCodecUtils.keys(compound))
                    result.put(key.decode(new NBTTagString(name)), value.decode(compound.getTag(name)));

                return result;
            }
        };
    }

    // ---------------------------------------------------------------- transformations

    default <B> Codec<B> xmap(Function<? super A, ? extends B> to, Function<? super B, ? extends A> from) {
        var self = this;

        return new Codec<>() {
            @Override
            public NBTBase encode(B value) {
                return self.encode(from.apply(value));
            }

            @Override
            public B decode(NBTBase tag) {
                return to.apply(self.decode(tag));
            }
        };
    }

    default Codec<A> validate(java.util.function.Predicate<A> check, Function<A, String> error) {
        var self = this;

        return new Codec<>() {
            @Override
            public NBTBase encode(A value) {
                if (!check.test(value))
                    throw new CodecException(error.apply(value));

                return self.encode(value);
            }

            @Override
            public A decode(NBTBase tag) {
                var value = self.decode(tag);

                if (!check.test(value))
                    throw new CodecException(error.apply(value));

                return value;
            }
        };
    }

    default Codec<List<A>> listOf() {
        return list(this);
    }

    // ---------------------------------------------------------------- fields

    default MapCodec<A> fieldOf(String name) {
        return MapCodec.required(name, this);
    }

    /**
     * Missing or malformed values decode to {@code defaultValue}; values equal to the default are not written.
     */
    default MapCodec<A> optionalFieldOf(String name, A defaultValue) {
        return MapCodec.optional(name, this, defaultValue);
    }

    default MapCodec<Optional<A>> optionalFieldOf(String name) {
        return MapCodec.optional(name, this);
    }

    default MapCodec<A> lenientOptionalFieldOf(String name, A defaultValue) {
        return optionalFieldOf(name, defaultValue);
    }

    default MapCodec<Optional<A>> lenientOptionalFieldOf(String name) {
        return optionalFieldOf(name);
    }
}
