package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import mtn.minecraft_layer.net.minecraft.util.MathHelper;

class MathHelperBehaviorTest {

    // ── func_154353_e (oracle: (int)(x >= 0 ? x : -x + 1.0)) ──

    @Test
    void func_154353_e_positive() {
        Assertions.assertEquals(1, MathHelper.func_154353_e(1.5));
    }

    @Test
    void func_154353_e_negative() {
        // -(-1.5) + 1.0 = 2.5 -> (int)2.5 = 2
        Assertions.assertEquals(2, MathHelper.func_154353_e(-1.5));
    }

    @Test
    void func_154353_e_zero() {
        Assertions.assertEquals(0, MathHelper.func_154353_e(0.0));
    }

    // ── bucketInt (oracle returns bucket INDEX, not bucket-aligned position) ──

    @Test
    void bucketInt_positive() {
        // 5 / 3 = 1
        Assertions.assertEquals(1, MathHelper.bucketInt(5, 3));
    }

    @Test
    void bucketInt_negative() {
        // -((-5 - 1) / 3) - 1 = -(6/3) - 1 = -2 - 1 = ... wait
        // Actually: -((5 - 1) / 3) - 1 = -(4/3) - 1 = -1 - 1 = -2
        Assertions.assertEquals(-2, MathHelper.bucketInt(-5, 3));
    }

    @Test
    void bucketInt_zero() {
        Assertions.assertEquals(0, MathHelper.bucketInt(0, 3));
    }

    // ── calculateLogBaseTwo (oracle DeBruijn with 125613361L >> 27) ──

    @Test
    void calculateLogBaseTwo_one() {
        Assertions.assertEquals(0, MathHelper.calculateLogBaseTwo(1));
    }

    @Test
    void calculateLogBaseTwo_two() {
        Assertions.assertEquals(1, MathHelper.calculateLogBaseTwo(2));
    }

    @Test
    void calculateLogBaseTwo_four() {
        Assertions.assertEquals(2, MathHelper.calculateLogBaseTwo(4));
    }

    @Test
    void calculateLogBaseTwo_five() {
        // not power of two, roundUp -> 8, log(8) = 3, subtract 1 => 2
        Assertions.assertEquals(2, MathHelper.calculateLogBaseTwo(5));
    }

    @Test
    void calculateLogBaseTwo_eight() {
        Assertions.assertEquals(3, MathHelper.calculateLogBaseTwo(8));
    }

    @Test
    void calculateLogBaseTwo_sixteen() {
        Assertions.assertEquals(4, MathHelper.calculateLogBaseTwo(16));
    }

    // ── func_154354_b (oracle: guard 0, negate bucket for negative value) ──

    @Test
    void func_154354_b_zero_multiple() {
        Assertions.assertEquals(0, MathHelper.func_154354_b(5, 0));
    }

    @Test
    void func_154354_b_negative_value() {
        // value=-5, multiple=3 -> multiple becomes -3. r=-5%-3=-2. return -5+(-3)-(-2)=-6
        Assertions.assertEquals(-6, MathHelper.func_154354_b(-5, 3));
    }

    @Test
    void func_154354_b_positive_remainder() {
        // 5%3=2, return 5+3-2=6
        Assertions.assertEquals(6, MathHelper.func_154354_b(5, 3));
    }

    @Test
    void func_154354_b_exact_multiple() {
        Assertions.assertEquals(6, MathHelper.func_154354_b(6, 3));
    }

    // ── denormalizeClamp (oracle: linear interpolation) ──

    @Test
    void denormalizeClamp_linear() {
        // value=0, min=100, scale=0.5: 0 + (100 - 0) * 0.5 = 50.0
        Assertions.assertEquals(50.0, MathHelper.denormalizeClamp(0, 100, 0.5));
    }

    @Test
    void denormalizeClamp_below_zero() {
        // scale=-0.1 < 0: return value=0
        Assertions.assertEquals(0, MathHelper.denormalizeClamp(0, 100, -0.1));
    }

    @Test
    void denormalizeClamp_above_one() {
        // scale=1.5 > 1: return min=100
        Assertions.assertEquals(100, MathHelper.denormalizeClamp(0, 100, 1.5));
    }

    // ── parseIntWithDefault / parseIntWithDefaultAndMax (catch Throwable) ──

    @Test
    void parseIntWithDefault_null() {
        Assertions.assertEquals(42, MathHelper.parseIntWithDefault(null, 42));
    }

    @Test
    void parseIntWithDefault_valid() {
        Assertions.assertEquals(7, MathHelper.parseIntWithDefault("7", 42));
    }

    @Test
    void parseIntWithDefault_invalid() {
        Assertions.assertEquals(42, MathHelper.parseIntWithDefault("abc", 42));
    }

    @Test
    void parseIntWithDefaultAndMax_parses_higher_than_max() {
        // oracle: if (var3 < max) var3 = max; so "10"->10, 10<7 false => 10
        Assertions.assertEquals(10, MathHelper.parseIntWithDefaultAndMax("10", 5, 7));
    }

    @Test
    void parseIntWithDefaultAndMax_parses_lower_than_max() {
        // "3"->3, 3<7 true => 7
        Assertions.assertEquals(7, MathHelper.parseIntWithDefaultAndMax("3", 5, 7));
    }

    @Test
    void parseIntWithDefaultAndMax_null() {
        // null -> default 5, 5 < 7 -> cap up to 7
        Assertions.assertEquals(7, MathHelper.parseIntWithDefaultAndMax(null, 5, 7));
    }

    // ── parseDoubleWithDefault / parseDoubleWithDefaultAndMax (catch Throwable) ──

    @Test
    void parseDoubleWithDefault_null() {
        Assertions.assertEquals(99.9, MathHelper.parseDoubleWithDefault(null, 99.9));
    }

    @Test
    void parseDoubleWithDefault_valid() {
        Assertions.assertEquals(3.14, MathHelper.parseDoubleWithDefault("3.14", 0.0));
    }

    @Test
    void parseDoubleWithDefault_invalid() {
        Assertions.assertEquals(99.9, MathHelper.parseDoubleWithDefault("xyz", 99.9));
    }

    @Test
    void parseDoubleWithDefaultAndMax_parses_higher_than_max() {
        Assertions.assertEquals(10.0, MathHelper.parseDoubleWithDefaultAndMax("10.0", 5.0, 7.0));
    }

    @Test
    void parseDoubleWithDefaultAndMax_parses_lower_than_max() {
        Assertions.assertEquals(7.0, MathHelper.parseDoubleWithDefaultAndMax("3.0", 5.0, 7.0));
    }

    // ── floor_double ──

    @Test
    void floor_double_negative() {
        Assertions.assertEquals(-1, MathHelper.floor_double(-0.5));
    }

    @Test
    void floor_double_positive() {
        Assertions.assertEquals(0, MathHelper.floor_double(0.5));
    }

    // ── sin / cos ──

    @Test
    void sin_zero() {
        Assertions.assertEquals(0.0f, MathHelper.sin(0.0f), 1e-6);
    }

    @Test
    void cos_zero() {
        Assertions.assertTrue(Math.abs(MathHelper.cos(0.0f) - 1.0f) < 1e-4);
    }
}
