package de.srendi.advancedperipherals.client.smartglasses;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import de.srendi.advancedperipherals.AdvancedPeripherals;
import de.srendi.advancedperipherals.common.items.SmartGlassesItem;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.objects.RenderableObject;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.gui.GuiLayer;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class OverlayModuleOverlay implements GuiLayer {
    public static final Identifier ID = AdvancedPeripherals.getRL("overlay_module_overlay");

    @Override
    public void render(@NotNull GuiGraphicsExtractor gui, @NotNull DeltaTracker deltaTracker) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || SmartGlassesItem.getEquipped(player).isEmpty()) {
            return;
        }
        List<RenderableObject> objects = OverlayRenderer.getObjects(true);
        if (!objects.isEmpty()) {
            gui.submitPictureInPictureRenderState(new RenderState(objects, gui.guiWidth(), gui.guiHeight(), deltaTracker.getGameTimeDeltaPartialTick(true)));
        }
    }

    public record RenderState(List<RenderableObject> objects, int x1, int y1, float partialTick) implements PictureInPictureRenderState {
        @Override
        public int x0() {
            return 0;
        }

        @Override
        public int y0() {
            return 0;
        }

        @Override
        public float scale() {
            return 1;
        }

        @Override
        public ScreenRectangle scissorArea() {
            return null;
        }

        @Override
        public ScreenRectangle bounds() {
            return new ScreenRectangle(0, 0, this.x1, this.y1);
        }
    }

    /**
     * The GUI itself can only draw flat elements, but our objects can be three-dimensional and rotated
     */
    public static class Renderer extends PictureInPictureRenderer<RenderState> {
        public Renderer(MultiBufferSource.BufferSource bufferSource) {
            super(bufferSource);
        }

        @Override
        @NotNull
        public Class<RenderState> getRenderStateClass() {
            return RenderState.class;
        }

        @Override
        protected void renderToTexture(RenderState state, PoseStack poseStack) {
            Minecraft.getInstance().gameRenderer.getLighting().setupFor(Lighting.Entry.ITEMS_3D);
            // Moves the origin to the top left corner and makes Z+ point to the player
            poseStack.translate(-state.x1() / 2f, 0, 0);
            poseStack.scale(1, 1, -1);
            OverlayRenderer.render(state.objects(), poseStack, this.bufferSource, state.partialTick(), false, object -> {});
        }

        @Override
        protected float getTranslateY(int height, int guiScale) {
            return 0;
        }

        @Override
        @NotNull
        protected String getTextureLabel() {
            return "ap_overlay";
        }
    }
}
