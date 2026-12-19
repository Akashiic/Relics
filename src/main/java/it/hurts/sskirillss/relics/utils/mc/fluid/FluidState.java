package it.hurts.sskirillss.relics.utils.mc.fluid;

import it.hurts.sskirillss.relics.utils.mc.BlockPos;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidBase;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.IFluidBlock;

/**
 * Modern {@code FluidState} of a block: which fluid is there and whether it is a source.
 */
public final class FluidState {
    private final Fluid fluid;
    private final boolean source;

    public static final FluidState EMPTY = new FluidState(Fluids.EMPTY, false);

    private FluidState(Fluid fluid, boolean source) {
        this.fluid = fluid;
        this.source = source;
    }

    public static FluidState of(World world, BlockPos pos) {
        return of(world, pos.getX(), pos.getY(), pos.getZ());
    }

    public static FluidState of(World world, int x, int y, int z) {
        var block = world.getBlock(x, y, z);
        var meta = world.getBlockMetadata(x, y, z);

        return new FluidState(fluidOf(block), isSourceBlock(block, meta));
    }

    /**
     * The fluid a block holds: vanilla water and lava (still or flowing) and Forge fluid blocks.
     */
    public static Fluid fluidOf(Block block) {
        if (block instanceof IFluidBlock fluidBlock && fluidBlock.getFluid() != null)
            return fluidBlock.getFluid();

        if (block instanceof BlockLiquid) {
            if (block.getMaterial() == Material.water)
                return FluidRegistry.WATER;

            if (block.getMaterial() == Material.lava)
                return FluidRegistry.LAVA;
        }

        var lookup = FluidRegistry.lookupFluidForBlock(block);

        return lookup == null ? Fluids.EMPTY : lookup;
    }

    private static boolean isSourceBlock(Block block, int meta) {
        if (block instanceof BlockLiquid)
            return meta == 0;

        if (block instanceof BlockFluidBase)
            return meta == 0;

        return block instanceof IFluidBlock;
    }

    public Fluid getType() {
        return fluid;
    }

    public boolean isSource() {
        return fluid != Fluids.EMPTY && source;
    }

    public boolean isEmpty() {
        return fluid == Fluids.EMPTY;
    }

    /**
     * Upstream keys fluids by their type's name; here the Forge fluid name.
     */
    public String getFluidKey() {
        return fluid.getName();
    }
}
