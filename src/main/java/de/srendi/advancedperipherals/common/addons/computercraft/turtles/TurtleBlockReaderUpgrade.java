package de.srendi.advancedperipherals.common.addons.computercraft.turtles;

import dan200.computercraft.api.turtle.ITurtleAccess;
import dan200.computercraft.api.turtle.ITurtleUpgrade;
import dan200.computercraft.api.turtle.TurtleSide;
import dan200.computercraft.api.upgrades.UpgradeType;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.BlockReaderPeripheral;
import de.srendi.advancedperipherals.common.setup.CCRegistration;
import de.srendi.advancedperipherals.lib.turtle.PeripheralTurtleUpgrade;
import net.minecraft.world.item.ItemStackTemplate;
import org.jetbrains.annotations.NotNull;

public class TurtleBlockReaderUpgrade extends PeripheralTurtleUpgrade<BlockReaderPeripheral> {
    public TurtleBlockReaderUpgrade(ItemStackTemplate stack) {
        super(CCRegistration.ID.Turtle.BLOCK_READER, stack);
    }

    @Override
    protected BlockReaderPeripheral buildPeripheral(@NotNull ITurtleAccess turtle, @NotNull TurtleSide side) {
        return new BlockReaderPeripheral(turtle, side);
    }

    @Override
    public UpgradeType<? extends ITurtleUpgrade> getType() {
        return CCRegistration.BLOCK_READER_TURTLE.get();
    }
}
