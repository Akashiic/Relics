package it.hurts.sskirillss.relics.utils.mc;

/**
 * Modern {@code ChunkPos}.
 */
public record ChunkPos(int x, int z) {
    public ChunkPos(BlockPos pos) {
        this(pos.getX() >> 4, pos.getZ() >> 4);
    }

    public int getMiddleBlockX() {
        return (x << 4) + 8;
    }

    public int getMiddleBlockZ() {
        return (z << 4) + 8;
    }
}
