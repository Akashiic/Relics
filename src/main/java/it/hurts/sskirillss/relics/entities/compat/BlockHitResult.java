package it.hurts.sskirillss.relics.entities.compat;

import it.hurts.sskirillss.relics.utils.mc.BlockPos;
import it.hurts.sskirillss.relics.utils.mc.Direction;
import it.hurts.sskirillss.relics.utils.mc.Vec3;

public class BlockHitResult extends HitResult {
    private final Direction direction;
    private final BlockPos blockPos;
    private final boolean miss;

    public BlockHitResult(Vec3 location, Direction direction, int x, int y, int z, boolean miss) {
        super(location);

        this.direction = direction == null ? Direction.UP : direction;
        this.blockPos = new BlockPos(x, y, z);
        this.miss = miss;
    }

    public BlockPos getBlockPos() {
        return blockPos;
    }

    public Direction getDirection() {
        return direction;
    }

    @Override
    public Type getType() {
        return miss ? Type.MISS : Type.BLOCK;
    }
}
