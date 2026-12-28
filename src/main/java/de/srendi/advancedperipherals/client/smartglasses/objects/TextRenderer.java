package de.srendi.advancedperipherals.client.smartglasses.objects;

import com.mojang.blaze3d.vertex.PoseStack;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.objects.TextObject;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

public class TextRenderer implements IObjectRenderer<TextObject> {

    @Override
    public void render(TextObject text, PoseStack poseStack, MultiBufferSource.BufferSource bufferSource, float partialTick, boolean is3D) {
        if (text.fontSize == 0) {
            return;
        }
        Font font = Minecraft.getInstance().font;
        poseStack.scale(text.fontSize, text.fontSize * (is3D ? -1 : 1), 1);

        Font.PreparedText prepared = font.prepareText(
            text.content,
            text.center ? -font.width(text.content) / 2f : 0,
            0,
            ARGB.color(Mth.clamp(text.opacity, 0, 1), text.color),
            text.shadow,
            0
        );
        Font.DisplayMode mode = text.depthTest ? Font.DisplayMode.NORMAL : Font.DisplayMode.SEE_THROUGH;
        prepared.visit(Font.GlyphVisitor.forMultiBufferSource(bufferSource, poseStack.last().pose(), mode, LightCoordsUtil.FULL_BRIGHT));
        if (!text.culling) {
            prepared.visit(Font.GlyphVisitor.forMultiBufferSource(
                type -> new BackFaceVertexConsumer(bufferSource.getBuffer(type)),
                poseStack.last().pose(),
                mode,
                LightCoordsUtil.FULL_BRIGHT
            ));
        }
        bufferSource.endBatch();
    }

    @Override
    public int getWeight() {
        return 110;
    }
}
