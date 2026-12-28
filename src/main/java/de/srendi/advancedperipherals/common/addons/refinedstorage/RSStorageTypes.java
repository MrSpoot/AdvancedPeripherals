package de.srendi.advancedperipherals.common.addons.refinedstorage;

import com.refinedmods.refinedstorage.common.api.storage.StorageType;
import com.refinedmods.refinedstorage.common.storage.StorageTypes;

/**
 * To better support third party RS addons and to prevent any jvm loading issues when third party addons are not loaded
 */
public enum RSStorageTypes {
    ITEM {
        @Override
        public StorageType getStorageType() {
            return StorageTypes.ITEM;
        }
    },
    FLUID {
        @Override
        public StorageType getStorageType() {
            return StorageTypes.FLUID;
        }
    },
    CHEMICAL {
        @Override
        public StorageType getStorageType() {
            return null;
        }
    };

    public abstract StorageType getStorageType();
}
