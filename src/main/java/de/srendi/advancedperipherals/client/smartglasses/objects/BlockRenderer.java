package de.srendi.advancedperipherals.client.smartglasses.objects;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import de.srendi.advancedperipherals.client.APRenderTypes;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.objects.BlockObject;
import de.srendi.advancedperipherals.common.util.fakelevel.FakeLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

public class BlockRenderer implements IObjectRenderer<BlockObject> {
    private final RandomSource random = RandomSource.create();
    private final QuadInstance quadInstance = new QuadInstance();
    private final WeakHashMap<ClientLevel, FakeLevel> fakeLevels = new WeakHashMap<>();

    @Override
    public void render(BlockObject block, PoseStack poseStack, MultiBufferSource.BufferSource bufferSource, float partialTick, boolean is3D) {
        BlockState state = block.getBlockState();
        if (state == null) {
            return;
        }

        IObjectRenderer.unmirror(poseStack, is3D);
        poseStack.scale(block.getSizeX(partialTick), block.getSizeY(partialTick), block.getSizeZ(partialTick));
        poseStack.translate(-0.5f, -0.5f, -0.5f);
        this.renderBlockModel(poseStack.last(), bufferSource.getBuffer(APRenderTypes.BLOCK_MAP.apply(block)), state, block);
        if (state.getBlock() instanceof EntityBlock entityBlock) {
            BlockEntity blockEntity = entityBlock.newBlockEntity(BlockPos.ZERO, state);
            if (blockEntity != null) {
                bufferSource.endBatch();
                this.renderBlockEntity(blockEntity, state, poseStack, partialTick);
            }
        }
    }

    private <S extends BlockEntityRenderState> void renderBlockEntity(BlockEntity blockEntity, BlockState blockState, PoseStack poseStack, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        BlockEntityRenderer<BlockEntity, S> renderer = minecraft.getBlockEntityRenderDispatcher().getRenderer(blockEntity);
        if (renderer == null) {
            return;
        }
        FakeLevel fakeLevel = this.fakeLevels.computeIfAbsent(minecraft.level, (level) -> new FakeLevel(minecraft.getConnection(), level));
        fakeLevel.setBlockAndUpdate(BlockPos.ZERO, blockState);
        blockEntity.setLevel(fakeLevel);

        S state = renderer.createRenderState();
        renderer.extractRenderState(blockEntity, state, partialTick, Vec3.ZERO, null);
        state.lightCoords = LightCoordsUtil.FULL_BRIGHT;
        FeatureRenderDispatcher features = minecraft.gameRenderer.getFeatureRenderDispatcher();
        renderer.submit(state, poseStack, features.getSubmitNodeStorage(), new CameraRenderState());
        features.renderAllFeatures();
    }

    private void renderBlockModel(PoseStack.Pose pose, VertexConsumer buffer, BlockState state, BlockObject block) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        this.random.setSeed(42);
        Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state).collectParts(this.random, parts);
        for (BlockStateModelPart part : parts) {
            for (Direction direction : Direction.values()) {
                this.renderQuads(pose, buffer, state, block, part.getQuads(direction));
            }
            this.renderQuads(pose, buffer, state, block, part.getQuads(null));
        }
    }

    private void renderQuads(PoseStack.Pose pose, VertexConsumer buffer, BlockState state, BlockObject block, List<BakedQuad> quads) {
        for (BakedQuad quad : quads) {
            int color = -1;
            if (block.color != -1) {
                if (block.tintAll || quad.materialInfo().isTinted()) {
                    color = block.color;
                }
            } else if (quad.materialInfo().isTinted()) {
                BlockTintSource tint = Minecraft.getInstance().getBlockColors().getTintSource(state, quad.materialInfo().tintIndex());
                if (tint != null) {
                    color = tint.color(state);
                }
            }
            this.quadInstance.setColor(ARGB.color(block.opacity, color));
            this.quadInstance.setLightCoords(LightCoordsUtil.FULL_BRIGHT);
            this.quadInstance.setOverlayCoords(OverlayTexture.NO_OVERLAY);
            buffer.putBakedQuad(pose, quad, this.quadInstance);
        }
    }
}
