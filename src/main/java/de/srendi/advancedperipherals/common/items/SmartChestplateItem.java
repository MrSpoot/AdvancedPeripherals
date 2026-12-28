package de.srendi.advancedperipherals.common.items;

import de.srendi.advancedperipherals.common.addons.APAddon;
import de.srendi.advancedperipherals.common.addons.curios.CuriosRegistries;
import de.srendi.advancedperipherals.common.component.ItemStackStorage;
import de.srendi.advancedperipherals.common.configuration.APConfig;
import de.srendi.advancedperipherals.common.entity.SmartChestHand;
import de.srendi.advancedperipherals.common.items.base.BaseItem;
import de.srendi.advancedperipherals.common.setup.APDataComponents;
import de.srendi.advancedperipherals.common.setup.APEntities;
import de.srendi.advancedperipherals.common.smartchestplate.SmartChestplateItemHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import de.srendi.advancedperipherals.common.util.inventory.ItemStorageResourceHandler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Inspired by F-Tech: Equipment (https://www.curseforge.com/minecraft/mc-mods/f-tech-equipment)
public class SmartChestplateItem extends BaseItem {
    private final int slots = SmartChestplateItemHandler.SLOTS;
    private final List<Vec3> zeroPositions = Collections.nCopies(this.slots, Vec3.ZERO);

    public SmartChestplateItem(ArmorMaterial material, Properties properties) {
        super(properties.humanoidArmor(material, ArmorType.CHESTPLATE));
    }

    public IItemHandlerModifiable createItemHandlerCap(ItemStack stack) {
        return new SmartChestplateItemHandler(stack);
    }

    public static ResourceHandler<ItemResource> createItemHandlerCap(ItemAccess access) {
        return new ItemStorageResourceHandler(access, SmartChestplateItemHandler.SLOTS, 64, (items, slot, stack) -> !(stack.getItem() instanceof SmartChestplateItem));
    }

    @Override
    public boolean isEnabled() {
        return !APConfig.PERIPHERALS_CONFIG.disableSmartChestplate.get();
    }

    public void onActiveTick(ItemStack chestStack, ServerLevel level, LivingEntity entity, DataStorage data) {
        ItemStackStorage items = SmartChestplateItemHandler.loadItems(chestStack);
        for (int i = 0; i < this.slots; i++) {
            data.getOrCreateHand(i, entity, chestStack).setHoldingStack(items.get(i));
        }
    }

    public Vec3 getHandPosition(ItemStack chestStack, int index) {
        return chestStack.getOrDefault(APDataComponents.POSITIONS, this.zeroPositions).get(index);
    }

    public void setHandPosition(ItemStack chestStack, int index, Vec3 pos) {
        List<Vec3> positions = new ArrayList<>(chestStack.getOrDefault(APDataComponents.POSITIONS, this.zeroPositions));
        positions.set(index, pos);
        chestStack.set(APDataComponents.POSITIONS, positions);
    }

    public static ItemStack getEquipped(final LivingEntity entity) {
        if (APConfig.PERIPHERALS_CONFIG.disableSmartChestplate.get()) {
            return ItemStack.EMPTY;
        }
        final ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (chest.getItem() instanceof SmartChestplateItem) {
            return chest;
        }
        return APAddon.CURIOS.isLoaded()
            ? CuriosRegistries.findEquipped(entity, stack -> stack.getItem() instanceof SmartChestplateItem)
            : ItemStack.EMPTY;
    }

    public static final class DataStorage {
        private final SmartChestHand[] hands = new SmartChestHand[SmartChestplateItemHandler.SLOTS];

        public SmartChestHand getOrCreateHand(int index, LivingEntity owner, ItemStack chestStack) {
            ServerLevel level = (ServerLevel) owner.level();
            SmartChestplateItem item = (SmartChestplateItem) chestStack.getItem();
            SmartChestHand hand = this.hands[index];
            boolean handInvalid = hand == null || hand.isRemoved();
            if (!handInvalid) {
                if (hand.level() != level) {
                    handInvalid = true;
                    hand.discard();
                }
            }
            if (handInvalid) {
                hand = new SmartChestHand(APEntities.SMART_CHEST_HAND.get(), level, chestStack, index);
                hand.setRelativePos(item.getHandPosition(chestStack, index).toVector3f());
                hand.setPos(owner.position());
                hand.attachTo(owner);
                this.hands[index] = hand;
                level.addFreshEntity(hand);
            }
            return hand;
        }
    }
}
