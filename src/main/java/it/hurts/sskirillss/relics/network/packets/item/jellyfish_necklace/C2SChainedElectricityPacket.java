package it.hurts.sskirillss.relics.network.packets.item.jellyfish_necklace;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.entities.ChainedElectricityEntity;
import it.hurts.sskirillss.relics.init.RelicsDataComponents;
import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.items.relics.belt.KineticBeltItem;
import io.netty.buffer.ByteBuf;
import cpw.mods.fml.common.network.ByteBufUtils;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.player.EntityPlayerMP;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import it.hurts.sskirillss.relics.network.IPayloadContext;
import it.hurts.sskirillss.relics.utils.curios.CuriosApi;

public record C2SChainedElectricityPacket(double x, double y, double z, float damage, int lifetime, boolean flawless, String slotId, int slotIndex) implements CustomPacketPayload {
    public static final Type<C2SChainedElectricityPacket> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "jellyfish_necklace/chained_electricity"));
    public static final StreamCodec<ByteBuf, C2SChainedElectricityPacket> STREAM_CODEC =
            StreamCodec.of(
                    (buffer, packet) -> {
                        buffer.writeDouble(packet.x);
                        buffer.writeDouble(packet.y);
                        buffer.writeDouble(packet.z);
                        buffer.writeFloat(packet.damage);
                        buffer.writeInt(packet.lifetime);
                        buffer.writeBoolean(packet.flawless);
                        ByteBufUtils.writeUTF8String(buffer, packet.slotId);
                        buffer.writeInt(packet.slotIndex);
                    },
                    buffer -> new C2SChainedElectricityPacket(
                            buffer.readDouble(),
                            buffer.readDouble(),
                            buffer.readDouble(),
                            buffer.readFloat(),
                            buffer.readInt(),
                            buffer.readBoolean(),
                            ByteBufUtils.readUTF8String(buffer),
                            buffer.readInt()
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(C2SChainedElectricityPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof EntityPlayerMP player) || player.worldObj.isRemote)
                return;

            var level = player.worldObj;
            var position = new Vec3(packet.x, packet.y, packet.z);
            var slot = CuriosApi.getCuriosInventory(player).flatMap(inventory -> inventory.findCurio(packet.slotId, packet.slotIndex));

            if (slot.isEmpty())
                return;

            var stack = slot.get().stack();

            if (!(stack != null && stack.getItem() instanceof KineticBeltItem relic) || !relic.isActive(stack))
                return;

            // The client only says where; what the spark does comes from the belt on the server (upstream trusted the
            // packet's damage, lifetime and look).
            var synergy = relic.getRelicData(player, stack).getAbilitiesData().getSynergyData("electricity");

            if (!synergy.isUnlocked() || !synergy.getMode().equals("enabled") || Vec3.position(player).distanceToSqr(position) > 16D)
                return;

            var damage = (float) synergy.getStatData("damage").getValue();
            var lifetime = (int) synergy.getStatData("lifetime").getValue();
            var flawless = relic.getRelicData(player, stack).isVisuallyFlawless();

            ChainedElectricityEntity previous = null;
            var previousId = RelicsDataComponents.KINETIC_BELT_LAST_ELECTRICITY_ID.getOrDefault(stack, -1);
            var bestDistance = Double.MAX_VALUE;

            if (previousId >= 0) {
                var raw = level.getEntityByID(previousId);

                if (raw instanceof ChainedElectricityEntity candidate && candidate.isAlive() && candidate.getOwner() == player) {
                    bestDistance = candidate.position().distanceToSqr(position);

                    if (bestDistance < 1D)
                        return;

                    if (bestDistance <= 100D)
                        previous = candidate;
                }
            }

            var electricity = new ChainedElectricityEntity(RelicsEntities.KINETIC_ELECTRICITY.get(), player.worldObj);

            electricity.setLifetime(Math.max(1, lifetime));
            electricity.setDamage(Math.max(0F, damage));
            electricity.setFlawless(flawless);
            electricity.setPos(position);
            electricity.setOwner(player);
            electricity.setStack(stack);

            if (previous != null && bestDistance <= 100D)
                electricity.setPreviousEntity(previous);

            level.spawnEntityInWorld(electricity);

            RelicsDataComponents.KINETIC_BELT_LAST_ELECTRICITY_ID.set(stack, electricity.getId());
        });
    }
}
