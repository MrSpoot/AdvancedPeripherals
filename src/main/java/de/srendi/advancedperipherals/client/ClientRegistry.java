package de.srendi.advancedperipherals.client;

import de.srendi.advancedperipherals.client.smartglasses.SmartGlassesCurioRenderer;
import de.srendi.advancedperipherals.client.screens.KeyboardScreen;
import de.srendi.advancedperipherals.client.screens.SmartGlassesScreen;
import de.srendi.advancedperipherals.client.smartglasses.OverlayModuleOverlay;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import dan200.computercraft.api.client.turtle.RegisterTurtleModelEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import de.srendi.advancedperipherals.client.renderer.AERendererRegister;
import de.srendi.advancedperipherals.client.renderer.DistanceDetectorRenderer;
import de.srendi.advancedperipherals.client.screens.InventoryManagerScreen;
import de.srendi.advancedperipherals.client.screens.SaddleTurtleOverlay;
import de.srendi.advancedperipherals.common.addons.APAddon;
import de.srendi.advancedperipherals.common.setup.APBlockEntityTypes;
import de.srendi.advancedperipherals.common.setup.APContainerTypes;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(Dist.CLIENT)
public class ClientRegistry {

    public static final SaddleTurtleOverlay SADDLE_TURTLE_OVERLAY = new SaddleTurtleOverlay();

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        if (APAddon.AE2.isLoaded()) {
            AERendererRegister.register();
        }
        if (APAddon.CURIOS.isLoaded()) {
            SmartGlassesCurioRenderer.register();
        }
    }

    @SubscribeEvent
    public static void menuRegister(RegisterMenuScreensEvent event) {
        event.register(APContainerTypes.INVENTORY_MANAGER_CONTAINER.get(), InventoryManagerScreen::new);
        event.register(APContainerTypes.KEYBOARD_CONTAINER.get(), KeyboardScreen::new);
        event.register(APContainerTypes.SMART_GLASSES_CONTAINER.get(), SmartGlassesScreen::new);
    }

    @SubscribeEvent
    public static void registerPictureInPictureRenderers(RegisterPictureInPictureRenderersEvent event) {
        event.register(OverlayModuleOverlay.RenderState.class, OverlayModuleOverlay.Renderer::new);
    }

    @SubscribeEvent
    public static void registerTurtleModels(RegisterTurtleModelEvent event) {
        event.register(ClockwiseAnimatedUpgradeModel.ID, ClockwiseAnimatedUpgradeModel.CODEC);
    }

    @SubscribeEvent
    public static void registeringKeymappings(RegisterKeyMappingsEvent event) {
        KeyBindings.register(event);
    }

    @SubscribeEvent
    public static void registeringRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(APBlockEntityTypes.DISTANCE_DETECTOR.get(), context -> new DistanceDetectorRenderer());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void registeringOverlays(RegisterGuiLayersEvent event) {
        event.registerAboveAll(SaddleTurtleOverlay.ID, SADDLE_TURTLE_OVERLAY);
        event.registerAboveAll(OverlayModuleOverlay.ID, new OverlayModuleOverlay());
    }
}
