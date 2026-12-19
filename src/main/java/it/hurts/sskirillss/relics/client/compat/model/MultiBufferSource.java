package it.hurts.sskirillss.relics.client.compat.model;

import it.hurts.sskirillss.relics.client.compat.VertexConsumer;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;

/**
 * Modern {@code MultiBufferSource}, drawing immediately: asking for another render type draws the quads of the
 * previous one first. Call {@link BufferSource#endBatch()} when done.
 */
public interface MultiBufferSource {
    VertexConsumer getBuffer(RenderType type);

    static BufferSource immediate() {
        return new BufferSource();
    }

    final class BufferSource implements MultiBufferSource {
        private final Tessellator tessellator = Tessellator.instance;
        private final VertexConsumer consumer = VertexConsumer.of(tessellator);
        private RenderType current;

        @Override
        public VertexConsumer getBuffer(RenderType type) {
            if (current != type) {
                endBatch();

                current = type;
                current.setup();
                tessellator.startDrawing(current.mode());
            }

            return consumer;
        }

        public void endBatch() {
            if (current == null)
                return;

            consumer.endVertex();
            tessellator.draw();
            current.clear();
            current = null;
        }
    }
}
