package it.hurts.sskirillss.relics.client.compat;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Modern {@code PoseStack}: a CPU stack of pose (and normal) matrices.
 */
public final class PoseStack {
    private static final FloatBuffer BUFFER = BufferUtils.createFloatBuffer(16);

    private final Deque<Pose> stack = new ArrayDeque<>();

    public PoseStack() {
        stack.add(new Pose(new Matrix4f(), new Matrix3f()));
    }

    public void pushPose() {
        var last = stack.getLast();

        stack.addLast(new Pose(new Matrix4f(last.pose), new Matrix3f(last.normal)));
    }

    public void popPose() {
        if (stack.size() > 1)
            stack.removeLast();
    }

    public boolean clear() {
        return stack.size() == 1;
    }

    public Pose last() {
        return stack.getLast();
    }

    public void translate(double x, double y, double z) {
        translate((float) x, (float) y, (float) z);
    }

    public void translate(float x, float y, float z) {
        stack.getLast().pose.translate(x, y, z);
    }

    public void scale(float x, float y, float z) {
        var last = stack.getLast();

        last.pose.scale(x, y, z);

        if (x == y && y == z) {
            if (x < 0F)
                last.normal.scale(-1F);

            return;
        }

        float ix = 1F / x;
        float iy = 1F / y;
        float iz = 1F / z;
        float cbrt = (float) Math.cbrt(Math.abs(ix * iy * iz));

        last.normal.scale(cbrt * ix, cbrt * iy, cbrt * iz);
    }

    public void mulPose(Quaternionf quaternion) {
        var last = stack.getLast();

        last.pose.rotate(quaternion);
        last.normal.rotate(quaternion);
    }

    public void rotateAround(Quaternionf quaternion, float x, float y, float z) {
        var last = stack.getLast();

        last.pose.rotateAround(quaternion, x, y, z);
        last.normal.rotate(quaternion);
    }

    public void mulPose(Matrix4f matrix) {
        var last = stack.getLast();

        last.pose.mul(matrix);

        // Like vanilla: normals take the inverse transpose of the linear part (unless it is a pure translation).
        var linear = new Matrix3f(matrix);

        if (!linear.equals(new Matrix3f(), 1.0E-6F))
            last.normal.mul(linear.invert().transpose());
    }

    public void setIdentity() {
        var last = stack.getLast();

        last.pose.identity();
        last.normal.identity();
    }

    /**
     * Multiplies the current GL modelview matrix by this stack's current pose (call inside glPush/PopMatrix).
     */
    public void applyToGL() {
        BUFFER.clear();
        stack.getLast().pose.get(BUFFER);
        BUFFER.rewind();

        GL11.glMultMatrix(BUFFER);
    }

    public static final class Pose {
        private final Matrix4f pose;
        private final Matrix3f normal;

        Pose(Matrix4f pose, Matrix3f normal) {
            this.pose = pose;
            this.normal = normal;
        }

        public Matrix4f pose() {
            return pose;
        }

        public Matrix3f normal() {
            return normal;
        }
    }
}
