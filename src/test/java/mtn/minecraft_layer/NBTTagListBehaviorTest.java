package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.Method;

/**
 * T1 behavior tests for NBTTagList.
 *
 * Reflection-only. Expected values copied from the vanilla 1.7.10 MCP oracle
 * (mc_src/minecraft/net/minecraft/nbt/NBTTagList.java).
 *
 * Cross-class: needs NBTTagByte/String/Compound/IntArray/Double/Float, so it
 * stays red until every tag class exists.
 */
class NBTTagListBehaviorTest {

    private static final String FQN = "mtn.minecraft_layer.net.minecraft.nbt.NBTTagList";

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

    private static Object newList(Class<?> c) throws Exception {
        return c.getConstructor().newInstance();
    }

    private static Object newByte(byte v) throws Exception {
        return cls("mtn.minecraft_layer.net.minecraft.nbt.NBTTagByte").getConstructor(byte.class).newInstance(v);
    }

    private static Object newString(String s) throws Exception {
        return cls("mtn.minecraft_layer.net.minecraft.nbt.NBTTagString").getConstructor(String.class).newInstance(s);
    }

    // ── T1-a: oracle-independent-of-subclass ──

    @Test
    void getIdAlwaysNine() throws Exception {
        Class<?> c = cls(FQN);
        Assertions.assertEquals((byte) 9, invoke(c.getMethod("getId"), newList(c)));
    }

    @Test
    void toStringOfFreshListIsEmptyBrackets() throws Exception {
        // oracle: iterates tags -> "[]"
        Class<?> c = cls(FQN);
        Assertions.assertEquals("[]", invoke(c.getMethod("toString"), newList(c)));
    }

    @Test
    void freshListHasZeroTagTypeAndCount() throws Exception {
        // oracle: tagType initialized to 0, empty list
        Class<?> c = cls(FQN);
        Object list = newList(c);
        Assertions.assertEquals(0, invoke(c.getMethod("func_150303_d"), list));
        Assertions.assertEquals(0, invoke(c.getMethod("tagCount"), list));
    }

    @Test
    void toStringFormatsIndexColonTagComma() throws Exception {
        // oracle: "[" + index + ":" + tag + ',' ... + "]"
        Class<?> c = cls(FQN);
        Object list = newList(c);
        append(list, newByte((byte) 5));
        append(list, newByte((byte) 6));
        Assertions.assertEquals("[0:5b,1:6b,]", invoke(c.getMethod("toString"), list));
    }

    // ── T1-b: cross-class list behavior ──

    @Test
    void appendTagSetsCountAndTagType() throws Exception {
        Class<?> c = cls(FQN);
        Object list = newList(c);
        append(list, newByte((byte) 5));
        Assertions.assertEquals(1, invoke(c.getMethod("tagCount"), list));
        Assertions.assertEquals(1, invoke(c.getMethod("func_150303_d"), list), "tagType = byte id 1");
    }

    @Test
    void appendMismatchedTypeIsIgnored() throws Exception {
        // oracle: WARNING + return (no add)
        Class<?> c = cls(FQN);
        Object list = newList(c);
        append(list, newByte((byte) 5));
        append(list, newString("x"));
        Assertions.assertEquals(1, invoke(c.getMethod("tagCount"), list));
        Assertions.assertEquals("[0:5b,]", invoke(c.getMethod("toString"), list));
    }

    @Test
    void setTagReplacesInBoundsElement() throws Exception {
        Class<?> c = cls(FQN);
        Object list = newList(c);
        append(list, newByte((byte) 5));
        c.getMethod("func_150304_a", int.class, cls("mtn.minecraft_layer.net.minecraft.nbt.NBTBase"))
            .invoke(list, 0, newByte((byte) 7));
        Assertions.assertEquals("[0:7b,]", invoke(c.getMethod("toString"), list));
    }

    @Test
    void removeTagReturnsRemovedElement() throws Exception {
        Class<?> c = cls(FQN);
        Object list = newList(c);
        append(list, newByte((byte) 5));
        append(list, newByte((byte) 6));
        Object removed = invoke(c.getMethod("removeTag", int.class), list, 0);
        Assertions.assertEquals(cls("mtn.minecraft_layer.net.minecraft.nbt.NBTTagByte").getName(),
            removed.getClass().getName());
        Assertions.assertEquals("5b", invoke(removed.getClass().getMethod("toString"), removed));
        Assertions.assertEquals(1, invoke(c.getMethod("tagCount"), list));
        Assertions.assertEquals("[0:6b,]", invoke(c.getMethod("toString"), list));
    }

    @Test
    void getStringTagAtReturnsRawForStringElseToString() throws Exception {
        // oracle: id==8 -> func_150285_a_() (raw), otherwise toString()
        Class<?> c = cls(FQN);
        Object list = newList(c);
        append(list, newString("hello"));
        append(list, newByte((byte) 5));
        Assertions.assertEquals("hello", invoke(c.getMethod("getStringTagAt", int.class), list, 0));
        Assertions.assertEquals("5b", invoke(c.getMethod("getStringTagAt", int.class), list, 1));
        Assertions.assertEquals("", invoke(c.getMethod("getStringTagAt", int.class), list, 2), "OOB -> empty");
    }

    @Test
    void typedAccessorsDispatchOnElementType() throws Exception {
        Class<?> c = cls(FQN);
        Object list = newList(c);
        append(list, cls("mtn.minecraft_layer.net.minecraft.nbt.NBTTagDouble")
            .getConstructor(double.class).newInstance(2.5d));
        append(list, cls("mtn.minecraft_layer.net.minecraft.nbt.NBTTagFloat")
            .getConstructor(float.class).newInstance(1.5f));
        append(list, cls("mtn.minecraft_layer.net.minecraft.nbt.NBTTagIntArray")
            .getConstructor(int[].class).newInstance(new int[]{1, 2, 3}));
        Assertions.assertEquals(2.5d, invoke(c.getMethod("func_150309_d", int.class), list, 0));
        Assertions.assertEquals(1.5f, invoke(c.getMethod("func_150308_e", int.class), list, 1));
        Assertions.assertArrayEquals(new int[]{1, 2, 3},
            (int[]) invoke(c.getMethod("func_150306_c", int.class), list, 2));
        // wrong type -> defaults, not crash
        Assertions.assertEquals(0.0d, invoke(c.getMethod("func_150309_d", int.class), list, 2));
        Assertions.assertEquals(0.0f, invoke(c.getMethod("func_150308_e", int.class), list, 0));
        Assertions.assertArrayEquals(new int[0],
            (int[]) invoke(c.getMethod("func_150306_c", int.class), list, 0));
        // out of bounds -> defaults
        Assertions.assertEquals(0.0d, invoke(c.getMethod("func_150309_d", int.class), list, 99));
    }

    @Test
    void getCompoundTagAtReturnsCompoundOnlyForId10() throws Exception {
        Class<?> c = cls(FQN);
        String compoundFqn = "mtn.minecraft_layer.net.minecraft.nbt.NBTTagCompound";
        Object list = newList(c);
        append(list, cls(compoundFqn).getConstructor().newInstance());
        Object got = invoke(c.getMethod("getCompoundTagAt", int.class), list, 0);
        Assertions.assertEquals(cls(compoundFqn).getName(), got.getClass().getName());
        // element id != 10 -> fresh empty compound
        Object list2 = newList(c);
        append(list2, newByte((byte) 1));
        Object fallback = invoke(c.getMethod("getCompoundTagAt", int.class), list2, 0);
        Assertions.assertEquals(cls(compoundFqn).getName(), fallback.getClass().getName());
        Assertions.assertTrue((Boolean) cls(compoundFqn).getMethod("hasNoTags").invoke(fallback));
    }

    @Test
    void copyDeepCopiesElements() throws Exception {
        Class<?> c = cls(FQN);
        Object list = newList(c);
        append(list, newByte((byte) 5));
        append(list, newByte((byte) 6));
        Object copyOf = invoke(c.getMethod("copy"), list);
        Assertions.assertEquals(c.getName(), copyOf.getClass().getName());
        Assertions.assertNotSame(list, copyOf);
        Assertions.assertEquals(2, invoke(c.getMethod("tagCount"), copyOf));
        Assertions.assertEquals(1, invoke(c.getMethod("func_150303_d"), copyOf));
        Assertions.assertEquals("[0:5b,1:6b,]", invoke(c.getMethod("toString"), copyOf));
    }

    @Test
    void equalsAndHashCodeConsistentForEqualLists() throws Exception {
        Class<?> c = cls(FQN);
        Method equals = c.getMethod("equals", Object.class);
        Method hashCode = c.getMethod("hashCode");
        Object a = newList(c);
        Object b = newList(c);
        append(a, newByte((byte) 5));
        append(b, newByte((byte) 5));
        Assertions.assertTrue((Boolean) invoke(equals, a, b));
        Assertions.assertEquals(invoke(hashCode, a), invoke(hashCode, b), "equal lists, equal hash codes");
        // different element -> not equal
        append(b, newByte((byte) 7));
        Assertions.assertFalse((Boolean) invoke(equals, a, b));
    }

    @Test
    void nbtFactoryListIdProducesListTag() throws Exception {
        Class<?> base = cls("mtn.minecraft_layer.net.minecraft.nbt.NBTBase");
        Method factory = base.getDeclaredMethod("func_150284_a", byte.class);
        factory.setAccessible(true);
        Object tag = factory.invoke(null, (byte) 9);
        Assertions.assertEquals(cls(FQN).getName(), tag.getClass().getName());
        Assertions.assertEquals((byte) 9, base.getMethod("getId").invoke(tag));
        Assertions.assertEquals("[]", base.getMethod("toString").invoke(tag));
    }

    // helper: appendTag(NBTBase)
    private static void append(Object list, Object tag) throws Exception {
        cls(FQN).getMethod("appendTag", cls("mtn.minecraft_layer.net.minecraft.nbt.NBTBase"))
            .invoke(list, tag);
    }
}
