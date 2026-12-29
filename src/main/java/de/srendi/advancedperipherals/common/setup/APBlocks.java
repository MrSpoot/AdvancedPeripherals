package de.srendi.advancedperipherals.common.setup;

import de.srendi.advancedperipherals.common.addons.APAddon;
import de.srendi.advancedperipherals.common.blocks.BlockReaderBlock;
import de.srendi.advancedperipherals.common.blocks.PlayerDetectorBlock;
import de.srendi.advancedperipherals.common.blocks.SmartRailBlock;
import de.srendi.advancedperipherals.common.blocks.base.APBlockEntityBlock;
import de.srendi.advancedperipherals.common.blocks.base.BaseBlock;
import de.srendi.advancedperipherals.common.configuration.APConfig;
import de.srendi.advancedperipherals.common.items.APBlockItem;
import de.srendi.advancedperipherals.lib.annotation.DefaultTooltip;
import de.srendi.advancedperipherals.lib.annotation.DefaultTranslation;
import java.util.function.Function;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.function.Supplier;

public class APBlocks {
    @DefaultTranslation("Peripheral Casing")
    @DefaultTooltip("&7An empty hull without the love it deserves. Used as crafting ingredient")
    public static final DeferredHolder<Block, BaseBlock> PERIPHERAL_CASING = register(
        "peripheral_casing",
        BaseBlock::new,
        properties -> new APBlockItem(APBlocks.PERIPHERAL_CASING.get(), properties.stacksTo(16), () -> true)
    );

    public static final DeferredHolder<Block, APBlockEntityBlock<?>> CHAT_BOX = register("chat_box", properties -> new APBlockEntityBlock<>(APBlockEntityTypes.CHAT_BOX, properties), properties -> new APBlockItem(APBlocks.CHAT_BOX.get(), properties, APConfig.PERIPHERALS_CONFIG.enableChatBox));
    @DefaultTranslation("Distance Detector")
    @DefaultTooltip("&7Measure the distance to the first obstruction.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> DISTANCE_DETECTOR = register("distance_detector", properties -> new APBlockEntityBlock<>(APBlockEntityTypes.DISTANCE_DETECTOR, properties), properties -> new APBlockItem(APBlocks.DISTANCE_DETECTOR.get(), properties, APConfig.PERIPHERALS_CONFIG.enableNBTStorage));
    @DefaultTranslation("Environment Detector")
    @DefaultTooltip("&7This peripheral interacts with the minecraft world.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> ENVIRONMENT_DETECTOR = register("environment_detector", properties -> new APBlockEntityBlock<>(APBlockEntityTypes.ENVIRONMENT_DETECTOR, properties), properties -> new APBlockItem(APBlocks.ENVIRONMENT_DETECTOR.get(), properties, APConfig.PERIPHERALS_CONFIG.enableEnvironmentDetector));
    @DefaultTranslation("Geo Scanner")
    @DefaultTooltip("&7Scans the area around it to find some shiny ores.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> GEO_SCANNER = register("geo_scanner", properties -> new APBlockEntityBlock<>(APBlockEntityTypes.GEO_SCANNER, properties), properties -> new APBlockItem(APBlocks.GEO_SCANNER.get(), properties, APConfig.PERIPHERALS_CONFIG.enableGeoScanner));
    @DefaultTranslation("Player Detector")
    @DefaultTooltip("&7This peripheral can be used to interact with players, but don't be a stalker.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> PLAYER_DETECTOR = register("player_detector", PlayerDetectorBlock::new, properties -> new APBlockItem(APBlocks.PLAYER_DETECTOR.get(), properties, APConfig.PERIPHERALS_CONFIG.enablePlayerDetector));

    @DefaultTranslation("Energy Detector")
    @DefaultTooltip("&7Can detect energy flow and acts as a resistor.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> ENERGY_DETECTOR = register("energy_detector", properties -> new APBlockEntityBlock<>(APBlockEntityTypes.ENERGY_DETECTOR, properties), properties -> new APBlockItem(APBlocks.ENERGY_DETECTOR.get(), properties, APConfig.PERIPHERALS_CONFIG.enableEnergyDetector));
    @DefaultTranslation("Fluid Detector")
    @DefaultTooltip("&7Can detect fluid flow and acts as a resistor.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> FLUID_DETECTOR = register("fluid_detector", properties -> new APBlockEntityBlock<>(APBlockEntityTypes.FLUID_DETECTOR, properties), properties -> new APBlockItem(APBlocks.FLUID_DETECTOR.get(), properties, APConfig.PERIPHERALS_CONFIG.enableFluidDetector));
    @DefaultTranslation("Gas Detector")
    @DefaultTooltip("&7Can detect gas flow and acts as a resistor.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> GAS_DETECTOR = register("gas_detector", properties -> new APBlockEntityBlock<>(APAddon.MEKANISM.isLoaded() ? APBlockEntityTypes.GAS_DETECTOR : null, properties), properties -> new APBlockItem(APBlocks.GAS_DETECTOR.get(), properties, APConfig.PERIPHERALS_CONFIG.enableGasDetector));

    @DefaultTranslation("Block Reader")
    @DefaultTooltip("&7Reads nbt data of blocks to interact with blocks which do not have computer support.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> BLOCK_READER = register("block_reader", BlockReaderBlock::new, properties -> new APBlockItem(APBlocks.BLOCK_READER.get(), properties, APConfig.PERIPHERALS_CONFIG.enableBlockReader));
    @DefaultTranslation("NBT Storage")
    @DefaultTooltip("&7Acts like a storage disk. Can store nbt based data.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> NBT_STORAGE = register("nbt_storage", properties -> new APBlockEntityBlock<>(APBlockEntityTypes.NBT_STORAGE, properties), properties -> new APBlockItem(APBlocks.NBT_STORAGE.get(), properties, APConfig.PERIPHERALS_CONFIG.enableNBTStorage));

    @DefaultTranslation("Inventory Manager")
    @DefaultTooltip("&7This block is able to send or receive specific items from a player inventory.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> INVENTORY_MANAGER = register("inventory_manager", properties -> new APBlockEntityBlock<>(APBlockEntityTypes.INVENTORY_MANAGER, properties), properties -> new APBlockItem(APBlocks.INVENTORY_MANAGER.get(), properties, APConfig.PERIPHERALS_CONFIG.enableInventoryManager));

    @DefaultTranslation("ME Bridge")
    @DefaultTooltip("&7The ME Bridge interacts with Applied Energistics to manage your items.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> ME_BRIDGE = register("me_bridge", properties -> new APBlockEntityBlock<>(APAddon.AE2.isLoaded() ? APBlockEntityTypes.ME_BRIDGE : null, properties), properties -> new APBlockItem(APBlocks.ME_BRIDGE.get(), properties, APConfig.PERIPHERALS_CONFIG.enableMEBridge));
    @DefaultTranslation("RS Bridge")
    @DefaultTooltip("&7The RS Bridge interacts with Refined Storage to manage your items.")
    public static final DeferredHolder<Block, APBlockEntityBlock<?>> RS_BRIDGE = register("rs_bridge", properties -> new APBlockEntityBlock<>(APAddon.REFINEDSTORAGE.isLoaded() ? APBlockEntityTypes.RS_BRIDGE : null, properties), properties -> new APBlockItem(APBlocks.RS_BRIDGE.get(), properties, APConfig.PERIPHERALS_CONFIG.enableRSBridge));

    @DefaultTranslation("Smart Rail")
    @DefaultTooltip("&7An advanced rail that can be controlled by computer.")
    public static final DeferredHolder<Block, SmartRailBlock> SMART_RAIL = register("smart_rail", SmartRailBlock::new, () -> Block.Properties.of().strength(0.7f).sound(SoundType.METAL).noCollision(), properties -> new APBlockItem(APBlocks.SMART_RAIL.get(), properties, () -> true));

    public static void register() {
    }

    private static Block.Properties defaultProperties() {
        return Block.Properties.of()
            .sound(SoundType.METAL)
            .mapColor(MapColor.METAL)
            .strength(1, 5)
            .noOcclusion()
            .requiresCorrectToolForDrops();
    }

    private static <T extends Block> DeferredHolder<Block, T> register(String name, Function<Block.Properties, T> block, Function<Item.Properties, BlockItem> blockItem) {
        return register(name, block, APBlocks::defaultProperties, blockItem);
    }

    private static <T extends Block> DeferredHolder<Block, T> register(String name, Function<Block.Properties, T> block, Supplier<Block.Properties> properties, Function<Item.Properties, BlockItem> blockItem) {
        DeferredHolder<Block, T> registryObject = APRegistration.BLOCKS.registerBlock(name, block, properties);
        APRegistration.ITEMS.registerItem(name, blockItem, () -> new Item.Properties().useBlockDescriptionPrefix());
        return registryObject;
    }

}
