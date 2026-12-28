package de.srendi.advancedperipherals.gametest;

import dan200.computercraft.api.lua.MethodResult;
import net.minecraft.gametest.framework.GameTestHelper;

import java.util.List;
import java.util.Map;

/**
 * Reads the values a peripheral method returns, the way a Lua program would see them, and fails the test with a clear
 * message when they do not have the expected shape.
 */
public final class LuaResults {

    private LuaResults() {
    }

    /**
     * @return the first return value, after checking the method did not return an error as second value
     */
    public static Object value(GameTestHelper helper, String method, MethodResult result) {
        Object[] values = result.getResult();
        if (values != null && values.length > 1 && values[1] != null)
            throw helper.assertionException(method + " returned the error \"" + values[1] + "\"");
        return values == null || values.length == 0 ? null : values[0];
    }

    public static long number(GameTestHelper helper, String method, MethodResult result) {
        Object value = value(helper, method, result);
        if (!(value instanceof Number number))
            throw helper.assertionException(method + " should return a number but returned " + value);
        return number.longValue();
    }

    @SuppressWarnings("unchecked")
    public static Map<Object, Object> table(GameTestHelper helper, String method, Object value) {
        if (!(value instanceof Map<?, ?> map))
            throw helper.assertionException(method + " should return a table but returned " + value);
        return (Map<Object, Object>) map;
    }

    @SuppressWarnings("unchecked")
    public static List<Object> list(GameTestHelper helper, String method, MethodResult result) {
        Object value = value(helper, method, result);
        if (!(value instanceof List<?> list))
            throw helper.assertionException(method + " should return a list but returned " + value);
        return (List<Object>) list;
    }
}
