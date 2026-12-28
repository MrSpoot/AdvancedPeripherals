package de.srendi.advancedperipherals.client.smartglasses.objects;

import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import de.srendi.advancedperipherals.client.APRenderTypes;
import de.srendi.advancedperipherals.client.RenderUtil;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.objects.SphereObject;

public class SphereRenderer implements IObjectRenderer<SphereObject> {
    @Override
    public void render(SphereObject sphere, PoseStack poseStack, MultiBufferSource.BufferSource bufferSource, float partialTick, boolean is3D) {
        IObjectRenderer.unmirror(poseStack, is3D);
        VertexConsumer bufferBuilder = bufferSource.getBuffer(APRenderTypes.QUADS_3D_MAP.apply(sphere));

        float r = RenderUtil.getRed(sphere.color), g = RenderUtil.getGreen(sphere.color), b = RenderUtil.getBlue(sphere.color), a = sphere.opacity;
        RenderUtil.drawSphere(poseStack, bufferBuilder, sphere.radius, r, g, b, a, sphere.sectors, sphere.stacks);
    }
}
