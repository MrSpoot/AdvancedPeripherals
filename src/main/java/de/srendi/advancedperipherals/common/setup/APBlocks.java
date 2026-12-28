package de.srendi.advancedperipherals.common.setup;

import de.srendi.advancedperipherals.common.addons.APAddon;
import net.neoforged.neoforge.registries.DeferredHolder;
import de.srendi.advancedperipherals.common.blocks.BlockReaderBlock;
import de.srendi.advancedperipherals.common.blocks.PlayerDetectorBlock;
import de.srendi.advancedperipherals.common.blocks.SmartRailBlock;
import de.srendi.advancedperipherals.common.blocks.base.APBlockEntityBlock;
import de.srendi.advancedperipherals.common.blocks.base.BaseBlock;
import de.srendi.advancedperipherals.common.configuration.APConfig;
import de.srendi.advancedperipherals.common.items.APBlockItem;
import de.srendi.advancedperipherals.lib.annotation.DefaultTooltip;
import de.srendi.advancedperipherals.lib.annotation.DefaultTranslation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;
import java.util.function.Supplier;

public class APBlocks {
    @DefaultTranslation("Peripheral Casing")
    @DefaultTooltip("&7An empty hull without the love it deserves. Used as crafting ingredient")
    public static final DeferredHolder<Block, BaseBlock> PERIPHERAL_CASING = register(
        "peripheral_casing",
        BaseBlock::new,
        BaseBlock::defaultProperties,
        props -> new APBlockItem(APBlocks.PERIPHERAL_CASING.get(), props.stacksTo(16), () -> true)
    );

    @DefaultTranslation("Chat Box")
    @DefaultTooltip("&7Interacts with the ingame chat, can read and write messages.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> CHAT_BOX = register("chat_box", props -> new APBlockEntityBlock<>(APBlockEntityTypes.CHAT_BOX, props), BaseBlock::defaultProperties, props -> new APBlockItem(APBlocks.CHAT_BOX.get(), props, APConfig.PERIPHERALS_CONFIG.enableChatBox));
    @DefaultTranslation("Distance Detector")
    @DefaultTooltip("&7Measure the distance to the first obstruction.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> DISTANCE_DETECTOR = register("distance_detector", props -> new APBlockEntityBlock<>(APBlockEntityTypes.DISTANCE_DETECTOR, props), BaseBlock::defaultProperties, props -> new APBlockItem(APBlocks.DISTANCE_DETECTOR.get(), props, APConfig.PERIPHERALS_CONFIG.enableNBTStorage));
    @DefaultTranslation("Environment Detector")
    @DefaultTooltip("&7This peripheral interacts with the minecraft world.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> ENVIRONMENT_DETECTOR = register("environment_detector", props -> new APBlockEntityBlock<>(APBlockEntityTypes.ENVIRONMENT_DETECTOR, props), BaseBlock::defaultProperties, props -> new APBlockItem(APBlocks.ENVIRONMENT_DETECTOR.get(), props, APConfig.PERIPHERALS_CONFIG.enableEnvironmentDetector));
    @DefaultTranslation("Geo Scanner")
    @DefaultTooltip("&7Scans the area around it to find some shiny ores.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> GEO_SCANNER = register("geo_scanner", props -> new APBlockEntityBlock<>(APBlockEntityTypes.GEO_SCANNER, props), BaseBlock::defaultProperties, props -> new APBlockItem(APBlocks.GEO_SCANNER.get(), props, APConfig.PERIPHERALS_CONFIG.enableGeoScanner));
    @DefaultTranslation("Player Detector")
    @DefaultTooltip("&7This peripheral can be used to interact with players, but don't be a stalker.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> PLAYER_DETECTOR = register("player_detector", PlayerDetectorBlock::new, BaseBlock::defaultProperties, props -> new APBlockItem(APBlocks.PLAYER_DETECTOR.get(), props, APConfig.PERIPHERALS_CONFIG.enablePlayerDetector));

    @DefaultTranslation("Energy Detector")
    @DefaultTooltip("&7Can detect energy flow and acts as a resistor.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> ENERGY_DETECTOR = register("energy_detector", props -> new APBlockEntityBlock<>(APBlockEntityTypes.ENERGY_DETECTOR, props), BaseBlock::defaultProperties, props -> new APBlockItem(APBlocks.ENERGY_DETECTOR.get(), props, APConfig.PERIPHERALS_CONFIG.enableEnergyDetector));
    @DefaultTranslation("Fluid Detector")
    @DefaultTooltip("&7Can detect fluid flow and acts as a resistor.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> FLUID_DETECTOR = register("fluid_detector", props -> new APBlockEntityBlock<>(APBlockEntityTypes.FLUID_DETECTOR, props), BaseBlock::defaultProperties, props -> new APBlockItem(APBlocks.FLUID_DETECTOR.get(), props, APConfig.PERIPHERALS_CONFIG.enableFluidDetector));
    @DefaultTranslation("Block Reader")
    @DefaultTooltip("&7Reads nbt data of blocks to interact with blocks which do not have computer support.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> BLOCK_READER = register("block_reader", BlockReaderBlock::new, BaseBlock::defaultProperties, props -> new APBlockItem(APBlocks.BLOCK_READER.get(), props, APConfig.PERIPHERALS_CONFIG.enableBlockReader));
    @DefaultTranslation("NBT Storage")
    @DefaultTooltip("&7Acts like a storage disk. Can store nbt based data.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> NBT_STORAGE = register("nbt_storage", props -> new APBlockEntityBlock<>(APBlockEntityTypes.NBT_STORAGE, props), BaseBlock::defaultProperties, props -> new APBlockItem(APBlocks.NBT_STORAGE.get(), props, APConfig.PERIPHERALS_CONFIG.enableNBTStorage));

    @DefaultTranslation("Inventory Manager")
    @DefaultTooltip("&7This block is able to send or receive specific items from a player inventory.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> INVENTORY_MANAGER = register("inventory_manager", props -> new APBlockEntityBlock<>(APBlockEntityTypes.INVENTORY_MANAGER, props), BaseBlock::defaultProperties, props -> new APBlockItem(APBlocks.INVENTORY_MANAGER.get(), props, APConfig.PERIPHERALS_CONFIG.enableInventoryManager));

    @DefaultTranslation("ME Bridge")
    @DefaultTooltip("&7The ME Bridge interacts with Applied Energistics to manage your items.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> ME_BRIDGE = register("me_bridge", props -> new APBlockEntityBlock<>(APAddon.AE2.isLoaded() ? APBlockEntityTypes.ME_BRIDGE : null, props), BaseBlock::defaultProperties, props -> new APBlockItem(APBlocks.ME_BRIDGE.get(), props, APConfig.PERIPHERALS_CONFIG.enableMEBridge));
    @DefaultTranslation("RS Bridge")
    @DefaultTooltip("&7The RS Bridge interacts with Refined Storage to manage your items.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> RS_BRIDGE = register("rs_bridge", props -> new APBlockEntityBlock<>(APAddon.REFINEDSTORAGE.isLoaded() ? APBlockEntityTypes.RS_BRIDGE : null, props), BaseBlock::defaultProperties, props -> new APBlockItem(APBlocks.RS_BRIDGE.get(), props, APConfig.PERIPHERALS_CONFIG.enableRSBridge));

    @DefaultTranslation("Smart Rail")
    @DefaultTooltip("&7An advanced rail that can be controlled by computer.")
    public static final DeferredHolder<Block, SmartRailBlock> SMART_RAIL = register("smart_rail", SmartRailBlock::new, SmartRailBlock::defaultProperties, props -> new APBlockItem(APBlocks.SMART_RAIL.get(), props, () -> true));

    public static void register() {
    }

    private static <T extends Block> DeferredHolder<Block, T> register(String name, Function<BlockBehaviour.Properties, ? extends T> block, Supplier<BlockBehaviour.Properties> properties, Function<Item.Properties, ? extends BlockItem> blockItem) {
        DeferredHolder<Block, T> registryObject = APRegistration.BLOCKS.registerBlock(name, block, properties);
        APRegistration.ITEMS.registerItem(name, blockItem, () -> new Item.Properties().useBlockDescriptionPrefix());
        return registryObject;
    }
}
