package it.hurts.sskirillss.relics.items;

import net.minecraft.entity.EntityList;
import it.hurts.sskirillss.relics.utils.ItemUtils;
import it.hurts.sskirillss.relics.utils.WorldUtils;
import it.hurts.sskirillss.relics.utils.mc.BlockPos;
import it.hurts.sskirillss.relics.misc.codec.Codec;
import it.hurts.sskirillss.relics.misc.codec.RecordCodecBuilder;
import it.hurts.sskirillss.relics.init.RelicsDataComponents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import it.hurts.sskirillss.relics.client.compat.SoundEvents;
import it.hurts.sskirillss.relics.items.compat.InteractionHand;
import it.hurts.sskirillss.relics.items.compat.InteractionResultHolder;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import it.hurts.sskirillss.relics.items.compat.Rarity;
import net.minecraft.world.World;

import java.util.UUID;

public class PetBoneItem extends ItemBase {
    public PetBoneItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(World level, EntityPlayer player, InteractionHand hand) {
        var stack = player.getHeldItem();

        if (level.isRemote)
            return InteractionResultHolder.pass(stack);

        var data = RelicsDataComponents.PET_BONE_DATA.getOrDefault(stack, PetBoneData.EMPTY);

        if (!data.isValid() || data.collectedHealth() < data.requiredHealth())
            return InteractionResultHolder.fail(stack);

        // 1.7.10 names entity types with EntityList strings (saved by fromEntity).
        var entity = EntityList.createEntityByName(data.entityType(), level);

        if (!(entity instanceof EntityLivingBase living))
            return InteractionResultHolder.fail(stack);

        var tag = (NBTTagCompound) data.entityData().copy();

        tag.removeTag("UUIDMost");
        tag.removeTag("UUIDLeast");
        tag.removeTag("Pos");
        tag.removeTag("Motion");
        tag.removeTag("Rotation");
        // 1.7.10 saves the dimension too (upstream does not): the pet takes the one it is revived in.
        tag.removeTag("Dimension");

        living.readFromNBT(tag);
        living.setLocationAndAngles(player.posX, player.boundingBox.minY, player.posZ, player.rotationYaw, player.rotationPitch);
        living.setHealth(living.getMaxHealth());

        level.spawnEntityInWorld(living);
        WorldUtils.playSound(level, BlockPos.of(player), new it.hurts.sskirillss.relics.utils.mc.SoundEvent("minecraft", "random.levelup"), 0.8F, 1.1F);

        if (!player.capabilities.isCreativeMode)
            ItemUtils.shrink(stack, 1);

        return InteractionResultHolder.sidedSuccess(stack, level.isRemote);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        var data = RelicsDataComponents.PET_BONE_DATA.getOrDefault(stack, PetBoneData.EMPTY);

        return data.isValid() && data.requiredHealth() > 0D
                && data.collectedHealth() < data.requiredHealth();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        var data = RelicsDataComponents.PET_BONE_DATA.getOrDefault(stack, PetBoneData.EMPTY);

        if (!data.isValid() || data.requiredHealth() <= 0D)
            return 0;

        var progress = (float) (data.collectedHealth() / data.requiredHealth());

        return Math.round(Math.clamp(progress, 0F, 1F) * 13F);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        var data = RelicsDataComponents.PET_BONE_DATA.getOrDefault(stack, PetBoneData.EMPTY);

        if (!data.isValid() || data.requiredHealth() <= 0D)
            return super.getBarColor(stack);

        var progress = Math.clamp((float) (data.collectedHealth() / data.requiredHealth()), 0F, 1F);

        return java.awt.Color.HSBtoRGB(progress / 3F, 1F, 1F);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        var data = RelicsDataComponents.PET_BONE_DATA.getOrDefault(stack, PetBoneData.EMPTY);

        return data.isValid() && data.collectedHealth() >= data.requiredHealth();
    }

    public record PetBoneData(String entityType, NBTTagCompound entityData, double requiredHealth, double collectedHealth, UUID owner) {
        public static final Codec<PetBoneData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("entity_type").forGetter(PetBoneData::entityType),
                Codec.COMPOUND_TAG.fieldOf("entity_data").forGetter(PetBoneData::entityData),
                Codec.DOUBLE.fieldOf("required_health").forGetter(PetBoneData::requiredHealth),
                Codec.DOUBLE.fieldOf("collected_health").forGetter(PetBoneData::collectedHealth),
                Codec.UUID.fieldOf("owner").forGetter(PetBoneData::owner)
        ).apply(instance, PetBoneData::new));

        public static final PetBoneData EMPTY = new PetBoneData("", new NBTTagCompound(), 0D, 0D, new UUID(0L, 0L));

        public static PetBoneData fromEntity(EntityLivingBase entity, UUID owner, double requiredHealth) {
            var data = new NBTTagCompound();

            entity.writeToNBT(data);

            data.removeTag("UUIDMost");
            data.removeTag("UUIDLeast");
            data.removeTag("Pos");
            data.removeTag("Motion");
            data.removeTag("Rotation");
            data.removeTag("Dimension");

            var typeId = EntityList.getEntityString(entity);

            return new PetBoneData(typeId, data, Math.max(1D, requiredHealth), 0D, owner);
        }

        public boolean isValid() {
            return !this.entityType().trim().isEmpty() && this.requiredHealth() > 0D && !this.owner().equals(new UUID(0L, 0L));
        }

        public PetBoneData withCollectedHealth(double health) {
            return new PetBoneData(this.entityType(), this.entityData(), this.requiredHealth(), Math.max(0D, health), this.owner());
        }
    }
}
