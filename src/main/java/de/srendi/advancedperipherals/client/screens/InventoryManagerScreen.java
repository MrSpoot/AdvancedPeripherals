package de.srendi.advancedperipherals.client.screens;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import de.srendi.advancedperipherals.AdvancedPeripherals;
import de.srendi.advancedperipherals.client.ClientUUIDCache;
import de.srendi.advancedperipherals.client.screens.base.BaseScreen;
import de.srendi.advancedperipherals.common.blocks.blockentities.InventoryManagerEntity;
import de.srendi.advancedperipherals.common.container.InventoryManagerContainer;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class InventoryManagerScreen extends BaseScreen<InventoryManagerContainer> {
    private static final Identifier BACKGROUND = AdvancedPeripherals.getRL("textures/gui/inventory_manager_gui.png");

    public InventoryManagerScreen(InventoryManagerContainer screenContainer, Inventory inv, Component titleIn) {
        super(screenContainer, inv, titleIn, 174, 165);
    }

    @Override
    public Identifier getBackgroundTexture() {
        return BACKGROUND;
    }

    @Override
    public void extractContents(@NotNull GuiGraphicsExtractor gui, int x, int y, float partialTicks) {
        super.extractContents(gui, x, y, partialTicks);
        InventoryManagerEntity blockEntity = (InventoryManagerEntity) this.menu.getBlockEntity();
        Font font = this.font;
        UUID owner = blockEntity.getOwnerUUID();

        String textToDraw = "No Owner";

        if (owner != null) {
            String username = ClientUUIDCache.getUsername(owner);
            if (username == null) {
                username = owner.toString();
            }
            textToDraw = "Owner: " + username;
        }
        gui.text(
            font,
            textToDraw,
            (getGuiLeft() + InventoryManagerContainer.SLOT_X + 8) - font.width(textToDraw) / 2,
            (getGuiTop() + InventoryManagerContainer.SLOT_Y) + 24,
            0xff404040,
            false
        );
    }
}
