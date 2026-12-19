package it.hurts.sskirillss.relics.utils.mc.fluid;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

/**
 * Modern {@code Fluids} over Forge 1.7.10 fluids. {@link #EMPTY} stands for "no fluid" and is never registered.
 */
public final class Fluids {
    public static final Fluid EMPTY = new Fluid("relics_empty");
    public static final Fluid WATER = FluidRegistry.WATER;
    public static final Fluid LAVA = FluidRegistry.LAVA;

    private Fluids() {
    }

    /**
     * The fluid with that registry name ({@code water}, {@code lava}, a mod's fluid...), or {@link #EMPTY}.
     */
    public static Fluid byName(String name) {
        var fluid = name == null ? null : FluidRegistry.getFluid(name);

        return fluid == null ? EMPTY : fluid;
    }
}
