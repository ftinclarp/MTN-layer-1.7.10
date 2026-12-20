package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * T1 behavior tests for NBTTagByteArray.
 *
 * Reflection-only. Expected values copied from the vanilla 1.7.10 MCP oracle
 * (mc_src/minecraft/net/minecraft/nbt/NBTTagByteArray.java).
 */
class NBTTagByteArrayBehaviorTest {

    private static final String FQN = "mtn.minecraft_layer.net.minecraft.nbt.NBTTagByteArray";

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

    private static Object newTag(Class<?> c, byte[] value) throws Exception {
        return c.getConstructor(byte[].class).newInstance(value);
    }

    private static byte[] raw(Class<?> c, Object tag) throws Exception {
        return (byte[]) invoke(c.getMethod("func_150292_c"), tag);
    }

    // ── T1-a: oracle-independent-of-subclass ──

    @Test
    void getIdAlwaysSeven() throws Exception {
        // oracle: return (byte)7
        Class<?> c = cls(FQN);
        Assertions.assertEquals((byte) 7, invoke(c.getMethod("getId"), newTag(c, new byte[0])));
        Assertions.assertEquals((byte) 7, invoke(c.getMethod("getId"), newTag(c, new byte[]{1, 2})));
    }

    @Test
    void toStringOfFreshTagIs0Bytes() throws Exception {
        // oracle: "[" + byteArray.length + " bytes]" -> "[0 bytes]"
        Class<?> c = cls(FQN);
        Assertions.assertEquals("[0 bytes]", invoke(c.getMethod("toString"), newTag(c, new byte[0])));
    }

    @Test
    void toStringReportsArrayLength() throws Exception {
        Class<?> c = cls(FQN);
        Method m = c.getMethod("toString");
        Assertions.assertEquals("[3 bytes]", invoke(m, newTag(c, new byte[]{1, 2, 3})));
        Assertions.assertEquals("[5 bytes]", invoke(m, newTag(c, new byte[5])));
    }

    @Test
    void rawDataAccessorReturnsStoredArray() throws Exception {
        // oracle func_150292_c: return byteArray
        Class<?> c = cls(FQN);
        byte[] src = {1, 2, 3, -5};
        Assertions.assertArrayEquals(src, raw(c, newTag(c, src)));
    }

    // ── T1-b: factory / cross-class shape ──

    @Test
    void copyDeepCopiesArray() throws Exception {
        Class<?> c = cls(FQN);
        byte[] src = {1, 2, 3};
        Object tag = newTag(c, src);
        Object copyOf = invoke(c.getMethod("copy"), tag);
        Assertions.assertEquals(c.getName(), copyOf.getClass().getName());
        byte[] origArr = raw(c, tag);
        byte[] copyArr = raw(c, copyOf);
        Assertions.assertNotSame(origArr, copyArr, "copy must allocate a new array (deep copy)");
        Assertions.assertArrayEquals(origArr, copyArr);
    }

    @Test
    void equalsIsContentSensitive() throws Exception {
        Class<?> c = cls(FQN);
        Method equals = c.getMethod("equals", Object.class);
        Assertions.assertTrue((Boolean) invoke(equals,
            newTag(c, new byte[]{1, 2}), newTag(c, new byte[]{1, 2})));
        Assertions.assertFalse((Boolean) invoke(equals,
            newTag(c, new byte[]{1, 2}), newTag(c, new byte[]{1, 3})));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, new byte[]{1}), "x"));
        Assertions.assertFalse((Boolean) invoke(equals, newTag(c, new byte[]{1}), (Object) null));
    }

    @Test
    void hashCodeXorsIdWithArrayHash() throws Exception {
        // oracle: super.hashCode() ^ Arrays.hashCode(byteArray) == 7 ^ hash
        Class<?> c = cls(FQN);
        Method hashCode = c.getMethod("hashCode");
        for (byte[] data : new byte[][]{{}, {1, 2}, {1, 2, 3, -5}}) {
            Assertions.assertEquals(7 ^ Arrays.hashCode(data), invoke(hashCode, newTag(c, data)),
                "data=" + Arrays.toString(data));
        }
    }

    @Test
    void nbtFactoryByteArrayIdProducesByteArrayTag() throws Exception {
        Class<?> base = cls("mtn.minecraft_layer.net.minecraft.nbt.NBTBase");
        Method factory = base.getDeclaredMethod("func_150284_a", byte.class);
        factory.setAccessible(true);
        Object tag = factory.invoke(null, (byte) 7);
        Assertions.assertEquals(cls(FQN).getName(), tag.getClass().getName());
        Assertions.assertEquals((byte) 7, base.getMethod("getId").invoke(tag));
        Assertions.assertEquals("[0 bytes]", base.getMethod("toString").invoke(tag));
    }
}
