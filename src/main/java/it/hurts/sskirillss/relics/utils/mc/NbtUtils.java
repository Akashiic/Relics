package it.hurts.sskirillss.relics.utils.mc;

import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;

import java.util.Optional;

/**
 * Modern {@code NbtUtils} for the values Relics saves: block positions and block states.
 */
public final class NbtUtils {
    private NbtUtils() {
    }

    public static NBTTagCompound writeBlockPos(BlockPos pos) {
        var tag = new NBTTagCompound();

        tag.setInteger("X", pos.getX());
        tag.setInteger("Y", pos.getY());
        tag.setInteger("Z", pos.getZ());

        return tag;
    }

    public static Optional<BlockPos> readBlockPos(NBTTagCompound parent, String key) {
        if (!parent.hasKey(key))
            return Optional.empty();

        var tag = parent.getCompoundTag(key);

        return Optional.of(new BlockPos(tag.getInteger("X"), tag.getInteger("Y"), tag.getInteger("Z")));
    }

    public static NBTTagCompound writeBlockState(BlockState state) {
        var tag = new NBTTagCompound();

        tag.setString("Name", String.valueOf(Block.blockRegistry.getNameForObject(state.getBlock())));
        tag.setInteger("Meta", state.getMeta());

        return tag;
    }

    public static BlockState readBlockState(NBTTagCompound tag) {
        var block = (Block) Block.blockRegistry.getObject(tag.getString("Name"));

        return BlockState.of(block == null ? net.minecraft.init.Blocks.air : block, tag.getInteger("Meta"));
    }
}
