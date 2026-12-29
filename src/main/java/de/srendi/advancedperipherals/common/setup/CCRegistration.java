package de.srendi.advancedperipherals.common.setup;

import dan200.computercraft.api.ComputerCraftAPI;
import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.api.turtle.ITurtleUpgrade;
import dan200.computercraft.api.upgrades.UpgradeType;
import de.srendi.advancedperipherals.AdvancedPeripherals;
import de.srendi.advancedperipherals.common.addons.computercraft.integrations.IntegrationPeripheralProvider;
import de.srendi.advancedperipherals.common.addons.computercraft.luaapi.APLuaAPI;
import de.srendi.advancedperipherals.common.addons.computercraft.pocket.PocketChatBoxUpgrade;
import de.srendi.advancedperipherals.common.addons.computercraft.pocket.PocketDistanceDetectorUpgrade;
import de.srendi.advancedperipherals.common.addons.computercraft.pocket.PocketEnvironmentUpgrade;
import de.srendi.advancedperipherals.common.addons.computercraft.pocket.PocketGeoScannerUpgrade;
import de.srendi.advancedperipherals.common.addons.computercraft.pocket.PocketInventoryManagerUpgrade;
import de.srendi.advancedperipherals.common.addons.computercraft.pocket.PocketPlayerDetectorUpgrade;
import de.srendi.advancedperipherals.common.addons.computercraft.turtles.TurtleBlockReaderUpgrade;
import de.srendi.advancedperipherals.common.addons.computercraft.turtles.TurtleChatBoxUpgrade;
import de.srendi.advancedperipherals.common.addons.computercraft.turtles.TurtleChunkyUpgrade;
import de.srendi.advancedperipherals.common.addons.computercraft.turtles.TurtleCompassUpgrade;
import de.srendi.advancedperipherals.common.addons.computercraft.turtles.TurtleEnvironmentDetectorUpgrade;
import de.srendi.advancedperipherals.common.addons.computercraft.turtles.TurtleGeoScannerUpgrade;
import de.srendi.advancedperipherals.common.addons.computercraft.turtles.TurtlePlayerDetectorUpgrade;
import de.srendi.advancedperipherals.common.addons.computercraft.turtles.TurtleSaddleUpgrade;
import de.srendi.advancedperipherals.common.addons.computercraft.turtles.metaphysics.EndAutomata;
import de.srendi.advancedperipherals.common.addons.computercraft.turtles.metaphysics.HusbandryAutomata;
import de.srendi.advancedperipherals.common.addons.computercraft.turtles.metaphysics.OverpoweredEndAutomata;
import de.srendi.advancedperipherals.common.addons.computercraft.turtles.metaphysics.OverpoweredHusbandryAutomata;
import de.srendi.advancedperipherals.common.addons.computercraft.turtles.metaphysics.OverpoweredWeakAutomata;
import de.srendi.advancedperipherals.common.addons.computercraft.turtles.metaphysics.WeakAutomata;
import de.srendi.advancedperipherals.common.smartglasses.SmartGlassesAPI;
import de.srendi.advancedperipherals.lib.annotation.DefaultTranslation;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.registries.DeferredHolder;

public class CCRegistration {
    public static final DeferredHolder<UpgradeType<? extends ITurtleUpgrade>, UpgradeType<TurtleBlockReaderUpgrade>> BLOCK_READER_TURTLE = APRegistration.TURTLE_SERIALIZER.register(ID.Turtle.BLOCK_READER.getPath(), () -> UpgradeType.simpleWithCustomItem(TurtleBlockReaderUpgrade::new));
    public static final DeferredHolder<UpgradeType<? extends ITurtleUpgrade>, UpgradeType<TurtleChatBoxUpgrade>> CHAT_BOX_TURTLE = APRegistration.TURTLE_SERIALIZER.register(ID.Turtle.CHATTY.getPath(), () -> UpgradeType.simpleWithCustomItem(TurtleChatBoxUpgrade::new));
    public static final DeferredHolder<UpgradeType<? extends ITurtleUpgrade>, UpgradeType<TurtleEnvironmentDetectorUpgrade>> ENVIRONMENT_TURTLE = APRegistration.TURTLE_SERIALIZER.register(ID.Turtle.ENVIRONMENT.getPath(), () -> UpgradeType.simpleWithCustomItem(TurtleEnvironmentDetectorUpgrade::new));
    public static final DeferredHolder<UpgradeType<? extends ITurtleUpgrade>, UpgradeType<TurtleGeoScannerUpgrade>> GEO_SCANNER_TURTLE = APRegistration.TURTLE_SERIALIZER.register(ID.Turtle.GEOSCANNER.getPath(), () -> UpgradeType.simpleWithCustomItem(TurtleGeoScannerUpgrade::new));
    public static final DeferredHolder<UpgradeType<? extends ITurtleUpgrade>, UpgradeType<TurtlePlayerDetectorUpgrade>> PLAYER_DETECTOR_TURTLE = APRegistration.TURTLE_SERIALIZER.register(ID.Turtle.PLAYER.getPath(), () -> UpgradeType.simpleWithCustomItem(TurtlePlayerDetectorUpgrade::new));

    public static final DeferredHolder<UpgradeType<? extends ITurtleUpgrade>, UpgradeType<TurtleCompassUpgrade>> COMPASS_TURTLE = APRegistration.TURTLE_SERIALIZER.register(ID.Turtle.COMPASS.getPath(), () -> UpgradeType.simpleWithCustomItem(TurtleCompassUpgrade::new));
    public static final DeferredHolder<UpgradeType<? extends ITurtleUpgrade>, UpgradeType<TurtleSaddleUpgrade>> SADDLE_TURTLE = APRegistration.TURTLE_SERIALIZER.register(ID.Turtle.SADDLE.getPath(), () -> UpgradeType.simpleWithCustomItem(TurtleSaddleUpgrade::new));

    public static final DeferredHolder<UpgradeType<? extends ITurtleUpgrade>, UpgradeType<TurtleChunkyUpgrade>> CHUNKY_TURTLE = APRegistration.TURTLE_SERIALIZER.register(ID.Turtle.CHUNKY.getPath(), () -> UpgradeType.simpleWithCustomItem(TurtleChunkyUpgrade::new));
    public static final DeferredHolder<UpgradeType<? extends ITurtleUpgrade>, UpgradeType<WeakAutomata>> WEAK_TURTLE = APRegistration.TURTLE_SERIALIZER.register(ID.Turtle.WEAK_AUTOMATA.getPath(), () -> UpgradeType.simpleWithCustomItem(WeakAutomata::new));
    public static final DeferredHolder<UpgradeType<? extends ITurtleUpgrade>, UpgradeType<OverpoweredWeakAutomata>> OP_WEAK_TURTLE = APRegistration.TURTLE_SERIALIZER.register(ID.Turtle.OP_WEAK_AUTOMATA.getPath(), () -> UpgradeType.simpleWithCustomItem(OverpoweredWeakAutomata::new));
    public static final DeferredHolder<UpgradeType<? extends ITurtleUpgrade>, UpgradeType<HusbandryAutomata>> HUSBANDRY_TURTLE = APRegistration.TURTLE_SERIALIZER.register(ID.Turtle.HUSBANDRY_AUTOMATA.getPath(), () -> UpgradeType.simpleWithCustomItem(HusbandryAutomata::new));
    public static final DeferredHolder<UpgradeType<? extends ITurtleUpgrade>, UpgradeType<OverpoweredHusbandryAutomata>> OP_HUSBANDRY_TURTLE = APRegistration.TURTLE_SERIALIZER.register(ID.Turtle.OP_HUSBANDRY_AUTOMATA.getPath(), () -> UpgradeType.simpleWithCustomItem(OverpoweredHusbandryAutomata::new));
    public static final DeferredHolder<UpgradeType<? extends ITurtleUpgrade>, UpgradeType<EndAutomata>> END_TURTLE = APRegistration.TURTLE_SERIALIZER.register(ID.Turtle.END_AUTOMATA.getPath(), () -> UpgradeType.simpleWithCustomItem(EndAutomata::new));
    public static final DeferredHolder<UpgradeType<? extends ITurtleUpgrade>, UpgradeType<OverpoweredEndAutomata>> OP_END_TURTLE = APRegistration.TURTLE_SERIALIZER.register(ID.Turtle.OP_END_AUTOMATA.getPath(), () -> UpgradeType.simpleWithCustomItem(OverpoweredEndAutomata::new));

    public static final DeferredHolder<UpgradeType<? extends IPocketUpgrade>, UpgradeType<PocketChatBoxUpgrade>> CHAT_BOX_POCKET = APRegistration.POCKET_SERIALIZER.register(ID.Pocket.CHATTY.getPath(), () -> UpgradeType.simpleWithCustomItem(PocketChatBoxUpgrade::new));
    public static final DeferredHolder<UpgradeType<? extends IPocketUpgrade>, UpgradeType<PocketDistanceDetectorUpgrade>> DISTANCE_DETECTOR_POCKET = APRegistration.POCKET_SERIALIZER.register(ID.Pocket.DISTANCE.getPath(), () -> UpgradeType.simpleWithCustomItem(PocketDistanceDetectorUpgrade::new));
    public static final DeferredHolder<UpgradeType<? extends IPocketUpgrade>, UpgradeType<PocketEnvironmentUpgrade>> ENVIRONMENT_POCKET = APRegistration.POCKET_SERIALIZER.register(ID.Pocket.ENVIRONMENT.getPath(), () -> UpgradeType.simpleWithCustomItem(PocketEnvironmentUpgrade::new));
    public static final DeferredHolder<UpgradeType<? extends IPocketUpgrade>, UpgradeType<PocketGeoScannerUpgrade>> GEO_SCANNER_POCKET = APRegistration.POCKET_SERIALIZER.register(ID.Pocket.GEOSCANNER.getPath(), () -> UpgradeType.simpleWithCustomItem(PocketGeoScannerUpgrade::new));
    public static final DeferredHolder<UpgradeType<? extends IPocketUpgrade>, UpgradeType<PocketInventoryManagerUpgrade>> INVENTORY_MANAGER_POCKET = APRegistration.POCKET_SERIALIZER.register(ID.Pocket.INVENTORY_MANAGER.getPath(), () -> UpgradeType.simpleWithCustomItem(PocketInventoryManagerUpgrade::new));
    public static final DeferredHolder<UpgradeType<? extends IPocketUpgrade>, UpgradeType<PocketPlayerDetectorUpgrade>> PLAYER_DETECTOR_POCKET = APRegistration.POCKET_SERIALIZER.register(ID.Pocket.PLAYER.getPath(), () -> UpgradeType.simpleWithCustomItem(PocketPlayerDetectorUpgrade::new));

    public static void register() {
    }

    /**
     * register main should only be invoked on main thread.
     */
    public static void registerMain() {
        IntegrationPeripheralProvider.load();
        ComputerCraftAPI.registerAPIFactory(system -> APLuaAPI.INSTANCE);
        ComputerCraftAPI.registerAPIFactory(SmartGlassesAPI::create);
    }

    public static class ID {
        public static class Turtle {
            @DefaultTranslation("Block Reader")
            public static final Identifier BLOCK_READER = AdvancedPeripherals.getRL("block_reader_turtle");
            @DefaultTranslation("Chatty")
            public static final Identifier CHATTY = AdvancedPeripherals.getRL("chatty_turtle");
            @DefaultTranslation("Chunky")
            public static final Identifier CHUNKY = AdvancedPeripherals.getRL("chunky_turtle");
            @DefaultTranslation("Compass")
            public static final Identifier COMPASS = AdvancedPeripherals.getRL("compass_turtle");
            @DefaultTranslation("End Automata")
            public static final Identifier END_AUTOMATA = AdvancedPeripherals.getRL("end_automata");
            @DefaultTranslation("Environment")
            public static final Identifier ENVIRONMENT = AdvancedPeripherals.getRL("environment_turtle");
            @DefaultTranslation("Geo")
            public static final Identifier GEOSCANNER = AdvancedPeripherals.getRL("geoscanner_turtle");
            @DefaultTranslation("Husbandry Automata")
            public static final Identifier HUSBANDRY_AUTOMATA = AdvancedPeripherals.getRL("husbandry_automata");
            @DefaultTranslation("Overpowered End Automata")
            public static final Identifier OP_END_AUTOMATA = AdvancedPeripherals.getRL("overpowered_end_automata");
            @DefaultTranslation("Overpowered Husbandry Automata")
            public static final Identifier OP_HUSBANDRY_AUTOMATA = AdvancedPeripherals.getRL("overpowered_husbandry_automata");
            @DefaultTranslation("Overpowered Weak Automata")
            public static final Identifier OP_WEAK_AUTOMATA = AdvancedPeripherals.getRL("overpowered_weak_automata");
            @DefaultTranslation("Player Detector")
            public static final Identifier PLAYER = AdvancedPeripherals.getRL("player_turtle");
            @DefaultTranslation("Saddle")
            public static final Identifier SADDLE = AdvancedPeripherals.getRL("saddle_turtle");
            @DefaultTranslation("Weak Automata")
            public static final Identifier WEAK_AUTOMATA = AdvancedPeripherals.getRL("weak_automata");
        }

        public static class Pocket {
            @DefaultTranslation("Chatty")
            public static final Identifier CHATTY = AdvancedPeripherals.getRL("chatty_pocket");
            @DefaultTranslation("Colony")
            public static final Identifier COLONY = AdvancedPeripherals.getRL("colony_pocket");
            @DefaultTranslation("Distance Detector")
            public static final Identifier DISTANCE = AdvancedPeripherals.getRL("distance_pocket");
            @DefaultTranslation("Environment")
            public static final Identifier ENVIRONMENT = AdvancedPeripherals.getRL("environment_pocket");
            @DefaultTranslation("Geo")
            public static final Identifier GEOSCANNER = AdvancedPeripherals.getRL("geoscanner_pocket");
            @DefaultTranslation("Inventory Manager")
            public static final Identifier INVENTORY_MANAGER = AdvancedPeripherals.getRL("inventory_manager_pocket");
            @DefaultTranslation("Player Detector")
            public static final Identifier PLAYER = AdvancedPeripherals.getRL("player_pocket");
        }
    }
}
