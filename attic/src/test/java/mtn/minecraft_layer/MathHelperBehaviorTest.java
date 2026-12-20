package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

/**
 * T1 behavior tests for MathHelper.
 *
 * Reflection-only (no compile-time reference to the implementation type):
 * every call goes through Class.forName + getMethod + invoke. MathHelper IS
 * implemented, so these tests must stay green.
 */
class MathHelperBehaviorTest {

    private static final String FQN = "mtn.minecraft_layer.net.minecraft.util.MathHelper";

    private static Class<?> mh() {
        try {
            return Class.forName(FQN);
        } catch (ClassNotFoundException e) {
            throw new AssertionFailedError(FQN + " absent: " + e.getMessage());
        }
    }

    private static int mi(String name, Class<?>[] ps, Object[] a) throws Exception {
        return (int) mh().getMethod(name, ps).invoke(null, a);
    }

    private static double md(String name, Class<?>[] ps, Object[] a) throws Exception {
        return (double) mh().getMethod(name, ps).invoke(null, a);
    }

    private static float mf(String name, Class<?>[] ps, Object[] a) throws Exception {
        return (float) mh().getMethod(name, ps).invoke(null, a);
    }

    // ── func_154353_e (oracle: (int)(x >= 0 ? x : -x + 1.0)) ──

    @Test
    void func_154353_e_positive() throws Exception {
        Assertions.assertEquals(1, mi("func_154353_e", new Class[]{double.class}, new Object[]{1.5}));
    }

    @Test
    void func_154353_e_negative() throws Exception {
        // -(-1.5) + 1.0 = 2.5 -> (int)2.5 = 2
        Assertions.assertEquals(2, mi("func_154353_e", new Class[]{double.class}, new Object[]{-1.5}));
    }

    @Test
    void func_154353_e_zero() throws Exception {
        Assertions.assertEquals(0, mi("func_154353_e", new Class[]{double.class}, new Object[]{0.0}));
    }

    // ── bucketInt (oracle returns bucket INDEX, not bucket-aligned position) ──

    @Test
    void bucketInt_positive() throws Exception {
        // 5 / 3 = 1
        Assertions.assertEquals(1, mi("bucketInt", new Class[]{int.class, int.class}, new Object[]{5, 3}));
    }

    @Test
    void bucketInt_negative() throws Exception {
        // -((5 - 1) / 3) - 1 = -(4/3) - 1 = -1 - 1 = -2
        Assertions.assertEquals(-2, mi("bucketInt", new Class[]{int.class, int.class}, new Object[]{-5, 3}));
    }

    @Test
    void bucketInt_zero() throws Exception {
        Assertions.assertEquals(0, mi("bucketInt", new Class[]{int.class, int.class}, new Object[]{0, 3}));
    }

    // ── calculateLogBaseTwo (oracle DeBruijn with 125613361L >> 27) ──

    @Test
    void calculateLogBaseTwo_one() throws Exception {
        Assertions.assertEquals(0, mi("calculateLogBaseTwo", new Class[]{int.class}, new Object[]{1}));
    }

    @Test
    void calculateLogBaseTwo_two() throws Exception {
        Assertions.assertEquals(1, mi("calculateLogBaseTwo", new Class[]{int.class}, new Object[]{2}));
    }

    @Test
    void calculateLogBaseTwo_four() throws Exception {
        Assertions.assertEquals(2, mi("calculateLogBaseTwo", new Class[]{int.class}, new Object[]{4}));
    }

    @Test
    void calculateLogBaseTwo_five() throws Exception {
        // not power of two, roundUp -> 8, log(8) = 3, subtract 1 => 2
        Assertions.assertEquals(2, mi("calculateLogBaseTwo", new Class[]{int.class}, new Object[]{5}));
    }

    @Test
    void calculateLogBaseTwo_eight() throws Exception {
        Assertions.assertEquals(3, mi("calculateLogBaseTwo", new Class[]{int.class}, new Object[]{8}));
    }

    @Test
    void calculateLogBaseTwo_sixteen() throws Exception {
        Assertions.assertEquals(4, mi("calculateLogBaseTwo", new Class[]{int.class}, new Object[]{16}));
    }

    // ── func_154354_b (oracle: guard 0, negate bucket for negative value) ──

    @Test
    void func_154354_b_zero_multiple() throws Exception {
        Assertions.assertEquals(0, mi("func_154354_b", new Class[]{int.class, int.class}, new Object[]{5, 0}));
    }

    @Test
    void func_154354_b_negative_value() throws Exception {
        // value=-5, multiple=3 -> multiple becomes -3. r=-5%-3=-2. return -5+(-3)-(-2)=-6
        Assertions.assertEquals(-6, mi("func_154354_b", new Class[]{int.class, int.class}, new Object[]{-5, 3}));
    }

    @Test
    void func_154354_b_positive_remainder() throws Exception {
        // 5%3=2, return 5+3-2=6
        Assertions.assertEquals(6, mi("func_154354_b", new Class[]{int.class, int.class}, new Object[]{5, 3}));
    }

    @Test
    void func_154354_b_exact_multiple() throws Exception {
        Assertions.assertEquals(6, mi("func_154354_b", new Class[]{int.class, int.class}, new Object[]{6, 3}));
    }

    // ── denormalizeClamp (oracle: linear interpolation, (DDD)D) ──

    @Test
    void denormalizeClamp_linear() throws Exception {
        // value=0, min=100, scale=0.5: 0 + (100 - 0) * 0.5 = 50.0
        Assertions.assertEquals(50.0, md("denormalizeClamp", new Class[]{double.class, double.class, double.class},
            new Object[]{0.0, 100.0, 0.5}), 1e-9);
    }

    @Test
    void denormalizeClamp_below_zero() throws Exception {
        // scale=-0.1 < 0: return value=0
        Assertions.assertEquals(0.0, md("denormalizeClamp", new Class[]{double.class, double.class, double.class},
            new Object[]{0.0, 100.0, -0.1}), 1e-9);
    }

    @Test
    void denormalizeClamp_above_one() throws Exception {
        // scale=1.5 > 1: return min=100
        Assertions.assertEquals(100.0, md("denormalizeClamp", new Class[]{double.class, double.class, double.class},
            new Object[]{0.0, 100.0, 1.5}), 1e-9);
    }

    // ── parseIntWithDefault / parseIntWithDefaultAndMax (catch Throwable) ──

    @Test
    void parseIntWithDefault_null() throws Exception {
        Assertions.assertEquals(42, mi("parseIntWithDefault", new Class[]{String.class, int.class},
            new Object[]{null, 42}));
    }

    @Test
    void parseIntWithDefault_valid() throws Exception {
        Assertions.assertEquals(7, mi("parseIntWithDefault", new Class[]{String.class, int.class},
            new Object[]{"7", 42}));
    }

    @Test
    void parseIntWithDefault_invalid() throws Exception {
        Assertions.assertEquals(42, mi("parseIntWithDefault", new Class[]{String.class, int.class},
            new Object[]{"abc", 42}));
    }

    @Test
    void parseIntWithDefaultAndMax_parses_higher_than_max() throws Exception {
        // oracle: if (var3 < max) var3 = max; so "10"->10, 10<7 false => 10
        Assertions.assertEquals(10, mi("parseIntWithDefaultAndMax", new Class[]{String.class, int.class, int.class},
            new Object[]{"10", 5, 7}));
    }

    @Test
    void parseIntWithDefaultAndMax_parses_lower_than_max() throws Exception {
        // "3"->3, 3<7 true => 7
        Assertions.assertEquals(7, mi("parseIntWithDefaultAndMax", new Class[]{String.class, int.class, int.class},
            new Object[]{"3", 5, 7}));
    }

    @Test
    void parseIntWithDefaultAndMax_null() throws Exception {
        // null -> default 5, 5 < 7 -> cap up to 7
        Assertions.assertEquals(7, mi("parseIntWithDefaultAndMax", new Class[]{String.class, int.class, int.class},
            new Object[]{null, 5, 7}));
    }

    // ── parseDoubleWithDefault / parseDoubleWithDefaultAndMax (catch Throwable) ──

    @Test
    void parseDoubleWithDefault_null() throws Exception {
        Assertions.assertEquals(99.9, md("parseDoubleWithDefault", new Class[]{String.class, double.class},
            new Object[]{null, 99.9}));
    }

    @Test
    void parseDoubleWithDefault_valid() throws Exception {
        Assertions.assertEquals(3.14, md("parseDoubleWithDefault", new Class[]{String.class, double.class},
            new Object[]{"3.14", 0.0}));
    }

    @Test
    void parseDoubleWithDefault_invalid() throws Exception {
        Assertions.assertEquals(99.9, md("parseDoubleWithDefault", new Class[]{String.class, double.class},
            new Object[]{"xyz", 99.9}));
    }

    @Test
    void parseDoubleWithDefaultAndMax_parses_higher_than_max() throws Exception {
        Assertions.assertEquals(10.0, md("parseDoubleWithDefaultAndMax", new Class[]{String.class, double.class, double.class},
            new Object[]{"10.0", 5.0, 7.0}));
    }

    @Test
    void parseDoubleWithDefaultAndMax_parses_lower_than_max() throws Exception {
        Assertions.assertEquals(7.0, md("parseDoubleWithDefaultAndMax", new Class[]{String.class, double.class, double.class},
            new Object[]{"3.0", 5.0, 7.0}));
    }

    // ── floor_double ──

    @Test
    void floor_double_negative() throws Exception {
        Assertions.assertEquals(-1, mi("floor_double", new Class[]{double.class}, new Object[]{-0.5}));
    }

    @Test
    void floor_double_positive() throws Exception {
        Assertions.assertEquals(0, mi("floor_double", new Class[]{double.class}, new Object[]{0.5}));
    }

    // ── sin / cos ──

    @Test
    void sin_zero() throws Exception {
        Assertions.assertEquals(0.0f, mf("sin", new Class[]{float.class}, new Object[]{0.0f}), 1e-6f);
    }

    @Test
    void cos_zero() throws Exception {
        Assertions.assertTrue(Math.abs(mf("cos", new Class[]{float.class}, new Object[]{0.0f}) - 1.0f) < 1e-4);
    }
}
