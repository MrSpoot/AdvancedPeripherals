package de.srendi.advancedperipherals.gametest;

import dan200.computercraft.api.filesystem.Mount;
import dan200.computercraft.api.filesystem.WritableMount;
import dan200.computercraft.api.peripheral.IComputerAccess;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.peripheral.WorkMonitor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A computer that peripherals can talk to in tests. It records every event a peripheral queues, so tests can check
 * the events a Lua program would receive.
 */
public final class TestComputer implements IComputerAccess {

    private final List<Event> events = new ArrayList<>();
    private final Map<String, Mount> mounts = new HashMap<>();

    public List<Event> events() {
        return events;
    }

    public Map<String, Mount> mounts() {
        return mounts;
    }

    public boolean hasEvent(String name) {
        for (Event event : events) {
            if (event.name().equals(name))
                return true;
        }
        return false;
    }

    @Override
    public void queueEvent(String event, @Nullable Object... arguments) {
        events.add(new Event(event, arguments == null ? new Object[0] : arguments));
    }

    @Override
    public int getID() {
        return 0;
    }

    @Override
    public String getAttachmentName() {
        return "test";
    }

    @Nullable
    @Override
    public String mount(String desiredLocation, Mount mount, String driveName) {
        return mounts.putIfAbsent(desiredLocation, mount) == null ? desiredLocation : null;
    }

    @Nullable
    @Override
    public String mountWritable(String desiredLocation, WritableMount mount, String driveName) {
        return mount(desiredLocation, mount, driveName);
    }

    @Override
    public void unmount(@Nullable String location) {
        mounts.remove(location);
    }

    @Override
    public Map<String, IPeripheral> getAvailablePeripherals() {
        return Map.of();
    }

    @Nullable
    @Override
    public IPeripheral getAvailablePeripheral(String name) {
        return null;
    }

    @Override
    public WorkMonitor getMainThreadMonitor() {
        throw new UnsupportedOperationException("Not available in tests");
    }

    public record Event(String name, Object[] arguments) {
    }
}
