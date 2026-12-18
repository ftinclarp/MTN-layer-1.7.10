package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.Method;

/**
 * T1 behavior tests for TileEntity.
 *
 * Reflection-only. Expected values copied from the vanilla 1.7.10 MCP oracle
 * (mc_src/minecraft/net/minecraft/tileentity/TileEntity.java) for a fresh,
 * world-less instance.
 *
 * Cross-class: readFromNBT needs NBTTagCompound.
 */
class TileEntityBehaviorTest {

    private static final String FQN = "mtn.minecraft_layer.net.minecraft.tileentity.TileEntity";
    private static final String COMP_FQN = "mtn.minecraft_layer.net.minecraft.nbt.NBTTagCompound";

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

    private static Object newEntity() throws Exception {
        return cls(FQN).getConstructor().newInstance();
    }

    // ── T1-a: oracle-independent-of-subclass ──

    @Test
    void defaultMaxRenderDistanceSquaredIs4096() throws Exception {
        // oracle: return 4096.0D
        Class<?> c = cls(FQN);
        Assertions.assertEquals(4096.0d, invoke(c.getMethod("getMaxRenderDistanceSquared"), newEntity()));
    }

    @Test
    void freshEntityHasNoWorld() throws Exception {
        // oracle: worldObj null -> hasWorldObj() == false
        Class<?> c = cls(FQN);
        Assertions.assertFalse((Boolean) invoke(c.getMethod("hasWorldObj"), newEntity()));
    }

    @Test
    void freshEntityIsNotInvalid() throws Exception {
        // oracle: tileEntityInvalid defaults false
        Class<?> c = cls(FQN);
        Assertions.assertFalse((Boolean) invoke(c.getMethod("isInvalid"), newEntity()));
    }

    @Test
    void invalidateThenValidateFlipFlag() throws Exception {
        // oracle: invalidate() -> true; validate() -> false
        Class<?> c = cls(FQN);
        Object e = newEntity();
        invoke(c.getMethod("invalidate"), e);
        Assertions.assertTrue((Boolean) invoke(c.getMethod("isInvalid"), e));
        invoke(c.getMethod("validate"), e);
        Assertions.assertFalse((Boolean) invoke(c.getMethod("isInvalid"), e));
    }

    @Test
    void getDescriptionPacketIsNull() throws Exception {
        // oracle: return null
        Class<?> c = cls(FQN);
        Assertions.assertNull(invoke(c.getMethod("getDescriptionPacket"), newEntity()));
    }

    @Test
    void receiveClientEventReturnsFalse() throws Exception {
        // oracle: return false
        Class<?> c = cls(FQN);
        Assertions.assertFalse((Boolean) invoke(c.getMethod("receiveClientEvent", int.class, int.class),
            newEntity(), 1, 2));
    }

    @Test
    void blockMetadataDefaultsToMinusOne() throws Exception {
        // oracle: public int blockMetadata = -1
        Class<?> c = cls(FQN);
        Assertions.assertEquals(-1, c.getField("blockMetadata").get(newEntity()));
    }

    @Test
    void getDistanceFromMeasuresSquaredFromCenter() throws Exception {
        // oracle: (x + 0.5 - px)^2 + (y + 0.5 - py)^2 + (z + 0.5 - pz)^2
        Class<?> c = cls(FQN);
        Method m = c.getMethod("getDistanceFrom", double.class, double.class, double.class);
        Assertions.assertEquals(0.0d, invoke(m, newEntity(), 0.5d, 0.5d, 0.5d));
        Assertions.assertEquals(0.75d, invoke(m, newEntity(), 0.0d, 0.0d, 0.0d));
    }

    // ── T1-b: cross-class shape ──

    @Test
    void readFromNBTLoadsCoordinates() throws Exception {
        // oracle: field_145851_c/d/e = getInteger("x"/"y"/"z")
        Class<?> c = cls(FQN);
        Object e = newEntity();
        Object tag = cls(COMP_FQN).getConstructor().newInstance();
        cls(COMP_FQN).getMethod("setInteger", String.class, int.class).invoke(tag, "x", 7);
        cls(COMP_FQN).getMethod("setInteger", String.class, int.class).invoke(tag, "y", 8);
        cls(COMP_FQN).getMethod("setInteger", String.class, int.class).invoke(tag, "z", 9);
        invoke(c.getMethod("readFromNBT", cls(COMP_FQN)), e, tag);
        Assertions.assertEquals(7, c.getField("field_145851_c").get(e));
        Assertions.assertEquals(8, c.getField("field_145848_d").get(e));
        Assertions.assertEquals(9, c.getField("field_145849_e").get(e));
    }
}
