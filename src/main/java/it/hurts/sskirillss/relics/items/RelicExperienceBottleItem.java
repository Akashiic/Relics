package it.hurts.sskirillss.relics.items;

import it.hurts.sskirillss.relics.entities.ThrownRelicExperienceBottle;
import it.hurts.sskirillss.relics.items.compat.Rarity;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorProjectileDispense;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * Bottle of relic experience: thrown like a bottle o' enchanting, it breaks into orbs that only relics take.
 */
public class RelicExperienceBottleItem extends ItemBase {
    public RelicExperienceBottleItem() {
        super(new Properties().rarity(Rarity.UNCOMMON));
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));

        if (!world.isRemote) {
            var bottle = new ThrownRelicExperienceBottle(world, player);

            bottle.shootFromRotation(player, player.rotationPitch, player.rotationYaw, -20F, 0.7F, 1F);

            world.spawnEntityInWorld(bottle);
        }

        if (!player.capabilities.isCreativeMode)
            stack.stackSize--;

        return stack;
    }

    @Override
    public boolean hasEffect(ItemStack stack, int pass) {
        return true;
    }

    /**
     * Dispensers throw it (upstream: {@code RelicsDispenserBehaviors}).
     */
    public void registerDispenserBehavior() {
        BlockDispenser.dispenseBehaviorRegistry.putObject(this, new BehaviorProjectileDispense() {
            @Override
            protected IProjectile getProjectileEntity(World world, IPosition position) {
                return new ThrownRelicExperienceBottle(world, position.getX(), position.getY(), position.getZ());
            }
        });
    }
}
