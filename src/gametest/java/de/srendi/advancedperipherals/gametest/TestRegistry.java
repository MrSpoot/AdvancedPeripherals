package de.srendi.advancedperipherals.gametest;

import dan200.computercraft.api.lua.LuaException;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Collects the game tests and registers them with Minecraft.
 * <p>
 * Every test is a function in the test function registry plus a test instance that points to it. All tests start in
 * the same empty area ({@link #EMPTY_STRUCTURE}) and build what they need themselves, so a test fully describes its
 * own setup in code.
 */
public final class TestRegistry {

    /** A 9x7x9 area filled with air. */
    public static final Identifier EMPTY_STRUCTURE = id("empty");
    /** A 64x8x9 area filled with air, for blocks that must be far apart. */
    public static final Identifier LONG_STRUCTURE = id("long");

    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS = DeferredRegister.create(Registries.TEST_FUNCTION, APGameTests.MOD_ID);
    private static final List<Definition> TESTS = new ArrayList<>();

    private TestRegistry() {
    }

    /**
     * Adds a test. Must be called while the test mod is constructed.
     *
     * @param name     unique name of the test, used in the /test command
     * @param maxTicks the test fails if it did not succeed after this many ticks
     * @param test     the test itself
     */
    public static void add(String name, int maxTicks, Consumer<GameTestHelper> test) {
        add(name, maxTicks, test, "default", EMPTY_STRUCTURE);
    }

    /**
     * Adds a test that runs in the {@link #LONG_STRUCTURE} area.
     */
    public static void addLong(String name, int maxTicks, Consumer<GameTestHelper> test) {
        add(name, maxTicks, test, "default", LONG_STRUCTURE);
    }

    /**
     * Adds a test that puts fake players on the server (see {@link TestPlayers}). These tests run in their own batch:
     * other mods send packets to every player near their blocks, which the fake connection of these players can't
     * take, so no other test may run while they exist.
     */
    public static void addWithPlayers(String name, int maxTicks, LuaTest test) {
        add(name, maxTicks, helper -> {
            try {
                test.run(helper);
            } catch (LuaException e) {
                throw helper.assertionException("unexpected Lua error: " + e.getMessage());
            }
        }, "players", EMPTY_STRUCTURE);
    }

    @FunctionalInterface
    public interface LuaTest {
        void run(GameTestHelper helper) throws LuaException;
    }

    private static void add(String name, int maxTicks, Consumer<GameTestHelper> test, String environment, Identifier structure) {
        FUNCTIONS.register(name, () -> test);
        TESTS.add(new Definition(name, maxTicks, environment, structure));
    }

    static void register(IEventBus modBus) {
        FUNCTIONS.register(modBus);
        modBus.addListener(TestRegistry::onRegisterGameTests);
    }

    private static void onRegisterGameTests(RegisterGameTestsEvent event) {
        Map<String, Holder<TestEnvironmentDefinition<?>>> environments = new HashMap<>();
        for (Definition test : TESTS) {
            // Tests are batched by environment, so each environment is a batch that runs on its own
            Holder<TestEnvironmentDefinition<?>> environment = environments.computeIfAbsent(test.environment(), name -> event.registerEnvironment(id(name)));
            ResourceKey<Consumer<GameTestHelper>> function = ResourceKey.create(Registries.TEST_FUNCTION, id(test.name()));
            TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(environment, test.structure(), test.maxTicks(), 0, true);
            event.registerTest(id(test.name()), new FunctionGameTestInstance(function, data));
        }
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(APGameTests.MOD_ID, path);
    }

    private record Definition(String name, int maxTicks, String environment, Identifier structure) {
    }
}
