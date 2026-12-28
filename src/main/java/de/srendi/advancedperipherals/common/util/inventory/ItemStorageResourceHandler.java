package de.srendi.advancedperipherals.common.util.inventory;

import de.srendi.advancedperipherals.common.component.ItemStackStorage;
import de.srendi.advancedperipherals.common.setup.APDataComponents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ItemAccessResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;

/**
 * Exposes the {@link ItemStackStorage} inside an item to other mods
 */
public class ItemStorageResourceHandler extends ItemAccessResourceHandler<ItemResource> {
    private final int slotLimit;
    private final Validator validator;

    public ItemStorageResourceHandler(ItemAccess itemAccess, int size, int slotLimit, Validator validator) {
        super(itemAccess, size);
        this.slotLimit = slotLimit;
        this.validator = validator;
    }

    private ItemStackStorage items(ItemResource accessResource) {
        ItemStackStorage items = accessResource.get(APDataComponents.ITEMS.get());
        return items == null ? ItemStackStorage.ofSize(this.size) : items;
    }

    @Override
    protected ItemResource getResourceFrom(ItemResource accessResource, int index) {
        return ItemResource.of(this.items(accessResource).get(index));
    }

    @Override
    protected int getAmountFrom(ItemResource accessResource, int index) {
        return this.items(accessResource).getAllUnsafe()[index].getCount();
    }

    @Override
    protected ItemResource update(ItemResource accessResource, int index, ItemResource newResource, int newAmount) {
        return accessResource.with(APDataComponents.ITEMS.get(), this.items(accessResource).set(index, newResource.toStack(newAmount)));
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return this.validator.isValid(this.items(this.itemAccess.getResource()), index, resource.toStack());
    }

    @Override
    protected int getCapacity(int index, ItemResource resource) {
        return resource.isEmpty() ? this.slotLimit : Math.min(this.slotLimit, resource.getMaxStackSize());
    }

    @FunctionalInterface
    public interface Validator {
        boolean isValid(ItemStackStorage items, int slot, ItemStack stack);
    }
}
