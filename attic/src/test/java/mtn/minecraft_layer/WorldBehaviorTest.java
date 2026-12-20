package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;

/**
 * T1 behavior tests for World.
 *
 * Reflection-only. World is abstract (its chunk provider is abstract) so it
 * cannot be instantiated; behavior is exercised through the pure STATIC
 * oracle-derived helper World.doesBlockHaveSolidTopSurface(IBlockAccess,...),
 * fed by a java.lang.reflect.Proxy IBlockAccess backed by a reflected Block.
 *
 * Oracle: vanilla 1.7.10 MCP source (mc_src/minecraft/net/minecraft/).
 * Expected values are derived from the oracle bodies, never guessed.
 */
class WorldBehaviorTest {

    private static final String WORLD = "mtn.minecraft_layer.net.minecraft.world.World";
    private static final String IBLOCKACCESS = "mtn.minecraft_layer.net.minecraft.world.IBlockAccess";
    private static final String BLOCK = "mtn.minecraft_layer.net.minecraft.block.Block";
    private static final String MATERIAL = "mtn.minecraft_layer.net.minecraft.block.material.Material";

    private static Class<?> cls(String fqn) {
        try {
            return Class.forName(fqn);
        } catch (ClassNotFoundException e) {
            throw new AssertionFailedError(fqn + " absent: " + e.getMessage());
        }
    }

    // ── T1-a: oracle-independent-of-subclass shape ──

    @Test
    void worldIsAbstract() throws Exception {
        // oracle: public abstract class World implements IBlockAccess
        Assertions.assertTrue(Modifier.isAbstract(cls(WORLD).getModifiers()), "World must be abstract");
    }

    @Test
    void twoPublicConstructorsMatchOracle() throws Exception {
        // oracle ctors: (ISaveHandler, String, WorldProvider, WorldSettings, Profiler)
        //            and (ISaveHandler, String, WorldSettings, WorldProvider, Profiler)
        Constructor<?>[] ctors = cls(WORLD).getConstructors();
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
                    if (!ps[i].getName().endsWith("." + order[i])) {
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
        Method m = cls(WORLD).getDeclaredMethod("createChunkProvider");
        Assertions.assertTrue(Modifier.isAbstract(m.getModifiers()));
        Assertions.assertTrue(Modifier.isProtected(m.getModifiers()));
        Assertions.assertTrue(m.getReturnType().getName().endsWith("IChunkProvider"));
    }

    // ── T1-b: real behavior via the static oracle helper ──

    /**
     * Oracle World.doesBlockHaveSolidTopSurface (World.java:2724-2729):
     *   Block b = acc.getBlock(x,y,z);
     *   int  m = acc.getBlockMetadata(x,y,z);
     *   return b.getMaterial().isOpaque() && b.renderAsNormalBlock()
     *        ? true
     *        : (b instanceof BlockStairs ? (m&4)==4
     *           : (b instanceof BlockSlab ? (m&8)==8
     *              : (b instanceof BlockHopper ? true
     *                 : (b instanceof BlockSnow ? (m&7)==7 : false))));
     */
    private static boolean solidTopForMaterial(String materialField) throws Exception {
        Class<?> materialCls = cls(MATERIAL);
        // rock/air are public static final Material fields; air is a
        // MaterialTransparent, rock a plain Material.
        Object material = materialCls.getField(materialField).get(null);

        // protected Block(Material) ctor (Block.java:418-428) -> blockMaterial.
        Constructor<?> bc = cls(BLOCK).getDeclaredConstructor(materialCls);
        bc.setAccessible(true);
        Object block = bc.newInstance(material);

        // IBlockAccess proxy: oracle body touches only getBlock + getBlockMetadata.
        Class<?> iba = cls(IBLOCKACCESS);
        Object proxy = Proxy.newProxyInstance(iba.getClassLoader(), new Class<?>[]{iba},
            (p, m, a) -> {
                if (m.getName().equals("getBlock")) {
                    return block;
                }
                if (m.getName().equals("getBlockMetadata")) {
                    return 0;
                }
                Class<?> rt = m.getReturnType();
                if (rt == boolean.class) return false;
                if (rt == int.class) return 0;
                if (rt == long.class) return 0L;
                if (rt == float.class) return 0.0f;
                if (rt == double.class) return 0.0d;
                return null;
            });

        Method m = cls(WORLD).getMethod("doesBlockHaveSolidTopSurface", iba, int.class, int.class, int.class);
        Assertions.assertTrue(Modifier.isStatic(m.getModifiers()) && Modifier.isPublic(m.getModifiers()));
        return (Boolean) m.invoke(null, proxy, 0, 0, 0);
    }

    @Test
    void solidTopIsTrueForOpaqueNormalBlock() throws Exception {
        // Material.rock (Material.java) is a plain Material: isOpaque() ==
        //   (isTranslucent ? false : blocksMovement()) == (false ?: true) == true
        //   (Material.java:168-171 + :108-111 default blocksMovement() true)
        // Block.renderAsNormalBlock() returns true (Block.java:480-483) and
        // getMaterial() returns the ctor material (Block.java:196-199).
        // -> true && true ? true -> doesBlockHaveSolidTopSurface == TRUE
        Assertions.assertTrue(solidTopForMaterial("rock"));
    }

    @Test
    void solidTopIsFalseForTransparentMaterial() throws Exception {
        // Material.air is a MaterialTransparent whose blocksMovement() returns
        // false (MaterialTransparent.java) -> isOpaque() == false.
        // -> false && true ? true : (not stairs/slab/hopper/snow) -> FALSE
        Assertions.assertFalse(solidTopForMaterial("air"));
    }
}
