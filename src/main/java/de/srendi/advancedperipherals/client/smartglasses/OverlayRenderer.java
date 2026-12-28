package de.srendi.advancedperipherals.client.smartglasses;

import com.mojang.blaze3d.vertex.PoseStack;
import de.srendi.advancedperipherals.client.smartglasses.objects.IObjectRenderer;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.objects.RenderableObject;
import net.minecraft.client.renderer.MultiBufferSource;

import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

public final class OverlayRenderer {

    private OverlayRenderer() {
    }

    public static List<RenderableObject> getObjects(boolean gui) {
        // We need to sort the objects by their weight, some things can't be rendered before something else.
        // For example, when texts are rendered before our circles, rectangles, etc., the other objects can't be transparent anymore
        return OverlayObjectHolder.getObjects().stream()
            .filter(object -> object.isEnabled() && object instanceof RenderableObject renderable && renderable.gui == gui)
            .map(RenderableObject.class::cast)
            .sorted(Comparator.comparingInt(object -> object.getType().getRenderer().getWeight()))
            .toList();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void render(
        List<RenderableObject> objects,
        PoseStack poseStack,
        MultiBufferSource.BufferSource bufferSource,
        float partialTick,
        boolean is3D,
        Consumer<RenderableObject> transform
    ) {
        for (RenderableObject object : objects) {
            IObjectRenderer renderer = object.getType().getRenderer();
            poseStack.pushPose();
            transform.accept(object);
            poseStack.translate(object.getX(partialTick), object.getY(partialTick), object.getZ(partialTick));
            poseStack.mulPose(object.getRotation(partialTick));
            renderer.render(object, poseStack, bufferSource, partialTick, is3D);
            poseStack.popPose();
        }
        bufferSource.endBatch();
    }
}
