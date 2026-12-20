package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.Field;
import java.util.List;

/**
 * T1 behavior tests for net.minecraftforge.oredict.OreDictionary.
 *
 * Reflection-only. Oracle behaviors taken from the Forge 1.7.10 MCP source
 * (forge_mcp_src/net/minecraftforge/oredict/OreDictionary.java). All tests use
 * only static, state-independent members, so no ore/block/item state is needed:
 * they do not depend on init or on registry contents.
 */
class OreDictionaryBehaviorTest {

    private static final String FQN = "mtn.forge_layer.net.minecraftforge.oredict.OreDictionary";

    private static Class<?> cls(String fqn) {
        try {
            return Class.forName(fqn);
        } catch (ClassNotFoundException e) {
            throw new AssertionFailedError(fqn + " absent: " + e.getMessage());
        }
    }

    // ── T1-a: oracle-independent-of-subclass behavior ──

    @Test
    void wildcardValueIsShortMax() throws Exception {
        // oracle: public static final int WILDCARD_VALUE = Short.MAX_VALUE;
        Field f = cls(FQN).getField("WILDCARD_VALUE");
        Assertions.assertEquals(Short.MAX_VALUE, f.getInt(null));
        Assertions.assertEquals(32767, f.getInt(null));
    }

    @Test
    void emptyListIsEmptyAndUnmodifiable() throws Exception {
        // oracle: public static final ArrayList<ItemStack> EMPTY_LIST =
        //             new UnmodifiableArrayList(Lists.newArrayList());
        Field f = cls(FQN).getField("EMPTY_LIST");
        Object list = f.get(null);
        Assertions.assertInstanceOf(List.class, list);
        @SuppressWarnings("unchecked")
        List<Object> l = (List<Object>) list;
        Assertions.assertTrue(l.isEmpty());
        Assertions.assertEquals(0, l.size());
        Assertions.assertThrows(UnsupportedOperationException.class, () -> l.add("x"),
            "EMPTY_LIST must be unmodifiable");
    }

    @Test
    void getOreNameIsUnknownForUnknownIds() throws Exception {
        // oracle: return (id >= 0 && id < idToName.size()) ? idToName.get(id) : "Unknown";
        Class<?> c = cls(FQN);
        Object name = c.getMethod("getOreName", int.class).invoke(null, -1);
        Assertions.assertEquals("Unknown", name);
        Object outOfRange = c.getMethod("getOreName", int.class).invoke(null, 1_000_000);
        Assertions.assertEquals("Unknown", outOfRange);
    }

    @Test
    void doesOreNameExistIsFalseForUnknownName() throws Exception {
        // oracle OreDictionary.java:414-417:
        //   return nameToId.get(name) != null;   // null -> false
        Class<?> c = cls(FQN);
        Assertions.assertFalse((Boolean) c.getMethod("doesOreNameExist", String.class)
            .invoke(null, "zzz_unknown_ore"));
    }

    @Test
    void getOresUnknownReturnsEmptyListConstant() throws Exception {
        // oracle OreDictionary.java:396-401: with alwaysCreateEntry=false an
        // unknown name takes the `: EMPTY_LIST` branch, returning the EMPTY_LIST
        // constant itself (identity, not a copy).
        Class<?> c = cls(FQN);
        Object empty = c.getField("EMPTY_LIST").get(null);
        Object ores = c.getMethod("getOres", String.class, boolean.class)
            .invoke(null, "zzz_unknown_ore", false);
        Assertions.assertSame(empty, ores, "getOres(unknown,false) must return EMPTY_LIST");
    }

    @Test
    void getOreNamesListsExactlyTheRegisteredNames() throws Exception {
        // oracle OreDictionary.java:424-427:
        //   return idToName.toArray(new String[idToName.size()]);
        // registerOre keeps idToName and nameToId in sync, so every returned
        // name satisfies doesOreNameExist(name) and an unknown probe is absent.
        // (idToName is non-empty after this class's own static init runs
        //  initVanillaEntries(), OreDictionary.java:55-56, so no "empty" claim.)
        Class<?> c = cls(FQN);
        Object names = c.getMethod("getOreNames").invoke(null);
        Assertions.assertInstanceOf(String[].class, names, "getOreNames() returns String[]");
        String[] arr = (String[]) names;
        for (String n : arr) {
            Assertions.assertTrue((Boolean) c.getMethod("doesOreNameExist", String.class)
                    .invoke(null, n),
                "registered name missing from nameToId: " + n);
        }
        Assertions.assertFalse((Boolean) c.getMethod("doesOreNameExist", String.class)
            .invoke(null, "zzz_unknown_ore"), "unknown ore name must not be registered");
    }
}
