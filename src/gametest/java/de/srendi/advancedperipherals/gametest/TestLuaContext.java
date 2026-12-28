package de.srendi.advancedperipherals.gametest;

import dan200.computercraft.api.lua.ILuaContext;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaTask;
import dan200.computercraft.api.lua.MethodResult;

/**
 * A Lua context for calling peripheral methods from a test. Tests run on the server thread, so main thread tasks run
 * right away instead of being queued.
 */
public final class TestLuaContext implements ILuaContext {

    public static final TestLuaContext INSTANCE = new TestLuaContext();

    private TestLuaContext() {
    }

    @Override
    public long issueMainThreadTask(LuaTask task) throws LuaException {
        task.execute();
        return 0;
    }

    @Override
    public MethodResult executeMainThreadTask(LuaTask task) throws LuaException {
        return MethodResult.of(task.execute());
    }
}
