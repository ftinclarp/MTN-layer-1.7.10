package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.Method;

/**
 * T1 behavior tests for Item.
 *
 * Reflection-only. Expected values copied from the vanilla 1.7.10 MCP oracle
 * (mc_src/minecraft/net/minecraft/item/Item.java) for a fresh, unconfigured
 * item instance.
 */
class ItemBehaviorTest {

    private static final String FQN = "mtn.minecraft_layer.net.minecraft.item.Item";

    private static Class<?> cls(String fqn) {
        try {
            return Class.forName(fqn);
        } catch (ClassNotFoundException e) {
            throw new AssertionFailedError(fqn + " absent: " + e.getMessage());
        }
    }

    private static Object newItem() throws Exception {
        return cls(FQN).getConstructor().newInstance();
    }

    private static Object invoke(Method m, Object target, Object... args) throws Exception {
        return m.invoke(target, args);
    }

    // ── T1-a: oracle-independent-of-subclass ──

    @Test
    void defaultMaxStackSizeIs64() throws Exception {
        // oracle: protected int maxStackSize = 64; getItemStackLimit() returns it
        Class<?> c = cls(FQN);
        Assertions.assertEquals(64, invoke(c.getMethod("getItemStackLimit"), newItem()));
    }

    @Test
    void defaultMaxDamageIsZeroAndNotDamageable() throws Exception {
        // oracle: maxDamage defaults 0; isDamageable() == maxDamage > 0 && !hasSubtypes
        Class<?> c = cls(FQN);
        Object item = newItem();
        Assertions.assertEquals(0, invoke(c.getMethod("getMaxDamage"), item));
        Assertions.assertFalse((Boolean) invoke(c.getMethod("isDamageable"), item));
    }

    @Test
    void defaultHasSubtypesIsFalse() throws Exception {
        Class<?> c = cls(FQN);
        Assertions.assertFalse((Boolean) invoke(c.getMethod("getHasSubtypes"), newItem()));
    }

    @Test
    void defaultUnlocalizedNameIsItemDotNull() throws Exception {
        // oracle: return "item." + unlocalizedName, unlocalizedName starts null -> "item.null"
        Class<?> c = cls(FQN);
        Assertions.assertEquals("item.null", invoke(c.getMethod("getUnlocalizedName"), newItem()));
    }

    @Test
    void getMetadataAlwaysZero() throws Exception {
        // oracle: return 0
        Class<?> c = cls(FQN);
        Assertions.assertEquals(0, invoke(c.getMethod("getMetadata", int.class), newItem(), 5));
        Assertions.assertEquals(0, invoke(c.getMethod("getMetadata", int.class), newItem(), 0));
    }

    // ── T1-b: mutator / cross-class shape ──

    @Test
    void setUnlocalizedNameReturnsThisAndChangesName() throws Exception {
        Class<?> c = cls(FQN);
        Object item = newItem();
        Object ret = invoke(c.getMethod("setUnlocalizedName", String.class), item, "foo");
        Assertions.assertSame(item, ret, "setUnlocalizedName returns this");
        Assertions.assertEquals("item.foo", invoke(c.getMethod("getUnlocalizedName"), item));
    }

    @Test
    void setMaxStackSizeReturnsThisAndSetsLimit() throws Exception {
        Class<?> c = cls(FQN);
        Object item = newItem();
        Object ret = invoke(c.getMethod("setMaxStackSize", int.class), item, 16);
        Assertions.assertSame(item, ret, "setMaxStackSize returns this");
        Assertions.assertEquals(16, invoke(c.getMethod("getItemStackLimit"), item));
    }

    @Test
    void isItemToolIsFalseForDefaultItem() throws Exception {
        // oracle: return getItemStackLimit() == 1 && isDamageable() -> 64 != 1 -> false
        Class<?> c = cls(FQN);
        Class<?> stackClass = cls("mtn.minecraft_layer.net.minecraft.item.ItemStack");
        Assertions.assertFalse((Boolean) invoke(c.getMethod("isItemTool", stackClass), newItem(), (Object) null));
    }

    @Test
    void getIdFromItemNullIsZero() throws Exception {
        // oracle: return item == null ? 0 : registry.getIDForObject(item)
        Class<?> c = cls(FQN);
        Assertions.assertEquals(0, invoke(c.getMethod("getIdFromItem", c), null, (Object) null));
    }
}
