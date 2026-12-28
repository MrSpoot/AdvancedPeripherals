package de.srendi.advancedperipherals.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.math.Transformation;
import com.mojang.serialization.MapCodec;
import dan200.computercraft.api.client.turtle.TurtleUpgradeModel;
import dan200.computercraft.api.turtle.ITurtleUpgrade;
import dan200.computercraft.api.turtle.TurtleSide;
import dan200.computercraft.api.upgrades.UpgradeData;
import de.srendi.advancedperipherals.AdvancedPeripherals;
import de.srendi.advancedperipherals.common.util.DataStorageUtil;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.function.Consumer;

import static de.srendi.advancedperipherals.common.setup.APDataComponents.ROTATION_CHARGE_SETTING;

public final class ClockwiseAnimatedUpgradeModel implements TurtleUpgradeModel {
    public static final Identifier ID = AdvancedPeripherals.getRL("clockwise_animated");
    private static final ClockwiseAnimatedUpgradeModel INSTANCE = new ClockwiseAnimatedUpgradeModel();
    private static final TurtleUpgradeModel.Unbaked UNBAKED = new Unbaked();
    public static final MapCodec<TurtleUpgradeModel.Unbaked> CODEC = MapCodec.unit(UNBAKED);

    private static final int STEPS = DataStorageUtil.RotationCharge.ROTATION_STEPS;
    private static final TransformedRenderer[] LEFT = computeRenderers(TurtleSide.LEFT);
    private static final TransformedRenderer[] RIGHT = computeRenderers(TurtleSide.RIGHT);

    private ClockwiseAnimatedUpgradeModel() {
    }

    @Override
    public void renderForItem(UpgradeData<ITurtleUpgrade> upgrade, TurtleSide side, ItemStackRenderState renderState, ItemModelResolver resolver, ItemTransform transform, int seed) {
        int step = rotationStep(upgrade);

        renderState.appendModelIdentityElement(this);
        TrackingItemStackRenderState itemState = new TrackingItemStackRenderState();
        resolver.updateForTopItem(itemState, upgrade.getUpgradeItem().create(), ItemDisplayContext.NONE, null, null, seed);
        if (itemState.isEmpty())
            return;

        renderState.appendModelIdentityElement(itemState.getModelIdentity());
        renderState.appendModelIdentityElement(transform);
        renderState.appendModelIdentityElement(step);

        ItemStackRenderState.LayerRenderState layer = renderState.newLayer();
        layer.setItemTransform(transform);
        layer.setupSpecialModel((side == TurtleSide.LEFT ? LEFT : RIGHT)[step], itemState);
    }

    private static int rotationStep(UpgradeData<ITurtleUpgrade> upgrade) {
        Optional<? extends Integer> charge = upgrade.data().getPatch(ROTATION_CHARGE_SETTING.get());
        if (charge == null || charge.isEmpty())
            return 0;
        return Math.floorMod(charge.get(), STEPS);
    }

    private static TransformedRenderer[] computeRenderers(TurtleSide side) {
        TransformedRenderer[] renderers = new TransformedRenderer[STEPS];
        for (int step = 0; step < STEPS; step++) {
            Matrix4f matrix = new Matrix4f()
                    .translate(0, 0.5f, 0.5f)
                    .rotate(Axis.XN.rotationDegrees(-10f * step))
                    .translate(0, -0.5f, -0.5f)
                    .rotate(Axis.YN.rotationDegrees(90))
                    .translate(0, 0, side == TurtleSide.LEFT ? -0.6f : -1.4f)
                    // 26.1 renders items centred on the origin, the old modeller used 0..1 item space
                    .translate(0.5f, 0.5f, 0.5f);
            renderers[step] = new TransformedRenderer(new Transformation(matrix));
        }
        return renderers;
    }

    private record TransformedRenderer(Transformation transform) implements SpecialModelRenderer<ItemStackRenderState> {
        @Override
        public void submit(@Nullable ItemStackRenderState state, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, boolean hasFoil, int outlineColor) {
            if (state == null)
                return;
            poseStack.pushPose();
            poseStack.mulPose(transform.getMatrix());
            state.submit(poseStack, collector, light, overlay, outlineColor);
            poseStack.popPose();
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
        }

        @Override
        public @Nullable ItemStackRenderState extractArgument(ItemStack stack) {
            return null;
        }
    }

    private static final class Unbaked implements TurtleUpgradeModel.Unbaked {
        @Override
        public MapCodec<? extends TurtleUpgradeModel.Unbaked> type() {
            return CODEC;
        }

        @Override
        public TurtleUpgradeModel bake(ModelBaker baker) {
            return INSTANCE;
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
        }
    }
}
