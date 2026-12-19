package it.hurts.sskirillss.relics.entities.compat;

import it.hurts.sskirillss.relics.utils.mc.BlockPos;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChunkCoordinates;
import org.joml.Vector3f;

import java.util.Optional;
import java.util.UUID;

/**
 * Modern {@code EntityDataSerializers}, mapped onto {@code DataWatcher} types. Vectors and UUIDs travel as text.
 */
public final class EntityDataSerializers {
    public static final EntityDataSerializer<Byte> BYTE = simple(Byte.class);
    public static final EntityDataSerializer<Integer> INT = simple(Integer.class);
    public static final EntityDataSerializer<Float> FLOAT = simple(Float.class);
    public static final EntityDataSerializer<String> STRING = simple(String.class);

    public static final EntityDataSerializer<Boolean> BOOLEAN = new EntityDataSerializer<>() {
        @Override
        public Object toWatcher(Boolean value) {
            return (byte) (Boolean.TRUE.equals(value) ? 1 : 0);
        }

        @Override
        public Boolean fromWatcher(Object value) {
            return ((Byte) value) != 0;
        }
    };

    public static final EntityDataSerializer<ItemStack> ITEM_STACK = new EntityDataSerializer<>() {
        @Override
        public Object toWatcher(ItemStack value) {
            return value;
        }

        @Override
        public ItemStack fromWatcher(Object value) {
            return (ItemStack) value;
        }

        @Override
        public ItemStack copy(ItemStack value) {
            return value == null ? null : value.copy();
        }
    };

    public static final EntityDataSerializer<Vector3f> VECTOR3 = new EntityDataSerializer<>() {
        @Override
        public Object toWatcher(Vector3f value) {
            return value.x + ";" + value.y + ";" + value.z;
        }

        @Override
        public Vector3f fromWatcher(Object value) {
            var parts = ((String) value).split(";");

            return new Vector3f(Float.parseFloat(parts[0]), Float.parseFloat(parts[1]), Float.parseFloat(parts[2]));
        }

        @Override
        public Vector3f copy(Vector3f value) {
            return new Vector3f(value);
        }
    };

    public static final EntityDataSerializer<BlockPos> BLOCK_POS = new EntityDataSerializer<>() {
        @Override
        public Object toWatcher(BlockPos value) {
            return new ChunkCoordinates(value.getX(), value.getY(), value.getZ());
        }

        @Override
        public BlockPos fromWatcher(Object value) {
            var coordinates = (ChunkCoordinates) value;

            return new BlockPos(coordinates.posX, coordinates.posY, coordinates.posZ);
        }
    };

    /**
     * A block and its metadata, as {@code (block id << 4) | meta}; the position is not part of it.
     */
    public static final EntityDataSerializer<net.minecraft.block.Block> BLOCK = new EntityDataSerializer<>() {
        @Override
        public Object toWatcher(net.minecraft.block.Block value) {
            return net.minecraft.block.Block.getIdFromBlock(value);
        }

        @Override
        public net.minecraft.block.Block fromWatcher(Object value) {
            return net.minecraft.block.Block.getBlockById((Integer) value);
        }
    };

    public static final EntityDataSerializer<it.hurts.sskirillss.relics.utils.mc.BlockState> BLOCK_STATE = new EntityDataSerializer<>() {
        @Override
        public Object toWatcher(it.hurts.sskirillss.relics.utils.mc.BlockState value) {
            return value.toId();
        }

        @Override
        public it.hurts.sskirillss.relics.utils.mc.BlockState fromWatcher(Object value) {
            return it.hurts.sskirillss.relics.utils.mc.BlockState.fromId((Integer) value);
        }
    };

    public static final EntityDataSerializer<Optional<UUID>> OPTIONAL_UUID = new EntityDataSerializer<>() {
        @Override
        public Object toWatcher(Optional<UUID> value) {
            return value.map(UUID::toString).orElse("");
        }

        @Override
        public Optional<UUID> fromWatcher(Object value) {
            var text = (String) value;

            return text.isEmpty() ? Optional.empty() : Optional.of(UUID.fromString(text));
        }
    };

    private EntityDataSerializers() {
    }

    private static <T> EntityDataSerializer<T> simple(Class<T> type) {
        return new EntityDataSerializer<>() {
            @Override
            public Object toWatcher(T value) {
                return value;
            }

            @Override
            public T fromWatcher(Object value) {
                return type.cast(value);
            }
        };
    }
}
