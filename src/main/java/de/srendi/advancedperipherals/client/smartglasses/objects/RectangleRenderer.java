package de.srendi.advancedperipherals.client.smartglasses.objects;

import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import de.srendi.advancedperipherals.client.APRenderTypes;
import de.srendi.advancedperipherals.client.RenderUtil;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.objects.RectangleObject;
import org.joml.Matrix4f;

public class RectangleRenderer implements IObjectRenderer<RectangleObject> {
    @Override
    public void render(RectangleObject obj, PoseStack poseStack, MultiBufferSource.BufferSource bufferSource, float partialTick, boolean is3D) {
        if (obj.sizeX == 0 || obj.sizeY == 0) {
            return;
        }

        VertexConsumer bufferBuilder = bufferSource.getBuffer(APRenderTypes.QUADS_2D);

        float w2 = obj.getSizeX(partialTick) / 2, h2 = obj.getSizeY(partialTick) / 2;
        float r = RenderUtil.getRed(obj.color), g = RenderUtil.getGreen(obj.color), b = RenderUtil.getBlue(obj.color), a = obj.opacity;

        Matrix4f matrix = poseStack.last().pose();
        bufferBuilder.addVertex(matrix, -w2, h2, 0).setColor(r, g, b, a);
        bufferBuilder.addVertex(matrix, w2, h2, 0).setColor(r, g, b, a);
        bufferBuilder.addVertex(matrix, w2, -h2, 0).setColor(r, g, b, a);
        bufferBuilder.addVertex(matrix, -w2, -h2, 0).setColor(r, g, b, a);
    }
}
