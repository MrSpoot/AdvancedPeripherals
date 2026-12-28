package de.srendi.advancedperipherals.client.smartglasses;

import com.mojang.blaze3d.vertex.PoseStack;
import de.srendi.advancedperipherals.common.items.SmartGlassesItem;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.objects.RenderableObject;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Quaternionf;

import java.util.List;

@EventBusSubscriber(Dist.CLIENT)
public class OverlayModuleLevelRenderer {

    // Not one stage earlier, there the features of the level are still queued and would be rendered again with our items
    @SubscribeEvent
    public static void renderLevelState(RenderLevelStageEvent.AfterTranslucentParticles event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!(minecraft.getCameraEntity() instanceof LivingEntity entity) || SmartGlassesItem.getEquipped(entity).isEmpty()) {
            return;
        }
        List<RenderableObject> objects = OverlayRenderer.getObjects(false);
        if (objects.isEmpty()) {
            return;
        }

        float partialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        Quaternionf eyeRotation = new Quaternionf()
            .rotationY(Mth.DEG_TO_RAD * (180 - entity.getViewYRot(partialTick)))
            .rotateX(Mth.DEG_TO_RAD * -entity.getViewXRot(partialTick));
        Vec3 view = event.getLevelRenderState().cameraRenderState.pos;
        Vec3 eyePos = entity.getEyePosition(partialTick);

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(-view.x, -view.y, -view.z);
        OverlayRenderer.render(objects, poseStack, minecraft.renderBuffers().bufferSource(), partialTick, true, object -> {
            if (object.relativePosition) {
                poseStack.translate(eyePos.x, eyePos.y, eyePos.z);
                if (object.relativeRotation) {
                    poseStack.mulPose(eyeRotation);
                }
            }
        });
        poseStack.popPose();
    }
}
