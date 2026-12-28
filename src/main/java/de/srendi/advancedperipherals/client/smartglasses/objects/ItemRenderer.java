package de.srendi.advancedperipherals.client.smartglasses.objects;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.objects.ItemObject;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class ItemRenderer implements IObjectRenderer<ItemObject> {
    private final ItemStackRenderState state = new ItemStackRenderState();

    @Override
    public void render(ItemObject object, PoseStack poseStack, MultiBufferSource.BufferSource bufferSource, float partialTick, boolean is3D) {
        if (object.item == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.getItemModelResolver().updateForTopItem(this.state, new ItemStack(object.item), ItemDisplayContext.GUI, minecraft.level, null, 0);
        poseStack.scale(16, is3D ? 16 : -16, 16);
        // Only flattens the shape, PoseStack#scale would also change the shading
        poseStack.last().pose().scale(1, 1, 1f / 256);

        bufferSource.endBatch();
        Lighting lighting = minecraft.gameRenderer.getLighting();
        lighting.setupFor(this.state.usesBlockLight() ? Lighting.Entry.ITEMS_3D : Lighting.Entry.ITEMS_FLAT);
        FeatureRenderDispatcher features = minecraft.gameRenderer.getFeatureRenderDispatcher();
        this.state.submit(poseStack, features.getSubmitNodeStorage(), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
        features.renderAllFeatures();
        bufferSource.endBatch();
        lighting.setupFor(is3D ? Lighting.Entry.LEVEL : Lighting.Entry.ITEMS_3D);
    }
}
