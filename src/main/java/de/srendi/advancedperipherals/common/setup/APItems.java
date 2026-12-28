package de.srendi.advancedperipherals.common.setup;

import net.neoforged.neoforge.registries.DeferredHolder;
import de.srendi.advancedperipherals.common.addons.APAddon;
import de.srendi.advancedperipherals.common.addons.ae2.AE2Registries;
import de.srendi.advancedperipherals.common.addons.ae2.disk.AEDiskCellItem;
import de.srendi.advancedperipherals.common.configuration.APConfig;
import de.srendi.advancedperipherals.common.items.APItem;
import de.srendi.advancedperipherals.common.items.MemoryCardItem;
import de.srendi.advancedperipherals.common.items.WeakAutomataCore;
import de.srendi.advancedperipherals.lib.annotation.DefaultTooltip;
import de.srendi.advancedperipherals.lib.annotation.DefaultTranslation;
import net.minecraft.world.item.Item;

public class APItems {
    @DefaultTranslation("Computer Tool")
    @DefaultTooltip("&7This tool was made to tune our blocks. But for now, it's just a blue useless wrench.")
    public static final DeferredHolder<Item, APItem> COMPUTER_TOOL = APRegistration.ITEMS.registerItem("computer_tool", props -> new APItem(props.stacksTo(1), () -> true));
    @DefaultTranslation("Memory Card")
    @DefaultTooltip("&7Can save the rights of a player to use it in an inventory manager.")
    public static final DeferredHolder<Item, APItem> MEMORY_CARD = APRegistration.ITEMS.registerItem("memory_card", MemoryCardItem::new);

    @DefaultTranslation("Chunk Controller")
    @DefaultTooltip("&7A crafting ingredient for the Chunky Turtle.")
    public static final DeferredHolder<Item, APItem> CHUNK_CONTROLLER = APRegistration.ITEMS.registerItem("chunk_controller", props -> new APItem(props.stacksTo(16), APConfig.PERIPHERALS_CONFIG.enableChunkyTurtle));
    @DefaultTranslation("Weak Automata Core")
    @DefaultTooltip("&7Upgrade for turtles, which makes turtles more useful.")
    public static final DeferredHolder<Item, APItem> WEAK_AUTOMATA_CORE = APRegistration.ITEMS.registerItem("weak_automata_core", props -> new WeakAutomataCore(props.stacksTo(1)));
    @DefaultTranslation("Overpowered Weak Automata Core")
    @DefaultTooltip("&7Improved version of the weak automata core, that provides some overpowered uses! Be careful, the upgrade is very fragile.")
    public static final DeferredHolder<Item, APItem> OVERPOWERED_WEAK_AUTOMATA_CORE = APRegistration.ITEMS.registerItem("overpowered_weak_automata_core", props -> new APItem(props.stacksTo(1), APConfig.METAPHYSICS_CONFIG.enableWeakAutomataCore));
    @DefaultTranslation("Husbandry Automata Core")
    @DefaultTooltip("&7Upgrade for turtles, that allows basic and advanced interactions with animals.")
    public static final DeferredHolder<Item, APItem> HUSBANDRY_AUTOMATA_CORE = APRegistration.ITEMS.registerItem("husbandry_automata_core", props -> new APItem(props.stacksTo(1), APConfig.METAPHYSICS_CONFIG.enableHusbandryAutomataCore));
    @DefaultTranslation("Overpowered Husbandry Automata Core")
    @DefaultTooltip("&7Improved version of the husbandry automata core, that provides some overpowered uses! Be careful, the upgrade is very fragile.")
    public static final DeferredHolder<Item, APItem> OVERPOWERED_HUSBANDRY_AUTOMATA_CORE = APRegistration.ITEMS.registerItem("overpowered_husbandry_automata_core", props -> new APItem(props.stacksTo(1), APConfig.METAPHYSICS_CONFIG.enableHusbandryAutomataCore));
    @DefaultTranslation("End Automata Core")
    @DefaultTooltip("&7Upgrade for turtles, that allows basic interaction with the world and teleportation in one dimension.")
    public static final DeferredHolder<Item, APItem> END_AUTOMATA_CORE = APRegistration.ITEMS.registerItem("end_automata_core", props -> new APItem(props.stacksTo(1), APConfig.METAPHYSICS_CONFIG.enableEndAutomataCore));
    @DefaultTranslation("Overpowered End Automata Core")
    @DefaultTooltip("&7Improved version of the end automata core, that provides some overpowered uses! Be careful, the upgrade is very fragile.")
    public static final DeferredHolder<Item, APItem> OVERPOWERED_END_AUTOMATA_CORE = APRegistration.ITEMS.registerItem("overpowered_end_automata_core", props -> new APItem(props.stacksTo(1), APConfig.METAPHYSICS_CONFIG.enableEndAutomataCore));

    @DefaultTranslation("Cable P2P Tunnel")
    @DefaultTooltip("&7Connect wired network via AE2.")
    public static final DeferredHolder<Item, APItem> CABLE_P2P_TUNNEL = APAddon.AE2.isLoaded() ? (DeferredHolder<Item, APItem>) (DeferredHolder<Item, ?>) AE2Registries.CABLE_P2P_TUNNEL : null;
    @DefaultTranslation("AE Disk Cell 1M")
    @DefaultTooltip("&7Provides a bit external file storage via ME Bridge.")
    public static final DeferredHolder<Item, AEDiskCellItem> AE_DISK_CELL_1M = APAddon.AE2.isLoaded() ? APRegistration.ITEMS.registerItem("ae_disk_cell_1m", props -> new AEDiskCellItem(props, AEDiskCellItem.Tier.DISK_1M)) : null;
    @DefaultTranslation("AE Disk Cell 4M")
    @DefaultTooltip("&7Provides some external file storage via ME Bridge.")
    public static final DeferredHolder<Item, AEDiskCellItem> AE_DISK_CELL_4M = APAddon.AE2.isLoaded() ? APRegistration.ITEMS.registerItem("ae_disk_cell_4m", props -> new AEDiskCellItem(props, AEDiskCellItem.Tier.DISK_4M)) : null;
    @DefaultTranslation("AE Disk Cell 16M")
    @DefaultTooltip("&7Provides some more external file storage via ME Bridge.")
    public static final DeferredHolder<Item, AEDiskCellItem> AE_DISK_CELL_16M = APAddon.AE2.isLoaded() ? APRegistration.ITEMS.registerItem("ae_disk_cell_16m", props -> new AEDiskCellItem(props, AEDiskCellItem.Tier.DISK_16M)) : null;
    @DefaultTranslation("AE Disk Cell 64M")
    @DefaultTooltip("&7Provides even more external file storage via ME Bridge.")
    public static final DeferredHolder<Item, AEDiskCellItem> AE_DISK_CELL_64M = APAddon.AE2.isLoaded() ? APRegistration.ITEMS.registerItem("ae_disk_cell_64m", props -> new AEDiskCellItem(props, AEDiskCellItem.Tier.DISK_64M)) : null;
    @DefaultTranslation("AE Disk Cell 256M")
    @DefaultTooltip("&7Provides a lot external file storage via ME Bridge.")
    public static final DeferredHolder<Item, AEDiskCellItem> AE_DISK_CELL_256M = APAddon.AE2.isLoaded() ? APRegistration.ITEMS.registerItem("ae_disk_cell_256m", props -> new AEDiskCellItem(props, AEDiskCellItem.Tier.DISK_256M)) : null;

    public static void register() {
    }
}
