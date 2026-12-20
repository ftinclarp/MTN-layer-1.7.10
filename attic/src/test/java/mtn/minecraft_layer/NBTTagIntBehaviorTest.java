package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.Method;

/**
 * T1 behavior tests for NBTTagInt.
 *
 * Reflection-only. Expected values copied from the vanilla 1.7.10 MCP oracle
 * (mc_src/minecraft/net/minecraft/nbt/NBTTagInt.java).
 */
class NBTTagIntBehaviorTest {

    private static final String FQN = "mtn.minecraft_layer.net.minecraft.nbt.NBTTagInt";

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

    private static Object newTag(Class<?> c, int value) throws Exception {
        return c.getConstructor(int.class).newInstance(value);
    }

    // ── T1-a: oracle-independent-of-subclass ──

    @Test
    void getIdAlwaysThree() throws Exception {
        // oracle: return (byte)3
        Class<?> c = cls(FQN);
        Method getId = c.getMethod("getId");
        Assertions.assertEquals((byte) 3, invoke(getId, newTag(c, 0)));
        Assertions.assertEquals((byte) 3, invoke(getId, newTag(c, Integer.MAX_VALUE)));
    }

    @Test
    void toStringOfFreshTagIs0() throws Exception {
        // oracle: "" + data (NO suffix for ints) -> "0"
        Class<?> c = cls(FQN);
        Assertions.assertEquals("0", invoke(c.getMethod("toString"), newTag(c, 0)));
    }

    @Test
    void toStringConcatenatesValueWithoutSuffix() throws Exception {
        Class<?> c = cls(FQN);
        Method m = c.getMethod("toString");
        Assertions.assertEquals("5", invoke(m, newTag(c, 5)));
        Assertions.assertEquals("-3", invoke(m, newTag(c, -3)));
        Assertions.assertEquals("2147483647", invoke(m, newTag(c, Integer.MAX_VALUE)));
    }

    @Test
    void primitiveWideningAccessorsMatchValue() throws Exception {
        Class<?> c = cls(FQN);
        Object tag = newTag(c, 123456);
        Assertions.assertEquals(123456L, invoke(c.getMethod("func_150291_c"), tag));
        Assertions.assertEquals(123456, invoke(c.getMethod("func_150287_d"), tag));
        Assertions.assertEquals(123456.0d, invoke(c.getMethod("func_150286_g"), tag));
        Assertions.assertEquals(123456.0f, invoke(c.getMethod("func_150288_h"), tag));
    }

    @Test
    void narrowingAccessorsMaskLowBits() throws Exception {
        // oracle: short = (short)(data & 65535); byte = (byte)(data & 255)
        Class<?> c = cls(FQN);
        Method s = c.getMethod("func_150289_e");
        Method b = c.getMethod("func_150290_f");
        int v = 70000;                       // 70000 & 65535 = 4464; 70000 & 255 = 112
        Assertions.assertEquals((short) 4464, invoke(s, newTag(c, v)));
        Assertions.assertEquals((byte) 112, invoke(b, newTag(c, v)));
        Assertions.assertEquals((short) 5, invoke(s, newTag(c, 5)));
        Assertions.assertEquals((byte) 5, invoke(b, newTag(c, 5)));
    }

    // ── T1-b: factory / cross-class shape ──

    @Test
    void copyReturnsIndependentEqualIntTag() throws Exception {
        Class<?> c = cls(FQN);
        Object tag = newTag(c, 42);
        Object copyOf = invoke(c.getMethod("copy"), tag);
        Assertions.assertEquals(c.getName(), copyOf.getClass().getName());
        Assertions.assertNotSame(tag, copyOf);
        Assertions.assertEquals(42, invoke(c.getMethod("func_150287_d"), copyOf));
        Assertions.assertEquals("42", invoke(c.getMethod("toString"), copyOf));
    }

    @Test
    void equalsIsValueSensitiveOnSameId() throws Exception {
        Class<?> c = cls(FQN);
        Method equals = c.getMethod("equals", Object.class);
        Assertions.assertTrue((Boolean) invoke(equals, newTag(c, 5), newTag(c, 5)));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, 5), newTag(c, 6)));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, 5), "a string"));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, 5), (Object) null));
    }

    @Test
    void hashCodeXorsIdWithValue() throws Exception {
        // oracle: super.hashCode() ^ data == 3 ^ data
        Class<?> c = cls(FQN);
        Method hashCode = c.getMethod("hashCode");
        Assertions.assertEquals(3 ^ 5, invoke(hashCode, newTag(c, 5)));
        Assertions.assertEquals(3 ^ 70000, invoke(hashCode, newTag(c, 70000)));
    }

    @Test
    void nbtFactoryIntIdProducesIntTag() throws Exception {
        Class<?> base = cls("mtn.minecraft_layer.net.minecraft.nbt.NBTBase");
        Method factory = base.getDeclaredMethod("func_150284_a", byte.class);
        factory.setAccessible(true);
        Object tag = factory.invoke(null, (byte) 3);
        Assertions.assertEquals(cls(FQN).getName(), tag.getClass().getName());
        Assertions.assertEquals((byte) 3, base.getMethod("getId").invoke(tag));
        Assertions.assertEquals("0", base.getMethod("toString").invoke(tag));
    }
}
