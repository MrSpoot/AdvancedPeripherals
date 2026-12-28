package de.srendi.advancedperipherals.common.village;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.api.turtle.ITurtleUpgrade;
import dan200.computercraft.api.upgrades.UpgradeBase;
import dan200.computercraft.api.upgrades.UpgradeData;
import dan200.computercraft.shared.ModRegistry;
import de.srendi.advancedperipherals.AdvancedPeripherals;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

import java.util.Optional;
import java.util.function.Supplier;

// Upgrades are resolved when the offer is generated: their registry may not be bound yet while villager trades load.
public record SetComputerUpgradeFunction(Slot slot, Identifier upgrade) implements LootItemFunction {
    public static final MapCodec<SetComputerUpgradeFunction> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Slot.CODEC.fieldOf("slot").forGetter(SetComputerUpgradeFunction::slot),
            Identifier.CODEC.fieldOf("upgrade").forGetter(SetComputerUpgradeFunction::upgrade)
    ).apply(i, SetComputerUpgradeFunction::new));

    @Override
    public MapCodec<SetComputerUpgradeFunction> codec() {
        return CODEC;
    }

    @Override
    public ItemStack apply(ItemStack stack, LootContext context) {
        boolean applied = switch (slot) {
            case LEFT_TURTLE -> setUpgrade(stack, context, ITurtleUpgrade.REGISTRY, ModRegistry.DataComponents.LEFT_TURTLE_UPGRADE::get);
            case RIGHT_TURTLE -> setUpgrade(stack, context, ITurtleUpgrade.REGISTRY, ModRegistry.DataComponents.RIGHT_TURTLE_UPGRADE::get);
            case BACK_POCKET -> setUpgrade(stack, context, IPocketUpgrade.REGISTRY, ModRegistry.DataComponents.BACK_POCKET_UPGRADE::get);
            case BOTTOM_POCKET -> setUpgrade(stack, context, IPocketUpgrade.REGISTRY, ModRegistry.DataComponents.BOTTOM_POCKET_UPGRADE::get);
        };
        if (!applied) {
            AdvancedPeripherals.LOGGER.warn("Upgrade {} ({}) does not exist or was removed by a datapack, skipping villager trade", upgrade, slot.getSerializedName());
            return ItemStack.EMPTY;
        }
        return stack;
    }

    private <T extends UpgradeBase> boolean setUpgrade(ItemStack stack, LootContext context, ResourceKey<Registry<T>> registryKey, Supplier<DataComponentType<UpgradeData<T>>> component) {
        Optional<Holder.Reference<T>> holder = context.getLevel().registryAccess().lookup(registryKey).flatMap(registry -> registry.get(upgrade));
        holder.ifPresent(h -> stack.set(component.get(), UpgradeData.ofDefault(h)));
        return holder.isPresent();
    }

    public enum Slot implements StringRepresentable {
        LEFT_TURTLE("left_turtle"),
        RIGHT_TURTLE("right_turtle"),
        BACK_POCKET("back_pocket"),
        BOTTOM_POCKET("bottom_pocket");

        public static final Codec<Slot> CODEC = StringRepresentable.fromEnum(Slot::values);

        private final String name;

        Slot(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
