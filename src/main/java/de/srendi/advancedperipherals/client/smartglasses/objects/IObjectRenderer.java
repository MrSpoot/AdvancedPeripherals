package de.srendi.advancedperipherals.client.smartglasses.objects;

import com.mojang.blaze3d.vertex.PoseStack;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.OverlayObject;
import net.minecraft.client.renderer.MultiBufferSource;

public interface IObjectRenderer<O extends OverlayObject> {
    /**
     * @param poseStack already moved to the position and rotation of the object
     * @param is3D      whether the object is in the world, where Y+ is up, or on the GUI, where Y- is up
     */
    void render(O object, PoseStack poseStack, MultiBufferSource.BufferSource bufferSource, float partialTick, boolean is3D);

    /**
     * Y+ is down on the GUI, which mirrors three-dimensional objects and shows their inside instead of their outside
     */
    static void unmirror(PoseStack poseStack, boolean is3D) {
        if (!is3D) {
            poseStack.scale(1, -1, 1);
        }
    }

    /**
     * Get the weight of the renderer. Lower weight means higher priority and it will render first.
     * Some things need to be rendered before others to prevent color and opacity issues.
     * @return the weight of the renderer.
     */
    default int getWeight() {
        return 100;
    }
}
