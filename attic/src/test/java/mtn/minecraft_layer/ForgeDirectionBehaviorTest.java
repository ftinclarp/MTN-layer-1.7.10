package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * T1 behavior tests for ForgeDirection.
 *
 * Reflection-only: no compile-time reference to the implementation type.
 * Expected values copied from the Forge 1.7.10 oracle source
 * (forge_mcp_src/net/minecraftforge/common/util/ForgeDirection.java).
 */
class ForgeDirectionBehaviorTest {

    private static final String FQN = "mtn.forge_layer.net.minecraftforge.common.util.ForgeDirection";

    private static Class<?> cls(String fqn) {
        try {
            return Class.forName(fqn);
        } catch (ClassNotFoundException e) {
            throw new AssertionFailedError(fqn + " absent: " + e.getMessage());
        }
    }

    private static Method method(Class<?> c, String name, Class<?>... params) throws Exception {
        return c.getMethod(name, params);
    }

    private static Object staticField(Class<?> c, String name) throws Exception {
        Field f = c.getDeclaredField(name);
        return f.get(null);
    }

    private static String enumName(Object o) {
        try {
            return (String) method(o.getClass(), "name").invoke(o);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static int ordinal(Object o) {
        try {
            return (Integer) method(o.getClass(), "ordinal").invoke(o);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static String invokeName(Method m, Object target, Object... args) throws Exception {
        return enumName(m.invoke(target, args));
    }

    private static final String[] ORDER = {"DOWN", "UP", "NORTH", "SOUTH", "WEST", "EAST", "UNKNOWN"};

    // ── T1-a: oracle-independent-of-subclass shape ──

    @Test
    void enumConstantOrderMatchesOracle() throws Exception {
        Object[] values = (Object[]) method(cls(FQN), "values").invoke(null);
        Assertions.assertEquals(ORDER.length, values.length, "constant count");
        for (int i = 0; i < ORDER.length; i++) {
            Assertions.assertEquals(ORDER[i], enumName(values[i]), "constant[" + i + "] name");
            Assertions.assertEquals(i, ordinal(values[i]), "constant[" + i + "] ordinal");
        }
    }

    @Test
    void offsetFieldsMatchOracle() throws Exception {
        Class<?> c = cls(FQN);
        // oracle: DOWN(0,-1,0) UP(0,1,0) NORTH(0,0,-1) SOUTH(0,0,1) WEST(-1,0,0) EAST(1,0,0) UNKNOWN(0,0,0)
        int[][] expected = {{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}, {0, 0, 0}};
        Object[] values = (Object[]) method(c, "values").invoke(null);
        for (int i = 0; i < expected.length; i++) {
            Object v = values[i];
            Assertions.assertEquals(expected[i][0], c.getField("offsetX").get(v), ORDER[i] + ".offsetX");
            Assertions.assertEquals(expected[i][1], c.getField("offsetY").get(v), ORDER[i] + ".offsetY");
            Assertions.assertEquals(expected[i][2], c.getField("offsetZ").get(v), ORDER[i] + ".offsetZ");
        }
    }

    @Test
    void flagIsBitOfOrdinal() throws Exception {
        // oracle: flag = 1 << ordinal()
        Object[] values = (Object[]) method(cls(FQN), "values").invoke(null);
        for (Object v : values) {
            Assertions.assertEquals(1 << ordinal(v), cls(FQN).getField("flag").get(v),
                enumName(v) + ".flag");
        }
    }

    @Test
    void validDirectionsMatchesOracle() throws Exception {
        // oracle: VALID_DIRECTIONS = {DOWN, UP, NORTH, SOUTH, WEST, EAST}
        Object[] valid = (Object[]) staticField(cls(FQN), "VALID_DIRECTIONS");
        Assertions.assertEquals(6, valid.length, "VALID_DIRECTIONS length");
        for (int i = 0; i < 6; i++) {
            Assertions.assertEquals(ORDER[i], enumName(valid[i]), "VALID_DIRECTIONS[" + i + "]");
        }
    }

    @Test
    void oppositesMatchesOracle() throws Exception {
        // oracle: OPPOSITES = {1, 0, 3, 2, 5, 4, 6}
        Assertions.assertArrayEquals(new int[]{1, 0, 3, 2, 5, 4, 6},
            (int[]) staticField(cls(FQN), "OPPOSITES"));
    }

    @Test
    void rotationMatrixMatchesOracle() throws Exception {
        // oracle left-hand rule rotation matrix
        int[][] expected = {
            {0, 1, 4, 5, 3, 2, 6},
            {0, 1, 5, 4, 2, 3, 6},
            {5, 4, 2, 3, 0, 1, 6},
            {4, 5, 2, 3, 1, 0, 6},
            {2, 3, 1, 0, 4, 5, 6},
            {3, 2, 0, 1, 4, 5, 6},
            {0, 1, 2, 3, 4, 5, 6}
        };
        Assertions.assertArrayEquals(expected, (int[][]) staticField(cls(FQN), "ROTATION_MATRIX"));
    }

    // ── T1-b: factory / cross-class behavior ──

    @Test
    void getOrientationInRangeMapsToDirection() throws Exception {
        Class<?> c = cls(FQN);
        Method m = method(c, "getOrientation", int.class);
        for (int id = 0; id < 6; id++) {
            Assertions.assertEquals(ORDER[id], invokeName(m, null, id), "getOrientation(" + id + ")");
        }
    }

    @Test
    void getOrientationOutOfRangeReturnsUnknown() throws Exception {
        Class<?> c = cls(FQN);
        Method m = method(c, "getOrientation", int.class);
        for (int id : new int[]{-1, 6, 7, 100, -123}) {
            Assertions.assertEquals("UNKNOWN", invokeName(m, null, id), "getOrientation(" + id + ")");
        }
    }

    @Test
    void getOppositePairsSwap() throws Exception {
        // oracle: getOpposite uses OPPOSITES[ordinal()] = {1,0,3,2,5,4,6}
        String[] pair = {"UP", "DOWN", "SOUTH", "NORTH", "EAST", "WEST", "UNKNOWN"};
        Class<?> c = cls(FQN);
        Method m = method(c, "getOpposite");
        for (int i = 0; i < ORDER.length; i++) {
            Object dir = c.getField(ORDER[i]).get(null);
            Assertions.assertEquals(pair[i], invokeName(m, dir), ORDER[i] + ".getOpposite()");
        }
    }

    @Test
    void getRotationUpAxisKnown() throws Exception {
        Class<?> c = cls(FQN);
        Method m = method(c, "getRotation", c);
        // rotate NORTH around UP: matrix[UP=1][NORTH=2] = 5 -> EAST
        Assertions.assertEquals("EAST", invokeName(m, c.getField("NORTH").get(null), c.getField("UP").get(null)));
        // rotate EAST around UP: matrix[1][5] = 3 -> SOUTH
        Assertions.assertEquals("SOUTH", invokeName(m, c.getField("EAST").get(null), c.getField("UP").get(null)));
        // rotate UP around EAST: matrix[5][1] = 2 -> NORTH
        Assertions.assertEquals("NORTH", invokeName(m, c.getField("UP").get(null), c.getField("EAST").get(null)));
    }

    @Test
    void getRotationUnknownAxisIsIdentity() throws Exception {
        Class<?> c = cls(FQN);
        Method m = method(c, "getRotation", c);
        for (String d : ORDER) {
            Object dir = c.getField(d).get(null);
            Assertions.assertEquals(d, invokeName(m, dir, c.getField("UNKNOWN").get(null)),
                d + ".getRotation(UNKNOWN)");
        }
    }
}
