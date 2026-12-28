package de.srendi.advancedperipherals.client.screens;

import net.minecraft.client.renderer.RenderPipelines;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import de.srendi.advancedperipherals.AdvancedPeripherals;
import de.srendi.advancedperipherals.common.entity.TurtleSeatEntity;
import de.srendi.advancedperipherals.common.setup.APTranslations;
import de.srendi.advancedperipherals.common.setup.CCRegistration;
import de.srendi.advancedperipherals.common.util.TranslationUtil;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class SaddleTurtleOverlay implements GuiLayer {
    public static final Identifier ID = AdvancedPeripherals.getRL("saddle_turtle_overlay");

    private static final long ACTIVE_TIMEOUT = 5000;

    private static final Identifier JUMP_BAR_COOLDOWN_SPRITE = Identifier.withDefaultNamespace("hud/jump_bar_cooldown");
    private static final Identifier JUMP_BAR_PROGRESS_SPRITE = Identifier.withDefaultNamespace("hud/jump_bar_progress");

    private int fuelLevel = 0;
    private int fuelLimit = 0;
    private int barColor = 0;
    private long lastActived = 0;

    public SaddleTurtleOverlay() {}

    public boolean isPlayerControllingTurtle() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.getVehicle() instanceof TurtleSeatEntity;
    }

    public boolean isPlayerMountedOnTurtle() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.getRootVehicle() instanceof TurtleSeatEntity;
    }

    public boolean shouldRenderFuelBar() {
        if (this.lastActived == 0) {
            return false;
        }
        if (!this.isPlayerMountedOnTurtle()) {
            this.hide();
            return false;
        }
        return this.lastActived + ACTIVE_TIMEOUT > System.currentTimeMillis();
    }

    public void hide() {
        this.fuelLevel = 0;
        this.fuelLimit = 0;
        this.barColor = 0;
        this.lastActived = 0;
    }

    public void keepAlive() {
        this.lastActived = System.currentTimeMillis();
    }

    public void setFuelLevel(int level) {
        if (level < 0) {
            level = 0;
        }
        if (this.fuelLevel != level) {
            this.fuelLevel = level;
            this.keepAlive();
        }
    }

    public void setFuelLimit(int limit) {
        if (this.fuelLimit != limit) {
            this.fuelLimit = limit;
            this.keepAlive();
        }
    }

    public void setBarColor(int color) {
        if (this.barColor != color) {
            this.barColor = color;
            this.keepAlive();
        }
    }

    private void renderFuelBar(GuiGraphicsExtractor gui) {
        Font font = Minecraft.getInstance().font;
        // TODO: use a better looking bar here, and/or find someway to change the bar's color
        int fontColor = 0xff80ff20;

        int width = 182;
        int left = gui.guiWidth() / 2 - 91;
        int top = gui.guiHeight() - 32 + 3;
        gui.blitSprite(RenderPipelines.GUI_TEXTURED, JUMP_BAR_COOLDOWN_SPRITE, left, top, width, 5);
        if (fuelLevel > 0 && fuelLimit > 0) {
            int progWidth = fuelLevel * width / fuelLimit;
            gui.blitSprite(RenderPipelines.GUI_TEXTURED, JUMP_BAR_PROGRESS_SPRITE, width, 5, 0, 0, left, top, progWidth, 5);
        }

        String text = fuelLimit > 0 ? String.format("%d / %d", fuelLevel, fuelLimit) : "Infinity";
        int x = (gui.guiWidth() - font.width(text)) / 2;
        int y = gui.guiHeight() - 31;
        gui.text(font, text, x + 1, y, 0xff000000, false);
        gui.text(font, text, x - 1, y, 0xff000000, false);
        gui.text(font, text, x, y + 1, 0xff000000, false);
        gui.text(font, text, x, y - 1, 0xff000000, false);
        gui.text(font, text, x, y, fontColor, false);
    }

    private void renderDismountHint(GuiGraphicsExtractor gui) {
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        Component name = Component.translatable(
            "block.computercraft.turtle_normal.upgraded",
            Component.translatable(TranslationUtil.turtle(CCRegistration.ID.Turtle.SADDLE))
        );
        // TODO: get and render turtle's label if exists
        Component text = Component.translatable(
            APTranslations.SADDLE_TURTLE_DISMOUNT_HINT,
            name,
            minecraft.options.keyShift.getTranslatedKeyMessage(),
            minecraft.options.keyInventory.getTranslatedKeyMessage()
        );
        int top = 10;
        int x = gui.guiWidth() / 2 - font.width(text) / 2;
        gui.text(font, text, x, top, 0xffffffff, true);
    }

    @Override
    public void render(@NotNull GuiGraphicsExtractor gui, @NotNull DeltaTracker deltaTracker) {
        if (!this.isPlayerMountedOnTurtle()) {
            return;
        }

        if (this.shouldRenderFuelBar()) {
            this.renderFuelBar(gui);
        }
        if (this.isPlayerControllingTurtle()) {
            this.renderDismountHint(gui);
        }
    }
}
