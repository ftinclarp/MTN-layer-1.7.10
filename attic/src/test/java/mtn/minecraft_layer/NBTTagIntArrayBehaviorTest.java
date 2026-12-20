package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * T1 behavior tests for NBTTagIntArray.
 *
 * Reflection-only. Expected values copied from the vanilla 1.7.10 MCP oracle
 * (mc_src/minecraft/net/minecraft/nbt/NBTTagIntArray.java).
 */
class NBTTagIntArrayBehaviorTest {

    private static final String FQN = "mtn.minecraft_layer.net.minecraft.nbt.NBTTagIntArray";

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

    private static Object newTag(Class<?> c, int[] value) throws Exception {
        return c.getConstructor(int[].class).newInstance(value);
    }

    private static int[] raw(Class<?> c, Object tag) throws Exception {
        return (int[]) invoke(c.getMethod("func_150302_c"), tag);
    }

    // ── T1-a: oracle-independent-of-subclass ──

    @Test
    void getIdAlwaysEleven() throws Exception {
        // oracle: return (byte)11
        Class<?> c = cls(FQN);
        Assertions.assertEquals((byte) 11, invoke(c.getMethod("getId"), newTag(c, new int[0])));
        Assertions.assertEquals((byte) 11, invoke(c.getMethod("getId"), newTag(c, new int[]{1})));
    }

    @Test
    void toStringOfFreshTagIsEmptyBrackets() throws Exception {
        // oracle: "[" + sum(v + ",") + "]" -> "[]" for empty
        Class<?> c = cls(FQN);
        Assertions.assertEquals("[]", invoke(c.getMethod("toString"), newTag(c, new int[0])));
    }

    @Test
    void toStringConcatenatesCommaAfterEachValue() throws Exception {
        // oracle: every value followed by ',' (trailing comma, no spaces)
        Class<?> c = cls(FQN);
        Method m = c.getMethod("toString");
        Assertions.assertEquals("[1,2,3,]", invoke(m, newTag(c, new int[]{1, 2, 3})));
        Assertions.assertEquals("[5,]", invoke(m, newTag(c, new int[]{5})));
        Assertions.assertEquals("[1,-1,0,]", invoke(m, newTag(c, new int[]{1, -1, 0})));
    }

    @Test
    void rawDataAccessorReturnsStoredArray() throws Exception {
        // oracle func_150302_c: return intArray
        Class<?> c = cls(FQN);
        int[] src = {1, 2, -3};
        Assertions.assertArrayEquals(src, raw(c, newTag(c, src)));
    }

    // ── T1-b: factory / cross-class shape ──

    @Test
    void copyDeepCopiesArray() throws Exception {
        Class<?> c = cls(FQN);
        Object tag = newTag(c, new int[]{1, 2, 3});
        Object copyOf = invoke(c.getMethod("copy"), tag);
        Assertions.assertEquals(c.getName(), copyOf.getClass().getName());
        Assertions.assertNotSame(raw(c, tag), raw(c, copyOf), "copy must allocate a new array");
        Assertions.assertArrayEquals(new int[]{1, 2, 3}, raw(c, copyOf));
    }

    @Test
    void equalsIsContentSensitive() throws Exception {
        Class<?> c = cls(FQN);
        Method equals = c.getMethod("equals", Object.class);
        Assertions.assertTrue((Boolean) invoke(equals,
            newTag(c, new int[]{1, 2}), newTag(c, new int[]{1, 2})));
        Assertions.assertFalse((Boolean) invoke(equals,
            newTag(c, new int[]{1, 2}), newTag(c, new int[]{1, 3})));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, new int[]{1}), "x"));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, new int[]{1}), (Object) null));
    }

    @Test
    void hashCodeXorsIdWithArrayHash() throws Exception {
        // oracle: super.hashCode() ^ Arrays.hashCode(intArray) == 11 ^ hash
        Class<?> c = cls(FQN);
        Method hashCode = c.getMethod("hashCode");
        for (int[] data : new int[][]{{}, {1, 2}, {1, 2, 3, -5}}) {
            Assertions.assertEquals(11 ^ Arrays.hashCode(data), invoke(hashCode, newTag(c, data)),
                "data=" + Arrays.toString(data));
        }
    }

    @Test
    void nbtFactoryIntArrayIdProducesIntArrayTag() throws Exception {
        Class<?> base = cls("mtn.minecraft_layer.net.minecraft.nbt.NBTBase");
        Method factory = base.getDeclaredMethod("func_150284_a", byte.class);
        factory.setAccessible(true);
        Object tag = factory.invoke(null, (byte) 11);
        Assertions.assertEquals(cls(FQN).getName(), tag.getClass().getName());
        Assertions.assertEquals((byte) 11, base.getMethod("getId").invoke(tag));
        Assertions.assertEquals("[]", base.getMethod("toString").invoke(tag));
    }
}
