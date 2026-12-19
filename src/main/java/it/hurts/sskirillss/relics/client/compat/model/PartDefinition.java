package it.hurts.sskirillss.relics.client.compat.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Modern {@code PartDefinition}: a named tree of cube lists, baked into {@link ModelPart}s.
 */
public final class PartDefinition {
    private final CubeListBuilder cubes;
    private final PartPose pose;
    private final Map<String, PartDefinition> children = new LinkedHashMap<>();

    PartDefinition(CubeListBuilder cubes, PartPose pose) {
        this.cubes = cubes;
        this.pose = pose;
    }

    public PartDefinition addOrReplaceChild(String name, CubeListBuilder cubes, PartPose pose) {
        var child = new PartDefinition(cubes, pose);
        var previous = children.put(name, child);

        // Like vanilla: replacing a part keeps the children it already had.
        if (previous != null)
            child.children.putAll(previous.children);

        return child;
    }

    public PartDefinition getChild(String name) {
        var child = children.get(name);

        if (child == null)
            throw new IllegalArgumentException("No part named " + name);

        return child;
    }

    public boolean hasChild(String name) {
        return children.containsKey(name);
    }

    ModelPart bake(int textureWidth, int textureHeight) {
        var bakedChildren = new LinkedHashMap<String, ModelPart>();

        for (var entry : children.entrySet())
            bakedChildren.put(entry.getKey(), entry.getValue().bake(textureWidth, textureHeight));

        var bakedCubes = new java.util.ArrayList<ModelPart.Cube>();

        for (var cube : cubes.cubes)
            bakedCubes.add(new ModelPart.Cube(cube, textureWidth, textureHeight));

        var part = new ModelPart(bakedCubes, bakedChildren);

        part.setInitialPose(pose);

        return part;
    }
}
