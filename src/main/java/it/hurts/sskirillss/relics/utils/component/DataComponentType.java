package it.hurts.sskirillss.relics.utils.component;

import com.google.common.collect.MapMaker;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.misc.codec.Codec;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.function.UnaryOperator;

/**
 * Typed item data stored in the stack NBT under {@code relics:<id>} (1.7.10 replacement for data components).
 * <p>
 * Values must be treated as immutable. Decoded values are cached per NBT tag instance (weak, identity
 * keyed), so repeated reads of an unchanged stack never re-parse NBT, while copied stacks (new tag
 * instances) are decoded once on first access. Writing always installs a fresh tag instance.
 */
public final class DataComponentType<T> {
    public static final String ROOT = Relics.MODID;

    private final String id;
    private final Codec<T> codec;
    private final Map<NBTBase, Object> cache = new MapMaker().weakKeys().concurrencyLevel(2).makeMap();

    public DataComponentType(String id, Codec<T> codec) {
        this.id = id;
        this.codec = codec;
    }

    public String getId() {
        return id;
    }

    public Codec<T> getCodec() {
        return codec;
    }

    @Nullable
    private NBTBase getTag(@Nullable ItemStack stack) {
        if (stack == null || stack.stackTagCompound == null || !stack.stackTagCompound.hasKey(ROOT, 10))
            return null;

        var root = stack.stackTagCompound.getCompoundTag(ROOT);

        return root.hasKey(id) ? root.getTag(id) : null;
    }

    public boolean has(@Nullable ItemStack stack) {
        return getTag(stack) != null;
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public T get(@Nullable ItemStack stack) {
        var tag = getTag(stack);

        if (tag == null)
            return null;

        var cached = cache.get(tag);

        if (cached != null)
            return (T) cached;

        var parsed = codec.parse(tag);

        if (parsed.isEmpty()) {
            Relics.LOGGER.warn("Ignoring malformed '{}' data on {}", id, stack);

            return null;
        }

        cache.put(tag, parsed.get());

        return parsed.get();
    }

    public T getOrDefault(@Nullable ItemStack stack, T defaultValue) {
        var value = get(stack);

        return value == null ? defaultValue : value;
    }

    public void set(@Nullable ItemStack stack, @Nullable T value) {
        if (stack == null)
            return;

        if (value == null) {
            remove(stack);

            return;
        }

        if (stack.stackTagCompound == null)
            stack.setTagCompound(new NBTTagCompound());

        if (!stack.stackTagCompound.hasKey(ROOT, 10))
            stack.stackTagCompound.setTag(ROOT, new NBTTagCompound());

        var tag = codec.encode(value);

        stack.stackTagCompound.getCompoundTag(ROOT).setTag(id, tag);

        cache.put(tag, value);
    }

    public T update(@Nullable ItemStack stack, T defaultValue, UnaryOperator<T> updater) {
        var value = updater.apply(getOrDefault(stack, defaultValue));

        set(stack, value);

        return value;
    }

    public void remove(@Nullable ItemStack stack) {
        if (stack == null || stack.stackTagCompound == null || !stack.stackTagCompound.hasKey(ROOT, 10))
            return;

        var root = stack.stackTagCompound.getCompoundTag(ROOT);

        root.removeTag(id);

        if (root.hasNoTags())
            stack.stackTagCompound.removeTag(ROOT);

        if (stack.stackTagCompound.hasNoTags())
            stack.setTagCompound(null);
    }
}
