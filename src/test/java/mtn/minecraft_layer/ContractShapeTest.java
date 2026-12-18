package mtn.minecraft_layer;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

class ContractShapeTest {

    private static final List<String[]> RELOCATIONS = List.of(
        new String[]{"Lnet/minecraft/", "Lmtn/minecraft_layer/net/minecraft/"},
        new String[]{"Lnet/minecraftforge/", "Lmtn/forge_layer/net/minecraftforge/"},
        new String[]{"Lcpw/mods/fml/", "Lmtn/forge_layer/cpw/mods/fml/"}
    );

    private static String relocateDesc(String desc) {
        String r = desc;
        for (String[] pair : RELOCATIONS) {
            r = r.replace(pair[0], pair[1]);
        }
        return r;
    }

    private static String descOf(Class<?> c) {
        if (c == void.class) return "V";
        if (c == boolean.class) return "Z";
        if (c == byte.class) return "B";
        if (c == char.class) return "C";
        if (c == short.class) return "S";
        if (c == int.class) return "I";
        if (c == long.class) return "J";
        if (c == float.class) return "F";
        if (c == double.class) return "D";
        if (c.isArray()) return c.getName().replace(".", "/");
        return "L" + c.getName().replace(".", "/") + ";";
    }

    private static String descOf(Method m) {
        StringBuilder sb = new StringBuilder("(");
        for (Class<?> p : m.getParameterTypes()) sb.append(descOf(p));
        sb.append(")").append(descOf(m.getReturnType()));
        return sb.toString();
    }

    private static String descOf(Constructor<?> c) {
        StringBuilder sb = new StringBuilder("(");
        for (Class<?> p : c.getParameterTypes()) sb.append(descOf(p));
        sb.append(")V");
        return sb.toString();
    }

    private static void checkModifiers(int actual, JsonArray required, String target, List<String> errors) {
        if (required == null) return;
        for (JsonElement el : required) {
            String mod = el.getAsString();
            boolean ok = switch (mod) {
                case "public" -> Modifier.isPublic(actual);
                case "protected" -> Modifier.isProtected(actual);
                case "private" -> Modifier.isPrivate(actual);
                case "static" -> Modifier.isStatic(actual);
                case "final" -> Modifier.isFinal(actual);
                case "abstract" -> Modifier.isAbstract(actual);
                case "native" -> Modifier.isNative(actual);
                case "synchronized" -> Modifier.isSynchronized(actual);
                case "volatile" -> Modifier.isVolatile(actual);
                case "transient" -> Modifier.isTransient(actual);
                default -> true;
            };
            if (!ok) errors.add(target + ": missing modifier " + mod);
        }
    }

    @Test
    void allContractSymbolsMatch() throws Exception {
        Path p = Path.of("schema", "api-contract-1.7.10.json");
        Assertions.assertTrue(Files.exists(p), "contract missing: " + p.toAbsolutePath());
        JsonObject root = new Gson().fromJson(Files.readString(p), JsonObject.class);
        JsonArray symbols = root.getAsJsonArray("symbols");
        Assertions.assertNotNull(symbols, "symbols missing");
        Assertions.assertTrue(symbols.size() > 0, "symbols empty");

        List<String> errors = new ArrayList<>();

        for (JsonElement se : symbols) {
            JsonObject sym = se.getAsJsonObject();
            String fqn = sym.get("layer_fqn").getAsString();
            String id = sym.get("id").getAsString();

            Class<?> clazz;
            try {
                clazz = Class.forName(fqn);
            } catch (ClassNotFoundException e) {
                errors.add(id + ": class not found: " + fqn);
                continue;
            }

            checkModifiers(clazz.getModifiers(), sym.getAsJsonArray("modifiers"), id, errors);

            if (sym.has("super") && !sym.get("super").isJsonNull()) {
                String expectedSuper = relocateDesc(sym.get("super").getAsString());
                Class<?> sup = clazz.getSuperclass();
                String actualSuper = sup == null ? null : descOf(sup);
                if (!expectedSuper.equals(actualSuper)) {
                    errors.add(id + ": super mismatch expected=" + expectedSuper + " actual=" + actualSuper);
                }
            }

            if (sym.has("fields")) {
                for (JsonElement fe : sym.getAsJsonArray("fields")) {
                    JsonObject f = fe.getAsJsonObject();
                    String fname = f.get("name").getAsString();
                    String expected = relocateDesc(f.get("descriptor").getAsString());
                    try {
                        Field field = clazz.getDeclaredField(fname);
                        String actual = descOf(field.getType());
                        if (!expected.equals(actual)) {
                            errors.add(id + "#" + fname + ": field desc expected=" + expected + " actual=" + actual);
                        }
                        checkModifiers(field.getModifiers(), f.getAsJsonArray("modifiers"), id + "#" + fname, errors);
                    } catch (NoSuchFieldException e) {
                        errors.add(id + "#" + fname + ": field missing");
                    }
                }
            }

            if (sym.has("methods")) {
                for (JsonElement me : sym.getAsJsonArray("methods")) {
                    JsonObject m = me.getAsJsonObject();
                    String mname = m.get("name").getAsString();
                    String expected = relocateDesc(m.get("descriptor").getAsString());
                    if ("<init>".equals(mname)) {
                        boolean found = false;
                        for (Constructor<?> c : clazz.getDeclaredConstructors()) {
                            if (expected.equals(descOf(c))) {
                                found = true;
                                checkModifiers(c.getModifiers(), m.getAsJsonArray("modifiers"), id + "#<init>", errors);
                                break;
                            }
                        }
                        if (!found) errors.add(id + "#<init>: constructor missing expected=" + expected);
                    } else {
                        boolean found = false;
                        for (Method method : clazz.getDeclaredMethods()) {
                            if (method.getName().equals(mname) && expected.equals(descOf(method))) {
                                found = true;
                                checkModifiers(method.getModifiers(), m.getAsJsonArray("modifiers"), id + "#" + mname + expected, errors);
                                break;
                            }
                        }
                        if (!found) errors.add(id + "#" + mname + ": method missing expected=" + expected);
                    }
                }
            }
        }

        Assertions.assertTrue(errors.isEmpty(), "Contract mismatches:\n" + String.join("\n", errors));
    }
}
