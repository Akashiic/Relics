#!/usr/bin/env python3
"""
Mechanical first pass for porting upstream (NeoForge 1.21.1) Relics sources to 1.7.10.

Usage: remap.py <file.java>...   (edits files in place)

It only rewrites things with an unambiguous 1.7.10 equivalent (imports, type names, event bus,
registries, compat shims under it.hurts.sskirillss.relics.utils.mc). Everything else is left for the
compiler to flag and for a human to port. See tools/porting/PORTING.md for the full mapping guide.
"""
import re
import sys

# (pattern, replacement) applied in order. Import rewrites come first.
IMPORTS = [
    ('net.minecraft.world.item.ItemStack', 'net.minecraft.item.ItemStack'),
    ('net.minecraft.world.item.Item', 'net.minecraft.item.Item'),
    ('net.minecraft.world.entity.LivingEntity', 'net.minecraft.entity.EntityLivingBase'),
    ('net.minecraft.world.damagesource.DamageSource', 'net.minecraft.util.DamageSource'),
    ('net.minecraft.client.renderer.entity.EntityRendererProvider.Context', 'it.hurts.sskirillss.relics.client.compat.entity.EntityRendererProvider'),
    ('net.minecraft.world.phys.AABB', 'net.minecraft.util.AxisAlignedBB'),
    ('net.minecraft.client.renderer.entity.ItemRenderer', 'it.hurts.sskirillss.relics.client.compat.model.ItemRenderer'),
    ('net.minecraft.world.entity.player.Player', 'net.minecraft.entity.player.EntityPlayer'),
    ('net.minecraft.server.level.ServerPlayer', 'net.minecraft.entity.player.EntityPlayerMP'),
    ('net.minecraft.world.entity.EntityType', 'it.hurts.sskirillss.relics.entities.compat.EntityType'),
    ('net.minecraft.world.entity.MobCategory', 'it.hurts.sskirillss.relics.entities.compat.MobCategory'),
    ('net.minecraft.world.entity.MoverType', 'it.hurts.sskirillss.relics.entities.compat.MoverType'),
    ('net.minecraft.network.syncher.SynchedEntityData', 'it.hurts.sskirillss.relics.entities.compat.SynchedEntityData'),
    ('net.minecraft.network.syncher.EntityDataAccessor', 'it.hurts.sskirillss.relics.entities.compat.EntityDataAccessor'),
    ('net.minecraft.network.syncher.EntityDataSerializers', 'it.hurts.sskirillss.relics.entities.compat.EntityDataSerializers'),
    ('net.minecraft.world.entity.projectile.ThrowableProjectile', 'it.hurts.sskirillss.relics.entities.compat.ModernThrowableProjectile'),
    ('net.minecraft.world.entity.projectile.Projectile', 'it.hurts.sskirillss.relics.entities.compat.ModernProjectile'),
    ('net.minecraft.world.phys.EntityHitResult', 'it.hurts.sskirillss.relics.entities.compat.EntityHitResult'),
    ('net.minecraft.world.phys.BlockHitResult', 'it.hurts.sskirillss.relics.entities.compat.BlockHitResult'),
    ('net.minecraft.world.phys.HitResult', 'it.hurts.sskirillss.relics.entities.compat.HitResult'),
    ('net.minecraft.world.entity.Entity', 'net.minecraft.entity.Entity'),
    ('net.neoforged.neoforge.fluids.FluidStack', 'net.minecraftforge.fluids.FluidStack'),
    ('net.minecraft.world.level.material.FluidState', 'it.hurts.sskirillss.relics.utils.mc.fluid.FluidState'),
    ('net.minecraft.world.level.material.Fluid', 'net.minecraftforge.fluids.Fluid'),
    ('net.minecraft.world.level.material.Fluids', 'it.hurts.sskirillss.relics.utils.mc.fluid.Fluids'),
    ('net.neoforged.neoforge.event.entity.living.LivingDropsEvent', 'net.minecraftforge.event.entity.living.LivingDropsEvent'),
    ('net.minecraft.world.entity.OwnableEntity', 'net.minecraft.entity.IEntityOwnable'),
    ('net.minecraft.world.InteractionResultHolder', 'it.hurts.sskirillss.relics.items.compat.InteractionResultHolder'),
    ('net.minecraft.world.InteractionResult', 'it.hurts.sskirillss.relics.items.compat.InteractionResult'),
    ('net.minecraft.world.InteractionHand', 'it.hurts.sskirillss.relics.items.compat.InteractionHand'),
    ('net.minecraft.world.item.Rarity', 'it.hurts.sskirillss.relics.items.compat.Rarity'),
    ('top.theillusivec4.curios.api.CuriosApi', 'it.hurts.sskirillss.relics.utils.curios.CuriosApi'),
    ('net.neoforged.neoforge.event.entity.player.PlayerXpEvent', 'net.minecraftforge.event.entity.player.PlayerPickupXpEvent'),
    ('net.minecraft.world.level.ChunkPos', 'it.hurts.sskirillss.relics.utils.mc.ChunkPos'),
    ('net.minecraft.core.particles.ParticleOptions', 'it.hurts.sskirillss.relics.particles.ParticleOptions'),
    ('net.minecraft.core.particles.ParticleTypes', 'it.hurts.sskirillss.relics.particles.VanillaParticleOptions'),
    ('net.minecraft.world.effect.MobEffects', 'net.minecraft.potion.Potion'),
    ('net.minecraft.world.effect.MobEffectInstance', 'net.minecraft.potion.PotionEffect'),
    ('net.minecraft.nbt.NbtUtils', 'it.hurts.sskirillss.relics.utils.mc.NbtUtils'),
    ('net.minecraft.world.item.Items', 'net.minecraft.init.Items'),
    ('net.minecraft.world.level.block.Blocks', 'net.minecraft.init.Blocks'),
    ('net.minecraft.core.Direction', 'it.hurts.sskirillss.relics.utils.mc.Direction'),
    ('net.minecraft.world.level.block.state.BlockState', 'it.hurts.sskirillss.relics.utils.mc.BlockState'),
    ('net.minecraft.world.level.Level', 'net.minecraft.world.World'),
    ('net.minecraft.server.level.ServerLevel', 'net.minecraft.world.WorldServer'),
    ('net.minecraft.nbt.CompoundTag', 'net.minecraft.nbt.NBTTagCompound'),
    ('net.minecraft.nbt.ListTag', 'net.minecraft.nbt.NBTTagList'),
    ('net.minecraft.nbt.Tag', 'net.minecraft.nbt.NBTBase'),
    ('net.minecraft.resources.ResourceLocation', 'net.minecraft.util.ResourceLocation'),
    ('net.minecraft.ChatFormatting', 'net.minecraft.util.EnumChatFormatting'),
    ('net.minecraft.util.ByIdMap', 'it.hurts.sskirillss.relics.utils.mc.ByIdMap'),
    ('net.minecraft.util.Mth', 'it.hurts.sskirillss.relics.utils.mc.Mth'),
    ('net.minecraft.util.RandomSource', 'java.util.Random'),
    ('net.minecraft.network.chat.MutableComponent', 'it.hurts.sskirillss.relics.utils.mc.Component.MutableComponent'),
    ('net.minecraft.network.chat.Component', 'it.hurts.sskirillss.relics.utils.mc.Component'),
    ('net.minecraft.network.chat.Style', 'it.hurts.sskirillss.relics.utils.mc.Style'),
    ('net.neoforged.bus.api.Event', 'cpw.mods.fml.common.eventhandler.Event'),
    ('net.neoforged.bus.api.SubscribeEvent', 'cpw.mods.fml.common.eventhandler.SubscribeEvent'),
    ('net.neoforged.bus.api.EventPriority', 'cpw.mods.fml.common.eventhandler.EventPriority'),
    ('net.neoforged.bus.api.ICancellableEvent', 'it.hurts.sskirillss.relics.utils.mc.ICancellableEvent'),
    ('net.neoforged.neoforge.common.NeoForge', 'it.hurts.sskirillss.relics.utils.mc.EventUtils'),
    ('net.neoforged.api.distmarker.Dist', 'cpw.mods.fml.relauncher.Side'),
    ('net.neoforged.api.distmarker.OnlyIn', 'cpw.mods.fml.relauncher.SideOnly'),
    ('io.netty.buffer.ByteBuf', 'io.netty.buffer.ByteBuf'),
    ('net.minecraft.network.protocol.common.custom.CustomPacketPayload', 'it.hurts.sskirillss.relics.network.CustomPacketPayload'),
    ('net.neoforged.neoforge.network.handling.IPayloadContext', 'it.hurts.sskirillss.relics.network.IPayloadContext'),
    ('net.neoforged.fml.common.EventBusSubscriber', 'com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber'),
    ('net.neoforged.neoforge.event.tick.PlayerTickEvent', 'cpw.mods.fml.common.gameevent.TickEvent'),
    ('net.neoforged.neoforge.event.tick.ServerTickEvent', 'cpw.mods.fml.common.gameevent.TickEvent'),
    ('net.neoforged.neoforge.client.event.ClientTickEvent', 'cpw.mods.fml.common.gameevent.TickEvent'),
    ('net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent', 'it.hurts.sskirillss.relics.api.events.living.LivingIncomingDamageEvent'),
    ('net.neoforged.neoforge.event.entity.living.LivingDamageEvent', 'it.hurts.sskirillss.relics.api.events.living.LivingDamageEvent'),
    ('net.minecraft.world.entity.ai.attributes.Attributes', 'it.hurts.sskirillss.relics.init.RelicsAttributes'),
    ('net.minecraft.world.entity.ai.attributes.AttributeModifier', 'it.hurts.sskirillss.relics.items.relics.base.data.RelicAttributeModifier'),
    ('net.neoforged.neoforge.event.entity.living.LivingDeathEvent', 'net.minecraftforge.event.entity.living.LivingDeathEvent'),
    ('net.neoforged.neoforge.event.entity.living.LivingHealEvent', 'net.minecraftforge.event.entity.living.LivingHealEvent'),
    ('net.neoforged.neoforge.event.entity.living.LivingEvent', 'net.minecraftforge.event.entity.living.LivingEvent'),
    ('net.neoforged.neoforge.event.entity.living.LivingFallEvent', 'net.minecraftforge.event.entity.living.LivingFallEvent'),
    ('net.neoforged.neoforge.event.entity.EntityEvent', 'net.minecraftforge.event.entity.EntityEvent'),
    ('net.neoforged.neoforge.event.entity.player.ItemTooltipEvent', 'net.minecraftforge.event.entity.player.ItemTooltipEvent'),
    ('net.minecraft.client.Minecraft', 'net.minecraft.client.Minecraft'),
    ('net.minecraft.network.RegistryFriendlyByteBuf', 'io.netty.buffer.ByteBuf'),
    ('net.minecraft.network.FriendlyByteBuf', 'io.netty.buffer.ByteBuf'),
    ('net.minecraft.network.codec.StreamCodec', 'it.hurts.sskirillss.relics.misc.codec.StreamCodec'),
    ('net.minecraft.network.codec.ByteBufCodecs', 'it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs'),
    # client UI/rendering compat layer (client/compat)
    ('net.minecraft.client.gui.GuiGraphics', 'it.hurts.sskirillss.relics.client.compat.GuiGraphics'),
    ('com.mojang.blaze3d.vertex.PoseStack', 'it.hurts.sskirillss.relics.client.compat.PoseStack'),
    ('com.mojang.blaze3d.systems.RenderSystem', 'it.hurts.sskirillss.relics.client.compat.RenderSystem'),
    ('com.mojang.math.Axis', 'it.hurts.sskirillss.relics.client.compat.Axis'),
    ('net.minecraft.client.gui.Font', 'it.hurts.sskirillss.relics.client.compat.Font'),
    ('net.minecraft.client.gui.screens.Screen', 'it.hurts.sskirillss.relics.client.compat.Screen'),
    ('net.minecraft.client.gui.components.AbstractButton', 'it.hurts.sskirillss.relics.client.compat.AbstractButton'),
    ('net.minecraft.client.gui.components.AbstractWidget', 'it.hurts.sskirillss.relics.client.compat.AbstractWidget'),
    ('net.minecraft.client.gui.components.Renderable', 'it.hurts.sskirillss.relics.client.compat.Renderable'),
    ('net.minecraft.client.gui.components.events.GuiEventListener', 'it.hurts.sskirillss.relics.client.compat.GuiEventListener'),
    ('net.minecraft.client.gui.narration.NarrationElementOutput', 'it.hurts.sskirillss.relics.client.compat.NarrationElementOutput'),
    ('net.minecraft.client.sounds.SoundManager', 'it.hurts.sskirillss.relics.client.compat.SoundManager'),
    ('net.minecraft.client.resources.sounds.SimpleSoundInstance', 'it.hurts.sskirillss.relics.client.compat.SimpleSoundInstance'),
    ('net.minecraft.sounds.SoundEvents', 'it.hurts.sskirillss.relics.client.compat.SoundEvents'),
    ('com.mojang.blaze3d.vertex.Tesselator', 'it.hurts.sskirillss.relics.client.compat.Tesselator'),
    ('com.mojang.blaze3d.vertex.BufferBuilder', 'it.hurts.sskirillss.relics.client.compat.BufferBuilder'),
    ('com.mojang.blaze3d.vertex.BufferUploader', 'it.hurts.sskirillss.relics.client.compat.BufferUploader'),
    ('com.mojang.blaze3d.vertex.VertexFormat', 'it.hurts.sskirillss.relics.client.compat.VertexFormat'),
    ('com.mojang.blaze3d.vertex.DefaultVertexFormat', 'it.hurts.sskirillss.relics.client.compat.DefaultVertexFormat'),
    ('com.mojang.blaze3d.vertex.VertexConsumer', 'it.hurts.sskirillss.relics.client.compat.VertexConsumer'),
    ('com.mojang.blaze3d.platform.InputConstants', 'it.hurts.sskirillss.relics.client.compat.InputConstants'),
    ('net.minecraft.world.phys.Vec2', 'it.hurts.sskirillss.relics.utils.mc.Vec2'),
    ('net.minecraft.world.phys.Vec3', 'it.hurts.sskirillss.relics.utils.mc.Vec3'),
    ('net.minecraft.core.BlockPos', 'it.hurts.sskirillss.relics.utils.mc.BlockPos'),
    ('net.minecraft.util.FastColor', 'it.hurts.sskirillss.relics.utils.mc.FastColor'),
    ('org.lwjgl.glfw.GLFW', 'it.hurts.sskirillss.relics.client.compat.GLFW'),
    ('net.minecraft.client.KeyMapping', 'it.hurts.sskirillss.relics.client.compat.KeyMapping'),
    ('net.minecraft.client.renderer.entity.EntityRendererProvider', 'it.hurts.sskirillss.relics.client.compat.entity.EntityRendererProvider'),
    ('net.minecraft.client.renderer.entity.EntityRenderer', 'it.hurts.sskirillss.relics.client.compat.entity.EntityRenderer'),
    ('net.minecraft.client.model.geom.ModelPart', 'it.hurts.sskirillss.relics.client.compat.model.ModelPart'),
    ('net.minecraft.client.model.geom.ModelLayerLocation', 'it.hurts.sskirillss.relics.client.compat.model.ModelLayerLocation'),
    ('net.minecraft.client.model.geom.PartPose', 'it.hurts.sskirillss.relics.client.compat.model.PartPose'),
    ('net.minecraft.client.model.geom.builders.CubeDeformation', 'it.hurts.sskirillss.relics.client.compat.model.CubeDeformation'),
    ('net.minecraft.client.model.geom.builders.CubeListBuilder', 'it.hurts.sskirillss.relics.client.compat.model.CubeListBuilder'),
    ('net.minecraft.client.model.geom.builders.LayerDefinition', 'it.hurts.sskirillss.relics.client.compat.model.LayerDefinition'),
    ('net.minecraft.client.model.geom.builders.MeshDefinition', 'it.hurts.sskirillss.relics.client.compat.model.MeshDefinition'),
    ('net.minecraft.client.model.geom.builders.PartDefinition', 'it.hurts.sskirillss.relics.client.compat.model.PartDefinition'),
    ('net.minecraft.client.model.HumanoidModel', 'it.hurts.sskirillss.relics.client.compat.model.HumanoidModel'),
    ('net.minecraft.client.model.EntityModel', 'it.hurts.sskirillss.relics.client.compat.model.EntityModel'),
    ('net.minecraft.client.renderer.RenderType', 'it.hurts.sskirillss.relics.client.compat.model.RenderType'),
    ('net.minecraft.client.renderer.MultiBufferSource', 'it.hurts.sskirillss.relics.client.compat.model.MultiBufferSource'),
    ('net.minecraft.client.renderer.LightTexture', 'it.hurts.sskirillss.relics.client.compat.model.LightTexture'),
    ('net.minecraft.client.renderer.texture.OverlayTexture', 'it.hurts.sskirillss.relics.client.compat.model.OverlayTexture'),
    ('net.minecraft.client.renderer.entity.RenderLayerParent', 'it.hurts.sskirillss.relics.client.compat.model.RenderLayerParent'),
    ('top.theillusivec4.curios.api.client.ICurioRenderer', 'it.hurts.sskirillss.relics.client.compat.model.ICurioRenderer'),
    ('top.theillusivec4.curios.api.SlotContext', 'it.hurts.sskirillss.relics.utils.SlotContext'),
    ('net.minecraft.util.FormattedCharSequence', 'it.hurts.sskirillss.relics.utils.mc.Component'),
    ('net.minecraft.client.player.LocalPlayer', 'net.minecraft.client.entity.EntityClientPlayerMP'),
    ('net.minecraft.client.multiplayer.ClientLevel', 'net.minecraft.client.multiplayer.WorldClient'),
    ('com.mojang.serialization.Codec', 'it.hurts.sskirillss.relics.misc.codec.Codec'),
    ('com.mojang.serialization.MapCodec', 'it.hurts.sskirillss.relics.misc.codec.MapCodec'),
    ('com.mojang.serialization.codecs.RecordCodecBuilder', 'it.hurts.sskirillss.relics.misc.codec.RecordCodecBuilder'),
    ('com.mojang.datafixers.util.Function3', 'it.hurts.sskirillss.relics.misc.function.Function3'),
    ('com.mojang.datafixers.util.Function4', 'it.hurts.sskirillss.relics.misc.function.Function4'),
    ('net.neoforged.neoforge.common.util.TriPredicate', 'it.hurts.sskirillss.relics.misc.predicate.Predicate3'),
    ('io.netty.util.internal.UnstableApi', 'org.jetbrains.annotations.ApiStatus'),
    ('com.mojang.datafixers.util.Pair', 'org.apache.commons.lang3.tuple.Pair'),
]

# package prefixes (OctoLib pieces are re-implemented under it.hurts.sskirillss.relics.octolib)
PREFIX_IMPORTS = [
    ('it.hurts.octostudios.octolib.module.config.', 'it.hurts.sskirillss.relics.octolib.config.'),
    ('it.hurts.octostudios.octolib.module.particle.trail.', 'it.hurts.sskirillss.relics.octolib.particle.trail.'),
    ('it.hurts.octostudios.octolib.module.', 'it.hurts.sskirillss.relics.octolib.'),
    ('it.hurts.octostudios.octolib.', 'it.hurts.sskirillss.relics.octolib.'),
]

DROP_IMPORTS = [
    'net.minecraft.Util',
    'net.minecraft.core.UUIDUtil',
    'net.minecraft.sounds.SoundSource',
    'net.minecraft.core.registries.Registries',
    'net.minecraft.core.registries.BuiltInRegistries',
    'net.minecraft.client.renderer.GameRenderer',
    'com.mojang.blaze3d.platform.GlStateManager',
]

CODE = [
    # EntityPlayer cape chase positions (MCP 1.7.10 leaves them unnamed).
    (r'\.xCloakO\b', '.field_71091_bM'), (r'\.yCloakO\b', '.field_71096_bN'), (r'\.zCloakO\b', '.field_71097_bO'),
    (r'\.xCloak\b', '.field_71094_bP'), (r'\.yCloak\b', '.field_71095_bQ'), (r'\.zCloak\b', '.field_71085_bR'),
    (r'\.yBodyRotO\b', '.prevRenderYawOffset'), (r'\.yBodyRot\b', '.renderYawOffset'),
    (r'\.getAttackAnim\(', '.getSwingProgress('),
    (r'com\.mojang\.math\.Axis\.', 'it.hurts.sskirillss.relics.client.compat.Axis.'),
    (r'public void setupAnim\(Entity entity, float limbSwing', 'public void setupAnim(T entity, float limbSwing'),
    (r'Random\.create\(([^)]*)\)', r'new java.util.Random(\1)'),
    (r'ItemStack\.parseOptional\([^,]*,\s*', 'ItemStack.loadItemStackFromNBT('),
    (r'(\w+(?:\.\w+)*)\.worldObj\.players\(\)', r'WorldUtils.players(\1.worldObj)'),
    (r'\bserverLevel\.getEntity\(([^)]*[uU]uid[^)]*)\)', r'WorldUtils.getEntityByUUID(serverLevel, \1)'),
    (r'((?<![.\w])(?!this\b)[a-z]\w*)\.getLookAngle\(\)', r'Vec3.viewVector(\1)'),
    (r'\.hasLineOfSight\(', '.canEntityBeSeen('),
    (r'(\b\w+)\.is\((\w+)\)', r'(\1 == \2)'),
    (r'((?<![.\w])(?!this\b)[a-z]\w*)\.isInLiquid\(\)', r'EntityUtils.isInLiquid(\1)'),
    (r'((?<![.\w])(?!this\b)[a-z]\w*)\.getEyePosition\(\)', r'Vec3.eyePosition(\1)'),
    (r'((?<![.\w])(?!this\b)[a-z]\w*)\.getDeltaMovement\(\)', r'Vec3.deltaMovement(\1)'),
    (r'\bthis\.random\.', 'this.rand.'),
    (r'((?:this\.)?\b\w+)\.isDeadOrDying\(\)', r'(\1.getHealth() <= 0F)'),
    (r'((?<![.\w])(?!this\b)[a-z]\w*)\.position\(\)', r'Vec3.position(\1)'),
    (r'event\.setDistance\(([^;]*)\);', r'event.distance = (float) (\1);'),
    (r'\.xOld\b', '.lastTickPosX'), (r'\.yOld\b', '.lastTickPosY'), (r'\.zOld\b', '.lastTickPosZ'),
    (r'\.getDirectEntity\(\)', '.getSourceOfDamage()'),
    (r'(\b\w+)\.getMaxAbsorption\(\)', r'EntityUtils.getMaxAbsorption(\1)'),
    (r'(\b\w+)\.isInRain\(\)', r'EntityUtils.isInRain(\1)'),
    (r'Entity::getStringUUID', 'e -> e.getUniqueID().toString()'),
    (r'\bnew AABB\(', 'AxisAlignedBB.getBoundingBox('),
    (r'\.getCommandSenderWorld\(\)', '.worldObj'),
    (r'\.isPaused\(\)', '.isGamePaused()'),
    (r'\.xo\b', '.prevPosX'), (r'\.yo\b', '.prevPosY'), (r'\.zo\b', '.prevPosZ'),
    (r'\.hasFoil\(\)', '.hasEffect(0)'),
    (r'net\.minecraft\.server\.level\.ServerPlayer\b', 'net.minecraft.entity.player.EntityPlayerMP'),
    (r'net\.minecraft\.world\.entity\.player\.Player\b', 'net.minecraft.entity.player.EntityPlayer'),
    (r'net\.minecraft\.world\.entity\.LivingEntity\b', 'net.minecraft.entity.EntityLivingBase'),
    (r'(\b\w+)\.giveExperiencePoints\(', r'EntityUtils.giveExperiencePoints(\1, '),
    (r'\.getPath\(\)', '.getResourcePath()'),
    (r'\.getNamespace\(\)', '.getResourceDomain()'),
    (r'\bServerPlayer\b', 'EntityPlayerMP'),
    (r'\bLivingEntity\b', 'EntityLivingBase'),
    (r'(?<![\w.])Player\b', 'EntityPlayer'),
    (r'\bCompoundTag\b', 'NBTTagCompound'),
    (r'\bListTag\b', 'NBTTagList'),
    (r'\bServerLevel\b', 'WorldServer'),
    (r'(?<![\w.])Level\b(?!Data|ing|Up|Change|ed\b)', 'World'),
    (r'\bChatFormatting\b', 'EnumChatFormatting'),
    (r'\bRandomSource\.create\(\)', 'new Random()'),
    (r'\bRandomSource\b', 'Random'),
    (r'\bRegistryFriendlyByteBuf\b', 'ByteBuf'),
    (r'\bFriendlyByteBuf\b', 'ByteBuf'),
    (r'RelicsRelicContainers\.CURIOS\b', 'RelicsRelicContainers.BAUBLES'),
    (r'ItemStack\.EMPTY\b', 'null'),
    (r'NeoForge\.EVENT_BUS\.post\(', 'EventUtils.post('),
    (r'NeoForge\.EVENT_BUS\.register\(', 'EventUtils.register('),
    (r'BuiltInRegistries\.ITEM\.getKey\(([^()]*(?:\([^()]*\))*[^()]*)\)', r'ItemUtils.getId(\1)'),
    (r'(\w+(?:\(\))?)\.getData\((RelicsAttachments\.\w+)(?:\.get\(\))?\)', r'\2.get(\1)'),
    (r'(\w+(?:\(\))?)\.setData\((RelicsAttachments\.\w+)(?:\.get\(\))?,\s*', r'\2.set(\1, '),
    (r'(\b\w+(?:\.getStack\(\))?|this\.getStack\(\))\.(getOrDefault|set|get|has|remove|update)\(RelicsDataComponents\.(\w+)(?:\.get\(\))?\s*,\s*', r'RelicsDataComponents.\3.\2(\1, '),
    (r'(\b\w+(?:\.getStack\(\))?|this\.getStack\(\))\.(get|has|remove)\(RelicsDataComponents\.(\w+)(?:\.get\(\))?\)', r'RelicsDataComponents.\3.\2(\1)'),
    (r'\bTriPredicate\b', 'Predicate3'),
    (r'@UnstableApi\b', '@ApiStatus.Experimental'),
    (r'ResourceLocation\.fromNamespaceAndPath\(', 'new ResourceLocation('),
    (r'ResourceLocation\.parse\(', 'new ResourceLocation('),
    (r'ResourceLocation\.tryParse\(', 'new ResourceLocation('),
    (r'ResourceLocation\.withDefaultNamespace\(', 'new ResourceLocation('),
    (r'\.getRandom\(\)', '.getRNG()'),
    (r'\.level\(\)\.isClientSide\(\)', '.worldObj.isRemote'),
    (r'\.level\(\)', '.worldObj'),
    (r'\.isClientSide\(\)', '.isRemote'),
    (r'@OnlyIn\(Dist\.CLIENT\)', '@SideOnly(Side.CLIENT)'),
    (r'@EventBusSubscriber\((?:modid\s*=\s*[\w.]+\s*,\s*)?value\s*=\s*Dist\.CLIENT\)', '@EventBusSubscriber(side = Side.CLIENT)'),
    (r'@EventBusSubscriber\(Dist\.CLIENT\)', '@EventBusSubscriber(side = Side.CLIENT)'),
    (r'@EventBusSubscriber\(modid\s*=\s*[\w.]+\)', '@EventBusSubscriber'),
    (r'\bMinecraft\.getInstance\(\)', 'Minecraft.getMinecraft()'),
    (r'(Minecraft\.getMinecraft\(\)|\bminecraft|\bmc|\bMC)\.player\b', r'\1.thePlayer'),
    (r'(Minecraft\.getMinecraft\(\)|\bminecraft|\bmc|\bMC)\.level\b', r'\1.theWorld'),
    (r'(Minecraft\.getMinecraft\(\)|\bminecraft|\bmc|\bMC)\.screen\b', r'\1.currentScreen'),
    (r'(Minecraft\.getMinecraft\(\)|\bminecraft|\bmc|\bMC)\.font\b', 'Font.get()'),
    (r'(Minecraft\.getMinecraft\(\)|\bminecraft|\bmc|\bMC)\.getSoundManager\(\)', 'SoundManager.get()'),
    (r'\bFormattedCharSequence\b', 'Component'),
    (r'\.tickCount\b', '.ticksExisted'),
    (r'\.containerMenu\.containerId\b', '.openContainer.windowId'),
    (r'\.containerMenu\b', '.openContainer'),
    (r'\.closeContainer\(\)', '.closeScreen()'),
    (r'(\w+)\.displayClientMessage\(', r'ChatUtils.send(\1, '),
    (r'(?<!particle)\.setScreen\(', '.displayGuiScreen('),
    (r'\bhasShiftDown\(\)', 'Screen.hasShiftDown()'),
    (r'\bhasControlDown\(\)', 'Screen.hasControlDown()'),
    (r'\bhasAltDown\(\)', 'Screen.hasAltDown()'),
    (r'\bUtil\.getMillis\(\)', 'System.currentTimeMillis()'),
    (r'(Minecraft\.getMinecraft\(\)|\bminecraft|\bmc|\bMC)\.getWindow\(\)', 'Window.get()'),
    (r'JsonParser\.parseReader\(', 'new JsonParser().parse('),
    (r'JsonParser\.parseString\(', 'new JsonParser().parse('),
    (r'GlStateManager\._getTexLevelParameter\(', 'GL11.glGetTexLevelParameteri('),
    (r'GlStateManager\._', 'GL11.gl'),
    (r'\.getTextureManager\(\)\.getTexture\(([^()]+)\)\.bind\(\)', r'.getTextureManager().bindTexture(\1)'),
    (r'\bUtil\.getPlatform\(\)\.openUri\(', 'LinkUtils.open('),
    (r'^\s*RenderSystem\.setShader\(GameRenderer::\w+\);\n', ''),
    (r'\bLocalPlayer\b', 'EntityClientPlayerMP'),
    (r'\bClientLevel\b', 'WorldClient'),
    (r'\.getGameTime\(\)', '.getTotalWorldTime()'),
    (r'(Minecraft\.getMinecraft\(\)|\bminecraft|\bmc|\bMC)\.options\b', r'\1.gameSettings'),
    (r'\.getEntity\((\w+)\)', r'.getEntityByID(\1)'),
    (r'@OnlyIn\(Dist\.DEDICATED_SERVER\)', '@SideOnly(Side.SERVER)'),
    # worn/entity models (client/compat/model)
    (r'Minecraft\.getMinecraft\(\)\.getEntityModels\(\)\.bakeLayer\(', 'ModelLayers.bake('),
    (r'\b\w+\.bakeLayer\(', 'ModelLayers.bake('),
    (r'RenderLayerParent<[^<>]*(?:<[^<>]*>[^<>]*)*>', 'RenderLayerParent'),
    (r'"textures/item/', '"textures/items/'),
]

# 1.7.10 names of vanilla blocks, items and potions where they differ from lower_snake of the modern name
VANILLA_BLOCKS = {'GRASS_BLOCK': 'grass', 'SHORT_GRASS': 'tallgrass', 'OAK_LEAVES': 'leaves', 'OAK_LOG': 'log', 'OAK_PLANKS': 'planks',
                  'COBWEB': 'web', 'SPAWNER': 'mob_spawner', 'NETHER_PORTAL': 'portal', 'TALL_GRASS': 'double_plant', 'SNOW_BLOCK': 'snow',
                  'SNOW': 'snow_layer', 'MAGMA_BLOCK': 'netherrack', 'POWDER_SNOW': 'snow', 'MOSS_BLOCK': 'mossy_cobblestone'}
VANILLA_ITEMS = {'GLASS_BOTTLE': 'glass_bottle', 'EXPERIENCE_BOTTLE': 'experience_bottle', 'GOLD_NUGGET': 'gold_nugget',
                 'ENCHANTED_GOLDEN_APPLE': 'golden_apple', 'BONE_MEAL': 'dye', 'INK_SAC': 'dye', 'COOKED_BEEF': 'cooked_beef'}
VANILLA_POTIONS = {'MOVEMENT_SPEED': 'moveSpeed', 'MOVEMENT_SLOWDOWN': 'moveSlowdown', 'DIG_SPEED': 'digSpeed', 'DIG_SLOWDOWN': 'digSlowdown',
                   'DAMAGE_BOOST': 'damageBoost', 'HEAL': 'heal', 'HARM': 'harm', 'JUMP': 'jump', 'CONFUSION': 'confusion',
                   'REGENERATION': 'regeneration', 'DAMAGE_RESISTANCE': 'resistance', 'FIRE_RESISTANCE': 'fireResistance',
                   'WATER_BREATHING': 'waterBreathing', 'INVISIBILITY': 'invisibility', 'BLINDNESS': 'blindness',
                   'NIGHT_VISION': 'nightVision', 'HUNGER': 'hunger', 'WEAKNESS': 'weakness', 'POISON': 'poison', 'WITHER': 'wither',
                   'HEALTH_BOOST': 'field_76434_w', 'ABSORPTION': 'field_76444_x', 'SATURATION': 'field_76443_y'}

# compat classes rules may introduce into a file
AUTO_IMPORTS = {
    'BlockPos': 'it.hurts.sskirillss.relics.utils.mc.BlockPos',
    'Vec3': 'it.hurts.sskirillss.relics.utils.mc.Vec3',
    'BlockState': 'it.hurts.sskirillss.relics.utils.mc.BlockState',
    'Direction': 'it.hurts.sskirillss.relics.utils.mc.Direction',
    'Mth': 'it.hurts.sskirillss.relics.utils.mc.Mth',
    'DamageSources': 'it.hurts.sskirillss.relics.utils.mc.DamageSources',
    'Effects': 'it.hurts.sskirillss.relics.utils.mc.Effects',
    'Particles': 'it.hurts.sskirillss.relics.utils.mc.Particles',
    'WorldUtils': 'it.hurts.sskirillss.relics.utils.WorldUtils',
    'EntityUtils': 'it.hurts.sskirillss.relics.utils.EntityUtils',
    'ItemUtils': 'it.hurts.sskirillss.relics.utils.ItemUtils',
    'KnownMovement': 'it.hurts.sskirillss.relics.utils.KnownMovement',
    'UUID': 'java.util.UUID',
    'FluidState': 'it.hurts.sskirillss.relics.utils.mc.fluid.FluidState',
    'Fluids': 'it.hurts.sskirillss.relics.utils.mc.fluid.Fluids',
    'EntityList': 'net.minecraft.entity.EntityList',
    'Codec': 'it.hurts.sskirillss.relics.misc.codec.Codec',
    'RelicsAttributes': 'it.hurts.sskirillss.relics.init.RelicsAttributes',
}

# entity API on variables named like entities (player, entity, target...); 'this' is left alone on purpose
ENTITY_VARS = r'((?<![.\w])(?:player|entity|target|owner|living|livingEntity|pet|animal|horse|wolf|tamable|mob|attacker|victim|shooter|projectile|passenger|vehicle|other|wearer|caster|source[A-Z]?\w*Entity|\w+Entity|\w+Player))'
ENTITY_CODE = [
    (ENTITY_VARS + r'\.getId\(\)', r'\1.getEntityId()'),
    (ENTITY_VARS + r'\.getUUID\(\)', r'\1.getUniqueID()'),
    (ENTITY_VARS + r'\.position\(\)', r'Vec3.position(\1)'),
    (ENTITY_VARS + r'\.getEyePosition\(\)', r'Vec3.eyePosition(\1)'),
    (ENTITY_VARS + r'\.getLookAngle\(\)', r'Vec3.viewVector(\1)'),
    (ENTITY_VARS + r'\.getDeltaMovement\(\)', r'Vec3.deltaMovement(\1)'),
    (ENTITY_VARS + r'\.getX\(\)', r'\1.posX'),
    (ENTITY_VARS + r'\.getY\(\)', r'\1.boundingBox.minY'),
    (ENTITY_VARS + r'\.getZ\(\)', r'\1.posZ'),
    (ENTITY_VARS + r'\.getEyeY\(\)', r'Vec3.eyePosition(\1).y'),
    (ENTITY_VARS + r'\.getBbHeight\(\)', r'\1.height'),
    (ENTITY_VARS + r'\.getBbWidth\(\)', r'\1.width'),
    (ENTITY_VARS + r'\.isAlive\(\)', r'\1.isEntityAlive()'),
    (ENTITY_VARS + r'\.discard\(\)', r'\1.setDead()'),
    (ENTITY_VARS + r'\.isRemoved\(\)', r'\1.isDead'),
    (ENTITY_VARS + r'\.isShiftKeyDown\(\)', r'\1.isSneaking()'),
    (ENTITY_VARS + r'\.onGround\(\)', r'\1.onGround'),
    (ENTITY_VARS + r'\.getYRot\(\)', r'\1.rotationYaw'),
    (ENTITY_VARS + r'\.getXRot\(\)', r'\1.rotationPitch'),
    (ENTITY_VARS + r'\.yBodyRot\b', r'\1.renderYawOffset'),
    (ENTITY_VARS + r'\.yHeadRot\b', r'\1.rotationYawHead'),
    (ENTITY_VARS + r'\.hurt\(', r'\1.attackEntityFrom('),
    (ENTITY_VARS + r'\.getMainHandItem\(\)', r'\1.getHeldItem()'),
    (ENTITY_VARS + r'\.getInventory\(\)', r'\1.inventory'),
    (ENTITY_VARS + r'\.getAbilities\(\)', r'\1.capabilities'),
    (ENTITY_VARS + r'\.getFoodData\(\)', r'\1.getFoodStats()'),
    (ENTITY_VARS + r'\.isCreative\(\)', r'\1.capabilities.isCreativeMode'),
    (ENTITY_VARS + r'\.isSpectator\(\)', r'false'),
    (ENTITY_VARS + r'\.getCommandSenderWorld\(\)', r'\1.worldObj'),
    (ENTITY_VARS + r'\.setDeltaMovement\(', r"Vec3.setDeltaMovement(\1, "),
    (ENTITY_VARS + r'\.addDeltaMovement\(', r'Vec3.addDeltaMovement(\1, '),
    (r'\.player\(\)\.getCommandSenderWorld\(\)', '.player().worldObj'),
    (r'\.getEntity\(([^()]*\([^()]*\)[^()]*)\)', r'.getEntityByID(\1)'),
    (r'\bnew ByteBuf\((\w+)\)', r'\1'),
    (r'\.addFreshEntity\(', '.spawnEntityInWorld('),
    (r'\bPlayerXpEvent\.PickupXp\b', 'PlayerPickupXpEvent'),
    (r'((?:\w+\.)*\w+)\.getFluidState\((?!\))', r'FluidState.of(\1, '),
    (r'\.getFluidType\(\)\.toString\(\)', '.getName()'),
    (r'BuiltInRegistries\.FLUID\.getKey\((\w+)\)\.toString\(\)', r'\1.getName()'),
    (r'BuiltInRegistries\.FLUID\.get\((?:new ResourceLocation|ResourceLocation\.parse)\(([^()]+)\)\)', r'Fluids.byName(\1)'),
    (ENTITY_VARS + r'\.getPersistentData\(\)', r'EntityUtils.persistentData(\1)'),
    (ENTITY_VARS + r'\.distanceToSqr\((\w+)\)', r'\1.getDistanceSqToEntity(\2)'),
    (ENTITY_VARS + r'\.distanceToSqr\(', r'\1.getDistanceSq('),
    (ENTITY_VARS + r'\.distanceTo\((\w+)\)', r'\1.getDistanceToEntity(\2)'),
    (r'\b((?:this|\w+))\.getBoundingBox\(\)', r'\1.boundingBox'),
    (r'\.inflate\(([^(),]+)\)', r'.expand(\1, \1, \1)'),
    (r'\.inflate\(', '.expand('),
    (r'\.deflate\(([^(),]+)\)', r'.contract(\1, \1, \1)'),
    (r'(EntityUtils\.persistentData\(\w+\))\.remove\(', r'\1.removeTag('),
    (ENTITY_VARS + r'\.getAttribute\(', r'RelicsAttributes.instance(\1, '),
    (ENTITY_VARS + r'\.getAttributeValue\(([^()]+)\)', r'RelicsAttributes.instance(\1, \2).getAttributeValue()'),
    (ENTITY_VARS + r'\.getAttributeBaseValue\(([^()]+)\)', r'RelicsAttributes.instance(\1, \2).getBaseValue()'),
    (ENTITY_VARS + r'\.spawnAtLocation\(', r'EntityUtils.spawnAtLocation(\1, '),
    (r'\)\.getUUID\(\)', ').getUniqueID()'),
    (r'\bNBTTagCompound\.CODEC\b', 'Codec.COMPOUND_TAG'),
    (r'\bUUIDUtil\.CODEC\b', 'Codec.UUID'),
    (r'\bUtil\.NIL_UUID\b', 'new UUID(0L, 0L)'),
    (r'\.getItemInHand\(\w+\)', '.getHeldItem()'),
    (r'\binventoryTick\(', 'onUpdate('),
    (r'\bOwnableEntity\b', 'IEntityOwnable'),
    (r'\.saveWithoutId\(', '.writeToNBT('),
    (r'\b(tag|data|nbt|compound)\.remove\(', r'\1.removeTag('),
    (r'\bevent\.getDrops\(\)', 'event.drops'),
    (ENTITY_VARS + r'\.load\(', r'\1.readFromNBT('),
    (ENTITY_VARS + r'\.moveTo\(', r'\1.setLocationAndAngles('),
    (r'BuiltInRegistries\.ENTITY_TYPE\.getKey\((\w+)\.getType\(\)\)\.toString\(\)', r'EntityList.getEntityString(\1)'),
    (r'\bItemStack\.isSameItemSameComponents\(', 'ItemStack.areItemStacksEqual('),
    (r'\bItemStack\.isSameItem\(', 'ItemUtils.isSameItem('),
    (r'\bItemStack\.matches\(', 'ItemStack.areItemStacksEqual('),
    (r'\bevent\.getOrb\(\)', 'event.orb'),
    (r'\b(orb|experienceOrb|xpOrb)\.getValue\(\)', r'\1.xpValue'),
    (r'\b(orb|experienceOrb|xpOrb)\.value\b', r'\1.xpValue'),
    (r'(\w+)\.getHandSlots\(\)', r'EntityUtils.getHandSlots(\1)'),
    (r'\bParticleTypes\.', 'VanillaParticleOptions.'),
    (r'\b((?:this\.)?(?:\w+\.)?(?:level|world|clientLevel|worldObj|serverLevel))\.addParticle\(', r'Particles.add(\1, '),
    (r'\b((?:this\.)?(?:\w+\.)?(?:level|world|worldObj|serverLevel))\.sendParticles\(', r'Particles.send(\1, '),
    (r'\b((?:this\.)?(?:\w+\.)?(?:level|world|worldObj|serverLevel))\.playSound\(\s*null\s*,\s*([^,]+(?:\([^()]*\))?)\s*,\s*([^,]+(?:\([^()]*\))?)\s*,\s*SoundSource\.\w+\s*,', r'WorldUtils.playSound(\1, \2, \3,'),
    (r'\b((?:this\.)?(?:\w+\.)?(?:level|world|worldObj|serverLevel))\.playSound\(\s*null\s*,\s*([^,]+),\s*([^,]+),\s*([^,]+),\s*([^,]+(?:\([^()]*\))?)\s*,\s*SoundSource\.\w+\s*,', r'WorldUtils.playSound(\1, \2, \3, \4, \5,'),
    # world randomness is a field in 1.7.10 (before the generic getRandom -> getRNG rule's result is used)
    (r'\b(level|world|serverLevel|clientLevel)\.getRNG\(\)', r'\1.rand'),
    (r'\b(level|world|serverLevel|clientLevel)\.random\b', r'\1.rand'),
    (r'(?:\w+(?:\(\))?\.)+damageSources\(\)\.', 'DamageSources.'),
    (r'((?:\w+\.)*\w+)\.getBlockState\((?!\))', r'BlockState.of(\1, '),
    (r'((?:\w+\.)*\w+)\.getEntitiesOfClass\(', r'WorldUtils.getEntitiesOfClass(\1, '),
    (r'NbtUtils\.readBlockState\([^,]*holderLookup\([^)]*\),\s*', 'NbtUtils.readBlockState('),
    (r'\bnew MobEffectInstance\(', 'Effects.instance('),
    (ENTITY_VARS + r'\.addEffect\(', r'\1.addPotionEffect('),
    (ENTITY_VARS + r'\.hasEffect\(', r'Effects.has(\1, '),
    (ENTITY_VARS + r'\.removeEffect\(', r'Effects.remove(\1, '),
    (ENTITY_VARS + r'\.getEffect\(', r'Effects.get(\1, '),
    (r'\bBlocks\.([A-Z][A-Z0-9_]*)\.defaultBlockState\(\)', lambda m: 'BlockState.defaultOf(Blocks.' + VANILLA_BLOCKS.get(m.group(1), m.group(1).lower()) + ')'),
    (r'\bBlocks\.([A-Z][A-Z0-9_]*)\b', lambda m: 'Blocks.' + VANILLA_BLOCKS.get(m.group(1), m.group(1).lower())),
    (r'\bItems\.([A-Z][A-Z0-9_]*)\b', lambda m: 'Items.' + VANILLA_ITEMS.get(m.group(1), m.group(1).lower())),
    (r'\bMobEffects\.([A-Z][A-Z0-9_]*)\b', lambda m: 'Potion.' + VANILLA_POTIONS[m.group(1)] if m.group(1) in VANILLA_POTIONS else 'RelicsMobEffects.' + m.group(1)),
    (r'\.getStringUUID\(\)', '.getUniqueID().toString()'),
    (r'\.noPhysics\b', '.noClip'),
    (r'\.capabilities\.flying\b', '.capabilities.isFlying'),
    (r'\.capabilities\.mayfly\b', '.capabilities.allowFlying'),
    (r'\.capabilities\.instabuild\b', '.capabilities.isCreativeMode'),
    (r'\.capabilities\.invulnerable\b', '.capabilities.disableDamage'),
    (r'\.onUpdateAbilities\(\)', '.sendPlayerAbilities()'),
    (ENTITY_VARS + r'\.blockPosition\(\)', r'BlockPos.of(\1)'),
    (r'\b(\w+)\.getMinBuildHeight\(\)', '0'),
    (r'\b(\w+)\.getMaxBuildHeight\(\)', r'\1.getHeight()'),
    # ItemStack.EMPTY is null in 1.7.10: guard comparisons and type checks on stacks
    (r'(?<![\w.])(\w+)\.getItem\(\)(?=\s*[=!]=)', r'ItemUtils.item(\1)'),
    (r'([=!]=\s*)(\w+)\.getItem\(\)', r'\1ItemUtils.item(\2)'),
    (r'(\b(?:\w*[a-z])?[sS]tack)\.isEmpty\(\)', r'ItemUtils.isEmpty(\1)'),
    (r'(\b(?:\w*[a-z])?[sS]tack)\.getCount\(\)', r'ItemUtils.count(\1)'),
    (r'(\b(?:\w*[a-z])?[sS]tack)\.shrink\(', r'ItemUtils.shrink(\1, '),
    (r'(\b(?:\w*[a-z])?[sS]tack)\.grow\(', r'ItemUtils.grow(\1, '),
    (r'(?<![\w.!=] )(?<![\w.])(\w+)\.getItem\(\) instanceof', r'\1 != null && \1.getItem() instanceof'),
    (r'\.invulnerableTime\b', '.hurtResistantTime'),
    (r'\.xxa\b', '.moveStrafing'),
    (r'\.zza\b', '.moveForward'),
    (ENTITY_VARS + r'\.isInLiquid\(\)', r'EntityUtils.isInLiquid(\1)'),
    (r'\bthis\.isInLiquid\(\)', 'EntityUtils.isInLiquid(this)'),
    (ENTITY_VARS + r'\.isFallFlying\(\)', 'false'),
    (ENTITY_VARS + r'\.getRemainingFireTicks\(\)', r'EntityUtils.getFireTicks(\1)'),
    (ENTITY_VARS + r'\.setRemainingFireTicks\(', r'EntityUtils.setFireTicks(\1, '),
    (ENTITY_VARS + r'\.igniteForSeconds\(', r'\1.setFire((int) '),
    (ENTITY_VARS + r'\.getKnownMovement\(\)', r'KnownMovement.of(\1)'),
    # NBT
    (r'\.putFloat\(', '.setFloat('),
    (r'\.putDouble\(', '.setDouble('),
    (r'\.putInt\(', '.setInteger('),
    (r'\.putLong\(', '.setLong('),
    (r'\.putBoolean\(', '.setBoolean('),
    (r'\.putString\(', '.setString('),
    (r'\.putByte\(', '.setByte('),
    (r'\.putShort\(', '.setShort('),
    (r'\.putIntArray\(', '.setIntArray('),
    (r'(\b(?:tag|nbt|compound|data|root)\w*)\.put\(', r'\1.setTag('),
    (r'\.getInt\((?=")', '.getInteger('),
    (r'\.contains\((?=")', '.hasKey('),
    (r'\.getCompound\((?=")', '.getCompoundTag('),
    (r'\.getList\((?=")', '.getTagList('),
    (r'(\w+)\.putUUID\(("[^"]*"),\s*([^;]*)\);', r'\1.setString(\2, String.valueOf(\3));'),
    (r'(\w+)\.getUUID\(("[^"]*")\)', r'UUID.fromString(\1.getString(\2))'),
    (r'(\w+)\.hasUUID\(("[^"]*")\)', r'\1.hasKey(\2)'),
    (r'(\w+)\.getEntityByID\(UUID\.fromString\(', r'WorldUtils.getEntityByUUID(\1, UUID.fromString('),
    (r'\bAttributes\.(\w+)\.value\(\)', r'RelicsAttributes.\1'),
    (r'\bAttributes\.(\w+)\b', r'RelicsAttributes.\1'),
    (r'(?<![\w.])AttributeModifier\.Operation\b', 'RelicAttributeModifier.Operation'),
    # synced entity data: Forge 1.7.10 already uses getEntityData() for the NBT of an entity
    (r'\bgetEntityData\(\)', 'entityData()'),
    (r'(?<![\w.])tickCount\b', 'ticksExisted'),
    (r'\.hurtMarked\b', '.velocityChanged'),
    (r'\bextends ThrowableProjectile\b', 'extends ModernThrowableProjectile'),
    (r'\bextends Entity\b', 'extends ModernEntity'),
    (r'\bextends Projectile\b', 'extends ModernProjectile'),
    (r'import net\.minecraft\.client\.renderer\.entity\.EntityRendererProvider\.Context;', 'import it.hurts.sskirillss.relics.client.compat.entity.EntityRendererProvider;'),
    (r'(?<![\w.])Context(?=\s+\w+\s*[,)])', 'EntityRendererProvider.Context'),
    (r'\bByteBuf\.readVector3f\(', 'ByteBufCodecs.readVector3f('),
    (r'\bByteBuf\.writeVector3f\(', 'ByteBufCodecs.writeVector3f('),
]


# Forge 1.7.10 events keep the entity in a public field; upstream calls getEntity()
LIVING_EVENTS = {'LivingDeathEvent', 'LivingDropsEvent', 'LivingFallEvent', 'LivingHealEvent', 'LivingHurtEvent', 'LivingAttackEvent',
                 'LivingEvent.LivingJumpEvent', 'LivingJumpEvent', 'LivingEvent.LivingUpdateEvent', 'LivingUpdateEvent',
                 'LivingDropsEvent', 'LivingSetAttackTargetEvent', 'LivingEntityUseItemEvent.Finish', 'LivingExperienceDropEvent',
                 'EntityTickEvent.Post', 'EntityTickEvent.Pre', 'PlayerUseItemEvent.Finish', 'PlayerUseItemEvent.Start'}
PLAYER_EVENTS = {'AttackEntityEvent', 'PlayerPickupXpEvent', 'PlayerEvent.BreakSpeed', 'PlayerInteractEvent.RightClickItem', 'PlayerInteractEvent.RightClickBlock',
                 'PlayerInteractEvent', 'PlayerXpEvent.PickupXp', 'ItemEntityPickupEvent.Post', 'EntityItemPickupEvent', 'ItemTossEvent',
                 'PlayerEvent.Clone', 'PlayerEvent.HarvestCheck', 'PlayerDropsEvent', 'ArrowLooseEvent', 'ArrowNockEvent', 'BonemealEvent',
                 'EntityInteractEvent', 'FillBucketEvent', 'PlayerFlyableFallEvent', 'PlayerSleepInBedEvent', 'UseHoeEvent'}
SOURCE_EVENTS = {'LivingDeathEvent', 'LivingDropsEvent', 'LivingHurtEvent', 'LivingAttackEvent'}
ENTITY_EVENTS = {'EntityJoinWorldEvent', 'EntityJoinLevelEvent', 'EntityEvent.EntityConstructing', 'EntityStruckByLightningEvent'}


def remap_event_entities(body: str) -> str:
    out = []
    pos = 0
    for m in re.finditer(r'@SubscribeEvent[^\n]*\n\s*(?:public\s+)?(?:static\s+)?void\s+\w+\(\s*([\w.]+)\s+(\w+)\s*\)\s*\{', body):
        etype, name = m.group(1), m.group(2)
        start = m.end()
        depth, i = 1, start
        while i < len(body) and depth:
            if body[i] == '{':
                depth += 1
            elif body[i] == '}':
                depth -= 1
            i += 1
        method = body[start:i]
        if etype in LIVING_EVENTS:
            field = 'entityLiving'
        elif etype in PLAYER_EVENTS:
            field = 'entityPlayer'
        elif etype in ENTITY_EVENTS:
            field = 'entity'
        else:
            field = None
        if field:
            method = re.sub(r'\b' + re.escape(name) + r'\.get(?:Entity|Player)\(\)', name + '.' + field, method)
        if etype in SOURCE_EVENTS:
            method = re.sub(r'\b' + re.escape(name) + r'\.getSource\(\)', name + '.source', method)
            method = re.sub(r'\b' + re.escape(name) + r'\.getAmount\(\)', name + '.ammount', method)
        out.append(body[pos:start])
        out.append(method)
        pos = i
    out.append(body[pos:])
    return ''.join(out)


def add_world_constructor(src: str) -> str:
    """1.7.10 creates entities through a public (World) constructor; add one calling the modern (EntityType, World) one."""
    m = re.search(r'public class (\w+)\s+extends\s+(?:ModernEntity|ModernThrowableProjectile|ModernProjectile)\b', src)
    if not m and re.search(r'^package it\.hurts\.sskirillss\.relics\.entities\b', src, flags=re.M):
        m = re.search(r'public class (\w+Entity)\s+extends\s+\w+Entity\b', src)
    if not m:
        return src
    cls = m.group(1)
    if re.search(r'public ' + cls + r'\(\s*World \w+\s*\)', src):
        return src
    ctor = re.search(r'(\n(\s*)public ' + cls + r'\(\s*EntityType<[^>]*>\s+\w+\s*,\s*(?:World|Level)\s+\w+\s*\)\s*\{)', src)
    if not ctor:
        return src
    holder = re.sub(r'Entity$', '', cls)
    holder = re.sub(r'(?<!^)(?=[A-Z])', '_', holder).upper()
    indent = ctor.group(2)
    addition = (f'\n{indent}public {cls}(World world) {{\n{indent}    this(RelicsEntities.{holder}.get(), world);\n{indent}}}\n')
    src = src[:ctor.start(1)] + addition + src[ctor.start(1):]
    if 'import it.hurts.sskirillss.relics.init.RelicsEntities;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.init.RelicsEntities;', src, count=1, flags=re.M)
    return src


def remap(src: str) -> str:
    for old, new in IMPORTS:
        src = re.sub(r'^import\s+' + re.escape(old) + r'\s*;', 'import ' + new + ';', src, flags=re.M)
    src = re.sub(r'^import com\.mojang\.blaze3d\.vertex\.\*;', 'import it.hurts.sskirillss.relics.client.compat.*;', src, flags=re.M)
    src = re.sub(r'^import net\.minecraft\.client\.model\.geom\.(?:builders\.)?\*;', 'import it.hurts.sskirillss.relics.client.compat.model.*;', src, flags=re.M)
    for old, new in PREFIX_IMPORTS:
        src = re.sub(r'^import\s+' + re.escape(old), 'import ' + new, src, flags=re.M)
    for old in DROP_IMPORTS:
        src = re.sub(r'^import\s+' + re.escape(old) + r'\s*;\n', '', src, flags=re.M)

    body_start = 0
    m = None
    for m in re.finditer(r'^import .*;$', src, flags=re.M):
        pass
    if m:
        body_start = m.end()
    head, body = src[:body_start], src[body_start:]
    for pat, rep in CODE:
        body = re.sub(pat, rep, body, flags=re.M)
    for pat, rep in ENTITY_CODE:
        body = re.sub(pat, rep, body, flags=re.M)
    body = remap_event_entities(body)
    src = head + body

    if 'LinkUtils.open(' in src and 'import it.hurts.sskirillss.relics.utils.mc.LinkUtils;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.utils.mc.LinkUtils;', src, count=1, flags=re.M)
    if 'ChatUtils.send(' in src and 'import it.hurts.sskirillss.relics.utils.mc.ChatUtils;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.utils.mc.ChatUtils;', src, count=1, flags=re.M)
    for cls, imp in (('Window.get()', 'it.hurts.sskirillss.relics.client.compat.Window'), ('Font.get()', 'it.hurts.sskirillss.relics.client.compat.Font'), ('SoundManager.get()', 'it.hurts.sskirillss.relics.client.compat.SoundManager')):
        if cls in src and f'import {imp};' not in src and 'package it.hurts.sskirillss.relics.client.compat;' not in src:
            src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport ' + imp + ';', src, count=1, flags=re.M)
    if ('EntityUtils.' in body or 'EntityUtils.isInLiquid(' in src or 'EntityUtils.getFireTicks(' in src or 'EntityUtils.setFireTicks(' in src) and 'import it.hurts.sskirillss.relics.utils.EntityUtils;' not in src and 'package it.hurts.sskirillss.relics.utils;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.utils.EntityUtils;', src, count=1, flags=re.M)
    if re.search(r'\bVec3\.(position|eyePosition|viewVector|deltaMovement|setDeltaMovement|addDeltaMovement)\(', body) and 'import it.hurts.sskirillss.relics.utils.mc.Vec3;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.utils.mc.Vec3;', src, count=1, flags=re.M)
    if 'ByteBufCodecs.' in body and 'import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;', src, count=1, flags=re.M)
    if 'extends ModernEntity' in body and 'import it.hurts.sskirillss.relics.entities.compat.ModernEntity;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.entities.compat.ModernEntity;', src, count=1, flags=re.M)
    if 'ModelLayers.bake(' in src and 'import it.hurts.sskirillss.relics.client.compat.model.ModelLayers;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.client.compat.model.ModelLayers;', src, count=1, flags=re.M)
    if 'DamageSources.' in body and 'import it.hurts.sskirillss.relics.utils.mc.DamageSources;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.utils.mc.DamageSources;', src, count=1, flags=re.M)
    if 'BlockState.of(' in body and 'import it.hurts.sskirillss.relics.utils.mc.BlockState;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.utils.mc.BlockState;', src, count=1, flags=re.M)
    if 'Particles.' in body and 'import it.hurts.sskirillss.relics.utils.mc.Particles;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.utils.mc.Particles;', src, count=1, flags=re.M)
    for name, fqcn in AUTO_IMPORTS.items():
        if re.search(r'(?<![\w.])' + name + r'\b(?=\.|\s*\(|\s+\w)', body) and not re.search(r'^import [\w.]*\.' + name + ';', src, flags=re.M) \
                and not re.search(r'^package ' + re.escape(fqcn.rsplit('.', 1)[0]) + ';', src, flags=re.M):
            src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport ' + fqcn + ';', src, count=1, flags=re.M)
    if 'KnownMovement.of(' in body and 'import it.hurts.sskirillss.relics.utils.KnownMovement;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.utils.KnownMovement;', src, count=1, flags=re.M)
    if 'Effects.' in body and 'import it.hurts.sskirillss.relics.utils.mc.Effects;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.utils.mc.Effects;', src, count=1, flags=re.M)
    if 'Potion.' in body and 'import net.minecraft.potion.Potion;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport net.minecraft.potion.Potion;', src, count=1, flags=re.M)
    if 'WorldUtils.' in body and 'import it.hurts.sskirillss.relics.utils.WorldUtils;' not in src and 'package it.hurts.sskirillss.relics.utils;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.utils.WorldUtils;', src, count=1, flags=re.M)
    if 'WorldUtils.getEntityByUUID(' in src and 'import it.hurts.sskirillss.relics.utils.WorldUtils;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.utils.WorldUtils;', src, count=1, flags=re.M)
    if 'ItemUtils.' in body and 'import it.hurts.sskirillss.relics.utils.ItemUtils;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.utils.ItemUtils;', src, count=1, flags=re.M)
    if re.search(r'\bnew Random\(\)|\bRandom\b', body) and 'import java.util.Random;' not in src and 'import java.util.*;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport java.util.Random;', src, count=1, flags=re.M)
    # 1.7.10 cancellation is declared with @Cancelable (inherited through superclasses), not an interface
    if 'ICancellableEvent' in body:
        src = re.sub(r'\s+implements\s+ICancellableEvent\b', '', src)
        src = re.sub(r',\s*ICancellableEvent\b', '', src)
        src = re.sub(r'\bICancellableEvent\s*,\s*', '', src)
        src = re.sub(r'^import it\.hurts\.sskirillss\.relics\.utils\.mc\.ICancellableEvent;\n', '', src, flags=re.M)
        src = re.sub(r'^((?:@\w+(?:\([^)]*\))?\s*\n)*)(public\s+(?:abstract\s+)?class\s)', r'@Cancelable\n\1\2', src, count=1, flags=re.M)
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport cpw.mods.fml.common.eventhandler.Cancelable;', src, count=1, flags=re.M)
    src = add_world_constructor(src)
    # de-duplicate identical imports created by the rewrite
    seen, out = set(), []
    for line in src.split('\n'):
        if line.startswith('import '):
            if line in seen:
                continue
            seen.add(line)
        out.append(line)
    return '\n'.join(out)


if __name__ == '__main__':
    for path in sys.argv[1:]:
        with open(path) as f:
            s = f.read()
        r = remap(s)
        if r != s:
            with open(path, 'w') as f:
                f.write(r)
