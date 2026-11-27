package it.hurts.sskirillss.relics.utils.attachment;

import it.hurts.sskirillss.relics.misc.codec.Codec;
import net.minecraft.entity.Entity;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/**
 * Typed per-entity data slot (1.7.10 replacement for NeoForge data attachments), stored in
 * {@link RelicsEntityData}. Persistent when a codec is given; optionally copied on player death.
 */
public final class AttachmentType<T> {
    private final String id;
    private final Supplier<T> defaultValue;
    @Nullable
    private final Codec<T> codec;
    private final boolean copyOnDeath;

    private AttachmentType(String id, Supplier<T> defaultValue, @Nullable Codec<T> codec, boolean copyOnDeath) {
        this.id = id;
        this.defaultValue = defaultValue;
        this.codec = codec;
        this.copyOnDeath = copyOnDeath;
    }

    public static <T> Builder<T> builder(String id, Supplier<T> defaultValue) {
        return new Builder<>(id, defaultValue);
    }

    public String getId() {
        return id;
    }

    public T createDefault() {
        return defaultValue.get();
    }

    @Nullable
    public Codec<T> getCodec() {
        return codec;
    }

    public boolean isCopyOnDeath() {
        return copyOnDeath;
    }

    /**
     * Equivalent of {@code entity.getData(type)}.
     */
    public T get(Entity entity) {
        return RelicsEntityData.get(entity).getData(this);
    }

    /**
     * Equivalent of {@code entity.setData(type, value)}.
     */
    public void set(Entity entity, T value) {
        RelicsEntityData.get(entity).setData(this, value);
    }

    public static final class Builder<T> {
        private final String id;
        private final Supplier<T> defaultValue;
        private Codec<T> codec;
        private boolean copyOnDeath;

        private Builder(String id, Supplier<T> defaultValue) {
            this.id = id;
            this.defaultValue = defaultValue;
        }

        public Builder<T> serialize(Codec<T> codec) {
            this.codec = codec;

            return this;
        }

        public Builder<T> copyOnDeath() {
            this.copyOnDeath = true;

            return this;
        }

        public AttachmentType<T> build() {
            return new AttachmentType<>(id, defaultValue, codec, copyOnDeath);
        }
    }
}
