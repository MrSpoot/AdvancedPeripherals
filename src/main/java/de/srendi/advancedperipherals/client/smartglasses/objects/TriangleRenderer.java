package de.srendi.advancedperipherals.client.smartglasses.objects;

import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import de.srendi.advancedperipherals.client.APRenderTypes;
import de.srendi.advancedperipherals.client.RenderUtil;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.objects.TriangleObject;
import org.joml.Matrix4f;

public class TriangleRenderer implements IObjectRenderer<TriangleObject> {
    public static final TriangleRenderer INSTANCE = new TriangleRenderer();

    @Override
    public void render(TriangleObject tri, PoseStack poseStack, MultiBufferSource.BufferSource bufferSource, float partialTick, boolean is3D) {
        VertexConsumer buffer = bufferSource.getBuffer(APRenderTypes.TRIANGLE_3D_MAP.apply(tri));

        float r = RenderUtil.getRed(tri.color), g = RenderUtil.getGreen(tri.color), b = RenderUtil.getBlue(tri.color), a = tri.opacity;

        Matrix4f mat = poseStack.last().pose();
        float x1 = tri.x1 - tri.x, y1 = tri.y1 - tri.y, z1 = tri.z1 - tri.z;
        float x2 = tri.x2 - tri.x, y2 = tri.y2 - tri.y, z2 = tri.z2 - tri.z;
        float x3 = tri.x3 - tri.x, y3 = tri.y3 - tri.y, z3 = tri.z3 - tri.z;
        buffer.addVertex(mat, x1, y1, z1).setColor(r, g, b, a);
        buffer.addVertex(mat, x2, y2, z2).setColor(r, g, b, a);
        buffer.addVertex(mat, x3, y3, z3).setColor(r, g, b, a);
    }
}
