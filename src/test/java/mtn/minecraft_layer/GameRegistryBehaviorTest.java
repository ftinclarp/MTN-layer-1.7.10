package mtn.minecraft_layer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * T1 behavior tests for cpw.mods.fml.common.registry.GameRegistry.
 *
 * Reflection-only. Oracle behaviors taken from the Forge 1.7.10 MCP source
 * (forge_mcp_src/cpw/mods/fml/common/registry/GameRegistry.java), exercised
 * through the class's own static registry so no world/itemstate is required.
 *
 * Cross-interface: IFuelHandler (java proxy); cross-class field: ItemStack.
 */
class GameRegistryBehaviorTest {

    private static final String FQN = "mtn.forge_layer.cpw.mods.fml.common.registry.GameRegistry";
    private static final String IFUEL = "mtn.forge_layer.cpw.mods.fml.common.IFuelHandler";
    private static final String ITEM_STACK = "mtn.minecraft_layer.net.minecraft.item.ItemStack";

    private static Class<?> cls(String fqn) {
        try {
            return Class.forName(fqn);
        } catch (ClassNotFoundException e) {
            throw new AssertionFailedError(fqn + " absent: " + e.getMessage());
        }
    }

    /** Proxy IFuelHandler whose getBurnTime returns the given fixed value. */
    private static Object fuelHandler(int burn) throws Exception {
        Class<?> iface = cls(IFUEL);
        InvocationHandler h = (p, m, a) -> {
            if (m.getName().equals("getBurnTime")) {
                return burn;
            }
            if (m.getReturnType() == int.class) return 0;
            if (m.getReturnType() == boolean.class) return false;
            return null;
        };
        return Proxy.newProxyInstance(iface.getClassLoader(), new Class<?>[]{iface}, h);
    }

    // ── T1-a: oracle-independent-of-subclass behavior ──

    @Test
    void publicDefaultConstructorIsUsable() throws Exception {
        // javap: public cpw.mods.fml.common.registry.GameRegistry() (implicit)
        Assertions.assertNotNull(cls(FQN).getConstructor().newInstance());
    }

    @Test
    void fuelValueUsesMaxOfRegisteredHandlers() throws Exception {
        // oracle getFuelValue(ItemStack) = max over fuelHandlers of
        // handler.getBurnTime(stack); returns 0 when no handlers are registered.
        Class<?> c = cls(FQN);
        Class<?> stackCls = cls(ITEM_STACK);
        Method fuel = c.getMethod("getFuelValue", stackCls);
        Method register = c.getMethod("registerFuelHandler", cls(IFUEL));
        Object gr = c.getConstructor().newInstance();

        Assertions.assertEquals(0, (int) fuel.invoke(gr, (Object) null),
            "no fuel handlers registered -> burn 0");

        Object h5 = fuelHandler(5);
        register.invoke(gr, h5);
        Assertions.assertEquals(5, (int) fuel.invoke(gr, (Object) null),
            "single handler returning 5 -> 5");

        Object h2 = fuelHandler(2);
        register.invoke(gr, h2);
        Assertions.assertEquals(5, (int) fuel.invoke(gr, (Object) null),
            "handlers 5 and 2 -> max is 5");
    }

    @Test
    void makeItemStackRejectsNullItemName() throws Exception {
        // oracle GameRegistry.java:524-525:
        //   if (itemName == null) throw new IllegalArgumentException(
        //          "The itemName cannot be null");
        Class<?> c = cls(FQN);
        Method m = c.getMethod("makeItemStack",
            String.class, int.class, int.class, String.class);
        java.lang.reflect.InvocationTargetException ite =
            Assertions.assertThrows(java.lang.reflect.InvocationTargetException.class,
                () -> m.invoke(null, new Object[]{null, 0, 0, null}));
        Assertions.assertInstanceOf(IllegalArgumentException.class, ite.getCause());
    }

    @Test
    void makeItemStackReturnsNullForUnknownItem() throws Exception {
        // oracle GameRegistry.java:522-529: registry lookup of an unknown name
        // returns null and the method returns null before any NBT parsing.
        Class<?> c = cls(FQN);
        Method m = c.getMethod("makeItemStack",
            String.class, int.class, int.class, String.class);
        Assertions.assertNull(m.invoke(null, new Object[]{"zzzmod:zzzitem", 0, 1, null}));
    }

    @Test
    void findItemStackReturnsNullForUnknown() throws Exception {
        // oracle GameRegistry.java:365-374:
        //   ItemStack found = GameData.findItemStack(modId, name);
        //   if (found != null) {...} return null;
        Class<?> c = cls(FQN);
        Method m = c.getMethod("findItemStack", String.class, String.class, int.class);
        Assertions.assertNull(m.invoke(null, "zzzmod", "zzzitem", 1));
    }

    @Test
    void findBlockReturnsNullForUnknown() throws Exception {
        // oracle GameRegistry.java:325-333:
        //   return GameData.findBlock(modId, name);  (null for unknown key)
        Class<?> c = cls(FQN);
        Method m = c.getMethod("findBlock", String.class, String.class);
        Assertions.assertNull(m.invoke(null, "zzzmod", "zzzitem"));
    }

    @Test
    void findItemReturnsNullForUnknown() throws Exception {
        // oracle GameRegistry.java:336-344:
        //   return GameData.findItem(modId, name);  (null for unknown key)
        Class<?> c = cls(FQN);
        Method m = c.getMethod("findItem", String.class, String.class);
        Assertions.assertNull(m.invoke(null, "zzzmod", "zzzitem"));
    }
}
