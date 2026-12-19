package it.hurts.sskirillss.relics.init;

import it.hurts.sskirillss.relics.entities.RelicExperienceOrbEntity;
import it.hurts.sskirillss.relics.entities.ThrownRelicExperienceBottle;

import cpw.mods.fml.common.registry.EntityRegistry;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.entities.RollerSparkEntity;
import it.hurts.sskirillss.relics.entities.ReflectiveOrbEntity;
import it.hurts.sskirillss.relics.entities.GoldenToothEntity;
import it.hurts.sskirillss.relics.entities.ElectricSparkEntity;
import it.hurts.sskirillss.relics.entities.ChainedElectricityEntity;
import it.hurts.sskirillss.relics.entities.SelfSacrificeProjectileEntity;
import it.hurts.sskirillss.relics.entities.LeavesBlockEntity;
import it.hurts.sskirillss.relics.entities.GhostlyFogEntity;
import it.hurts.sskirillss.relics.entities.GlitchyIllusionEntity;
import it.hurts.sskirillss.relics.entities.FallingStarShockwaveBlockEntity;
import it.hurts.sskirillss.relics.entities.relic.midnight_mantle.FallingStarEntity;
import it.hurts.sskirillss.relics.entities.relic.midnight_mantle.ConstellationStarEntity;
import it.hurts.sskirillss.relics.entities.ShockwaveBlockEntity;
import it.hurts.sskirillss.relics.entities.SpringyBootShockwaveBlockEntity;
import it.hurts.sskirillss.relics.entities.compat.EntityType;
import it.hurts.sskirillss.relics.entities.compat.MobCategory;
import net.minecraft.entity.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Relics entities. FML network ids follow the order of this file, so keep adding at the end.
 */
public class RelicsEntities {
    private static final List<EntityHolder<?>> ENTITIES = new ArrayList<>();

    public static final EntityHolder<RollerSparkEntity> ROLLER_SPARK = register("roller_spark",
            EntityType.Builder.of(RollerSparkEntity::new, RollerSparkEntity.class, MobCategory.MISC)
                    .sized(0.15F, 0.15F));

    public static final EntityHolder<ShockwaveBlockEntity> SHOCKWAVE_BLOCK = register("shockwave_block",
            EntityType.Builder.of(ShockwaveBlockEntity::new, ShockwaveBlockEntity.class, MobCategory.MISC)
                    .sized(1F, 1F));

    // 1.7.10 registers entities by class, so upstream's subclasses of SHOCKWAVE_BLOCK get their own entries.
    public static final EntityHolder<SpringyBootShockwaveBlockEntity> SPRINGY_BOOT_SHOCKWAVE_BLOCK = register("springy_boot_shockwave_block",
            EntityType.Builder.of(SpringyBootShockwaveBlockEntity::new, SpringyBootShockwaveBlockEntity.class, MobCategory.MISC)
                    .sized(1F, 1F));

    public static final EntityHolder<ReflectiveOrbEntity> REFLECTIVE_ORB = register("reflective_orb",
            EntityType.Builder.of(ReflectiveOrbEntity::new, ReflectiveOrbEntity.class, MobCategory.MISC)
                    .sized(0.4F, 0.4F));

    public static final EntityHolder<GoldenToothEntity> GOLDEN_TOOTH = register("golden_tooth",
            EntityType.Builder.of(GoldenToothEntity::new, GoldenToothEntity.class, MobCategory.MISC)
                    .sized(0.35F, 0.5F));

    public static final EntityHolder<ElectricSparkEntity> ELECTRIC_SPARK = register("electric_spark",
            EntityType.Builder.of(ElectricSparkEntity::new, ElectricSparkEntity.class, MobCategory.MISC)
                    .sized(0.5F, 0.5F));

    public static final EntityHolder<ChainedElectricityEntity> KINETIC_ELECTRICITY = register("kinetic_electricity",
            EntityType.Builder.of(ChainedElectricityEntity::new, ChainedElectricityEntity.class, MobCategory.MISC)
                    .sized(0.4F, 0.4F));

    public static final EntityHolder<SelfSacrificeProjectileEntity> SELF_SACRIFICE_PROJECTILE = register("self_sacrifice_projectile",
            EntityType.Builder.of(SelfSacrificeProjectileEntity::new, SelfSacrificeProjectileEntity.class, MobCategory.MISC)
                    .sized(0.35F, 0.35F));

    public static final EntityHolder<LeavesBlockEntity> LEAVES_BLOCK = register("leaves_block",
            EntityType.Builder.of(LeavesBlockEntity::new, LeavesBlockEntity.class, MobCategory.MISC)
                    .sized(0.75F, 0.75F));

    public static final EntityHolder<GhostlyFogEntity> GHOSTLY_FOG = register("ghostly_fog",
            EntityType.Builder.of(GhostlyFogEntity::new, GhostlyFogEntity.class, MobCategory.MISC)
                    .sized(0.35F, 0.35F));

    public static final EntityHolder<FallingStarEntity> FALLING_STAR = register("falling_star",
            EntityType.Builder.of(FallingStarEntity::new, FallingStarEntity.class, MobCategory.MISC)
                    .sized(0.5F, 0.5F));

    public static final EntityHolder<ConstellationStarEntity> CONSTELLATION_STAR = register("constellation_star",
            EntityType.Builder.of(ConstellationStarEntity::new, ConstellationStarEntity.class, MobCategory.MISC)
                    .sized(0.5F, 0.5F));

    // A subclass of SHOCKWAVE_BLOCK upstream; 1.7.10 registers entities by class.
    public static final EntityHolder<FallingStarShockwaveBlockEntity> FALLING_STAR_SHOCKWAVE_BLOCK = register("falling_star_shockwave_block",
            EntityType.Builder.of(FallingStarShockwaveBlockEntity::new, FallingStarShockwaveBlockEntity.class, MobCategory.MISC)
                    .sized(1F, 1F));

    public static final EntityHolder<GlitchyIllusionEntity> GLITCHY_ILLUSION = register("glitchy_illusion",
            EntityType.Builder.of(GlitchyIllusionEntity::new, GlitchyIllusionEntity.class, MobCategory.MISC)
                    .sized(0.6F, 1.8F));

    public static final EntityHolder<RelicExperienceOrbEntity> RELIC_EXPERIENCE_ORB = register("relic_experience_orb",
            EntityType.Builder.of(RelicExperienceOrbEntity::new, RelicExperienceOrbEntity.class, MobCategory.MISC)
                    .sized(0.25F, 0.25F));

    public static final EntityHolder<ThrownRelicExperienceBottle> THROWN_RELIC_EXPERIENCE_BOTTLE = register("thrown_relic_experience_bottle",
            EntityType.Builder.of(ThrownRelicExperienceBottle::new, ThrownRelicExperienceBottle.class, MobCategory.MISC)
                    .sized(0.25F, 0.25F));

    private static <T extends Entity> EntityHolder<T> register(String name, EntityType.Builder<T> builder) {
        var holder = new EntityHolder<>(builder.build(name));

        ENTITIES.add(holder);

        return holder;
    }

    /**
     * Registers every entity with FML; call in pre-init on both sides.
     */
    public static void register() {
        int id = 0;

        for (var holder : ENTITIES) {
            var type = holder.get();

            EntityRegistry.registerModEntity(type.getEntityClass(), type.getName(), id++, Relics.instance,
                    type.getTrackingRange() * 16, type.getUpdateInterval(), type.sendsVelocity());
        }
    }

    public static List<EntityHolder<?>> all() {
        return ENTITIES;
    }

    public static final class EntityHolder<T extends Entity> implements Supplier<EntityType<T>> {
        private final EntityType<T> type;

        private EntityHolder(EntityType<T> type) {
            this.type = type;
        }

        @Override
        public EntityType<T> get() {
            return type;
        }
    }
}
