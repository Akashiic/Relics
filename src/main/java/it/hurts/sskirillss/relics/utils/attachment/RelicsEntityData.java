package it.hurts.sskirillss.relics.utils.attachment;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import it.hurts.sskirillss.relics.Relics;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Container for all {@link AttachmentType} values of one entity. Attached lazily to any entity,
 * eagerly to players (so their data is loaded from disk).
 */
public final class RelicsEntityData implements IExtendedEntityProperties {
    public static final String KEY = Relics.MODID + "_data";

    private static final Map<String, AttachmentType<?>> TYPES = new LinkedHashMap<>();

    private final Map<AttachmentType<?>, Object> values = new HashMap<>();
    /**
     * Raw NBT of persistent types read before the type was registered (kept so data is never lost).
     */
    private NBTTagCompound pending = new NBTTagCompound();

    public static <T> AttachmentType<T> register(AttachmentType<T> type) {
        if (TYPES.putIfAbsent(type.getId(), type) != null)
            throw new IllegalStateException("Duplicate attachment " + type.getId());

        return type;
    }

    public static RelicsEntityData get(Entity entity) {
        var data = (RelicsEntityData) entity.getExtendedProperties(KEY);

        if (data == null) {
            data = new RelicsEntityData();

            entity.registerExtendedProperties(KEY, data);
        }

        return data;
    }

    @SuppressWarnings("unchecked")
    public <T> T getData(AttachmentType<T> type) {
        var value = values.get(type);

        if (value == null) {
            value = load(type);

            values.put(type, value);
        }

        return (T) value;
    }

    public <T> void setData(AttachmentType<T> type, T value) {
        values.put(type, value);
    }

    private <T> T load(AttachmentType<T> type) {
        var codec = type.getCodec();

        if (codec != null && pending.hasKey(type.getId())) {
            var tag = pending.getTag(type.getId());

            pending.removeTag(type.getId());

            var parsed = codec.parse(tag);

            if (parsed.isPresent())
                return parsed.get();

            Relics.LOGGER.warn("Discarding malformed attachment data {}", type.getId());
        }

        return type.createDefault();
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void saveNBTData(NBTTagCompound compound) {
        var tag = (NBTTagCompound) pending.copy();

        for (var entry : values.entrySet()) {
            AttachmentType type = entry.getKey();

            if (type.getCodec() != null)
                tag.setTag(type.getId(), type.getCodec().encode(entry.getValue()));
        }

        compound.setTag(KEY, tag);
    }

    @Override
    public void loadNBTData(NBTTagCompound compound) {
        values.clear();
        pending = compound.getCompoundTag(KEY);
    }

    @Override
    public void init(Entity entity, World world) {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void copyFrom(RelicsEntityData old, boolean death) {
        var tag = new NBTTagCompound();

        old.saveNBTData(tag);

        var raw = tag.getCompoundTag(KEY);

        if (death) {
            for (var type : TYPES.values())
                if (!type.isCopyOnDeath())
                    raw.removeTag(type.getId());
        }

        this.values.clear();
        this.pending = raw;

        // Non-persistent values (no codec) survive dimension changes as live objects.
        if (!death) {
            for (var entry : old.values.entrySet()) {
                AttachmentType type = entry.getKey();

                if (type.getCodec() == null)
                    this.values.put(type, entry.getValue());
            }
        }
    }

    public static class Events {
        @SubscribeEvent
        public void onEntityConstructing(EntityEvent.EntityConstructing event) {
            if (event.entity instanceof EntityPlayer && event.entity.getExtendedProperties(KEY) == null)
                event.entity.registerExtendedProperties(KEY, new RelicsEntityData());
        }

        @SubscribeEvent
        public void onPlayerClone(PlayerEvent.Clone event) {
            get(event.entityPlayer).copyFrom(get(event.original), event.wasDeath);
        }
    }
}
