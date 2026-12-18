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
}
