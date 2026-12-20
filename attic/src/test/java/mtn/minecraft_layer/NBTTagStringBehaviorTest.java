package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * T1 behavior tests for NBTTagString.
 *
 * Reflection-only. Expected values copied from the vanilla 1.7.10 MCP oracle
 * (mc_src/minecraft/net/minecraft/nbt/NBTTagString.java).
 */
class NBTTagStringBehaviorTest {

    private static final String FQN = "mtn.minecraft_layer.net.minecraft.nbt.NBTTagString";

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

    private static Object newTag(Class<?> c, String value) throws Exception {
        return c.getConstructor(String.class).newInstance(value);
    }

    // ── T1-a: oracle-independent-of-subclass ──

    @Test
    void getIdAlwaysEight() throws Exception {
        // oracle: return (byte)8
        Class<?> c = cls(FQN);
        Assertions.assertEquals((byte) 8, invoke(c.getMethod("getId"), newTag(c, "")));
        Assertions.assertEquals((byte) 8, invoke(c.getMethod("getId"), newTag(c, "hello")));
    }

    @Test
    void toStringOfFreshTagIsEmptyQuotes() throws Exception {
        // oracle: "\"" + data + "\"" with data == "" -> "\"\""
        Class<?> c = cls(FQN);
        Assertions.assertEquals("\"\"", invoke(c.getMethod("toString"), newTag(c, "")));
    }

    @Test
    void toStringQuotesTheValue() throws Exception {
        Class<?> c = cls(FQN);
        Method m = c.getMethod("toString");
        Assertions.assertEquals("\"hello\"", invoke(m, newTag(c, "hello")));
        Assertions.assertEquals("\"\"", invoke(m, newTag(c, "")));
        // embedded quote is not escaped in oracle
        Assertions.assertEquals("\"" + "a\"b" + "\"", invoke(m, newTag(c, "a\"b")));
    }

    @Test
    void rawDataAccessorReturnsStoredString() throws Exception {
        // oracle func_150285_a_: return data
        Class<?> c = cls(FQN);
        Assertions.assertEquals("hello", invoke(c.getMethod("func_150285_a_"), newTag(c, "hello")));
        Assertions.assertEquals("", invoke(c.getMethod("func_150285_a_"), newTag(c, "")));
    }

    @Test
    void stringConstructorRejectsNull() throws Exception {
        // oracle: if (p == null) throw new IllegalArgumentException("Empty string not allowed")
        Class<?> c = cls(FQN);
        Constructor<?> ctor = c.getConstructor(String.class);
        InvocationTargetException ex = Assertions.assertThrows(InvocationTargetException.class,
            () -> ctor.newInstance((String) null));
        Assertions.assertTrue(ex.getCause() instanceof IllegalArgumentException,
            "cause must be IllegalArgumentException, was " + ex.getCause());
    }

    // ── T1-b: factory / cross-class shape ──

    @Test
    void copyReturnsIndependentEqualStringTag() throws Exception {
        Class<?> c = cls(FQN);
        Object tag = newTag(c, "hello");
        Object copyOf = invoke(c.getMethod("copy"), tag);
        Assertions.assertEquals(c.getName(), copyOf.getClass().getName());
        Assertions.assertNotSame(tag, copyOf);
        Assertions.assertEquals("hello", invoke(c.getMethod("func_150285_a_"), copyOf));
    }

    @Test
    void equalsIsValueSensitiveOnSameId() throws Exception {
        Class<?> c = cls(FQN);
        Method equals = c.getMethod("equals", Object.class);
        Assertions.assertTrue((Boolean) invoke(equals, newTag(c, "a"), newTag(c, "a")));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, "a"), newTag(c, "b")));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, "a"), "a string"));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, "a"), (Object) null));
    }

    @Test
    void hashCodeXorsIdWithStringHash() throws Exception {
        // oracle: super.hashCode() ^ data.hashCode() == 8 ^ data.hashCode()
        Class<?> c = cls(FQN);
        Method hashCode = c.getMethod("hashCode");
        Assertions.assertEquals(8 ^ "".hashCode(), invoke(hashCode, newTag(c, "")));
        Assertions.assertEquals(8 ^ "hello".hashCode(), invoke(hashCode, newTag(c, "hello")));
    }

    @Test
    void nbtFactoryStringIdProducesStringTag() throws Exception {
        Class<?> base = cls("mtn.minecraft_layer.net.minecraft.nbt.NBTBase");
        Method factory = base.getDeclaredMethod("func_150284_a", byte.class);
        factory.setAccessible(true);
        Object tag = factory.invoke(null, (byte) 8);
        Assertions.assertEquals(cls(FQN).getName(), tag.getClass().getName());
        Assertions.assertEquals((byte) 8, base.getMethod("getId").invoke(tag));
        Assertions.assertEquals("\"\"", base.getMethod("toString").invoke(tag));
    }
}
