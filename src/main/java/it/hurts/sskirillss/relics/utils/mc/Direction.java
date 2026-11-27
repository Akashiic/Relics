package it.hurts.sskirillss.relics.utils.mc;

/**
 * Modern {@code Direction}. The order matches 1.7.10 block sides (0 down, 1 up, 2 north, 3 south, 4 west, 5 east).
 */
public enum Direction {
    DOWN(0, -1, 0),
    UP(0, 1, 0),
    NORTH(0, 0, -1),
    SOUTH(0, 0, 1),
    WEST(-1, 0, 0),
    EAST(1, 0, 0);

    private final int stepX;
    private final int stepY;
    private final int stepZ;

    Direction(int stepX, int stepY, int stepZ) {
        this.stepX = stepX;
        this.stepY = stepY;
        this.stepZ = stepZ;
    }

    public static Direction fromSide(int side) {
        return side >= 0 && side < 6 ? values()[side] : UP;
    }

    public int getStepX() {
        return stepX;
    }

    public int getStepY() {
        return stepY;
    }

    public int getStepZ() {
        return stepZ;
    }

    public int get3DDataValue() {
        return ordinal();
    }

    public Axis getAxis() {
        return stepX != 0 ? Axis.X : stepY != 0 ? Axis.Y : Axis.Z;
    }

    public Direction getOpposite() {
        return switch (this) {
            case DOWN -> UP;
            case UP -> DOWN;
            case NORTH -> SOUTH;
            case SOUTH -> NORTH;
            case WEST -> EAST;
            case EAST -> WEST;
        };
    }

    public BlockPos getNormal() {
        return new BlockPos(stepX, stepY, stepZ);
    }

    public org.joml.Vector3f step() {
        return new org.joml.Vector3f(stepX, stepY, stepZ);
    }

    public enum Axis {
        X,
        Y,
        Z
    }
}
