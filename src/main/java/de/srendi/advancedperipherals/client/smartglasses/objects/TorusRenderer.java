package de.srendi.advancedperipherals.client.smartglasses.objects;

import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import de.srendi.advancedperipherals.client.APRenderTypes;
import de.srendi.advancedperipherals.client.RenderUtil;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.objects.TorusObject;

public class TorusRenderer implements IObjectRenderer<TorusObject> {
    @Override
    public void render(TorusObject torus, PoseStack poseStack, MultiBufferSource.BufferSource bufferSource, float partialTick, boolean is3D) {
        IObjectRenderer.unmirror(poseStack, is3D);
        VertexConsumer bufferBuilder = bufferSource.getBuffer(APRenderTypes.QUADS_3D_MAP.apply(torus));

        float r = RenderUtil.getRed(torus.color), g = RenderUtil.getGreen(torus.color), b = RenderUtil.getBlue(torus.color), a = torus.opacity;
        RenderUtil.drawTorus(poseStack, bufferBuilder, torus.majorRadius, torus.minorRadius, r, g, b, a, torus.sides, torus.rings);
    }
}
