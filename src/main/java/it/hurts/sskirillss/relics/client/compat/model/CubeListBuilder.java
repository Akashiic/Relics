package it.hurts.sskirillss.relics.client.compat.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Modern {@code CubeListBuilder}: boxes of a part, each with its texture offset and mirror flag.
 */
public final class CubeListBuilder {
    final List<CubeDefinition> cubes = new ArrayList<>();

    private int u;
    private int v;
    private boolean mirror;

    public static CubeListBuilder create() {
        return new CubeListBuilder();
    }

    public CubeListBuilder texOffs(int u, int v) {
        this.u = u;
        this.v = v;

        return this;
    }

    public CubeListBuilder mirror() {
        return mirror(true);
    }

    public CubeListBuilder mirror(boolean mirror) {
        this.mirror = mirror;

        return this;
    }

    public CubeListBuilder addBox(float x, float y, float z, float width, float height, float depth) {
        return addBox(x, y, z, width, height, depth, CubeDeformation.NONE);
    }

    public CubeListBuilder addBox(float x, float y, float z, float width, float height, float depth, boolean mirror) {
        cubes.add(new CubeDefinition(u, v, x, y, z, width, height, depth, CubeDeformation.NONE, mirror));

        return this;
    }

    public CubeListBuilder addBox(float x, float y, float z, float width, float height, float depth, CubeDeformation deformation) {
        cubes.add(new CubeDefinition(u, v, x, y, z, width, height, depth, deformation, mirror));

        return this;
    }

    public CubeListBuilder addBox(String name, float x, float y, float z, int width, int height, int depth, CubeDeformation deformation, int u, int v) {
        cubes.add(new CubeDefinition(u, v, x, y, z, width, height, depth, deformation, mirror));

        return this;
    }

    static final class CubeDefinition {
        final int u;
        final int v;
        final float x;
        final float y;
        final float z;
        final float width;
        final float height;
        final float depth;
        final CubeDeformation deformation;
        final boolean mirror;

        CubeDefinition(int u, int v, float x, float y, float z, float width, float height, float depth, CubeDeformation deformation, boolean mirror) {
            this.u = u;
            this.v = v;
            this.x = x;
            this.y = y;
            this.z = z;
            this.width = width;
            this.height = height;
            this.depth = depth;
            this.deformation = deformation;
            this.mirror = mirror;
        }
    }
}
