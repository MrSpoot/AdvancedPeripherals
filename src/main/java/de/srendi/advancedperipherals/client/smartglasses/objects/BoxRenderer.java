package de.srendi.advancedperipherals.client.smartglasses.objects;

import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import de.srendi.advancedperipherals.client.APRenderTypes;
import de.srendi.advancedperipherals.client.RenderUtil;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.objects.BoxObject;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class BoxRenderer implements IObjectRenderer<BoxObject> {
    @Override
    public void render(BoxObject box, PoseStack poseStack, MultiBufferSource.BufferSource bufferSource, float partialTick, boolean is3D) {
        IObjectRenderer.unmirror(poseStack, is3D);
        VertexConsumer bufferBuilder = bufferSource.getBuffer(APRenderTypes.QUADS_3D_MAP.apply(box));

        Vector4f color = new Vector4f(RenderUtil.getRed(box.color), RenderUtil.getGreen(box.color), RenderUtil.getBlue(box.color), box.opacity);

        RenderUtil.drawBox(
            poseStack.last().pose(),
            bufferBuilder,
            color,
            new Vector3f(box.getSizeX(partialTick), box.getSizeY(partialTick), box.getSizeZ(partialTick))
        );
    }
}
