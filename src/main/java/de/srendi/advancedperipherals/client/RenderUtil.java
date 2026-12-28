package de.srendi.advancedperipherals.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class RenderUtil {
    private RenderUtil() {}

    public static void drawBox(Matrix4f pose, VertexConsumer buffer, Vector4f rgba, Vector3f size) {
        drawPlane(pose, buffer, rgba, Direction.UP, size);
        drawPlane(pose, buffer, rgba, Direction.DOWN, size);
        drawPlane(pose, buffer, rgba, Direction.EAST, size);
        drawPlane(pose, buffer, rgba, Direction.WEST, size);
        drawPlane(pose, buffer, rgba, Direction.NORTH, size);
        drawPlane(pose, buffer, rgba, Direction.SOUTH, size);
    }

    public static void drawPlane(Matrix4f pose, VertexConsumer buffer, Vector4f rgba, Direction perspective, Vector3f size) {
        float sX = size.x / 2, sY = size.y / 2, sZ = size.z / 2;

        final float r = rgba.x, g = rgba.y, b = rgba.z, a = rgba.w;

        switch (perspective) {
            case UP -> {
                buffer.addVertex(pose, -sX, sY, sZ).setColor(r, g, b, a);
                buffer.addVertex(pose, sX, sY, sZ).setColor(r, g, b, a);
                buffer.addVertex(pose, sX, sY, -sZ).setColor(r, g, b, a);
                buffer.addVertex(pose, -sX, sY, -sZ).setColor(r, g, b, a);
            }
            case DOWN -> {
                buffer.addVertex(pose, -sX, -sY, sZ).setColor(r, g, b, a);
                buffer.addVertex(pose, -sX, -sY, -sZ).setColor(r, g, b, a);
                buffer.addVertex(pose, sX, -sY, -sZ).setColor(r, g, b, a);
                buffer.addVertex(pose, sX, -sY, sZ).setColor(r, g, b, a);
            }
            case SOUTH -> {
                buffer.addVertex(pose, -sX, -sY, sZ).setColor(r, g, b, a);
                buffer.addVertex(pose, sX, -sY, sZ).setColor(r, g, b, a);
                buffer.addVertex(pose, sX, sY, sZ).setColor(r, g, b, a);
                buffer.addVertex(pose, -sX, sY, sZ).setColor(r, g, b, a);
            }
            case NORTH -> {
                buffer.addVertex(pose, -sX, -sY, -sZ).setColor(r, g, b, a);
                buffer.addVertex(pose, -sX, sY, -sZ).setColor(r, g, b, a);
                buffer.addVertex(pose, sX, sY, -sZ).setColor(r, g, b, a);
                buffer.addVertex(pose, sX, -sY, -sZ).setColor(r, g, b, a);
            }
            case EAST -> {
                buffer.addVertex(pose, sX, -sY, -sZ).setColor(r, g, b, a);
                buffer.addVertex(pose, sX, sY, -sZ).setColor(r, g, b, a);
                buffer.addVertex(pose, sX, sY, sZ).setColor(r, g, b, a);
                buffer.addVertex(pose, sX, -sY, sZ).setColor(r, g, b, a);
            }
            case WEST -> {
                buffer.addVertex(pose, -sX, -sY, -sZ).setColor(r, g, b, a);
                buffer.addVertex(pose, -sX, -sY, sZ).setColor(r, g, b, a);
                buffer.addVertex(pose, -sX, sY, sZ).setColor(r, g, b, a);
                buffer.addVertex(pose, -sX, sY, -sZ).setColor(r, g, b, a);
            }
        }
    }

    public static void drawSphere(PoseStack poseStack, VertexConsumer consumer, float radius, float r, float g, float b, float a, int sectors, int stacks) {
        Matrix4f matrix4f = poseStack.last().pose();

        float z, xy;

        float sectorStep = (float) (2 * Math.PI / sectors);
        float stackStep = (float) (Math.PI / stacks);
        float sectorAngle, stackAngle;

        for (int i = 1; i <= stacks; ++i) {
            stackAngle = (float) (Math.PI / 2 - i * stackStep);

            xy = (float) (radius * Math.cos(stackAngle));
            z = (float) (radius * Math.sin(stackAngle));

            for (int j = 0; j < sectors; ++j) {

                sectorAngle = j * sectorStep;

                float x1 = (float) (xy * Math.cos(sectorAngle));
                float y1 = (float) (xy * Math.sin(sectorAngle));

                float x2 = (float) (xy * Math.cos(sectorAngle + sectorStep));
                float y2 = (float) (xy * Math.sin(sectorAngle + sectorStep));

                float x3 = (float) (radius * Math.cos(stackAngle + stackStep) * Math.cos(sectorAngle + sectorStep));
                float y3 = (float) (radius * Math.cos(stackAngle + stackStep) * Math.sin(sectorAngle + sectorStep));
                float z3 = (float) (radius * Math.sin(stackAngle + stackStep));

                float x4 = (float) (radius * Math.cos(stackAngle + stackStep) * Math.cos(sectorAngle));
                float y4 = (float) (radius * Math.cos(stackAngle + stackStep) * Math.sin(sectorAngle));
                float z4 = (float) (radius * Math.sin(stackAngle + stackStep));

                consumer.addVertex(matrix4f, x1, y1, z).setColor(r, g, b, a);
                consumer.addVertex(matrix4f, x2, y2, z).setColor(r, g, b, a);
                consumer.addVertex(matrix4f, x3, y3, z3).setColor(r, g, b, a);
                consumer.addVertex(matrix4f, x4, y4, z4).setColor(r, g, b, a);

            }
        }
    }

    public static void drawTorus(PoseStack poseStack, VertexConsumer consumer, float majorRadius, float minorRadius, float r, float g, float b, float a, int sides, int rings) {
        Matrix4f matrix4f = poseStack.last().pose();

        float x, y, z;

        float ringStep = (float) (2 * Math.PI / rings);
        float sideStep = (float) (2 * Math.PI / sides);
        float ringAngle, sideAngle;

        for (int i = 0; i < rings; ++i) {
            ringAngle = i * ringStep;
            float cosRingAngle = (float) Math.cos(ringAngle);
            float sinRingAngle = (float) Math.sin(ringAngle);

            float nextRingAngle = (i + 1) * ringStep;
            float nextCosRingAngle = (float) Math.cos(nextRingAngle);
            float nextSinRingAngle = (float) Math.sin(nextRingAngle);

            // Calculate the center point of the minor circles
            float centerX = majorRadius * cosRingAngle;
            float centerY = majorRadius * sinRingAngle;
            float nextCenterX = majorRadius * nextCosRingAngle;
            float nextCenterY = majorRadius * nextSinRingAngle;

            for (int j = 0; j < sides; ++j) {
                sideAngle = j * sideStep;
                float cosSideAngle = (float) Math.cos(sideAngle);
                float sinSideAngle = (float) Math.sin(sideAngle);

                float nextSideAngle = (j + 1) * sideStep;
                float nextCosSideAngle = (float) Math.cos(nextSideAngle);
                float nextSinSideAngle = (float) Math.sin(nextSideAngle);

                x = centerX + minorRadius * nextCosSideAngle * cosRingAngle;
                y = centerY + minorRadius * nextCosSideAngle * sinRingAngle;
                z = minorRadius * nextSinSideAngle;

                consumer.addVertex(matrix4f, x, y, z).setColor(r, g, b, a);

                // Calculate vertex positions
                x = centerX + minorRadius * cosSideAngle * cosRingAngle;
                y = centerY + minorRadius * cosSideAngle * sinRingAngle;
                z = minorRadius * sinSideAngle;

                consumer.addVertex(matrix4f, x, y, z).setColor(r, g, b, a);

                x = nextCenterX + minorRadius * cosSideAngle * nextCosRingAngle;
                y = nextCenterY + minorRadius * cosSideAngle * nextSinRingAngle;
                z = minorRadius * sinSideAngle;

                consumer.addVertex(matrix4f, x, y, z).setColor(r, g, b, a);

                x = nextCenterX + minorRadius * nextCosSideAngle * nextCosRingAngle;
                y = nextCenterY + minorRadius * nextCosSideAngle * nextSinRingAngle;
                z = minorRadius * nextSinSideAngle;

                consumer.addVertex(matrix4f, x, y, z).setColor(r, g, b, a);
            }
        }
    }

    public static float getBlue(int hex) {
        return (hex & 0xff) / 255.0f;
    }

    public static float getGreen(int hex) {
        return (hex >> 8 & 0xff) / 255.0f;
    }

    public static float getRed(int hex) {
        return (hex >> 16 & 0xff) / 255.0f;
    }
}
