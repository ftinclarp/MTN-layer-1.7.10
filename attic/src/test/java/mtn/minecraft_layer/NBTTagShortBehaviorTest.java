package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.Method;

/**
 * T1 behavior tests for NBTTagShort.
 *
 * Reflection-only. Expected values copied from the vanilla 1.7.10 MCP oracle
 * (mc_src/minecraft/net/minecraft/nbt/NBTTagShort.java).
 */
class NBTTagShortBehaviorTest {

    private static final String FQN = "mtn.minecraft_layer.net.minecraft.nbt.NBTTagShort";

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

    private static Object newTag(Class<?> c, short value) throws Exception {
        return c.getConstructor(short.class).newInstance(value);
    }

    // ── T1-a: oracle-independent-of-subclass ──

    @Test
    void getIdAlwaysTwo() throws Exception {
        // oracle: return (byte)2
        Class<?> c = cls(FQN);
        Method getId = c.getMethod("getId");
        Assertions.assertEquals((byte) 2, invoke(getId, newTag(c, (short) 0)));
        Assertions.assertEquals((byte) 2, invoke(getId, newTag(c, (short) 32767)));
    }

    @Test
    void toStringOfFreshTagIs0s() throws Exception {
        // oracle: "" + data + "s" with data == 0 -> "0s"
        Class<?> c = cls(FQN);
        Method m = c.getMethod("toString");
        Assertions.assertEquals("0s", invoke(m, newTag(c, (short) 0)));
    }

    @Test
    void toStringConcatenatesValueAndS() throws Exception {
        Class<?> c = cls(FQN);
        Method m = c.getMethod("toString");
        Assertions.assertEquals("5s", invoke(m, newTag(c, (short) 5)));
        Assertions.assertEquals("-3s", invoke(m, newTag(c, (short) -3)));
        Assertions.assertEquals("32767s", invoke(m, newTag(c, (short) 32767)));
    }

    @Test
    void primitiveWideningAccessorsMatchValue() throws Exception {
        Class<?> c = cls(FQN);
        Object tag = newTag(c, (short) 20000);
        Assertions.assertEquals(20000L, invoke(c.getMethod("func_150291_c"), tag));
        Assertions.assertEquals(20000, invoke(c.getMethod("func_150287_d"), tag));
        Assertions.assertEquals((short) 20000, invoke(c.getMethod("func_150289_e"), tag));
        Assertions.assertEquals(20000.0d, invoke(c.getMethod("func_150286_g"), tag));
        Assertions.assertEquals(20000.0f, invoke(c.getMethod("func_150288_h"), tag));
    }

    @Test
    void byteAccessorNarrowsToLowByte() throws Exception {
        // oracle: return (byte)(data & 255)
        Class<?> c = cls(FQN);
        Method b = c.getMethod("func_150290_f");
        Assertions.assertEquals((byte) 44, invoke(b, newTag(c, (short) 300)));  // 300 & 255 = 44
        Assertions.assertEquals((byte) 0, invoke(b, newTag(c, (short) 256)));
        Assertions.assertEquals((byte) 5, invoke(b, newTag(c, (short) 5)));
    }

    // ── T1-b: factory / cross-class shape ──

    @Test
    void copyReturnsIndependentEqualShortTag() throws Exception {
        Class<?> c = cls(FQN);
        Object tag = newTag(c, (short) 42);
        Method copy = c.getMethod("copy");
        Object copyOf = invoke(copy, tag);
        Assertions.assertEquals(c.getName(), copyOf.getClass().getName());
        Assertions.assertNotSame(tag, copyOf);
        Assertions.assertEquals((short) 42, invoke(c.getMethod("func_150289_e"), copyOf));
        Assertions.assertEquals("42s", invoke(c.getMethod("toString"), copyOf));
    }

    @Test
    void equalsIsValueSensitiveOnSameId() throws Exception {
        Class<?> c = cls(FQN);
        Method equals = c.getMethod("equals", Object.class);
        Assertions.assertTrue((Boolean) invoke(equals, newTag(c, (short) 5), newTag(c, (short) 5)));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, (short) 5), newTag(c, (short) 6)));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, (short) 5), "a string"));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, (short) 5), (Object) null));
    }

    @Test
    void hashCodeXorsIdWithValue() throws Exception {
        // oracle: super.hashCode() ^ data == getId() ^ data == 2 ^ data
        Class<?> c = cls(FQN);
        Method hashCode = c.getMethod("hashCode");
        Assertions.assertEquals(2 ^ 5, invoke(hashCode, newTag(c, (short) 5)));
        Assertions.assertEquals(2 ^ 300, invoke(hashCode, newTag(c, (short) 300)));
        Assertions.assertEquals(2 ^ 0, invoke(hashCode, newTag(c, (short) 0)));
    }

    @Test
    void nbtFactoryShortIdProducesShortTag() throws Exception {
        Class<?> base = cls("mtn.minecraft_layer.net.minecraft.nbt.NBTBase");
        Method factory = base.getDeclaredMethod("func_150284_a", byte.class);
        factory.setAccessible(true);
        Object tag = factory.invoke(null, (byte) 2);
        Assertions.assertEquals(cls(FQN).getName(), tag.getClass().getName());
        Assertions.assertEquals((byte) 2, base.getMethod("getId").invoke(tag));
        Assertions.assertEquals("0s", base.getMethod("toString").invoke(tag));
    }
}
