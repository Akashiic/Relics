package it.hurts.sskirillss.relics.client.compat.model;

import it.hurts.sskirillss.relics.client.compat.PoseStack;
import it.hurts.sskirillss.relics.client.compat.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Modern {@code ModelPart}: a pivot with boxes and children, drawn through a {@link VertexConsumer}. Positions are in
 * pixels (1/16 block) and rotations in radians, applied Z, Y, X like vanilla.
 */
public final class ModelPart {
    public float x;
    public float y;
    public float z;
    public float xRot;
    public float yRot;
    public float zRot;
    public float xScale = 1F;
    public float yScale = 1F;
    public float zScale = 1F;
    public boolean visible = true;
    public boolean skipDraw;

    /**
     * When set, the part is placed at this frame (bone space: blocks, y up, front towards -z) instead of its pivot and
     * rotation: used to wear models on 3D Futura Engine's custom player models.
     */
    private Matrix4f anchor;
    private boolean anchorMissing;

    private final List<Cube> cubes;
    private final Map<String, ModelPart> children;
    private PartPose initialPose = PartPose.ZERO;

    public ModelPart(List<Cube> cubes, Map<String, ModelPart> children) {
        this.cubes = cubes;
        this.children = children;
    }

    public ModelPart getChild(String name) {
        var child = children.get(name);

        if (child == null)
            throw new java.util.NoSuchElementException("Can't find part " + name);

        return child;
    }

    public boolean hasChild(String name) {
        return children.containsKey(name);
    }

    public Map<String, ModelPart> getChildren() {
        return Collections.unmodifiableMap(children);
    }

    public boolean isEmpty() {
        return cubes.isEmpty();
    }

    public List<ModelPart> getAllParts() {
        var parts = new ArrayList<ModelPart>();

        visitParts(parts::add);

        return parts;
    }

    private void visitParts(Consumer<ModelPart> visitor) {
        visitor.accept(this);

        for (var child : children.values())
            child.visitParts(visitor);
    }

    public PartPose storePose() {
        return PartPose.offsetAndRotation(x, y, z, xRot, yRot, zRot);
    }

    public PartPose getInitialPose() {
        return initialPose;
    }

    public void setInitialPose(PartPose pose) {
        this.initialPose = pose;

        loadPose(pose);
    }

    public void resetPose() {
        loadPose(initialPose);
    }

    public void loadPose(PartPose pose) {
        this.x = pose.x;
        this.y = pose.y;
        this.z = pose.z;
        this.xRot = pose.xRot;
        this.yRot = pose.yRot;
        this.zRot = pose.zRot;
        this.xScale = 1F;
        this.yScale = 1F;
        this.zScale = 1F;
    }

    public void copyFrom(ModelPart other) {
        this.anchor = other.anchor == null ? null : new Matrix4f(other.anchor);
        this.anchorMissing = other.anchorMissing;
        this.xScale = other.xScale;
        this.yScale = other.yScale;
        this.zScale = other.zScale;
        this.xRot = other.xRot;
        this.yRot = other.yRot;
        this.zRot = other.zRot;
        this.x = other.x;
        this.y = other.y;
        this.z = other.z;
    }

    /**
     * Copies the pose of a 1.7.10 model part, so a worn model follows the wearer's body.
     */
    public void copyFrom(net.minecraft.client.model.ModelRenderer other) {
        clearAnchor();

        this.xRot = other.rotateAngleX;
        this.yRot = other.rotateAngleY;
        this.zRot = other.rotateAngleZ;
        this.x = other.rotationPointX;
        this.y = other.rotationPointY;
        this.z = other.rotationPointZ;
    }

    public void setPos(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public void setRotation(float xRot, float yRot, float zRot) {
        this.xRot = xRot;
        this.yRot = yRot;
        this.zRot = zRot;
    }

    public void offsetPos(Vector3f offset) {
        this.x += offset.x;
        this.y += offset.y;
        this.z += offset.z;
    }

    public void offsetRotation(Vector3f offset) {
        this.xRot += offset.x;
        this.yRot += offset.y;
        this.zRot += offset.z;
    }

    public void offsetScale(Vector3f offset) {
        this.xScale += offset.x;
        this.yScale += offset.y;
        this.zScale += offset.z;
    }

    /**
     * Places this part at a bone frame; {@code null} hides the part (its bone is missing from the model).
     */
    public void setAnchor(Matrix4f anchor) {
        this.anchor = anchor;
        this.anchorMissing = anchor == null;
    }

    public void clearAnchor() {
        this.anchor = null;
        this.anchorMissing = false;
    }

    public void translateAndRotate(PoseStack poseStack) {
        if (anchor != null) {
            poseStack.mulPose(anchor);
            // Model space is bone space with X and Y flipped (1.7.10 draws entities scaled by -1, -1, 1).
            poseStack.scale(-1F, -1F, 1F);

            if (xScale != 1F || yScale != 1F || zScale != 1F)
                poseStack.scale(xScale, yScale, zScale);

            return;
        }

        poseStack.translate(x / 16F, y / 16F, z / 16F);

        if (xRot != 0F || yRot != 0F || zRot != 0F)
            poseStack.mulPose(new Quaternionf().rotationZYX(zRot, yRot, xRot));

        if (xScale != 1F || yScale != 1F || zScale != 1F)
            poseStack.scale(xScale, yScale, zScale);
    }

    public void render(PoseStack poseStack, VertexConsumer consumer, int light, int overlay) {
        render(poseStack, consumer, light, overlay, -1);
    }

    public void render(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, float red, float green, float blue, float alpha) {
        render(poseStack, consumer, light, overlay, (int) (alpha * 255F) << 24 | (int) (red * 255F) << 16 | (int) (green * 255F) << 8 | (int) (blue * 255F));
    }

    public void render(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color) {
        if (!visible || anchorMissing || (cubes.isEmpty() && children.isEmpty()))
            return;

        poseStack.pushPose();

        translateAndRotate(poseStack);

        if (!skipDraw)
            compile(poseStack.last(), consumer, light, overlay, color);

        for (var child : children.values())
            child.render(poseStack, consumer, light, overlay, color);

        poseStack.popPose();
    }

    private void compile(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, int color) {
        var position = new Vector4f();
        var normal = new Vector3f();

        for (var cube : cubes) {
            for (var polygon : cube.polygons) {
                pose.normal().transform(normal.set(polygon.normal));

                for (var vertex : polygon.vertices) {
                    pose.pose().transform(position.set(vertex.x / 16F, vertex.y / 16F, vertex.z / 16F, 1F));

                    consumer.addVertex(position.x, position.y, position.z)
                            .setColor(color)
                            .setUv(vertex.u, vertex.v)
                            .setOverlay(overlay)
                            .setLight(light)
                            .setNormal(normal.x, normal.y, normal.z);
                }
            }
        }
    }

    /**
     * A box with its six faces; same UV layout as vanilla (and as 1.7.10 {@code ModelBox}).
     */
    public static final class Cube {
        final Polygon[] polygons;

        Cube(CubeListBuilder.CubeDefinition definition, float textureWidth, float textureHeight) {
            float minX = definition.x - definition.deformation.growX;
            float minY = definition.y - definition.deformation.growY;
            float minZ = definition.z - definition.deformation.growZ;
            float maxX = definition.x + definition.width + definition.deformation.growX;
            float maxY = definition.y + definition.height + definition.deformation.growY;
            float maxZ = definition.z + definition.depth + definition.deformation.growZ;

            if (definition.mirror) {
                float swap = maxX;

                maxX = minX;
                minX = swap;
            }

            var v0 = new Vertex(minX, minY, minZ);
            var v1 = new Vertex(maxX, minY, minZ);
            var v2 = new Vertex(maxX, maxY, minZ);
            var v3 = new Vertex(minX, maxY, minZ);
            var v4 = new Vertex(minX, minY, maxZ);
            var v5 = new Vertex(maxX, minY, maxZ);
            var v6 = new Vertex(maxX, maxY, maxZ);
            var v7 = new Vertex(minX, maxY, maxZ);

            float u = definition.u;
            float v = definition.v;
            float w = definition.width;
            float h = definition.height;
            float d = definition.depth;

            float u0 = u;
            float u1 = u + d;
            float u2 = u + d + w;
            float u3 = u + d + w + w;
            float u4 = u + d + w + d;
            float u5 = u + d + w + d + w;
            float vTop = v;
            float vMid = v + d;
            float vBottom = v + d + h;

            boolean mirror = definition.mirror;

            this.polygons = new Polygon[]{
                    new Polygon(new Vertex[]{v5, v4, v0, v1}, u1, vTop, u2, vMid, textureWidth, textureHeight, mirror, 0F, -1F, 0F),
                    new Polygon(new Vertex[]{v2, v3, v7, v6}, u2, vMid, u3, vTop, textureWidth, textureHeight, mirror, 0F, 1F, 0F),
                    new Polygon(new Vertex[]{v0, v4, v7, v3}, u0, vMid, u1, vBottom, textureWidth, textureHeight, mirror, -1F, 0F, 0F),
                    new Polygon(new Vertex[]{v1, v0, v3, v2}, u1, vMid, u2, vBottom, textureWidth, textureHeight, mirror, 0F, 0F, -1F),
                    new Polygon(new Vertex[]{v5, v1, v2, v6}, u2, vMid, u4, vBottom, textureWidth, textureHeight, mirror, 1F, 0F, 0F),
                    new Polygon(new Vertex[]{v4, v5, v6, v7}, u4, vMid, u5, vBottom, textureWidth, textureHeight, mirror, 0F, 0F, 1F)
            };
        }
    }

    static final class Polygon {
        final Vertex[] vertices;
        final Vector3f normal;

        Polygon(Vertex[] corners, float uMin, float vMin, float uMax, float vMax, float textureWidth, float textureHeight, boolean mirror, float nx, float ny, float nz) {
            this.vertices = new Vertex[]{
                    corners[0].withUv(uMax / textureWidth, vMin / textureHeight),
                    corners[1].withUv(uMin / textureWidth, vMin / textureHeight),
                    corners[2].withUv(uMin / textureWidth, vMax / textureHeight),
                    corners[3].withUv(uMax / textureWidth, vMax / textureHeight)
            };

            if (mirror) {
                for (int i = 0; i < vertices.length / 2; i++) {
                    var swap = vertices[i];

                    vertices[i] = vertices[vertices.length - 1 - i];
                    vertices[vertices.length - 1 - i] = swap;
                }
            }

            this.normal = new Vector3f(mirror ? -nx : nx, ny, nz);
        }
    }

    static final class Vertex {
        final float x;
        final float y;
        final float z;
        final float u;
        final float v;

        Vertex(float x, float y, float z) {
            this(x, y, z, 0F, 0F);
        }

        Vertex(float x, float y, float z, float u, float v) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.u = u;
            this.v = v;
        }

        Vertex withUv(float u, float v) {
            return new Vertex(x, y, z, u, v);
        }
    }
}
