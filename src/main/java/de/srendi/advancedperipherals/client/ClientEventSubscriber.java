package de.srendi.advancedperipherals.client;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.minecraft.world.entity.player.Input;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import com.mojang.blaze3d.platform.InputConstants;
import de.srendi.advancedperipherals.common.entity.TurtleSeatEntity;
import de.srendi.advancedperipherals.common.network.toserver.SaddleTurtleControlPacket;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;


@EventBusSubscriber(Dist.CLIENT)
public class ClientEventSubscriber {
    @SubscribeEvent
    public static void onClientLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        ClientUUIDCache.reset();
    }

    @SubscribeEvent
    public static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientUUIDCache.reset();
    }

    @SubscribeEvent
    public static void renderingHuds(RenderGuiLayerEvent.Pre event) {
        if (ClientRegistry.SADDLE_TURTLE_OVERLAY.shouldRenderFuelBar() && (event.getName().equals(VanillaGuiLayers.CONTEXTUAL_INFO_BAR_BACKGROUND) || event.getName().equals(VanillaGuiLayers.CONTEXTUAL_INFO_BAR))) {
            event.setCanceled(true);
        }
    }

    private static boolean sneaking = false;

    @SubscribeEvent
    public static void playerTryDismount(InputEvent.Key event) {
        Minecraft minecraft = Minecraft.getInstance();
        boolean isShift = minecraft.options.keyShift.matches(event.getKeyEvent());
        if (!isShift) {
            return;
        }
        switch (event.getAction()) {
            case InputConstants.PRESS -> {
                sneaking = true;
                if (ClientRegistry.SADDLE_TURTLE_OVERLAY.isPlayerControllingTurtle()) {
                    minecraft.options.keyShift.setDown(false);
                }
            }
            case InputConstants.RELEASE -> {
                sneaking = false;
            }
        }
    }

    private static Input lastInput = Input.EMPTY;
    private static boolean lastSneak = false;

    @SubscribeEvent
    public static void playerMounting(EntityMountEvent event) {
        if (event.isMounting() && event.getEntityMounting() == Minecraft.getInstance().player && event.getEntityBeingMounted() instanceof TurtleSeatEntity) {
            // clear last key records
            lastInput = Input.EMPTY;
            lastSneak = false;
        }
    }

    @SubscribeEvent
    public static void playerMove(MovementInputUpdateEvent event) {
        if (!ClientRegistry.SADDLE_TURTLE_OVERLAY.isPlayerControllingTurtle()) {
            return;
        }
        Input input = event.getInput().keyPresses;
        if (sneaking == lastSneak && lastInput.equals(input)) {
            return;
        }
        lastInput = input;
        lastSneak = sneaking;
        ClientPacketDistributor.sendToServer(new SaddleTurtleControlPacket(input.forward(), input.backward(), input.left(), input.right(), input.jump(), sneaking));
    }

}
