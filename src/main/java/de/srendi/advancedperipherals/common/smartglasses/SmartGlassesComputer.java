package de.srendi.advancedperipherals.common.smartglasses;

import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.api.upgrades.UpgradeData;
import dan200.computercraft.core.computer.ComputerSide;
import dan200.computercraft.impl.PocketUpgrades;
import dan200.computercraft.shared.computer.core.ServerComputer;
import dan200.computercraft.shared.computer.core.TerminalSize;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.OverlayModule;
import de.srendi.advancedperipherals.common.component.ItemStackStorage;
import de.srendi.advancedperipherals.common.items.SmartChestplateItem;
import de.srendi.advancedperipherals.common.items.SmartGlassesItem;
import de.srendi.advancedperipherals.common.setup.APComputerComponents;
import de.srendi.advancedperipherals.common.setup.APDataComponents;
import de.srendi.advancedperipherals.common.setup.CCEvents;
import de.srendi.advancedperipherals.common.smartglasses.modules.IModule;
import de.srendi.advancedperipherals.common.smartglasses.modules.IModuleItem;
import de.srendi.advancedperipherals.common.smartglasses.modules.ModulePeripheral;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * Basically just a {@link dan200.computercraft.shared.pocket.core.PocketServerComputer} but with some changes
 */
public class SmartGlassesComputer extends ServerComputer {

    private ItemStack stack;
    @Nullable
    private Entity entity;
    private final SmartGlassesSideAccess[] sideAccesses = new SmartGlassesSideAccess[ComputerSide.values().length];
    private final UpgradeData<IPocketUpgrade>[] upgrades = new UpgradeData[SmartGlassesSlot.PERIPHERAL_SLOTS];
    private final ModulePeripheral modulePeripheral = new ModulePeripheral(this);
    private final NonNullList<ItemStack> moduleItems = NonNullList.withSize(SmartGlassesSlot.MODULE_SLOTS, ItemStack.EMPTY);
    private final IModule[] modules = new IModule[SmartGlassesSlot.MODULE_SLOTS];
    private DataComponentPatch moduleDatas;
    private ItemStackStorage lastItems;

    private volatile boolean upgradesUpdated = false;
    private volatile boolean modulesUpdated = false;
    private volatile boolean moduleDatasUpdated = false;

    private volatile ScreenSize screenSize = new ScreenSize(0, 0, 1);

    public SmartChestplateItem.DataStorage chestDataStorage = new SmartChestplateItem.DataStorage();

    protected SmartGlassesComputer(ServerLevel level, BlockPos pos, ServerComputer.Properties properties, ItemStack stack) {
        super(level, pos, properties);
        this.stack = stack;
        this.moduleDatas = stack.getOrDefault(APDataComponents.MODULE_DATAS.get(), DataComponentPatch.EMPTY);
        for (ComputerSide side : ComputerSide.values()) {
            this.sideAccesses[side.ordinal()] = new SmartGlassesSideAccess(side, this);
        }

        RegistryAccess registryAccess = level.registryAccess();
        ItemStackStorage items = SmartGlassesItemHandler.loadItems(stack);
        this.lastItems = items;
        // build upgrades
        for (ComputerSide side : SmartGlassesSlot.UPGRADE_SIDES) {
            int slot = SmartGlassesSlot.sideToIndex(side);
            ItemStack upgradeStack = items.getAllUnsafe()[slot];
            UpgradeData<IPocketUpgrade> upgradeData = PocketUpgrades.instance().get(registryAccess, upgradeStack);
            if (upgradeData == null) {
                this.setPeripheral(side, null);
                continue;
            }
            this.upgrades[slot] = upgradeData;
            IPeripheral peripheral = upgradeData.upgrade().createPeripheral(this.getSmartGlassesUpgradeAccess(side));
            this.setPeripheral(side, peripheral);
        }
        // build modules
        SmartGlassesSideAccess smartGlassesModuleAccess = this.getSmartGlassesModuleAccess();
        for (int slot = 0; slot < SmartGlassesSlot.MODULE_SLOTS; slot++) {
            ItemStack moduleStack = items.get(slot + SmartGlassesSlot.MODULE_SLOT_OFFSET);
            this.moduleItems.set(slot, moduleStack);
            if (moduleStack.getItem() instanceof IModuleItem moduleItem) {
                IModule newModule = moduleItem.createModule(smartGlassesModuleAccess);
                checkModuleId(moduleItem, newModule);
                this.modules[slot] = newModule;
            }
        }
        this.modulePeripheral.updateModules(Stream.of(this.modules).filter(Objects::nonNull).toList());
        this.setPeripheral(ComputerSide.BACK, this.modulePeripheral);
    }

    public static SmartGlassesComputer create(ServerLevel level, BlockPos pos, ServerComputer.Properties properties, ItemStack stack) {
        ComputerRef ref = new ComputerRef();
        SmartGlassesComputer computer = new SmartGlassesComputer(
            level,
            pos,
            properties
                .terminalSize(new TerminalSize(39, 13))
                .addComponent(APComputerComponents.SMARTGLASSES_EQUIPPED, ref),
            stack
        );
        ref.computer = computer;
        return computer;
    }

    @Nullable
    public Entity getEntity() {
        Entity entity = this.entity;
        if (entity == null || !entity.isAlive()) {
            return null;
        }
        return entity;
    }

    public boolean isEquipped() {
        Entity entity = this.getEntity();
        if (entity == null || !(entity instanceof LivingEntity livingEntity)) {
            return false;
        }
        return SmartGlassesItem.getEquipped(livingEntity) == this.stack;
    }

    public boolean updateStack(ItemStack stack, boolean keepFlags) {
        boolean changed = false;
        if (!keepFlags) {
            this.stack = stack;
        }
        ItemStackStorage items = SmartGlassesItemHandler.loadItems(stack);
        if (!keepFlags && !this.upgradesUpdated && !this.modulesUpdated && !items.equals(this.lastItems)) {
            this.loadItems(items);
        }
        if (this.upgradesUpdated) {
            if (!keepFlags) {
                this.upgradesUpdated = false;
            }
            changed = true;
            synchronized (this.upgrades) {
                for (int slot = 0; slot < SmartGlassesSlot.PERIPHERAL_SLOTS; slot++) {
                    UpgradeData<IPocketUpgrade> upgrade = this.upgrades[slot];
                    items = items.set(slot, upgrade == null ? ItemStack.EMPTY : upgrade.getUpgradeItem().create());
                }
            }
        }
        if (this.modulesUpdated) {
            if (!keepFlags) {
                this.modulesUpdated = false;
            }
            changed = true;
            for (int slot = 0; slot < SmartGlassesSlot.MODULE_SLOTS; slot++) {
                ItemStack moduleStack = this.moduleItems.get(slot);
                items = items.set(slot + SmartGlassesSlot.MODULE_SLOT_OFFSET, moduleStack);
            }
        }
        if (changed) {
            SmartGlassesItemHandler.saveItems(stack, items);
        }
        if (!keepFlags) {
            this.lastItems = items;
        }
        if (this.moduleDatasUpdated) {
            if (!keepFlags) {
                this.moduleDatasUpdated = false;
            }
            changed = true;
            stack.set(APDataComponents.MODULE_DATAS.get(), this.moduleDatas);
        }
        return changed;
    }

    /**
     * Applies items another mod changed directly on the stack
     */
    private void loadItems(ItemStackStorage items) {
        RegistryAccess registryAccess = this.getLevel().registryAccess();
        for (int slot = 0; slot < SmartGlassesSlot.SLOTS; slot++) {
            ItemStack stack = items.get(slot);
            if (this.lastItems.isSameItemSameComponents(slot, stack)) {
                continue;
            }
            if (slot < SmartGlassesSlot.PERIPHERAL_SLOTS) {
                this.setUpgrade(SmartGlassesSlot.indexToSide(slot), PocketUpgrades.instance().get(registryAccess, stack));
            } else {
                this.setModuleStack(slot - SmartGlassesSlot.MODULE_SLOT_OFFSET, stack);
            }
        }
    }

    @NotNull
    public DataComponentPatch getModulesData() {
        return this.moduleDatas;
    }

    public void setModulesData(DataComponentPatch data) {
        if (this.moduleDatas.equals(data)) {
            return;
        }
        this.moduleDatas = data;
        this.moduleDatasUpdated = true;
    }

    public <T> T getModuleData(final DataComponentType<? extends T> component, final T defaultValue) {
        T value = this.moduleDatas.get(DataComponentMap.EMPTY, component);
        return value == null ? defaultValue : value;
    }

    public <T> void setModuleData(final DataComponentType<? super T> component, final @Nullable T value) {
        if (value == null) {
            this.moduleDatas = this.moduleDatas.forget(component::equals);
        } else {
            PatchedDataComponentMap datas = PatchedDataComponentMap.fromPatch(DataComponentMap.EMPTY, this.moduleDatas);
            datas.set(component, value);
            this.moduleDatas = datas.asPatch();
        }
        this.moduleDatasUpdated = true;
    }

    @Nullable
    public UpgradeData<IPocketUpgrade> getUpgrade(@NotNull ComputerSide side) {
        synchronized (this.upgrades) {
            return this.upgrades[SmartGlassesSlot.sideToIndex(side)];
        }
    }

    public void setUpgrade(@NotNull ComputerSide side, @Nullable UpgradeData<IPocketUpgrade> upgradeData) {
        int slot = SmartGlassesSlot.sideToIndex(side);
        UpgradeData<IPocketUpgrade> old;
        synchronized (this.upgrades) {
            old = this.upgrades[slot];
            if (Objects.equals(old, upgradeData)) {
                return;
            }
            this.upgrades[slot] = upgradeData;
        }
        this.upgradesUpdated = true;
        if (upgradeData == null) {
            this.setPeripheral(side, null);
        } else if (old == null || old.upgrade() != upgradeData.upgrade()) {
            this.invalidatePeripheral(side);
        }
    }

    public DataComponentPatch getUpgradeData(@NotNull ComputerSide side) {
        UpgradeData<IPocketUpgrade> upgrade = this.getUpgrade(side);
        return upgrade == null ? DataComponentPatch.EMPTY : upgrade.data();
    }

    public void setUpgradeData(@NotNull ComputerSide side, DataComponentPatch data) {
        UpgradeData<IPocketUpgrade> upgrade = this.getUpgrade(side);
        if (upgrade != null) {
            this.setUpgrade(side, UpgradeData.of(upgrade.holder(), data));
        }
    }

    public void invalidatePeripheral(@NotNull ComputerSide side) {
        UpgradeData<IPocketUpgrade> upgradeData = this.getUpgrade(side);
        if (upgradeData == null) {
            return;
        }
        IPeripheral peripheral = upgradeData.upgrade().createPeripheral(this.getSmartGlassesUpgradeAccess(side));
        this.setPeripheral(side, peripheral);
    }

    public ItemStack getModuleStack(int slot) {
        return this.moduleItems.get(slot);
    }

    public void setModuleStack(int slot, ItemStack stack) {
        this.moduleItems.set(slot, stack);
        this.modulesUpdated = true;

        boolean isEquipped = this.isEquipped();

        SmartGlassesSideAccess smartGlassesModuleAccess = this.getSmartGlassesModuleAccess();
        IModule oldModule = this.modules[slot];
        if (stack.getItem() instanceof IModuleItem moduleItem) {
            IModule newModule = moduleItem.createModule(smartGlassesModuleAccess);
            checkModuleId(moduleItem, newModule);
            if (oldModule != null) {
                if (oldModule.getId().equals(newModule.getId())) {
                    return;
                }
                this.queueEvent(CCEvents.GLASSES_MODULE_DETACH, new Object[]{oldModule.getId().toString()});
                if (isEquipped) {
                    oldModule.onUnequipped(smartGlassesModuleAccess);
                }
            }
            this.queueEvent(CCEvents.GLASSES_MODULE, new Object[]{newModule.getId().toString()});
            this.modules[slot] = newModule;
        } else if (oldModule != null) {
            this.queueEvent(CCEvents.GLASSES_MODULE_DETACH, new Object[]{oldModule.getId().toString()});
            if (isEquipped) {
                oldModule.onUnequipped(smartGlassesModuleAccess);
            }
            this.modules[slot] = null;
        }
        this.modulePeripheral.updateModules(Stream.of(this.modules).filter(Objects::nonNull).toList());
    }

    @Override
    protected void tickServer() {
        Entity entity = this.entity;
        if (entity != null) {
            this.setPosition((ServerLevel) entity.level(), BlockPos.containing(entity.getEyePosition()));
        }

        super.tickServer();

        SmartGlassesSideAccess smartGlassesModuleAccess = this.getSmartGlassesModuleAccess();
        for (IModule module : this.modules) {
            if (module != null) {
                module.serverTick(smartGlassesModuleAccess);
            }
        }
        if (entity instanceof LivingEntity livingEntity) {
            ItemStack chestStack = SmartChestplateItem.getEquipped(livingEntity);
            if (!chestStack.isEmpty()) {
                ((SmartChestplateItem) chestStack.getItem()).onActiveTick(
                    chestStack, (ServerLevel) livingEntity.level(), livingEntity, this.chestDataStorage
                );
            }
        }
    }

    public void setEntity(@Nullable Entity entity) {
        if (this.entity == entity) {
            return;
        }
        this.entity = entity;
        if (entity == null) {
            return;
        }
        this.setPosition((ServerLevel) entity.level(), BlockPos.containing(entity.getEyePosition()));
    }

    @Nullable
    public IModule getModuleBySlot(int slot) {
        return this.modules[slot];
    }

    @Nullable
    public <T extends IModule> T getModule(Class<T> moduleClass) {
        for (IModule module : this.modules) {
            if (module != null && module.getClass() == moduleClass) {
                return (T) module;
            }
        }
        return null;
    }

    @NotNull
    public SmartGlassesSideAccess getSmartGlassesUpgradeAccess(ComputerSide side) {
        checkUpgradeSide(side);
        return this.sideAccesses[side.ordinal()];
    }

    @NotNull
    public SmartGlassesSideAccess getSmartGlassesModuleAccess() {
        return this.sideAccesses[ComputerSide.BACK.ordinal()];
    }

    /**
     * The size of the wearer's window, kept here because the client only sends it when it changes and modules can be
     * installed later
     */
    public ScreenSize getScreenSize() {
        return this.screenSize;
    }

    public void setScreenSize(ScreenSize screenSize) {
        this.screenSize = screenSize;
        if (this.getModule(OverlayModule.class) != null) {
            this.queueEvent(CCEvents.OVERLAY_RESIZE);
        }
    }

    public record ScreenSize(int width, int height, double guiScale) {
    }

    private static void checkUpgradeSide(ComputerSide side) throws IllegalArgumentException {
        if (side == ComputerSide.BACK) {
            throw new IllegalArgumentException("upgrade side cannot be BACK");
        }
    }

    private static void checkModuleId(IModuleItem<?> moduleItem, IModule module) throws IllegalStateException {
        if (!moduleItem.moduleId().equals(module.getId())) {
            throw new IllegalStateException(
                "Incorrect implementation of smartglasses module: " +
                moduleItem.getClass() + ".moduleId() [" + moduleItem.moduleId() + "] mismatch " +
                module.getClass() + ".getId() [" + module.getId() + "]"
            );
        }
    }

    private static final class ComputerRef implements Supplier<SmartGlassesComputer> {
        private SmartGlassesComputer computer = null;

        @Override
        @NotNull
        public SmartGlassesComputer get() {
            return Objects.requireNonNull(this.computer);
        }
    }
}
