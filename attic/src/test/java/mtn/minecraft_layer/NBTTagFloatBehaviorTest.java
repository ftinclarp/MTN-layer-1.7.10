package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.Method;

/**
 * T1 behavior tests for NBTTagFloat.
 *
 * Reflection-only. Expected values copied from the vanilla 1.7.10 MCP oracle
 * (mc_src/minecraft/net/minecraft/nbt/NBTTagFloat.java).
 */
class NBTTagFloatBehaviorTest {

    private static final String FQN = "mtn.minecraft_layer.net.minecraft.nbt.NBTTagFloat";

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

    private static Object newTag(Class<?> c, float value) throws Exception {
        return c.getConstructor(float.class).newInstance(value);
    }

    // ── T1-a: oracle-independent-of-subclass ──

    @Test
    void getIdAlwaysFive() throws Exception {
        // oracle: return (byte)5
        Class<?> c = cls(FQN);
        Assertions.assertEquals((byte) 5, invoke(c.getMethod("getId"), newTag(c, 0.0f)));
        Assertions.assertEquals((byte) 5, invoke(c.getMethod("getId"), newTag(c, 3.14f)));
    }

    @Test
    void toStringOfFreshTagIs0_0f() throws Exception {
        // oracle: "" + data + "f" with data == 0.0f -> "0.0f"
        Class<?> c = cls(FQN);
        Assertions.assertEquals("0.0f", invoke(c.getMethod("toString"), newTag(c, 0.0f)));
    }

    @Test
    void toStringConcatenatesValueAndF() throws Exception {
        Class<?> c = cls(FQN);
        Method m = c.getMethod("toString");
        Assertions.assertEquals("5.5f", invoke(m, newTag(c, 5.5f)));
        Assertions.assertEquals("-3.25f", invoke(m, newTag(c, -3.25f)));
        Assertions.assertEquals("1.0f", invoke(m, newTag(c, 1.0f)));
    }

    @Test
    void intAccessorFloorsValue() throws Exception {
        // oracle: MathHelper.floor_float(data) — floor, not truncation
        Class<?> c = cls(FQN);
        Assertions.assertEquals(5, invoke(c.getMethod("func_150287_d"), newTag(c, 5.5f)));
        Assertions.assertEquals(-4, invoke(c.getMethod("func_150287_d"), newTag(c, -3.25f)));
        Assertions.assertEquals(3, invoke(c.getMethod("func_150287_d"), newTag(c, 3.0f)));
    }

    @Test
    void longAccessorTruncatesTowardZero() throws Exception {
        // oracle: (long)data — truncation
        Class<?> c = cls(FQN);
        Assertions.assertEquals(5L, invoke(c.getMethod("func_150291_c"), newTag(c, 5.5f)));
        Assertions.assertEquals(-3L, invoke(c.getMethod("func_150291_c"), newTag(c, -3.25f)));
    }

    @Test
    void shortByteAccessorsFloorThenMask() throws Exception {
        // oracle: (short)(floor & 65535), (byte)(floor & 255)
        Class<?> c = cls(FQN);
        Assertions.assertEquals((short) 300, invoke(c.getMethod("func_150289_e"), newTag(c, 300.9f)));
        Assertions.assertEquals((short) 4464, invoke(c.getMethod("func_150289_e"), newTag(c, 70000.9f)));
        Assertions.assertEquals((byte) 112, invoke(c.getMethod("func_150290_f"), newTag(c, 70000.9f)));
        Assertions.assertEquals((byte) 3, invoke(c.getMethod("func_150290_f"), newTag(c, 3.99f)));
    }

    @Test
    void doubleAndFloatAccessorsMatchValue() throws Exception {
        Class<?> c = cls(FQN);
        Object tag = newTag(c, 2.5f);
        Assertions.assertEquals(2.5d, invoke(c.getMethod("func_150286_g"), tag));
        Assertions.assertEquals(2.5f, invoke(c.getMethod("func_150288_h"), tag));
    }

    // ── T1-b: factory / cross-class shape ──

    @Test
    void copyReturnsIndependentEqualFloatTag() throws Exception {
        Class<?> c = cls(FQN);
        Object tag = newTag(c, 42.5f);
        Object copyOf = invoke(c.getMethod("copy"), tag);
        Assertions.assertEquals(c.getName(), copyOf.getClass().getName());
        Assertions.assertNotSame(tag, copyOf);
        Assertions.assertEquals(42.5f, invoke(c.getMethod("func_150288_h"), copyOf));
    }

    @Test
    void equalsIsValueSensitiveOnSameId() throws Exception {
        Class<?> c = cls(FQN);
        Method equals = c.getMethod("equals", Object.class);
        Assertions.assertTrue((Boolean) invoke(equals, newTag(c, 5.5f), newTag(c, 5.5f)));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, 5.5f), newTag(c, 5.6f)));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, 5.5f), "a string"));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, 5.5f), (Object) null));
    }

    @Test
    void hashCodeXorsIdWithFloatToIntBits() throws Exception {
        // oracle: super.hashCode() ^ Float.floatToIntBits(data) == 5 ^ bits
        Class<?> c = cls(FQN);
        Method hashCode = c.getMethod("hashCode");
        Assertions.assertEquals(5 ^ Float.floatToIntBits(0.0f), invoke(hashCode, newTag(c, 0.0f)));
        Assertions.assertEquals(5 ^ Float.floatToIntBits(1.5f), invoke(hashCode, newTag(c, 1.5f)));
        Assertions.assertEquals(5 ^ Float.floatToIntBits(-2.25f), invoke(hashCode, newTag(c, -2.25f)));
    }

    @Test
    void nbtFactoryFloatIdProducesFloatTag() throws Exception {
        Class<?> base = cls("mtn.minecraft_layer.net.minecraft.nbt.NBTBase");
        Method factory = base.getDeclaredMethod("func_150284_a", byte.class);
        factory.setAccessible(true);
        Object tag = factory.invoke(null, (byte) 5);
        Assertions.assertEquals(cls(FQN).getName(), tag.getClass().getName());
        Assertions.assertEquals((byte) 5, base.getMethod("getId").invoke(tag));
        Assertions.assertEquals("0.0f", base.getMethod("toString").invoke(tag));
    }
}
