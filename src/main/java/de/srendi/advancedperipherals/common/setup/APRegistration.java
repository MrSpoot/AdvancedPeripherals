package de.srendi.advancedperipherals.common.setup;

import dan200.computercraft.api.media.MediaCapability;
import dan200.computercraft.shared.media.MountMedia;
import de.srendi.advancedperipherals.common.addons.curios.CuriosRegistries;
import de.srendi.advancedperipherals.common.addons.APAddon;
import de.srendi.advancedperipherals.common.items.SmartChestplateItem;
import de.srendi.advancedperipherals.common.items.SmartGlassesItem;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.OverlayObjectType;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import de.srendi.advancedperipherals.common.village.TradesEnabledCondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import de.srendi.advancedperipherals.common.village.SetComputerUpgradeFunction;
import com.mojang.serialization.MapCodec;
import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.api.turtle.ITurtleUpgrade;
import dan200.computercraft.api.upgrades.UpgradeType;
import de.srendi.advancedperipherals.AdvancedPeripherals;
import de.srendi.advancedperipherals.common.blocks.base.BlockCapabilityProvider;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

public class APRegistration {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(AdvancedPeripherals.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AdvancedPeripherals.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AdvancedPeripherals.MOD_ID);
    public static final DeferredRegister<MenuType<?>> CONTAINER_TYPES = DeferredRegister.create(Registries.MENU, AdvancedPeripherals.MOD_ID);
    public static final DeferredRegister<PoiType> POI_TYPES = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, AdvancedPeripherals.MOD_ID);
    public static final DeferredRegister<VillagerProfession> VILLAGER_PROFESSIONS = DeferredRegister.create(Registries.VILLAGER_PROFESSION, AdvancedPeripherals.MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, AdvancedPeripherals.MOD_ID);
    public static final DeferredRegister<UpgradeType<? extends ITurtleUpgrade>> TURTLE_SERIALIZER = DeferredRegister.create(ITurtleUpgrade.typeRegistry(), AdvancedPeripherals.MOD_ID);
    public static final DeferredRegister<UpgradeType<? extends IPocketUpgrade>> POCKET_SERIALIZER = DeferredRegister.create(IPocketUpgrade.typeRegistry(), AdvancedPeripherals.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AdvancedPeripherals.MOD_ID);
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENT_TYPES = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, AdvancedPeripherals.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends LootItemCondition>> LOOT_CONDITION_TYPES = DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, AdvancedPeripherals.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends LootItemFunction>> LOOT_FUNCTION_TYPES = DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, AdvancedPeripherals.MOD_ID);
    public static final DeferredRegister<OverlayObjectType<?>> OVERLAY_OBJECTS = DeferredRegister.create(APRegistries.OVERLAY_OBJECTS, AdvancedPeripherals.MOD_ID);

    static {
        LOOT_CONDITION_TYPES.register("trades_enabled", () -> TradesEnabledCondition.CODEC);
        LOOT_FUNCTION_TYPES.register("set_computer_upgrade", () -> SetComputerUpgradeFunction.CODEC);
    }

    public static void register(IEventBus modEventBus) {
        APBlocks.register();
        APItems.register();
        APBlockEntityTypes.register();
        APContainerTypes.register();
        APTags.register();
        APVillagers.register();
        APEntities.register();
        APCreativeTabs.register();
        APDataComponents.register();
        CCRegistration.register();
        APOverlayObjects.register();

        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        CONTAINER_TYPES.register(modEventBus);
        POI_TYPES.register(modEventBus);
        VILLAGER_PROFESSIONS.register(modEventBus);
        ENTITIES.register(modEventBus);
        TURTLE_SERIALIZER.register(modEventBus);
        POCKET_SERIALIZER.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        DATA_COMPONENT_TYPES.register(modEventBus);
        LOOT_CONDITION_TYPES.register(modEventBus);
        LOOT_FUNCTION_TYPES.register(modEventBus);
        OVERLAY_OBJECTS.register(modEventBus);

        modEventBus.addListener(APRegistration::registerRegistries);
        modEventBus.addListener(APRegistration::registerCapabilities);
        modEventBus.addListener(APRegistration::onCommonSetup);
    }

    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // CC:T's registries are not thread safe
            CCRegistration.registerMain();
        });
    }

    private static void registerRegistries(NewRegistryEvent event) {
        event.create(new RegistryBuilder<>(OVERLAY_OBJECTS.getRegistryKey()));
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        BLOCK_ENTITIES.getEntries().forEach((entry) -> {
            if (entry.get() instanceof BlockCapabilityProvider provider) {
                provider.registerCapabilities(event);
            }
        });
        ItemLike[] smartGlasses = {APItems.SMART_GLASSES.get(), APItems.SMART_GLASSES_NETHERITE.get()};
        event.registerItem(MediaCapability.get(), (stack, ignored) -> MountMedia.COMPUTER, smartGlasses);
        event.registerItem(Capabilities.Item.ITEM, (stack, access) -> SmartGlassesItem.createItemHandlerCap(access), smartGlasses);
        event.registerItem(Capabilities.Item.ITEM, (stack, access) -> SmartChestplateItem.createItemHandlerCap(access), APItems.SMART_CHESTPLATE.get());
        if (APAddon.CURIOS.isLoaded()) {
            CuriosRegistries.registerCapabilities(event);
        }
    }
}
