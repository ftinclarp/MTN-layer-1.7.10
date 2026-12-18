package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.Method;

/**
 * T1 behavior tests for Block.
 *
 * Reflection-only. Expected values copied from the vanilla 1.7.10 MCP oracle
 * (mc_src/minecraft/net/minecraft/block/Block.java) for a fresh
 * Block(Material) instance.
 *
 * Cross-class: needs Material (impl dependency), so stays red until Block and
 * its material classes exist.
 */
class BlockBehaviorTest {

    private static final String FQN = "mtn.minecraft_layer.net.minecraft.block.Block";
    private static final String MATERIAL_FQN = "mtn.minecraft_layer.net.minecraft.block.material.Material";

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

    /** protected Block(Material) */
    private static Object newBlock(Object material) throws Exception {
        Class<?> c = cls(FQN);
        java.lang.reflect.Constructor<?> ctor = c.getDeclaredConstructor(cls(MATERIAL_FQN));
        ctor.setAccessible(true);
        return ctor.newInstance(material);
    }

    private static Object newRockMaterial() throws Exception {
        return cls(MATERIAL_FQN).getField("rock").get(null);
    }

    // ── T1-a: oracle-independent-of-subclass ──

    @Test
    void getMaterialReturnsPassedMaterial() throws Exception {
        // oracle: return this.blockMaterial
        Class<?> c = cls(FQN);
        Object material = newRockMaterial();
        Object block = newBlock(material);
        Assertions.assertSame(material, invoke(c.getMethod("getMaterial"), block));
    }

    @Test
    void isOpaqueCubeIsTrueByDefault() throws Exception {
        Class<?> c = cls(FQN);
        Assertions.assertTrue((Boolean) invoke(c.getMethod("isOpaqueCube"), newBlock(newRockMaterial())));
    }

    @Test
    void renderAsNormalBlockIsTrueByDefault() throws Exception {
        Class<?> c = cls(FQN);
        Assertions.assertTrue((Boolean) invoke(c.getMethod("renderAsNormalBlock"), newBlock(newRockMaterial())));
    }

    @Test
    void getLightValueDefaultsToZero() throws Exception {
        // oracle: lightValue default 0
        Class<?> c = cls(FQN);
        Assertions.assertEquals(0, invoke(c.getMethod("getLightValue"), newBlock(newRockMaterial())));
    }

    @Test
    void getUnlocalizedNameDefaultsToTileNull() throws Exception {
        // oracle: return "tile." + unlocalizedNameBlock (null initially) -> "tile.null"
        Class<?> c = cls(FQN);
        Assertions.assertEquals("tile.null", invoke(c.getMethod("getUnlocalizedName"), newBlock(newRockMaterial())));
    }

    // ── T1-b: mutator / cross-class shape ──

    @Test
    void setLightLevelReturnsThisAndScalesToFifteen() throws Exception {
        // oracle: lightValue = (int)(15.0F * level)
        Class<?> c = cls(FQN);
        Object block = newBlock(newRockMaterial());
        Object ret = invoke(c.getMethod("setLightLevel", float.class), block, 1.0f);
        Assertions.assertSame(block, ret, "setLightLevel returns this");
        Assertions.assertEquals(15, invoke(c.getMethod("getLightValue"), block));
        Assertions.assertEquals(7, invoke(c.getMethod("getLightValue"),
            invoke(c.getMethod("setLightLevel", float.class), newBlock(newRockMaterial()), 0.5f)));
    }

    @Test
    void setBlockNameReturnsThisAndPrefixesUnlocalizedName() throws Exception {
        // oracle: setBlockName stores name; getUnlocalizedName() == "tile." + name
        Class<?> c = cls(FQN);
        Object block = newBlock(newRockMaterial());
        Object ret = invoke(c.getMethod("setBlockName", String.class), block, "dirt");
        Assertions.assertSame(block, ret, "setBlockName returns this");
        Assertions.assertEquals("tile.dirt", invoke(c.getMethod("getUnlocalizedName"), block));
    }
}
