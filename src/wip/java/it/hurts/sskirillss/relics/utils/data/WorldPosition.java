package it.hurts.sskirillss.relics.utils.data;

import it.hurts.sskirillss.relics.misc.codec.Codec;
import it.hurts.sskirillss.relics.misc.codec.RecordCodecBuilder;
import lombok.AllArgsConstructor;
import lombok.Data;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import it.hurts.sskirillss.relics.utils.mc.Vec3;

@Data
@AllArgsConstructor
public class WorldPosition {
    private ResourceKey<World> level;
    private Vec3 pos;

    public WorldPosition(Entity entity) {
        this.level = entity.worldObj.dimension();
        this.pos = entity.position();
    }

    public static final Codec<WorldPosition> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(ResourceKey.codec(Registries.DIMENSION).fieldOf("level").forGetter(WorldPosition::getLevel),
                            Vec3.CODEC.fieldOf("pos").forGetter(WorldPosition::getPos))
                    .apply(instance, WorldPosition::new)
    );

//    public static final StreamCodec<ByteBuf, WorldPosition> STREAM_CODEC = StreamCodec.composite(
//            ResourceKey.streamCodec(Registries.DIMENSION), WorldPosition::getLevel,
//            Vec3.CODEC, WorldPosition::getPos,
//            WorldPosition::new
//    );
}