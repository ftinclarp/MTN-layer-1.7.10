package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.Method;

/**
 * T1 behavior tests for NBTTagByte.
 *
 * Reflection-only: no compile-time reference to the implementation type.
 * Expected values copied from the vanilla 1.7.10 MCP oracle
 * (mc_src/minecraft/net/minecraft/nbt/NBTTagByte.java).
 */
class NBTTagByteBehaviorTest {

    private static final String FQN = "mtn.minecraft_layer.net.minecraft.nbt.NBTTagByte";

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

    private static Object newTag(Class<?> c, byte value) throws Exception {
        return c.getConstructor(byte.class).newInstance(value);
    }

    // ── T1-a: oracle-independent-of-subclass ──

    @Test
    void getIdAlwaysOne() throws Exception {
        // oracle: return (byte)1
        Class<?> c = cls(FQN);
        Method getId = c.getMethod("getId");
        Assertions.assertEquals((byte) 1, invoke(getId, newTag(c, (byte) 0)));
        Assertions.assertEquals((byte) 1, invoke(getId, newTag(c, (byte) 127)));
        Assertions.assertEquals((byte) 1, invoke(getId, newTag(c, (byte) -128)));
    }

    @Test
    void toStringOfFreshTagIs0b() throws Exception {
        // oracle: "" + data + "b" with data == 0 -> "0b" (NOT the type name)
        Class<?> c = cls(FQN);
        Method toString = c.getMethod("toString");
        Assertions.assertEquals("0b", invoke(toString, newTag(c, (byte) 0)));
    }

    @Test
    void toStringConcatenatesValueAndB() throws Exception {
        // oracle: "" + data + "b"
        Class<?> c = cls(FQN);
        Method toString = c.getMethod("toString");
        Assertions.assertEquals("5b", invoke(toString, newTag(c, (byte) 5)));
        Assertions.assertEquals("-3b", invoke(toString, newTag(c, (byte) -3)));
        Assertions.assertEquals("127b", invoke(toString, newTag(c, (byte) 127)));
        Assertions.assertEquals("-128b", invoke(toString, newTag(c, (byte) -128)));
    }

    @Test
    void primitiveWideningAccessorsMatchValue() throws Exception {
        // oracle widening: long, int, short, byte, double, float
        Class<?> c = cls(FQN);
        Object tag = newTag(c, (byte) 5);
        Assertions.assertEquals(5L, invoke(c.getMethod("func_150291_c"), tag));
        Assertions.assertEquals(5, invoke(c.getMethod("func_150287_d"), tag));
        Assertions.assertEquals((short) 5, invoke(c.getMethod("func_150289_e"), tag));
        Assertions.assertEquals((byte) 5, invoke(c.getMethod("func_150290_f"), tag));
        Assertions.assertEquals(5.0d, invoke(c.getMethod("func_150286_g"), tag));
        Assertions.assertEquals(5.0f, invoke(c.getMethod("func_150288_h"), tag));
    }

    // ── T1-b: factory / cross-class shape ──

    @Test
    void copyReturnsIndependentEqualByteTag() throws Exception {
        // oracle: return new NBTTagByte(this.data)
        Class<?> c = cls(FQN);
        Object tag = newTag(c, (byte) 42);
        Method copy = c.getMethod("copy");
        Object copyOf = invoke(copy, tag);
        Assertions.assertEquals(c.getName(), copyOf.getClass().getName(), "copy's class");
        Assertions.assertNotSame(tag, copyOf, "copy must be a new instance");
        Assertions.assertEquals((byte) 42, invoke(c.getMethod("func_150290_f"), copyOf));
        Assertions.assertEquals("42b", invoke(c.getMethod("toString"), copyOf));
    }

    @Test
    void equalsIsValueSensitiveOnSameId() throws Exception {
        // oracle: super.equals(id match) && data == other.data
        Class<?> c = cls(FQN);
        Method equals = c.getMethod("equals", Object.class);
        Assertions.assertTrue((Boolean) invoke(equals, newTag(c, (byte) 5), newTag(c, (byte) 5)));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, (byte) 5), newTag(c, (byte) 6)));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, (byte) 5), "a string"));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, (byte) 5), (Object) null));
    }

    @Test
    void hashCodeXorsIdWithValue() throws Exception {
        // oracle: super.hashCode() ^ data == getId() ^ data == 1 ^ data
        Class<?> c = cls(FQN);
        Method hashCode = c.getMethod("hashCode");
        Assertions.assertEquals(1 ^ 5, invoke(hashCode, newTag(c, (byte) 5)));
        Assertions.assertEquals(1 ^ 6, invoke(hashCode, newTag(c, (byte) 6)));
        Assertions.assertEquals(1 ^ 0, invoke(hashCode, newTag(c, (byte) 0)));
    }

    @Test
    void nbtFactoryByteIdProducesByteTag() throws Exception {
        // cross-class: NBTBase.func_150284_a((byte)1) -> new NBTTagByte()
        Class<?> base = cls("mtn.minecraft_layer.net.minecraft.nbt.NBTBase");
        Method factory = base.getDeclaredMethod("func_150284_a", byte.class);
        factory.setAccessible(true);
        Object tag = factory.invoke(null, (byte) 1);
        Assertions.assertEquals(cls(FQN).getName(), tag.getClass().getName());
        Assertions.assertEquals((byte) 1, base.getMethod("getId").invoke(tag));
        // fresh tag (default ctor) has data 0 -> "0b"
        Assertions.assertEquals("0b", base.getMethod("toString").invoke(tag));
    }
}
