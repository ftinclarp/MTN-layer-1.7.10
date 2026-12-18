package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.Method;
import java.util.Set;

/**
 * T1 behavior tests for NBTTagCompound.
 *
 * Reflection-only. Expected values copied from the vanilla 1.7.10 MCP oracle
 * (mc_src/minecraft/net/minecraft/nbt/NBTTagCompound.java).
 *
 * Cross-class: needs every tag type, so stays red until all exist.
 */
class NBTTagCompoundBehaviorTest {

    private static final String FQN = "mtn.minecraft_layer.net.minecraft.nbt.NBTTagCompound";
    private static final String NBT = "mtn.minecraft_layer.net.minecraft.nbt.NBTBase";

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

    private static Object newCompound(Class<?> c) throws Exception {
        return c.getConstructor().newInstance();
    }

    private static Method m(Class<?> c, String name, Class<?>... params) throws Exception {
        return c.getMethod(name, params);
    }

    private static Object newByteTag(byte v) throws Exception {
        return cls("mtn.minecraft_layer.net.minecraft.nbt.NBTTagByte").getConstructor(byte.class).newInstance(v);
    }

    // ── T1-a: oracle-independent-of-subclass ──

    @Test
    void getIdAlwaysTen() throws Exception {
        Class<?> c = cls(FQN);
        Assertions.assertEquals((byte) 10, invoke(c.getMethod("getId"), newCompound(c)));
    }

    @Test
    void toStringOfFreshTagIsBraces() throws Exception {
        // oracle: "{" + key + ":" + tag + ',' ... + "}" -> "{}" for empty
        Class<?> c = cls(FQN);
        Assertions.assertEquals("{}", invoke(c.getMethod("toString"), newCompound(c)));
    }

    @Test
    void freshCompoundHasNoTagsAndEmptyKeyset() throws Exception {
        Class<?> c = cls(FQN);
        Object tag = newCompound(c);
        Assertions.assertTrue((Boolean) invoke(c.getMethod("hasNoTags"), tag));
        Set<?> keys = (Set<?>) invoke(c.getMethod("func_150296_c"), tag);
        Assertions.assertTrue(keys.isEmpty());
    }

    @Test
    void toStringFormatsKeyColonTagComma() throws Exception {
        // oracle single entry: "{" + key + ":" + tag + ',' + "}"
        Class<?> c = cls(FQN);
        Object tag = newCompound(c);
        c.getMethod("setByte", String.class, byte.class).invoke(tag, "b", (byte) 5);
        Assertions.assertEquals("{b:5b,}", invoke(c.getMethod("toString"), tag));
    }

    // ── T1-b: cross-class compound behavior ──

    @Test
    void setGetRoundTripUpdatesKeyState() throws Exception {
        Class<?> c = cls(FQN);
        Object tag = newCompound(c);
        c.getMethod("setInteger", String.class, int.class).invoke(tag, "n", 42);
        Assertions.assertEquals(42, invoke(c.getMethod("getInteger", String.class), tag, "n"));
        Assertions.assertTrue((Boolean) invoke(c.getMethod("hasKey", String.class), tag, "n"));
        Assertions.assertEquals((byte) 3, invoke(c.getMethod("func_150299_b", String.class), tag, "n"));
        Assertions.assertFalse((Boolean) invoke(c.getMethod("hasNoTags"), tag));
    }

    @Test
    void typedSettersStoreCorrectTagTypes() throws Exception {
        Class<?> c = cls(FQN);
        Object tag = newCompound(c);
        c.getMethod("setByte", String.class, byte.class).invoke(tag, "b", (byte) 1);
        c.getMethod("setShort", String.class, short.class).invoke(tag, "s", (short) 2);
        c.getMethod("setInteger", String.class, int.class).invoke(tag, "i", 3);
        c.getMethod("setLong", String.class, long.class).invoke(tag, "l", 4L);
        c.getMethod("setFloat", String.class, float.class).invoke(tag, "f", 5.0f);
        c.getMethod("setDouble", String.class, double.class).invoke(tag, "d", 6.0d);
        c.getMethod("setString", String.class, String.class).invoke(tag, "str", "seven");
        Assertions.assertEquals((byte) 1, invoke(c.getMethod("func_150299_b", String.class), tag, "b"));
        Assertions.assertEquals((byte) 2, invoke(c.getMethod("func_150299_b", String.class), tag, "s"));
        Assertions.assertEquals((byte) 3, invoke(c.getMethod("func_150299_b", String.class), tag, "i"));
        Assertions.assertEquals((byte) 4, invoke(c.getMethod("func_150299_b", String.class), tag, "l"));
        Assertions.assertEquals((byte) 5, invoke(c.getMethod("func_150299_b", String.class), tag, "f"));
        Assertions.assertEquals((byte) 6, invoke(c.getMethod("func_150299_b", String.class), tag, "d"));
        Assertions.assertEquals((byte) 8, invoke(c.getMethod("func_150299_b", String.class), tag, "str"));
        Assertions.assertEquals(1, invoke(c.getMethod("getByte", String.class), tag, "b"));
        Assertions.assertEquals((short) 2, invoke(c.getMethod("getShort", String.class), tag, "s"));
        Assertions.assertEquals(3, invoke(c.getMethod("getInteger", String.class), tag, "i"));
        Assertions.assertEquals(4L, invoke(c.getMethod("getLong", String.class), tag, "l"));
        Assertions.assertEquals(5.0f, invoke(c.getMethod("getFloat", String.class), tag, "f"));
        Assertions.assertEquals(6.0d, invoke(c.getMethod("getDouble", String.class), tag, "d"));
        Assertions.assertEquals("seven", invoke(c.getMethod("getString", String.class), tag, "str"));
    }

    @Test
    void gettersDefaultToZeroWhenMissing() throws Exception {
        Class<?> c = cls(FQN);
        Object tag = newCompound(c);
        Assertions.assertEquals((byte) 0, invoke(c.getMethod("getByte", String.class), tag, "x"));
        Assertions.assertEquals((short) 0, invoke(c.getMethod("getShort", String.class), tag, "x"));
        Assertions.assertEquals(0, invoke(c.getMethod("getInteger", String.class), tag, "x"));
        Assertions.assertEquals(0L, invoke(c.getMethod("getLong", String.class), tag, "x"));
        Assertions.assertEquals(0.0f, invoke(c.getMethod("getFloat", String.class), tag, "x"));
        Assertions.assertEquals(0.0d, invoke(c.getMethod("getDouble", String.class), tag, "x"));
        Assertions.assertEquals("", invoke(c.getMethod("getString", String.class), tag, "x"));
        Assertions.assertEquals((byte) 0, invoke(c.getMethod("func_150299_b", String.class), tag, "x"));
        Assertions.assertFalse((Boolean) invoke(c.getMethod("hasKey", String.class), tag, "x"));
    }

    @Test
    void getStringOnNonStringTagFallsBackToToString() throws Exception {
        // oracle: tag.func_150285_a_() where plain tags delegate to toString()
        Class<?> c = cls(FQN);
        Object tag = newCompound(c);
        c.getMethod("setByte", String.class, byte.class).invoke(tag, "b", (byte) 5);
        Assertions.assertEquals("5b", invoke(c.getMethod("getString", String.class), tag, "b"));
    }

    @Test
    void setBooleanStoresByteAndGetBooleanReadsIt() throws Exception {
        Class<?> c = cls(FQN);
        Object tag = newCompound(c);
        c.getMethod("setBoolean", String.class, boolean.class).invoke(tag, "t", true);
        c.getMethod("setBoolean", String.class, boolean.class).invoke(tag, "f", false);
        Assertions.assertEquals((byte) 1, invoke(c.getMethod("getByte", String.class), tag, "t"));
        Assertions.assertEquals((byte) 0, invoke(c.getMethod("getByte", String.class), tag, "f"));
        Assertions.assertTrue((Boolean) invoke(c.getMethod("getBoolean", String.class), tag, "t"));
        Assertions.assertFalse((Boolean) invoke(c.getMethod("getBoolean", String.class), tag, "f"));
    }

    @Test
    void getCompoundTagReturnsFreshOrStoredCompound() throws Exception {
        Class<?> c = cls(FQN);
        String cfqn = FQN;
        Object tag = newCompound(c);
        // missing -> fresh empty compound
        Object fresh = invoke(c.getMethod("getCompoundTag", String.class), tag, "sub");
        Assertions.assertEquals(cls(cfqn).getName(), fresh.getClass().getName());
        Assertions.assertTrue((Boolean) cls(cfqn).getMethod("hasNoTags").invoke(fresh));
        // stored -> same instance
        Object sub = newCompound(c);
        c.getMethod("setTag", String.class, cls(NBT)).invoke(tag, "sub", sub);
        Assertions.assertSame(sub, invoke(c.getMethod("getCompoundTag", String.class), tag, "sub"));
    }

    @Test
    void getTagListReturnsFreshOrStoredTypedList() throws Exception {
        Class<?> c = cls(FQN);
        String lfqn = "mtn.minecraft_layer.net.minecraft.nbt.NBTTagList";
        Class<?> listC = cls(lfqn);
        Method append = listC.getMethod("appendTag", cls(NBT));
        Object tag = newCompound(c);
        // missing -> fresh empty list
        Object fresh = invoke(c.getMethod("getTagList", String.class, int.class), tag, "l", 1);
        Assertions.assertEquals(listC.getName(), fresh.getClass().getName());
        Assertions.assertEquals(0, invoke(listC.getMethod("tagCount"), fresh));
        // stored list with right type -> the list
        Object list = listC.getConstructor().newInstance();
        append.invoke(list, newByteTag((byte) 5));
        c.getMethod("setTag", String.class, cls(NBT)).invoke(tag, "l", list);
        Assertions.assertSame(list, invoke(c.getMethod("getTagList", String.class, int.class), tag, "l", 1));
        // wrong expected type -> fresh empty list
        Object wrong = invoke(c.getMethod("getTagList", String.class, int.class), tag, "l", 2);
        Assertions.assertEquals(0, invoke(listC.getMethod("tagCount"), wrong));
    }

    @Test
    void hasKeyWithTypeExtendsNumericMagic99() throws Exception {
        // oracle: func_150297_b(key, type) or type==99 -> any primitive
        Class<?> c = cls(FQN);
        Object tag = newCompound(c);
        c.getMethod("setInteger", String.class, int.class).invoke(tag, "n", 42);
        Assertions.assertTrue((Boolean) invoke(c.getMethod("func_150297_b", String.class, int.class), tag, "n", 3));
        Assertions.assertFalse((Boolean) invoke(c.getMethod("func_150297_b", String.class, int.class), tag, "n", 2));
        Assertions.assertTrue((Boolean) invoke(c.getMethod("func_150297_b", String.class, int.class), tag, "n", 99));
    }

    @Test
    void removeTagDropsKey() throws Exception {
        Class<?> c = cls(FQN);
        Object tag = newCompound(c);
        c.getMethod("setInteger", String.class, int.class).invoke(tag, "n", 42);
        c.getMethod("removeTag", String.class).invoke(tag, "n");
        Assertions.assertFalse((Boolean) invoke(c.getMethod("hasKey", String.class), tag, "n"));
        Assertions.assertEquals(0, invoke(c.getMethod("getInteger", String.class), tag, "n"));
    }

    @Test
    void copyDeepCopiesAllEntries() throws Exception {
        Class<?> c = cls(FQN);
        Object tag = newCompound(c);
        c.getMethod("setInteger", String.class, int.class).invoke(tag, "n", 42);
        c.getMethod("setString", String.class, String.class).invoke(tag, "s", "hi");
        Object copyOf = invoke(c.getMethod("copy"), tag);
        Assertions.assertEquals(c.getName(), copyOf.getClass().getName());
        Assertions.assertNotSame(tag, copyOf);
        Assertions.assertEquals(42, invoke(c.getMethod("getInteger", String.class), copyOf, "n"));
        Assertions.assertEquals("hi", invoke(c.getMethod("getString", String.class), copyOf, "s"));
    }

    @Test
    void equalsAndHashCodeConsistent() throws Exception {
        Class<?> c = cls(FQN);
        Method equals = c.getMethod("equals", Object.class);
        Method hashCode = c.getMethod("hashCode");
        Object a = newCompound(c);
        Object b = newCompound(c);
        c.getMethod("setInteger", String.class, int.class).invoke(a, "n", 42);
        c.getMethod("setInteger", String.class, int.class).invoke(b, "n", 42);
        Assertions.assertTrue((Boolean) invoke(equals, a, b));
        Assertions.assertEquals(invoke(hashCode, a), invoke(hashCode, b));
        c.getMethod("setInteger", String.class, int.class).invoke(b, "n", 43);
        Assertions.assertFalse((Boolean) invoke(equals, a, b));
    }

    @Test
    void nbtFactoryCompoundIdProducesCompoundTag() throws Exception {
        Class<?> base = cls(NBT);
        Method factory = base.getDeclaredMethod("func_150284_a", byte.class);
        factory.setAccessible(true);
        Object tag = factory.invoke(null, (byte) 10);
        Assertions.assertEquals(cls(FQN).getName(), tag.getClass().getName());
        Assertions.assertEquals((byte) 10, base.getMethod("getId").invoke(tag));
        Assertions.assertEquals("{}", base.getMethod("toString").invoke(tag));
    }
}
