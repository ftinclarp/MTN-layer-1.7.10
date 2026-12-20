package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * T1 behavior tests for ItemStack.
 *
 * Reflection-only. Expected values copied from the vanilla 1.7.10 MCP oracle
 * (mc_src/minecraft/net/minecraft/item/ItemStack.java).
 *
 * Cross-class: needs Item and NBTTagCompound, so stays red until they exist.
 */
class ItemStackBehaviorTest {

    private static final String FQN = "mtn.minecraft_layer.net.minecraft.item.ItemStack";
    private static final String ITEM_FQN = "mtn.minecraft_layer.net.minecraft.item.Item";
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

    private static Object newItem() throws Exception {
        Class<?> c = cls(ITEM_FQN);
        Constructor<?> ctor;
        try {
            ctor = c.getConstructor();
        } catch (NoSuchMethodException e) {
            ctor = c.getDeclaredConstructor();
            ctor.setAccessible(true);
        }
        return ctor.newInstance();
    }

    private static Object newStack(Object item) throws Exception {
        return cls(FQN).getConstructor(cls(ITEM_FQN), int.class, int.class)
            .newInstance(item, 1, 0);
    }

    /** private ctor ItemStack() — creates a stack with a null item */
    private static Object newNullStack() throws Exception {
        Constructor<?> ctor = cls(FQN).getDeclaredConstructor();
        ctor.setAccessible(true);
        return ctor.newInstance();
    }

    private static int stackSize(Object stack) throws Exception {
        return ((Number) cls(FQN).getField("stackSize").get(stack)).intValue();
    }

    private static Object newCompound() throws Exception {
        return cls(COMP_FQN).getConstructor().newInstance();
    }

    // ── T1-a: oracle-independent-of-subclass shape ──

    @Test
    void privateCtorProducesEmptyUndamagedStack() throws Exception {
        // oracle private ItemStack() leaves item null, size 0, damage 0, no tag
        Class<?> c = cls(FQN);
        Object stack = newNullStack();
        Assertions.assertNull(invoke(c.getMethod("getItem"), stack));
        Assertions.assertEquals(0, invoke(c.getMethod("getItemDamage"), stack));
        Assertions.assertEquals(0, stackSize(stack));
        Assertions.assertFalse((Boolean) invoke(c.getMethod("hasTagCompound"), stack));
    }

    @Test
    void negativeDamageIsClampedToZeroInCtor() throws Exception {
        // oracle: if (itemDamage < 0) itemDamage = 0
        Class<?> c = cls(FQN);
        Object stack = c.getConstructor(cls(ITEM_FQN), int.class, int.class)
            .newInstance(newItem(), 1, -5);
        Assertions.assertEquals(0, invoke(c.getMethod("getItemDamage"), stack));
    }

    @Test
    void ctorStoresItemAndSize() throws Exception {
        Class<?> c = cls(FQN);
        Object item = newItem();
        Object stack = c.getConstructor(cls(ITEM_FQN), int.class, int.class)
            .newInstance(item, 7, 3);
        Assertions.assertSame(item, invoke(c.getMethod("getItem"), stack));
        Assertions.assertEquals(7, stackSize(stack));
        Assertions.assertEquals(3, invoke(c.getMethod("getItemDamage"), stack));
    }

    @Test
    void setItemDamageClampsNegative() throws Exception {
        // oracle: set then clamp to 0
        Class<?> c = cls(FQN);
        Object stack = newStack(newItem());
        c.getMethod("setItemDamage", int.class).invoke(stack, -3);
        Assertions.assertEquals(0, invoke(c.getMethod("getItemDamage"), stack));
        c.getMethod("setItemDamage", int.class).invoke(stack, 9);
        Assertions.assertEquals(9, invoke(c.getMethod("getItemDamage"), stack));
    }

    // ── T1-b: factory / cross-class shape ──

    @Test
    void copyReturnsIndependentEqualStack() throws Exception {
        // oracle copy(): new ItemStack(item, size, damage); tag deep-copied if present
        Class<?> c = cls(FQN);
        Object item = newItem();
        Object stack = c.getConstructor(cls(ITEM_FQN), int.class, int.class)
            .newInstance(item, 3, 5);
        Object tag = newCompound();
        c.getMethod("setTagCompound", cls(COMP_FQN)).invoke(stack, tag);
        Object copy = invoke(c.getMethod("copy"), stack);
        Assertions.assertEquals(c.getName(), copy.getClass().getName());
        Assertions.assertNotSame(stack, copy);
        Assertions.assertSame(item, invoke(c.getMethod("getItem"), copy));
        Assertions.assertEquals(3, stackSize(copy));
        Assertions.assertEquals(5, invoke(c.getMethod("getItemDamage"), copy));
        // tag deep copied, not shared
        Object copyTag = invoke(c.getMethod("getTagCompound"), copy);
        Assertions.assertNotNull(copyTag);
        Assertions.assertNotSame(tag, copyTag);
    }

    @Test
    void splitStackShrinksOriginalAndReturnsNew() throws Exception {
        // oracle: new ItemStack(item, amount, damage); original.stackSize -= amount
        Class<?> c = cls(FQN);
        Object stack = c.getConstructor(cls(ITEM_FQN), int.class, int.class)
            .newInstance(newItem(), 5, 2);
        Object part = invoke(c.getMethod("splitStack", int.class), stack, 2);
        Assertions.assertEquals(2, stackSize(part), "returned stack size");
        Assertions.assertEquals(3, stackSize(stack), "original shrunk");
        Assertions.assertEquals(2, invoke(c.getMethod("getItemDamage"), part));
    }

    @Test
    void tagCompoundIsSetAndGet() throws Exception {
        Class<?> c = cls(FQN);
        Object stack = newStack(newItem());
        Assertions.assertFalse((Boolean) invoke(c.getMethod("hasTagCompound"), stack));
        Object tag = newCompound();
        c.getMethod("setTagCompound", cls(COMP_FQN)).invoke(stack, tag);
        Assertions.assertTrue((Boolean) invoke(c.getMethod("hasTagCompound"), stack));
        Assertions.assertSame(tag, invoke(c.getMethod("getTagCompound"), stack));
    }

    @Test
    void writeReadNbtRoundTripsCountAndDamage() throws Exception {
        // oracle: writeToNBT stores id/Count/Damage/tag; readFromNBT restores them
        Class<?> c = cls(FQN);
        Object stack = c.getConstructor(cls(ITEM_FQN), int.class, int.class)
            .newInstance(newItem(), 3, 5);
        Object tag = newCompound();
        c.getMethod("writeToNBT", cls(COMP_FQN)).invoke(stack, tag);
        Assertions.assertTrue((Boolean) cls(COMP_FQN).getMethod("hasKey", String.class).invoke(tag, "id"));
        Assertions.assertTrue((Boolean) cls(COMP_FQN).getMethod("hasKey", String.class).invoke(tag, "Count"));
        Assertions.assertTrue((Boolean) cls(COMP_FQN).getMethod("hasKey", String.class).invoke(tag, "Damage"));
        Assertions.assertEquals((byte) 3, cls(COMP_FQN).getMethod("getByte", String.class).invoke(tag, "Count"));
        Assertions.assertEquals((short) 5, cls(COMP_FQN).getMethod("getShort", String.class).invoke(tag, "Damage"));

        Object restored = newNullStack();
        c.getMethod("readFromNBT", cls(COMP_FQN)).invoke(restored, tag);
        Assertions.assertEquals(3, stackSize(restored));
        Assertions.assertEquals(5, invoke(c.getMethod("getItemDamage"), restored));
    }
}
