package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * T1 behavior tests for World.
 *
 * Reflection-only. World is abstract (its chunk provider is abstract) and its
 * constructors require the whole world-storage dependency graph, so it cannot
 * be instantiated here. Tests cover only oracle-derived SHAPE facts (from the
 * vanilla 1.7.10 MCP source + javap), never invented behavior.
 */
class WorldBehaviorTest {

    private static final String FQN = "mtn.minecraft_layer.net.minecraft.world.World";

    private static Class<?> cls(String fqn) {
        try {
            return Class.forName(fqn);
        } catch (ClassNotFoundException e) {
            throw new AssertionFailedError(fqn + " absent: " + e.getMessage());
        }
    }

    private static String simpleName(Class<?> c) {
        String n = c.getName();
        return n.substring(n.lastIndexOf('.') + 1);
    }

    // ── T1-a: oracle-independent-of-subclass shape ──

    @Test
    void worldIsAbstract() throws Exception {
        // oracle: public abstract class World implements IBlockAccess
        Assertions.assertTrue(Modifier.isAbstract(cls(FQN).getModifiers()), "World must be abstract");
    }

    @Test
    void twoPublicConstructorsMatchOracle() throws Exception {
        // oracle ctors: (ISaveHandler, String, WorldProvider, WorldSettings, Profiler)
        //            and (ISaveHandler, String, WorldSettings, WorldProvider, Profiler)
        Constructor<?>[] ctors = cls(FQN).getConstructors();
        Assertions.assertEquals(2, ctors.length, "exactly two public constructors");
        String[][] expected = {
            {"ISaveHandler", "String", "WorldProvider", "WorldSettings", "Profiler"},
            {"ISaveHandler", "String", "WorldSettings", "WorldProvider", "Profiler"}
        };
        outer:
        for (String[] order : expected) {
            for (Constructor<?> ctor : ctors) {
                Class<?>[] ps = ctor.getParameterTypes();
                if (ps.length != order.length) {
                    continue;
                }
                boolean match = true;
                for (int i = 0; i < ps.length; i++) {
                    if (!simpleName(ps[i]).equals(order[i])) {
                        match = false;
                        break;
                    }
                }
                if (match) {
                    continue outer;
                }
            }
            Assertions.fail("missing constructor with params " + String.join(",", order));
        }
    }

    @Test
    void createChunkProviderIsAbstractProtected() throws Exception {
        // oracle: protected abstract IChunkProvider createChunkProvider();
        Method m = cls(FQN).getDeclaredMethod("createChunkProvider");
        Assertions.assertTrue(Modifier.isAbstract(m.getModifiers()));
        Assertions.assertTrue(Modifier.isProtected(m.getModifiers()));
        Assertions.assertEquals("IChunkProvider", simpleName(m.getReturnType()));
    }

    @Test
    void doesBlockHaveSolidTopSurfaceIsPublicStaticBoolean() throws Exception {
        // oracle: public static boolean doesBlockHaveSolidTopSurface(IBlockAccess, int, int, int)
        Method m = cls(FQN).getMethod("doesBlockHaveSolidTopSurface",
            cls("mtn.minecraft_layer.net.minecraft.world.IBlockAccess"), int.class, int.class, int.class);
        int mods = m.getModifiers();
        Assertions.assertTrue(Modifier.isStatic(mods) && Modifier.isPublic(mods));
        Assertions.assertEquals(boolean.class, m.getReturnType());
    }
}
