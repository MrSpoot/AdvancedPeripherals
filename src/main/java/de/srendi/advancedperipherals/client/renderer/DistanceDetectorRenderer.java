package de.srendi.advancedperipherals.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import de.srendi.advancedperipherals.common.blocks.base.BaseBlock;
import de.srendi.advancedperipherals.common.blocks.blockentities.DistanceDetectorEntity;
import de.srendi.advancedperipherals.common.util.EnumColor;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DistanceDetectorRenderer implements BlockEntityRenderer<DistanceDetectorEntity, DistanceDetectorRenderer.LaserState> {
    private static final float LASER_RADIUS = 0.05f;
    private static final float GLOW_RADIUS = 0.09f;
    private static final int GLOW_ALPHA = 57;

    @Override
    public LaserState createRenderState() {
        return new LaserState();
    }

    @Override
    public void extractRenderState(DistanceDetectorEntity be, LaserState state, float partialTick, Vec3 cameraPos, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPos, breakProgress);
        state.visible = be.getShowLaser();
        state.length = Mth.lerp(partialTick, be.currentDistanceO, be.currentDistanceLerped) + 0.5f;
        float[] rgb = (be.detected() ? EnumColor.RED : EnumColor.DARK_RED).getRgb();
        state.color = ARGB.colorFromFloat(1, rgb[0], rgb[1], rgb[2]);
        state.direction = be.getBlockState().getValue(BaseBlock.ORIENTATION).front();
        state.animationTime = Math.floorMod(be.getLevel().getGameTime(), 360) + partialTick;
    }

    @Override
    public void submit(LaserState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.visible) {
            return;
        }
        float length = state.length;
        int color = state.color;
        float scroll = length < 0 ? state.animationTime : -state.animationTime;
        float maxV = -1 + Mth.frac(scroll * 0.2f - Mth.floor(scroll * 0.1f));

        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.mulPose(state.direction.getRotation());

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(state.animationTime * 2.25f - 45));
        collector.submitCustomGeometry(
            poseStack,
            RenderTypes.beaconBeam(BeaconRenderer.BEAM_LOCATION, false),
            (pose, buffer) -> renderPart(
                pose, buffer, color, length,
                0, LASER_RADIUS, LASER_RADIUS, 0, -LASER_RADIUS, 0, 0, -LASER_RADIUS,
                length * (0.5f / LASER_RADIUS) + maxV, maxV
            )
        );
        poseStack.popPose();

        collector.submitCustomGeometry(
            poseStack,
            RenderTypes.beaconBeam(BeaconRenderer.BEAM_LOCATION, true),
            (pose, buffer) -> renderPart(
                pose, buffer, ARGB.color(GLOW_ALPHA, color), length,
                -GLOW_RADIUS, -GLOW_RADIUS, GLOW_RADIUS, -GLOW_RADIUS, -GLOW_RADIUS, GLOW_RADIUS, GLOW_RADIUS, GLOW_RADIUS,
                length + maxV, maxV
            )
        );
        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    @Override
    @NotNull
    public AABB getRenderBoundingBox(DistanceDetectorEntity be) {
        float currentDistance = be.getCurrentDistance();
        if (currentDistance == -1) {
            currentDistance = be.getMaxRange();
        }
        currentDistance += 1.5f;
        Direction direction = be.getBlockState().getValue(BaseBlock.ORIENTATION).front();
        Vec3 blockPos = Vec3.atCenterOf(be.getBlockPos());
        return new AABB(blockPos, blockPos.add(direction.getStepX() * currentDistance, direction.getStepY() * currentDistance, direction.getStepZ() * currentDistance));
    }

    @Override
    public boolean shouldRender(@NotNull DistanceDetectorEntity be, @NotNull Vec3 cameraPos) {
        return true;
    }

    private static void renderPart(PoseStack.Pose pose, VertexConsumer buffer, int color, float length, float x0, float z0, float x1, float z1, float x2, float z2, float x3, float z3, float minV, float maxV) {
        renderQuad(pose, buffer, color, length, x0, z0, x1, z1, minV, maxV);
        renderQuad(pose, buffer, color, length, x3, z3, x2, z2, minV, maxV);
        renderQuad(pose, buffer, color, length, x1, z1, x3, z3, minV, maxV);
        renderQuad(pose, buffer, color, length, x2, z2, x0, z0, minV, maxV);
    }

    private static void renderQuad(PoseStack.Pose pose, VertexConsumer buffer, int color, float length, float minX, float minZ, float maxX, float maxZ, float minV, float maxV) {
        addVertex(pose, buffer, color, length, minX, minZ, 1, minV);
        addVertex(pose, buffer, color, 0, minX, minZ, 1, maxV);
        addVertex(pose, buffer, color, 0, maxX, maxZ, 0, maxV);
        addVertex(pose, buffer, color, length, maxX, maxZ, 0, minV);
    }

    private static void addVertex(PoseStack.Pose pose, VertexConsumer buffer, int color, float y, float x, float z, float u, float v) {
        buffer.addVertex(pose, x, y, z)
            .setColor(color)
            .setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(LightCoordsUtil.FULL_BRIGHT)
            .setNormal(pose, 0, 1, 0);
    }

    public static class LaserState extends BlockEntityRenderState {
        private boolean visible;
        private float length;
        private int color;
        private Direction direction = Direction.NORTH;
        private float animationTime;
    }
}
