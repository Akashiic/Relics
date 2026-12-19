package it.hurts.sskirillss.relics.client.compat.model;

/**
 * Modern {@code LayerDefinition}: a mesh with its texture size, baked on demand.
 */
public final class LayerDefinition {
    private final MeshDefinition mesh;
    private final int textureWidth;
    private final int textureHeight;

    private LayerDefinition(MeshDefinition mesh, int textureWidth, int textureHeight) {
        this.mesh = mesh;
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
    }

    public static LayerDefinition create(MeshDefinition mesh, int textureWidth, int textureHeight) {
        return new LayerDefinition(mesh, textureWidth, textureHeight);
    }

    public ModelPart bakeRoot() {
        return mesh.getRoot().bake(textureWidth, textureHeight);
    }
}
