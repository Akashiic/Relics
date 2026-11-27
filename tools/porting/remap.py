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
    ('net.minecraft.world.entity.player.Player', 'net.minecraft.entity.player.EntityPlayer'),
    ('net.minecraft.server.level.ServerPlayer', 'net.minecraft.entity.player.EntityPlayerMP'),
    ('net.minecraft.world.entity.Entity', 'net.minecraft.entity.Entity'),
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
    ('net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent', 'net.minecraftforge.event.entity.living.LivingAttackEvent'),
    ('net.neoforged.neoforge.event.entity.living.LivingDamageEvent', 'net.minecraftforge.event.entity.living.LivingHurtEvent'),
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
    ('it.hurts.octostudios.octolib.module.', 'it.hurts.sskirillss.relics.octolib.'),
    ('it.hurts.octostudios.octolib.', 'it.hurts.sskirillss.relics.octolib.'),
]

DROP_IMPORTS = [
    'net.minecraft.core.registries.BuiltInRegistries',
    'net.minecraft.client.renderer.GameRenderer',
    'com.mojang.blaze3d.platform.GlStateManager',
]

CODE = [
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
    (r'\.setScreen\(', '.displayGuiScreen('),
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

# entity API on variables named like entities (player, entity, target...); 'this' is left alone on purpose
ENTITY_VARS = r'(\b(?:player|entity|target|owner|living|livingEntity|mob|attacker|victim|shooter|projectile|passenger|vehicle|other|wearer|caster|source[A-Z]?\w*Entity|\w+Entity|\w+Player))'
ENTITY_CODE = [
    (ENTITY_VARS + r'\.getId\(\)', r'\1.getEntityId()'),
    (ENTITY_VARS + r'\.getUUID\(\)', r'\1.getUniqueID()'),
    (ENTITY_VARS + r'\.position\(\)', r'Vec3.position(\1)'),
    (ENTITY_VARS + r'\.getEyePosition\(\)', r'Vec3.eyePosition(\1)'),
    (ENTITY_VARS + r'\.getLookAngle\(\)', r'Vec3.viewVector(\1)'),
    (ENTITY_VARS + r'\.getDeltaMovement\(\)', r'Vec3.deltaMovement(\1)'),
    (ENTITY_VARS + r'\.getX\(\)', r'\1.posX'),
    (ENTITY_VARS + r'\.getY\(\)', r'\1.posY'),
    (ENTITY_VARS + r'\.getZ\(\)', r'\1.posZ'),
    (ENTITY_VARS + r'\.getEyeY\(\)', r'(\1.boundingBox.minY + \1.getEyeHeight())'),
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
    (r'\bByteBuf\.readVector3f\(', 'ByteBufCodecs.readVector3f('),
    (r'\bByteBuf\.writeVector3f\(', 'ByteBufCodecs.writeVector3f('),
]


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
    src = head + body

    if 'LinkUtils.open(' in src and 'import it.hurts.sskirillss.relics.utils.mc.LinkUtils;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.utils.mc.LinkUtils;', src, count=1, flags=re.M)
    if 'ChatUtils.send(' in src and 'import it.hurts.sskirillss.relics.utils.mc.ChatUtils;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.utils.mc.ChatUtils;', src, count=1, flags=re.M)
    for cls, imp in (('Window.get()', 'it.hurts.sskirillss.relics.client.compat.Window'), ('Font.get()', 'it.hurts.sskirillss.relics.client.compat.Font'), ('SoundManager.get()', 'it.hurts.sskirillss.relics.client.compat.SoundManager')):
        if cls in src and f'import {imp};' not in src and 'package it.hurts.sskirillss.relics.client.compat;' not in src:
            src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport ' + imp + ';', src, count=1, flags=re.M)
    if ('EntityUtils.giveExperiencePoints(' in src or 'EntityUtils.setDeltaMovement(' in src or 'EntityUtils.addDeltaMovement(' in src) and 'import it.hurts.sskirillss.relics.utils.EntityUtils;' not in src and 'package it.hurts.sskirillss.relics.utils;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.utils.EntityUtils;', src, count=1, flags=re.M)
    if re.search(r'\bVec3\.(position|eyePosition|viewVector|deltaMovement|setDeltaMovement|addDeltaMovement)\(', body) and 'import it.hurts.sskirillss.relics.utils.mc.Vec3;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.utils.mc.Vec3;', src, count=1, flags=re.M)
    if 'ByteBufCodecs.' in body and 'import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;', src, count=1, flags=re.M)
    if 'ModelLayers.bake(' in src and 'import it.hurts.sskirillss.relics.client.compat.model.ModelLayers;' not in src:
        src = re.sub(r'^(package [^;]+;\n)', r'\1\nimport it.hurts.sskirillss.relics.client.compat.model.ModelLayers;', src, count=1, flags=re.M)
    if 'ItemUtils.getId(' in src and 'import it.hurts.sskirillss.relics.utils.ItemUtils;' not in src:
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
