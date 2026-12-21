package it.hurts.sskirillss.relics.init;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingEvent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Modern {@code Attributes} as 1.7.10 attributes. Those 1.7.10 lacks are Relics' own, registered on a living entity
 * the first time they are asked for; step height, gravity and jump strength then act every tick, as a difference from
 * their base, so values set by other mods are kept.
 */
public final class RelicsAttributes {
    public static final IAttribute MAX_HEALTH = SharedMonsterAttributes.maxHealth;
    public static final IAttribute MOVEMENT_SPEED = SharedMonsterAttributes.movementSpeed;
    public static final IAttribute ATTACK_DAMAGE = SharedMonsterAttributes.attackDamage;
    public static final IAttribute KNOCKBACK_RESISTANCE = SharedMonsterAttributes.knockbackResistance;
    public static final IAttribute FOLLOW_RANGE = SharedMonsterAttributes.followRange;

    /**
     * Base 0.6 like modern players; the entity's step height moves by the difference.
     */
    public static final IAttribute STEP_HEIGHT = new RangedAttribute("relics.stepHeight", 0.6D, 0D, 10D).setDescription("Step Height").setShouldWatch(true);

    /**
     * Base 0.08 like vanilla; while airborne the entity falls faster or slower by the difference.
     */
    public static final IAttribute GRAVITY = new RangedAttribute("relics.gravity", 0.08D, -1D, 1D).setDescription("Gravity").setShouldWatch(true);

    /**
     * Base 0.42 like vanilla's jump; jumps get the difference.
     */
    public static final IAttribute JUMP_STRENGTH = new RangedAttribute("relics.jumpStrength", 0.42D, 0D, 32D).setDescription("Jump Strength").setShouldWatch(true);

    /**
     * Kept for relic stats; 1.7.10 has no attack cooldown, so it changes nothing by itself.
     */
    public static final IAttribute ATTACK_SPEED = new RangedAttribute("relics.attackSpeed", 4D, 0D, 1024D).setDescription("Attack Speed").setShouldWatch(true);

    /**
     * Cap of the absorption a relic may give (1.7.10 itself has no cap).
     */
    public static final IAttribute MAX_ABSORPTION = new RangedAttribute("relics.maxAbsorption", 0D, 0D, 2048D).setDescription("Max Absorption").setShouldWatch(true);

    /**
     * Reach for interacting with entities; read by relics, not by 1.7.10's own reach.
     */
    public static final IAttribute ENTITY_INTERACTION_RANGE = new RangedAttribute("relics.entityInteractionRange", 3D, 0D, 64D).setDescription("Entity Interaction Range").setShouldWatch(true);

    private RelicsAttributes() {
    }

    /**
     * The entity's instance of an attribute, registering Relics' own attributes on first use.
     */
    public static IAttributeInstance instance(EntityLivingBase entity, IAttribute attribute) {
        var map = entity.getAttributeMap();
        var instance = map.getAttributeInstance(attribute);

        if (instance == null) {
            // A client may already know the attribute by name from the server's sync.
            instance = map.getAttributeInstanceByName(attribute.getAttributeUnlocalizedName());

            if (instance == null)
                instance = map.registerAttribute(attribute);
        }

        return instance;
    }

    private static double value(EntityLivingBase entity, IAttribute attribute) {
        var instance = entity.getAttributeMap().getAttributeInstanceByName(attribute.getAttributeUnlocalizedName());

        return instance == null ? attribute.getDefaultValue() : instance.getAttributeValue();
    }

    public static class Events {
        // Fired for every living entity on the client and the integrated server's threads at once in singleplayer. Each
        // side's entities are its own objects, so each thread keeps its own map: no lock shared by the two threads, and
        // no map lookup at all while no entity of this side has a step height of its own.
        private final ThreadLocal<Map<EntityLivingBase, Float>> appliedStep = ThreadLocal.withInitial(WeakHashMap::new);

        @SubscribeEvent
        public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
            var entity = event.entityLiving;

            // Step height: replace last tick's difference with this tick's.
            float step = (float) (value(entity, STEP_HEIGHT) - STEP_HEIGHT.getDefaultValue());
            var applied = appliedStep.get();

            if (step != 0F || !applied.isEmpty()) {
                var previous = applied.get(entity);

                if (previous != null || step != 0F) {
                    entity.stepHeight += step - (previous == null ? 0F : previous);

                    if (step == 0F)
                        applied.remove(entity);
                    else
                        applied.put(entity, step);
                }
            }

            // Gravity, applied before 1.7.10 subtracts its own 0.08 in the movement code.
            double gravity = value(entity, GRAVITY) - GRAVITY.getDefaultValue();

            if (gravity != 0D && !entity.onGround && !entity.isInWater() && !entity.handleLavaMovement()
                    && !(entity instanceof EntityPlayer player && player.capabilities.isFlying))
                entity.motionY -= gravity;
        }

        @SubscribeEvent
        public void onJump(LivingEvent.LivingJumpEvent event) {
            double jump = value(event.entityLiving, JUMP_STRENGTH) - JUMP_STRENGTH.getDefaultValue();

            if (jump != 0D)
                event.entityLiving.motionY += jump;
        }
    }
}
