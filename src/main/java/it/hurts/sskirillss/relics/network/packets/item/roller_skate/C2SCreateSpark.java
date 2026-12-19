package it.hurts.sskirillss.relics.network.packets.item.roller_skate;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.entities.RollerSparkEntity;
import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.items.relics.feet.RollerSkateItem;
import it.hurts.sskirillss.relics.misc.stream_codec.ExtendedStreamCodec;
import lombok.AllArgsConstructor;
import lombok.Data;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;
import it.hurts.sskirillss.relics.network.IPayloadContext;
import org.joml.Vector3f;
import it.hurts.sskirillss.relics.relic_containers.RelicStackResolver;

import java.util.UUID;

@Data
@AllArgsConstructor
public class C2SCreateSpark implements CustomPacketPayload {
    private final String identifier;
    private final int index;

    private final Vector3f pos;
    private final Vector3f motion;
    private final String owner;
    private final float damage;
    private final float ignite;
    private final boolean flawless;

    /**
     * Highest horizontal speed (blocks per tick) a skating player plausibly reaches.
     */
    private static final float MAX_SPEED = 1.5F;

    public static final Type<C2SCreateSpark> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "roller_skate/create_spark"));

    public static final StreamCodec<ByteBuf, C2SCreateSpark> STREAM_CODEC = ExtendedStreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, C2SCreateSpark::getIdentifier,
            ByteBufCodecs.INT, C2SCreateSpark::getIndex,
            ByteBufCodecs.VECTOR3F, C2SCreateSpark::getPos,
            ByteBufCodecs.VECTOR3F, C2SCreateSpark::getMotion,
            ByteBufCodecs.STRING_UTF8, C2SCreateSpark::getOwner,
            ByteBufCodecs.FLOAT, C2SCreateSpark::getDamage,
            ByteBufCodecs.FLOAT, C2SCreateSpark::getIgnite,
            ByteBufCodecs.BOOL, C2SCreateSpark::isFlawless,
            C2SCreateSpark::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var player = ctx.player();
            var level = player.worldObj;

            var stack = RelicStackResolver.resolve(player, RelicStackResolver.BAUBLES, this.getIndex());

            if (stack == null || !(stack.getItem() instanceof RollerSkateItem relic))
                return;

            // The client works out the spark from its speed; the server caps what it accepts at the relic's stats.
            var ability = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData("skating");

            if (!ability.getRankModifierData("sparkling").isEnabled())
                return;

            var damage = Math.min(this.damage, (float) ability.getStatData("damage").getValue() * MAX_SPEED);
            var ignite = Math.min(this.ignite, (float) ability.getStatData("ignite").getValue() * MAX_SPEED);

            // Sparks come from the skater's feet; ignore positions far from the player.
            if (player.getDistanceSq(this.pos.x(), this.pos.y(), this.pos.z()) > 16D)
                return;

            var spark = new RollerSparkEntity(RelicsEntities.ROLLER_SPARK.get(), level);

            spark.setDeltaMovement(this.motion.x(), this.motion.y(), this.motion.z());
            spark.setPos(this.pos.x(), this.pos.y(), this.pos.z());
            spark.setFlawless(this.flawless);
            spark.setDamage(damage);
            spark.setIgnite(ignite);
            spark.setStack(stack);

            spark.setOwner(player);

            level.spawnEntityInWorld(spark);

            relic.getRelicData(player, stack).getAbilitiesData().getAbilityData("skating").getStatisticData().getMetricData("sparks_created").addValue(1);

            if (relic.getRelicData(player, stack).getAbilitiesData().getAbilityData("skating").getStatisticData().getMetricData("sparks_created").getValue() % 10 == 0)
                relic.getRelicData(player, stack).getLevelingData().addExperience("skating", "creating_sparks", 1);
        });
    }
}