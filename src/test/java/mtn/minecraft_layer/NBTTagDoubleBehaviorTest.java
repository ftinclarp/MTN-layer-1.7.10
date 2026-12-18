package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.Method;

/**
 * T1 behavior tests for NBTTagDouble.
 *
 * Reflection-only. Expected values copied from the vanilla 1.7.10 MCP oracle
 * (mc_src/minecraft/net/minecraft/nbt/NBTTagDouble.java).
 */
class NBTTagDoubleBehaviorTest {

    private static final String FQN = "mtn.minecraft_layer.net.minecraft.nbt.NBTTagDouble";

    private static Class<?> cls(String fqn) {
        try {
            return Class.forName(fqn);
        } catch (ClassNotFoundException e) {
            throw new AssertionFailedError(fqn + " absent: " + e.getMessage());
        }
    }

    private static Object invoke(Method m, Object target, Object... args) throws Exception {
        return m.invoke(target, args);
    }

    private static Object newTag(Class<?> c, double value) throws Exception {
        return c.getConstructor(double.class).newInstance(value);
    }

    // ── T1-a: oracle-independent-of-subclass ──

    @Test
    void getIdAlwaysSix() throws Exception {
        // oracle: return (byte)6
        Class<?> c = cls(FQN);
        Assertions.assertEquals((byte) 6, invoke(c.getMethod("getId"), newTag(c, 0.0d)));
        Assertions.assertEquals((byte) 6, invoke(c.getMethod("getId"), newTag(c, 3.14d)));
    }

    @Test
    void toStringOfFreshTagIs0_0d() throws Exception {
        // oracle: "" + data + "d" with data == 0.0d -> "0.0d"
        Class<?> c = cls(FQN);
        Assertions.assertEquals("0.0d", invoke(c.getMethod("toString"), newTag(c, 0.0d)));
    }

    @Test
    void toStringConcatenatesValueAndD() throws Exception {
        Class<?> c = cls(FQN);
        Method m = c.getMethod("toString");
        Assertions.assertEquals("5.5d", invoke(m, newTag(c, 5.5d)));
        Assertions.assertEquals("-3.25d", invoke(m, newTag(c, -3.25d)));
        Assertions.assertEquals("1.0d", invoke(m, newTag(c, 1.0d)));
    }

    @Test
    void longAccessorFloorsValue() throws Exception {
        // oracle: (long)Math.floor(data) — FLOOR, not truncation (differs from float tag)
        Class<?> c = cls(FQN);
        Assertions.assertEquals(5L, invoke(c.getMethod("func_150291_c"), newTag(c, 5.5d)));
        Assertions.assertEquals(-4L, invoke(c.getMethod("func_150291_c"), newTag(c, -3.25d)));
    }

    @Test
    void intAccessorFloorsValue() throws Exception {
        // oracle: MathHelper.floor_double(data)
        Class<?> c = cls(FQN);
        Assertions.assertEquals(5, invoke(c.getMethod("func_150287_d"), newTag(c, 5.5d)));
        Assertions.assertEquals(-4, invoke(c.getMethod("func_150287_d"), newTag(c, -3.25d)));
        Assertions.assertEquals(3, invoke(c.getMethod("func_150287_d"), newTag(c, 3.0d)));
    }

    @Test
    void shortByteAccessorsFloorThenMask() throws Exception {
        // oracle: (short)(floor & 65535), (byte)(floor & 255)
        Class<?> c = cls(FQN);
        Assertions.assertEquals((short) 300, invoke(c.getMethod("func_150289_e"), newTag(c, 300.9d)));
        Assertions.assertEquals((short) 4464, invoke(c.getMethod("func_150289_e"), newTag(c, 70000.9d)));
        Assertions.assertEquals((byte) 112, invoke(c.getMethod("func_150290_f"), newTag(c, 70000.9d)));
    }

    @Test
    void doubleAndFloatAccessorsMatchValue() throws Exception {
        Class<?> c = cls(FQN);
        Object tag = newTag(c, 2.5d);
        Assertions.assertEquals(2.5d, invoke(c.getMethod("func_150286_g"), tag));
        Assertions.assertEquals(2.5f, invoke(c.getMethod("func_150288_h"), tag));
    }

    // ── T1-b: factory / cross-class shape ──

    @Test
    void copyReturnsIndependentEqualDoubleTag() throws Exception {
        Class<?> c = cls(FQN);
        Object tag = newTag(c, 42.5d);
        Object copyOf = invoke(c.getMethod("copy"), tag);
        Assertions.assertEquals(c.getName(), copyOf.getClass().getName());
        Assertions.assertNotSame(tag, copyOf);
        Assertions.assertEquals(42.5d, invoke(c.getMethod("func_150286_g"), copyOf));
    }

    @Test
    void equalsIsValueSensitiveOnSameId() throws Exception {
        Class<?> c = cls(FQN);
        Method equals = c.getMethod("equals", Object.class);
        Assertions.assertTrue((Boolean) invoke(equals, newTag(c, 5.5d), newTag(c, 5.5d)));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, 5.5d), newTag(c, 5.6d)));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, 5.5d), "a string"));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, 5.5d), (Object) null));
    }

    @Test
    void hashCodeMixesDoubleBitsWithId() throws Exception {
        // oracle: 6 ^ (int)(bits ^ bits >>> 32) where bits = Double.doubleToLongBits(data)
        Class<?> c = cls(FQN);
        Method hashCode = c.getMethod("hashCode");
        for (double v : new double[]{0.0d, 1.5d, -2.25d, 123.456d}) {
            long bits = Double.doubleToLongBits(v);
            int expected = 6 ^ (int) (bits ^ (bits >>> 32));
            Assertions.assertEquals(expected, invoke(hashCode, newTag(c, v)), "data=" + v);
        }
    }

    @Test
    void nbtFactoryDoubleIdProducesDoubleTag() throws Exception {
        Class<?> base = cls("mtn.minecraft_layer.net.minecraft.nbt.NBTBase");
        Method factory = base.getDeclaredMethod("func_150284_a", byte.class);
        factory.setAccessible(true);
        Object tag = factory.invoke(null, (byte) 6);
        Assertions.assertEquals(cls(FQN).getName(), tag.getClass().getName());
        Assertions.assertEquals((byte) 6, base.getMethod("getId").invoke(tag));
        Assertions.assertEquals("0.0d", base.getMethod("toString").invoke(tag));
    }
}
