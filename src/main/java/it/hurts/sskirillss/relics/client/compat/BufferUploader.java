package it.hurts.sskirillss.relics.client.compat;

public final class BufferUploader {
    private BufferUploader() {
    }

    public static void drawWithShader(BufferBuilder builder) {
        if (builder != null)
            builder.draw();
    }

    public static void draw(BufferBuilder builder) {
        drawWithShader(builder);
    }
}
