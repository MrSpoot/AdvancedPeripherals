package de.srendi.advancedperipherals.common.addons.extendedae;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.glodblock.github.extendedae.common.items.ItemInfinityCell;
import com.glodblock.github.extendedae.common.items.ItemVoidCell;
import com.glodblock.github.extendedae.common.parts.base.PartSpecialStorageBus;
import de.srendi.advancedperipherals.common.addons.ae2.AEApi;
import net.minecraft.world.item.Item;

import java.util.Map;

/**
 * Covers the parts of ExtendedAE that do not extend their AE2 counterparts: the precise, mod and tag storage bus and
 * the infinity and void cells.
 * <p>
 * Only call this class after checking {@code APAddon.EXTENDED_AE.isLoaded()}.
 */
public final class ExtendedAEApi {

    private ExtendedAEApi() {
    }

    public static boolean isStorageBus(Class<?> machineClass) {
        return PartSpecialStorageBus.class.isAssignableFrom(machineClass);
    }

    /**
     * Adds the properties of the cells which have no byte or type limits
     */
    public static void addCellProperties(Item cell, Map<String, Object> properties) {
        if (cell instanceof ItemInfinityCell infinityCell) {
            properties.put("cellType", "infinity");
            AEKey resource = infinityCell.getRecord();
            if (resource != null) {
                properties.put("type", resource.getType().getId().toString());
                properties.put("resource", AEApi.parseGenericStack(new GenericStack(resource, ItemInfinityCell.getAsIntMax(resource))));
            }
        } else if (cell instanceof ItemVoidCell) {
            properties.put("cellType", "void");
        }
    }
}
