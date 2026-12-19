/**
 * Client rendering/UI classes with the names and call shapes of modern Minecraft (PoseStack, GuiGraphics, Font,
 * RenderSystem, Screen, widgets...), implemented on 1.7.10 GL11/Tessellator so upstream client code ports with
 * minimal changes.
 * <p>
 * Model: like modern Minecraft, {@link it.hurts.sskirillss.relics.client.compat.PoseStack} is a CPU matrix stack.
 * Draw helpers apply its current matrix with {@code glMultMatrix} around each draw; code that builds vertices itself
 * transforms them with {@code pose.last().pose()}.
 */
package it.hurts.sskirillss.relics.client.compat;
