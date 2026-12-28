package de.srendi.advancedperipherals.client.screens.base;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import de.srendi.advancedperipherals.common.container.base.BaseItemContainer;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public abstract class BaseItemScreen<T extends BaseItemContainer> extends AbstractContainerScreen<T> {

    protected BaseItemScreen(T screenContainer, Inventory inv, Component titleIn, int width, int height) {
        super(screenContainer, inv, titleIn, width, height);
    }

    @Override
    public void extractBackground(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        super.extractBackground(graphics, mouseX, mouseY, partialTicks);
        graphics.blit(RenderPipelines.GUI_TEXTURED, getTexture(), leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
    }

    public abstract Identifier getTexture();
}
