package it.hurts.sskirillss.relics.misc.codec;

import net.minecraft.nbt.NBTTagCompound;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

final class NbtCodecUtils {
    private NbtCodecUtils() {
    }

    @SuppressWarnings("unchecked")
    static List<String> keys(NBTTagCompound compound) {
        return new ArrayList<>((Set<String>) compound.func_150296_c());
    }
}
