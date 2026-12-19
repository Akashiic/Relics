package it.hurts.sskirillss.relics.client.post_effects;

import it.hurts.sskirillss.relics.client.shader.GlslProgram;

/**
 * A full-screen pass over the frame (upstream's {@code api.post_effects.PostEffect} with a one-pass post chain):
 * a GLSL 120 fragment shader in {@code shaders/legacy} reading the frame as {@code DiffuseSampler}.
 */
public abstract class PostEffect {
    public enum Stage {
        /** After the world and the hand, before the HUD. */
        LEVEL,
        /** Over everything, screens included. */
        SCREEN
    }

    /** The fragment shader's name in {@code shaders/legacy}. */
    public abstract String getShader();

    public boolean shouldRender() {
        return true;
    }

    public Stage getStage() {
        return Stage.SCREEN;
    }

    /** Sets the effect's own uniforms; {@code DiffuseSampler} and {@code ScreenSize} are set by the caller. */
    public void construct(GlslProgram program, float partialTicks) {
    }

    /** Undoes what {@link #construct} bound beyond the frame (extra texture units). */
    public void cleanup() {
    }
}
