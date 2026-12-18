package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * T1 behavior tests for NBTBase (incl. inner NBTPrimitive).
 *
 * Reflection-only: no compile-time reference to the implementation type.
 * Expected values copied from the vanilla 1.7.10 MCP oracle
 * (mc_src/minecraft/net/minecraft/nbt/NBTBase.java).
 *
 * The factory (func_150284_a) is cross-class: it constructs NBTTagEnd/Byte/...
 * instances, so these tests stay red until every tag class exists.
 */
class NBTBaseBehaviorTest {

    private static final String FQN = "mtn.minecraft_layer.net.minecraft.nbt.NBTBase";
    private static final String PRIM_FQN = "mtn.minecraft_layer.net.minecraft.nbt.NBTBase$NBTPrimitive";

    private static Class<?> cls(String fqn) {
        try {
            return Class.forName(fqn);
        } catch (ClassNotFoundException e) {
            throw new AssertionFailedError(fqn + " absent: " + e.getMessage());
        }
    }

    private static final String[] TAG_SIMPLE_NAMES = {
        "NBTTagEnd", "NBTTagByte", "NBTTagShort", "NBTTagInt", "NBTTagLong",
        "NBTTagFloat", "NBTTagDouble", "NBTTagByteArray", "NBTTagString",
        "NBTTagList", "NBTTagCompound", "NBTTagIntArray"
    };

    /** protected static NBTBase func_150284_a(byte) */
    private static Method factory(Class<?> c) throws Exception {
        Method m = c.getDeclaredMethod("func_150284_a", byte.class);
        m.setAccessible(true);
        return m;
    }

    // ── T1-a: oracle-independent-of-subclass ──

    @Test
    void nbtTypesArrayMatchesOracle() throws Exception {
        // oracle: {"END","BYTE","SHORT","INT","LONG","FLOAT","DOUBLE","BYTE[]","STRING","LIST","COMPOUND","INT[]"}
        String[] expected = {"END", "BYTE", "SHORT", "INT", "LONG", "FLOAT",
            "DOUBLE", "BYTE[]", "STRING", "LIST", "COMPOUND", "INT[]"};
        String[] actual = (String[]) cls(FQN).getField("NBTTypes").get(null);
        Assertions.assertArrayEquals(expected, actual);
    }

    @Test
    void nbtPrimitiveInnerIsAbstractStatic() throws Exception {
        Class<?> prim = cls(PRIM_FQN);
        int mods = prim.getModifiers();
        Assertions.assertTrue(Modifier.isAbstract(mods), "NBTPrimitive must be abstract");
        Assertions.assertTrue(Modifier.isStatic(mods), "NBTPrimitive must be static");
    }

    @Test
    void nbtPrimitiveExposesSixAbstractAccessors() throws Exception {
        // oracle nursery: func_150291_c/J, func_150287_d/I, func_150289_e/S,
        // func_150290_f/B, func_150286_g/D, func_150288_h/F — all public abstract
        Class<?> prim = cls(PRIM_FQN);
        Assertions.assertTrue(Modifier.isAbstract(prim.getMethod("func_150291_c").getModifiers()));
        Assertions.assertEquals(long.class, prim.getMethod("func_150291_c").getReturnType());
        Assertions.assertEquals(int.class, prim.getMethod("func_150287_d").getReturnType());
        Assertions.assertEquals(short.class, prim.getMethod("func_150289_e").getReturnType());
        Assertions.assertEquals(byte.class, prim.getMethod("func_150290_f").getReturnType());
        Assertions.assertEquals(double.class, prim.getMethod("func_150286_g").getReturnType());
        Assertions.assertEquals(float.class, prim.getMethod("func_150288_h").getReturnType());
    }

    // ── T1-b: factory / cross-class shape ──

    @Test
    void factoryMapsEveryIdToItsTagClass() throws Exception {
        // oracle func_150284_a switch: id -> matching NBTTag* constructor
        Method m = factory(cls(FQN));
        for (int id = 0; id < TAG_SIMPLE_NAMES.length; id++) {
            Object tag = m.invoke(null, (byte) id);
            Assertions.assertNotNull(tag, "factory(" + id + ") must not be null");
            Assertions.assertEquals("mtn.minecraft_layer.net.minecraft.nbt." + TAG_SIMPLE_NAMES[id],
                tag.getClass().getName(), "factory id=" + id);
        }
    }

    @Test
    void factoryInvalidIdReturnsNull() throws Exception {
        // oracle default branch returns null
        Method m = factory(cls(FQN));
        Assertions.assertNull(m.invoke(null, (byte) -1));
        Assertions.assertNull(m.invoke(null, (byte) 12));
        Assertions.assertNull(m.invoke(null, (byte) 13));
    }

    @Test
    void everyTagClassIsResolvableAndExtendsNBTBase() throws Exception {
        Class<?> base = cls(FQN);
        for (String name : TAG_SIMPLE_NAMES) {
            Class<?> tag = cls("mtn.minecraft_layer.net.minecraft.nbt." + name);
            Assertions.assertNotEquals(base, tag, name + " is not itself NBTBase");
            Assertions.assertTrue(base.isAssignableFrom(tag), name + " must extend NBTBase");
        }
    }

    @Test
    void equalsComparesOnlyTagId() throws Exception {
        // oracle: return p instanceof NBTBase && this.getId() == that.getId()
        Method m = factory(cls(FQN));
        Object a = m.invoke(null, (byte) 1);
        Object b = m.invoke(null, (byte) 1);
        Method equals = cls(FQN).getMethod("equals", Object.class);
        Assertions.assertTrue((Boolean) equals.invoke(a, b), "same id -> equal");
        Assertions.assertTrue((Boolean) equals.invoke(b, a), "symmetric");
        Assertions.assertFalse((Boolean) equals.invoke(a, "not a tag"), "String not equal");
        Assertions.assertFalse((Boolean) equals.invoke(a, (Object) null), "null not equal");
    }

    @Test
    void hashCodeReturnsTagId() throws Exception {
        // oracle: return this.getId()
        Class<?> c = cls(FQN);
        Method hashCode = c.getMethod("hashCode");
        Method m = factory(c);
        Assertions.assertEquals(1, hashCode.invoke(m.invoke(null, (byte) 1)));
        Assertions.assertEquals(5, hashCode.invoke(m.invoke(null, (byte) 5)));
    }
}
