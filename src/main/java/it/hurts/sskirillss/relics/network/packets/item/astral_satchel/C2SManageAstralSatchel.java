package it.hurts.sskirillss.relics.network.packets.item.astral_satchel;

import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import it.hurts.sskirillss.relics.init.RelicsDataComponents;
import it.hurts.sskirillss.relics.items.AstralSatchelItem;
import it.hurts.sskirillss.relics.items.AstralSatchelItem.WindowScale;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import it.hurts.sskirillss.relics.network.IPayloadContext;
import lombok.AllArgsConstructor;
import lombok.Data;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;

import java.util.LinkedHashSet;
import java.util.UUID;

/**
 * An action on a satchel's contents from the storage overlay of an inventory screen ("storage management" rank).
 */
@Data
@AllArgsConstructor
public class C2SManageAstralSatchel implements CustomPacketPayload {
    /** Upstream reads at most {@code Inventory.SLOT_OFFHAND + 1} slot indices. */
    private static final int MAX_SLOTS = 41;

    private final int container;
    private final int slot;
    private final Action action;
    private final int[] slots;
    private final UUID entry;
    private final UUID held;
    private final float x;
    private final float y;

    public static final Type<C2SManageAstralSatchel> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "astral_satchel/manage"));

    public static final StreamCodec<ByteBuf, C2SManageAstralSatchel> STREAM_CODEC = StreamCodec.of(
            (buffer, packet) -> {
                ByteBufUtils.writeVarInt(buffer, packet.container, 5);
                ByteBufUtils.writeVarInt(buffer, packet.slot, 5);
                ByteBufUtils.writeVarInt(buffer, packet.action.ordinal(), 5);
                ByteBufUtils.writeVarInt(buffer, packet.slots.length, 5);

                for (var index : packet.slots)
                    ByteBufUtils.writeVarInt(buffer, index, 5);

                writeNullable(buffer, packet.entry);
                writeNullable(buffer, packet.held);
                buffer.writeFloat(packet.x);
                buffer.writeFloat(packet.y);
            },
            buffer -> {
                var container = ByteBufUtils.readVarInt(buffer, 5);
                var slot = ByteBufUtils.readVarInt(buffer, 5);
                var ordinal = ByteBufUtils.readVarInt(buffer, 5);

                if (ordinal < 0 || ordinal >= Action.values().length)
                    throw new DecoderException("Unknown astral satchel action " + ordinal);

                var length = ByteBufUtils.readVarInt(buffer, 5);

                if (length < 0 || length > MAX_SLOTS)
                    throw new DecoderException("VarIntArray with size " + length + " is bigger than allowed " + MAX_SLOTS);

                var slots = new int[length];

                for (var i = 0; i < length; i++)
                    slots[i] = ByteBufUtils.readVarInt(buffer, 5);

                return new C2SManageAstralSatchel(container, slot, Action.values()[ordinal], slots, readNullable(buffer), readNullable(buffer), buffer.readFloat(), buffer.readFloat());
            }
    );

    private static void writeNullable(ByteBuf buffer, UUID id) {
        buffer.writeBoolean(id != null);

        if (id != null)
            ByteBufCodecs.UUID.encode(buffer, id);
    }

    private static UUID readNullable(ByteBuf buffer) {
        return buffer.readBoolean() ? ByteBufCodecs.UUID.decode(buffer) : null;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> apply(ctx.player()));
    }

    public void apply(EntityPlayer player) {
        if (action == Action.CLOSE) {
            if (!AstralSatchelItem.isActive(player))
                AstralSatchelItem.setOpenSlot(player, -1);

            return;
        }

        var source = DescriptionUtils.getEditableRelicSlot(player, container, slot);

        if (!AstralSatchelItem.canManage(player, source) || !Float.isFinite(x) || !Float.isFinite(y))
            return;

        AstralSatchelItem.setOpenSlot(player, source.getSlotIndex());

        if (action == Action.OPEN)
            return;

        var menu = DescriptionUtils.getContainerMenu(player);
        var satchel = source.getStack();
        var placing = action == Action.PLACE || action == Action.PLACE_ONE;

        if (action == Action.RESIZE) {
            var area = AstralSatchelItem.getMaxWindowArea(player, satchel);

            RelicsDataComponents.ASTRAL_SATCHEL_WINDOW_SCALE.set(satchel, WindowScale.fit(x, y, area));
        } else if (action == Action.COLLECT) {
            if (entry == null)
                return;

            AstralSatchelItem.collect(player, satchel, entry);
        } else if (placing && held == null) {
            AstralSatchelItem.store(player, satchel, null, entry, action == Action.PLACE_ONE, x, y);
        } else if (player.inventory.getItemStack() != null) {
            return;
        } else if (placing || action == Action.QUICK_MOVE && slots.length == 1) {
            var targets = new LinkedHashSet<Slot>();

            for (var index : slots) {
                if (index < 0 || index >= menu.inventorySlots.size() || index == slot)
                    return;

                var target = menu.getSlot(index);

                // 1.7.10 has no inactive or fake slots.
                if (target.inventory != player.inventory || placing && !menu.canDragIntoSlot(target))
                    return;

                targets.add(target);
            }

            if (placing)
                AstralSatchelItem.move(player, satchel, held, entry, targets, action == Action.PLACE_ONE, x, y);
            else
                AstralSatchelItem.store(player, satchel, targets.iterator().next(), null, false, x, y);
        } else if (held == null && entry != null) {
            if (action == Action.SWAP) {
                if (slots.length != 1)
                    return;

                AstralSatchelItem.swap(player, satchel, entry, slots[0], x, y);
            } else
                AstralSatchelItem.take(player, satchel, entry, action);
        }

        menu.detectAndSendChanges();

        // The cursor stack changed outside a vanilla click: send it (modern broadcastChanges does).
        if (player instanceof EntityPlayerMP serverPlayer)
            serverPlayer.updateHeldItem();
    }

    public enum Action {
        PICKUP, PICKUP_ONE, QUICK_MOVE, PLACE, PLACE_ONE, CLONE, SWAP, THROW_ONE, THROW_STACK, COLLECT, OPEN, CLOSE, RESIZE
    }
}
