package de.srendi.advancedperipherals.common.addons.computercraft.turtles;

import dan200.computercraft.api.turtle.ITurtleAccess;
import dan200.computercraft.api.turtle.ITurtleUpgrade;
import dan200.computercraft.api.turtle.TurtleSide;
import dan200.computercraft.api.upgrades.UpgradeType;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.CompassPeripheral;
import de.srendi.advancedperipherals.common.setup.CCRegistration;
import de.srendi.advancedperipherals.lib.turtle.PeripheralTurtleUpgrade;
import net.minecraft.world.item.ItemStackTemplate;
import org.jetbrains.annotations.NotNull;

public class TurtleCompassUpgrade extends PeripheralTurtleUpgrade<CompassPeripheral> {

    public TurtleCompassUpgrade(ItemStackTemplate stack) {
        super(CCRegistration.ID.Turtle.COMPASS, stack);
    }

    @Override
    protected CompassPeripheral buildPeripheral(@NotNull ITurtleAccess turtle, @NotNull TurtleSide side) {
        return new CompassPeripheral(turtle, side);
    }

    @Override
    public UpgradeType<? extends ITurtleUpgrade> getType() {
        return CCRegistration.COMPASS_TURTLE.get();
    }
}
