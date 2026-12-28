package de.srendi.advancedperipherals.client.smartglasses.objects;

import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import de.srendi.advancedperipherals.client.RenderUtil;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.objects.TextureObject;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.objects.ThreeDimensionalObject;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.joml.Matrix4f;

import java.util.function.Function;

public class TextureRenderer implements IObjectRenderer<TextureObject> {
    @Override
    public void render(TextureObject obj, PoseStack poseStack, MultiBufferSource.BufferSource bufferSource, float partialTick, boolean is3D) {
        Function<ThreeDimensionalObject, RenderType> renderTypesMap = obj.updateAndGetRenderTypes();
        if (renderTypesMap == null) {
            return;
        }
        VertexConsumer buffer = bufferSource.getBuffer(renderTypesMap.apply(obj));

        float r = RenderUtil.getRed(obj.color), g = RenderUtil.getGreen(obj.color), b = RenderUtil.getBlue(obj.color), a = obj.opacity;

        Matrix4f mat = poseStack.last().pose();
        if (is3D) {
            // in 3D Y+ is up
            buffer.addVertex(mat, 0, 0, 0).setColor(r, g, b, a).setUv(0, 1);
            buffer.addVertex(mat, obj.sizeX, 0, 0).setColor(r, g, b, a).setUv(1, 1);
            buffer.addVertex(mat, obj.sizeX, obj.sizeY, 0).setColor(r, g, b, a).setUv(1, 0);
            buffer.addVertex(mat, 0, obj.sizeY, 0).setColor(r, g, b, a).setUv(0, 0);
        } else {
            // in 2D Y- is up
            buffer.addVertex(mat, 0, 0, 0).setColor(r, g, b, a).setUv(0, 0);
            buffer.addVertex(mat, 0, obj.sizeY, 0).setColor(r, g, b, a).setUv(0, 1);
            buffer.addVertex(mat, obj.sizeX, obj.sizeY, 0).setColor(r, g, b, a).setUv(1, 1);
            buffer.addVertex(mat, obj.sizeX, 0, 0).setColor(r, g, b, a).setUv(1, 0);
        }
    }
}
