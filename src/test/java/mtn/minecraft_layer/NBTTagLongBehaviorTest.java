package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.Method;

/**
 * T1 behavior tests for NBTTagLong.
 *
 * Reflection-only. Expected values copied from the vanilla 1.7.10 MCP oracle
 * (mc_src/minecraft/net/minecraft/nbt/NBTTagLong.java).
 */
class NBTTagLongBehaviorTest {

    private static final String FQN = "mtn.minecraft_layer.net.minecraft.nbt.NBTTagLong";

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

    private static Object newTag(Class<?> c, long value) throws Exception {
        return c.getConstructor(long.class).newInstance(value);
    }

    // ── T1-a: oracle-independent-of-subclass ──

    @Test
    void getIdAlwaysFour() throws Exception {
        // oracle: return (byte)4
        Class<?> c = cls(FQN);
        Method getId = c.getMethod("getId");
        Assertions.assertEquals((byte) 4, invoke(getId, newTag(c, 0L)));
        Assertions.assertEquals((byte) 4, invoke(getId, newTag(c, Long.MAX_VALUE)));
    }

    @Test
    void toStringOfFreshTagIs0L() throws Exception {
        // oracle: "" + data + "L" -> "0L"
        Class<?> c = cls(FQN);
        Assertions.assertEquals("0L", invoke(c.getMethod("toString"), newTag(c, 0L)));
    }

    @Test
    void toStringConcatenatesValueAndL() throws Exception {
        Class<?> c = cls(FQN);
        Method m = c.getMethod("toString");
        Assertions.assertEquals("5L", invoke(m, newTag(c, 5L)));
        Assertions.assertEquals("-3L", invoke(m, newTag(c, -3L)));
        Assertions.assertEquals("9223372036854775807L", invoke(m, newTag(c, Long.MAX_VALUE)));
    }

    @Test
    void wideningAccessorsMatchValue() throws Exception {
        Class<?> c = cls(FQN);
        Object tag = newTag(c, 1234567890123L);
        Assertions.assertEquals(1234567890123L, invoke(c.getMethod("func_150291_c"), tag));
        Assertions.assertEquals(1234567890123.0d, invoke(c.getMethod("func_150286_g"), tag));
        Assertions.assertEquals(1234567890123.0f, invoke(c.getMethod("func_150288_h"), tag));
    }

    @Test
    void narrowingAccessorsMaskLowBits() throws Exception {
        // oracle: int = (int)(data & -1L); short = (short)(int)(data & 65535L); byte = (byte)(int)(data & 255L)
        Class<?> c = cls(FQN);
        long v = 0x12345L;                 // 74565: &0xFFFF = 0x2345 = 9029; &0xFF = 0x45 = 69
        Assertions.assertEquals(74565, invoke(c.getMethod("func_150287_d"), newTag(c, v)));
        Assertions.assertEquals((short) 9029, invoke(c.getMethod("func_150289_e"), newTag(c, v)));
        Assertions.assertEquals((byte) 69, invoke(c.getMethod("func_150290_f"), newTag(c, v)));
        // low word only when high bits set
        long big = 0x1_0000_0005L;        // low 32 bits = 5
        Assertions.assertEquals(5, invoke(c.getMethod("func_150287_d"), newTag(c, big)));
    }

    // ── T1-b: factory / cross-class shape ──

    @Test
    void copyReturnsIndependentEqualLongTag() throws Exception {
        Class<?> c = cls(FQN);
        Object tag = newTag(c, 42L);
        Object copyOf = invoke(c.getMethod("copy"), tag);
        Assertions.assertEquals(c.getName(), copyOf.getClass().getName());
        Assertions.assertNotSame(tag, copyOf);
        Assertions.assertEquals(42L, invoke(c.getMethod("func_150291_c"), copyOf));
        Assertions.assertEquals("42L", invoke(c.getMethod("toString"), copyOf));
    }

    @Test
    void equalsIsValueSensitiveOnSameId() throws Exception {
        Class<?> c = cls(FQN);
        Method equals = c.getMethod("equals", Object.class);
        Assertions.assertTrue((Boolean) invoke(equals, newTag(c, 5L), newTag(c, 5L)));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, 5L), newTag(c, 6L)));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, 5L), "a string"));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, 5L), (Object) null));
    }

    @Test
    void hashCodeMixesHighAndLowWordsWithId() throws Exception {
        // oracle: 4 ^ (int)(data ^ data >>> 32)
        Class<?> c = cls(FQN);
        Method hashCode = c.getMethod("hashCode");
        Assertions.assertEquals(4 ^ 5, invoke(hashCode, newTag(c, 5L)));            // 4^5 = 1
        long v = 0x1_0000_0005L;                                                    // low=5, high=1 -> 5^1=4 -> 4^4=0
        Assertions.assertEquals(0, invoke(hashCode, newTag(c, v)));
    }

    @Test
    void nbtFactoryLongIdProducesLongTag() throws Exception {
        Class<?> base = cls("mtn.minecraft_layer.net.minecraft.nbt.NBTBase");
        Method factory = base.getDeclaredMethod("func_150284_a", byte.class);
        factory.setAccessible(true);
        Object tag = factory.invoke(null, (byte) 4);
        Assertions.assertEquals(cls(FQN).getName(), tag.getClass().getName());
        Assertions.assertEquals((byte) 4, base.getMethod("getId").invoke(tag));
        Assertions.assertEquals("0L", base.getMethod("toString").invoke(tag));
    }
}
