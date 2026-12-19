package it.hurts.sskirillss.relics.utils.mc;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

/**
 * Modern {@code BlockState} as a 1.7.10 block, metadata and position, with the queries upstream code makes most.
 */
public final class BlockState {
    private final World world;
    private final int x;
    private final int y;
    private final int z;
    private final Block block;
    private final int meta;

    private BlockState(Block block, int meta) {
        this.world = null;
        this.x = 0;
        this.y = 0;
        this.z = 0;
        this.block = block;
        this.meta = meta;
    }

    /**
     * A detached state (no position): what an entity keeps or a packet carries. Queries needing the world answer for
     * the block alone.
     */
    public static BlockState of(Block block, int meta) {
        return new BlockState(block, meta);
    }

    /**
     * Modern {@code block.defaultBlockState()}.
     */
    public static BlockState defaultOf(Block block) {
        return new BlockState(block, 0);
    }

    public int toId() {
        return Block.getIdFromBlock(block) << 4 | (meta & 15);
    }

    public static BlockState fromId(int id) {
        return new BlockState(Block.getBlockById(id >> 4), id & 15);
    }

    private BlockState(World world, int x, int y, int z) {
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.block = world.getBlock(x, y, z);
        this.meta = world.getBlockMetadata(x, y, z);
    }

    /**
     * Modern {@code level.getBlockState(pos)}.
     */
    public static BlockState of(World world, BlockPos pos) {
        return new BlockState(world, pos.getX(), pos.getY(), pos.getZ());
    }

    public static BlockState of(World world, int x, int y, int z) {
        return new BlockState(world, x, y, z);
    }

    public Block getBlock() {
        return block;
    }

    public int getMeta() {
        return meta;
    }

    public boolean is(Block other) {
        return block == other;
    }

    public boolean isAir() {
        return world == null ? block.getMaterial() == Material.air : block.isAir(world, x, y, z);
    }

    public Material getMaterial() {
        return block.getMaterial();
    }

    public boolean blocksMotion() {
        return block.getMaterial().blocksMovement();
    }

    public boolean isSolid() {
        return block.getMaterial().isSolid();
    }

    public boolean isSolidRender() {
        return block.isOpaqueCube();
    }

    public boolean canBeReplaced() {
        return world == null ? block.getMaterial().isReplaceable() : block.isReplaceable(world, x, y, z);
    }

    public boolean isLiquid() {
        return block.getMaterial().isLiquid();
    }

    public boolean isWater() {
        return block.getMaterial() == Material.water;
    }

    public boolean isLava() {
        return block.getMaterial() == Material.lava;
    }

    public float getDestroySpeed() {
        return world == null ? block.blockHardness : block.getBlockHardness(world, x, y, z);
    }

    public boolean isCollisionShapeFullBlock() {
        return block.renderAsNormalBlock() && hasCollision();
    }

    public boolean hasCollision() {
        return world == null ? block.getMaterial().blocksMovement() : block.getCollisionBoundingBoxFromPool(world, x, y, z) != null;
    }

    public boolean isFire() {
        return block == Blocks.fire;
    }

    public int getLightEmission() {
        return world == null ? block.getLightValue() : block.getLightValue(world, x, y, z);
    }

    @Override
    public String toString() {
        return Block.blockRegistry.getNameForObject(block) + ":" + meta;
    }
}
