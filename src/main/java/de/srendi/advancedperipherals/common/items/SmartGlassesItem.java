package de.srendi.advancedperipherals.common.items;

import java.util.function.IntFunction;
import java.util.function.Predicate;

import com.google.common.base.Objects;
import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.api.upgrades.UpgradeData;
import dan200.computercraft.core.computer.ComputerSide;
import dan200.computercraft.shared.ModRegistry;
import dan200.computercraft.shared.computer.core.ComputerFamily;
import dan200.computercraft.shared.computer.core.ServerComputer;
import dan200.computercraft.shared.computer.core.ServerComputerRegistry;
import dan200.computercraft.shared.computer.core.ServerContext;
import dan200.computercraft.shared.computer.items.ServerComputerReference;
import dan200.computercraft.shared.network.container.ComputerContainerData;
import dan200.computercraft.shared.util.DataComponentUtil;
import dan200.computercraft.shared.util.IDAssigner;
import dan200.computercraft.shared.util.NonNegativeId;
import dan200.computercraft.shared.util.StorageCapacity;
import de.srendi.advancedperipherals.common.addons.APAddon;
import de.srendi.advancedperipherals.common.addons.curios.CuriosRegistries;
import de.srendi.advancedperipherals.common.component.ItemStackStorage;
import de.srendi.advancedperipherals.common.items.base.BaseItem;
import de.srendi.advancedperipherals.common.setup.APDataComponents;
import de.srendi.advancedperipherals.common.smartglasses.SmartGlassesComputer;
import de.srendi.advancedperipherals.common.smartglasses.SmartGlassesItemHandler;
import de.srendi.advancedperipherals.common.smartglasses.SmartGlassesMenuProvider;
import de.srendi.advancedperipherals.common.smartglasses.SmartGlassesSideAccess;
import de.srendi.advancedperipherals.common.smartglasses.SmartGlassesSlot;
import de.srendi.advancedperipherals.common.smartglasses.modules.IModule;
import de.srendi.advancedperipherals.common.smartglasses.modules.IModuleItem;
import de.srendi.advancedperipherals.AdvancedPeripherals;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import de.srendi.advancedperipherals.common.util.inventory.ItemStorageResourceHandler;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SmartGlassesItem extends BaseItem {
    public static final ResourceKey<EquipmentAsset> EQUIPMENT_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, AdvancedPeripherals.getRL("smart_glasses"));

    // Not Properties#humanoidArmor, the glasses must not have a durability. They would break together with their computer
    public SmartGlassesItem(ArmorMaterial material, Properties properties) {
        super(properties
            .stacksTo(1)
            .attributes(material.createAttributes(ArmorType.HELMET))
            .enchantable(material.enchantmentValue())
            .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD).setEquipSound(material.equipSound()).setAsset(EQUIPMENT_ASSET).build()));
    }

    @Nullable
    public static ResourceHandler<ItemResource> createItemHandlerCap(ItemAccess access) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return null;
        }
        return new ItemStorageResourceHandler(access, SmartGlassesSlot.SLOTS, 1,
            (items, slot, stack) -> SmartGlassesItemHandler.isItemValid(server.registryAccess(), items, slot, stack));
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public boolean canEquip(ItemStack stack, EquipmentSlot slot, LivingEntity entity) {
        return super.canEquip(stack, slot, entity) && getEquippedCurios(entity).isEmpty();
    }

    private boolean postInventoryTick(ItemStack stack, ServerLevel level, Entity entity, SmartGlassesComputer computer) {
        computer.setPosition(level, entity != null ? entity.blockPosition() : computer.getPosition());

        boolean changed = false;

        // Sync ID
        int id = computer.getID();
        if (id != getComputerID(stack)) {
            changed = true;
            stack.set(ModRegistry.DataComponents.COMPUTER_ID.get(), new NonNegativeId.Computer(id));
        }

        // Sync label
        String label = computer.getLabel();
        if (!Objects.equal(label, getLabel(stack))) {
            changed = true;
            setLabel(stack, label);
        }

        boolean on = computer.isOn();
        if (on != isMarkedOn(stack)) {
            changed = true;
            stack.set(ModRegistry.DataComponents.ON.get(), on);
        }

        Entity computerEntity = computer.getEntity();
        if (computerEntity != entity) {
            changed = true;
            computer.setEntity(entity);
        }

        if (computer.updateStack(stack, false)) {
            changed = true;
        }

        return changed;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        if (!(entity instanceof LivingEntity livingEntity)) {
            return;
        }
        SmartGlassesComputer computer = getOrCreateComputer(level, livingEntity, stack);
        computer.keepAlive();

        for (ComputerSide side : SmartGlassesSlot.UPGRADE_SIDES) {
            SmartGlassesSideAccess access = computer.getSmartGlassesUpgradeAccess(side);
            UpgradeData<IPocketUpgrade> upgrade = access.getUpgrade();
            if (upgrade != null) {
                upgrade.upgrade().update(access, computer.getPeripheral(side));
            }
        }
        if (slot == EquipmentSlot.HEAD) {
            this.onEquippedTick(stack, level, livingEntity);
        }
    }

    /**
     * Runs on both client and server side
     */
    public void onEquippedTick(ItemStack stack, Level level, LivingEntity entity) {
        SmartGlassesComputer computer = level instanceof ServerLevel serverLevel
            ? getOrCreateComputer(serverLevel, entity, stack)
            : null;

        ItemStackStorage items = SmartGlassesItemHandler.loadItems(stack);
        IntFunction<Item> moduleInv = computer == null
                ? (slot) -> items.getItem(slot + SmartGlassesSlot.MODULE_SLOT_OFFSET)
                : (slot) -> computer.getModuleStack(slot).getItem();

        for (int slot = 0; slot < SmartGlassesSlot.MODULE_SLOTS; slot++) {
            Item item = moduleInv.apply(slot);
            if (!(item instanceof IModuleItem moduleItem)) {
                continue;
            }
            SmartGlassesSideAccess glassesAccess = null;
            IModule module = null;
            if (computer != null) {
                glassesAccess = computer.getSmartGlassesModuleAccess();
                module = computer.getModuleBySlot(slot);
                if (module == null) {
                    continue;
                }
            }
            moduleItem.moduleTick(level, entity, slot, glassesAccess, module);
        }
        if (computer != null && postInventoryTick(stack, (ServerLevel) level, entity, computer) && entity instanceof Player player) {
            player.getInventory().setChanged();
        }
    }

    public void onUnequip(ItemStack stack, ServerLevel level, LivingEntity entity) {
        SmartGlassesComputer computer = getServerComputer(level.getServer(), stack);
        if (computer == null) {
            return;
        }

        SmartGlassesSideAccess smartGlassesModuleAccess = computer.getSmartGlassesModuleAccess();
        for (int i = 0; i < SmartGlassesSlot.MODULE_SLOTS; i++) {
            IModule module = computer.getModuleBySlot(i);
            if (module != null) {
                module.onUnequipped(smartGlassesModuleAccess);
            }
        }
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (!(entity.level() instanceof ServerLevel serverLevel)) {
            return false;
        }

        SmartGlassesComputer computer = getServerComputer(serverLevel.getServer(), stack);
        if (computer != null && postInventoryTick(stack, serverLevel, entity, computer)) {
            entity.setItem(stack.copy());
        }
        return false;
    }

    @Override
    @NotNull
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack glasses = player.getItemInHand(hand);
        if (!player.isSecondaryUseActive()) {
            return glasses.canEquip(EquipmentSlot.HEAD, player) ? super.use(level, player, hand) : InteractionResult.PASS;
        }

        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        SmartGlassesComputer computer = getOrCreateComputer(serverLevel, player, glasses);
        if (!computer.isOn()) {
            computer.turnOn();
        }

        SmartGlassesItemHandler itemHandler = new SmartGlassesItemHandler(glasses, computer);
        player.openMenu(
            new SmartGlassesMenuProvider(computer, glasses, itemHandler),
            new ComputerContainerData(computer, glasses)::toBytes
        );
        return InteractionResult.CONSUME;
    }

    public SmartGlassesComputer getOrCreateComputer(ServerLevel level, Entity entity, ItemStack stack) {
        ServerComputerRegistry registry = ServerContext.get(level.getServer()).registry();
        SmartGlassesComputer computer = (SmartGlassesComputer) ServerComputerReference.get(stack, registry);
        if (computer != null) {
            return computer;
        }

        int computerID = getComputerID(stack);
        if (computerID < 0) {
            computerID = NonNegativeId.getOrCreate(level.getServer(), stack, ModRegistry.DataComponents.COMPUTER_ID.get(), NonNegativeId.Computer::new, IDAssigner.COMPUTER);
        }

        SmartGlassesComputer newComputer = SmartGlassesComputer.create(
            level,
            BlockPos.containing(entity.getEyePosition()),
            ServerComputer.properties(getComputerID(stack), ComputerFamily.ADVANCED)
                .label(getLabel(stack))
                .storageCapacity(StorageCapacity.getOrDefault(stack.get(ModRegistry.DataComponents.STORAGE_CAPACITY.get()), -1)),
            stack
        );

        stack.set(ModRegistry.DataComponents.COMPUTER.get(), new ServerComputerReference(registry.getSessionID(), newComputer.register()));

        if (entity instanceof Player player) {
            // Only turn on when initially creating the computer, rather than each tick.
            if (isMarkedOn(stack)) {
                newComputer.turnOn();
            }
            player.getInventory().setChanged();
        }
        return newComputer;
    }

    @Nullable
    public static SmartGlassesComputer getServerComputer(MinecraftServer server, ItemStack stack) {
        return (SmartGlassesComputer) ServerComputerReference.get(stack, ServerContext.get(server).registry());
    }

    public static int getComputerID(ItemStack stack) {
        return NonNegativeId.getId(stack.get(ModRegistry.DataComponents.COMPUTER_ID.get()));
    }

    private @Nullable String getLabel(ItemStack stack) {
        return DataComponentUtil.getCustomName(stack);
    }

    private void setLabel(ItemStack stack, @Nullable String label) {
        DataComponentUtil.setCustomName(stack, label);
    }

    private static boolean isMarkedOn(ItemStack stack) {
        return stack.getOrDefault(ModRegistry.DataComponents.ON.get(), false);
    }

    public static ItemStack getEquipped(final LivingEntity entity) {
        final ItemStack glasses = entity.getItemBySlot(EquipmentSlot.HEAD);
        return glasses.getItem() instanceof SmartGlassesItem ? glasses : getEquippedCurios(entity);
    }

    private static ItemStack getEquippedCurios(final LivingEntity entity) {
        return APAddon.CURIOS.isLoaded()
            ? CuriosRegistries.findEquipped(entity, stack -> stack.getItem() instanceof SmartGlassesItem)
            : ItemStack.EMPTY;
    }

    public static boolean containsGlassesStack(final Player player, final Predicate<ItemStack> tester) {
        return player.getInventory().contains(tester)
            || APAddon.CURIOS.isLoaded() && !CuriosRegistries.findEquipped(player, tester).isEmpty();
    }

    public static <T> T getModuleData(final ItemStack stack, final Identifier moduleID, final DataComponentType<? extends T> component, final T defaultValue) {
        DataComponentPatch moduleDatas = stack.getOrDefault(APDataComponents.MODULE_DATAS.get(), DataComponentPatch.EMPTY);
        T value = moduleDatas.get(DataComponentMap.EMPTY, component);
        if (value == null) {
            return defaultValue;
        }
        ItemStackStorage items = SmartGlassesItemHandler.loadItems(stack);
        for (int slot = 0; slot < SmartGlassesSlot.MODULE_SLOTS; slot++) {
            ItemStack moduleStack = items.get(slot + SmartGlassesSlot.MODULE_SLOT_OFFSET);
            if (moduleStack.getItem() instanceof IModuleItem moduleItem && moduleItem.moduleId().equals(moduleID)) {
                return value;
            }
        }
        return defaultValue;
    }
}
