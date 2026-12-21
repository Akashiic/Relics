package it.hurts.sskirillss.relics.client.shader;

import it.hurts.sskirillss.relics.Relics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

import javax.annotation.Nullable;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * A GLSL program for the fixed-function 1.7.10 pipeline (GL 2.0, GLSL 120, so it runs on legacy and compatibility
 * contexts alike and next to Angelica). Upstream's core shaders (GLSL 150, ShaderInstance) are rewritten for it in
 * {@code shaders/legacy}. A program that fails to compile is logged once and {@link #load} answers null, so callers
 * draw a fallback.
 */
public final class GlslProgram {
    private final int id;
    private final Map<String, Integer> uniforms = new HashMap<>();

    private GlslProgram(int id) {
        this.id = id;
    }

    @Nullable
    public static GlslProgram load(ResourceLocation vertex, ResourceLocation fragment) {
        if (!OpenGlHelper.shadersSupported)
            return null;

        int vs = 0;
        int fs = 0;

        try {
            vs = compile(GL20.GL_VERTEX_SHADER, vertex);
            fs = compile(GL20.GL_FRAGMENT_SHADER, fragment);

            var program = GL20.glCreateProgram();

            GL20.glAttachShader(program, vs);
            GL20.glAttachShader(program, fs);
            GL20.glLinkProgram(program);

            if (GL20.glGetProgrami(program, GL20.GL_LINK_STATUS) == GL11.GL_FALSE)
                throw new IllegalStateException(GL20.glGetProgramInfoLog(program, 4096));

            return new GlslProgram(program);
        } catch (Exception e) {
            Relics.LOGGER.error("Could not load shader {} / {}; its effect falls back to plain drawing", vertex, fragment, e);

            return null;
        } finally {
            if (vs != 0)
                GL20.glDeleteShader(vs);

            if (fs != 0)
                GL20.glDeleteShader(fs);
        }
    }

    private static int compile(int type, ResourceLocation location) throws Exception {
        String source;

        try (var stream = Minecraft.getMinecraft().getResourceManager().getResource(location).getInputStream()) {
            source = IOUtils.toString(stream, StandardCharsets.UTF_8);
        }

        var shader = GL20.glCreateShader(type);

        GL20.glShaderSource(shader, source);
        GL20.glCompileShader(shader);

        if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            var log = GL20.glGetShaderInfoLog(shader, 4096);

            GL20.glDeleteShader(shader);

            throw new IllegalStateException(location + ": " + log);
        }

        return shader;
    }

    public void use() {
        GL20.glUseProgram(id);
    }

    public static void release() {
        GL20.glUseProgram(0);
    }

    private int uniform(String name) {
        return uniforms.computeIfAbsent(name, key -> GL20.glGetUniformLocation(id, key));
    }

    public void set(String name, float value) {
        GL20.glUniform1f(uniform(name), value);
    }

    public void set(String name, float x, float y, float z) {
        GL20.glUniform3f(uniform(name), x, y, z);
    }

    public void set4(String name, float x, float y, float z, float w) {
        GL20.glUniform4f(uniform(name), x, y, z, w);
    }

    public void set2(String name, float x, float y) {
        GL20.glUniform2f(uniform(name), x, y);
    }

    public void set(String name, float[] values) {
        var buffer = org.lwjgl.BufferUtils.createFloatBuffer(values.length);

        buffer.put(values).flip();

        GL20.glUniform1(uniform(name), buffer);
    }

    public void set(String name, int value) {
        GL20.glUniform1i(uniform(name), value);
    }
}
