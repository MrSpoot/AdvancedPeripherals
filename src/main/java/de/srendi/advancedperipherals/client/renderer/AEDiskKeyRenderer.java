package de.srendi.advancedperipherals.client.renderer;

import appeng.client.api.AEKeyRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import de.srendi.advancedperipherals.common.addons.ae2.disk.AEDiskKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Unit;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Disk keys never show up as an item, only their name is needed
 */
public class AEDiskKeyRenderer implements AEKeyRenderer<AEDiskKey, Unit> {
    @Override
    public void drawInGui(Minecraft minecraft, GuiGraphicsExtractor graphics, int x, int y, AEDiskKey key) {}

    @Override
    public Class<Unit> stateClass() {
        return Unit.class;
    }

    @Override
    public Unit createState() {
        return Unit.INSTANCE;
    }

    @Override
    public void extract(Unit state, AEDiskKey key, Level level, int seed) {}

    @Override
    public void submit(PoseStack poseStack, Unit state, SubmitNodeCollector collector, int light) {}

    @Override
    public List<Component> getTooltip(AEDiskKey key) {
        return List.of(key.getDisplayName());
    }
}
