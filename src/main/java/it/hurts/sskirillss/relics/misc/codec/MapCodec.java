package it.hurts.sskirillss.relics.misc.codec;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * A codec for one or more fields inside an {@link NBTTagCompound}. Mirrors DFU's {@code MapCodec}.
 */
public abstract class MapCodec<A> {
    public abstract void encode(A value, NBTTagCompound tag);

    public abstract A decode(NBTTagCompound tag);

    public <O> RecordCodecBuilder<O, A> forGetter(Function<O, A> getter) {
        return RecordCodecBuilder.of(getter, this);
    }

    public Codec<A> codec() {
        var self = this;

        return new Codec<>() {
            @Override
            public NBTBase encode(A value) {
                var tag = new NBTTagCompound();

                self.encode(value, tag);

                return tag;
            }

            @Override
            public A decode(NBTBase tag) {
                if (tag instanceof NBTTagCompound compound)
                    return self.decode(compound);

                throw new CodecException("Expected compound, got " + tag);
            }
        };
    }

    public <B> MapCodec<B> xmap(Function<? super A, ? extends B> to, Function<? super B, ? extends A> from) {
        var self = this;

        return new MapCodec<>() {
            @Override
            public void encode(B value, NBTTagCompound tag) {
                self.encode(from.apply(value), tag);
            }

            @Override
            public B decode(NBTTagCompound tag) {
                return to.apply(self.decode(tag));
            }
        };
    }

    static <A> MapCodec<A> required(String name, Codec<A> codec) {
        return new MapCodec<>() {
            @Override
            public void encode(A value, NBTTagCompound tag) {
                tag.setTag(name, codec.encode(value));
            }

            @Override
            public A decode(NBTTagCompound tag) {
                if (!tag.hasKey(name))
                    throw new CodecException("Missing field '" + name + "'");

                try {
                    return codec.decode(tag.getTag(name));
                } catch (CodecException e) {
                    throw new CodecException("Field '" + name + "': " + e.getMessage(), e);
                }
            }
        };
    }

    static <A> MapCodec<A> optional(String name, Codec<A> codec, A defaultValue) {
        return new MapCodec<>() {
            @Override
            public void encode(A value, NBTTagCompound tag) {
                if (!Objects.equals(value, defaultValue))
                    tag.setTag(name, codec.encode(value));
            }

            @Override
            public A decode(NBTTagCompound tag) {
                if (!tag.hasKey(name))
                    return defaultValue;

                return codec.parse(tag.getTag(name)).orElse(defaultValue);
            }
        };
    }

    static <A> MapCodec<Optional<A>> optional(String name, Codec<A> codec) {
        return new MapCodec<>() {
            @Override
            public void encode(Optional<A> value, NBTTagCompound tag) {
                value.ifPresent(present -> tag.setTag(name, codec.encode(present)));
            }

            @Override
            public Optional<A> decode(NBTTagCompound tag) {
                if (!tag.hasKey(name))
                    return Optional.empty();

                return codec.parse(tag.getTag(name));
            }
        };
    }
}
