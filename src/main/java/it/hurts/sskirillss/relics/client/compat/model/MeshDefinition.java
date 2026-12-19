package it.hurts.sskirillss.relics.client.compat.model;

/**
 * Modern {@code MeshDefinition}: holds the root part of a model.
 */
public final class MeshDefinition {
    private final PartDefinition root = new PartDefinition(CubeListBuilder.create(), PartPose.ZERO);

    public PartDefinition getRoot() {
        return root;
    }
}
