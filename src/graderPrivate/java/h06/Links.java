package h06;

import org.sourcegrade.jagr.api.testing.TestCycle;
import org.sourcegrade.jagr.api.testing.extension.TestCycleResolver;
import org.tudalgo.algoutils.tutor.general.assertions.Context;
import org.tudalgo.algoutils.tutor.general.match.MatchingUtils;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.contextBuilder;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.fail;

/**
 * Reflective access to the classes the students have to create. The sheet does not prescribe packages, so a class is
 * searched by its simple name in package h06 and all of its sub-packages (or, if there is no class with the exact
 * name, by a similar name, see {@link #similarClass}).
 */
public final class Links {

    private static final List<String> PACKAGES = List.of("h06", "h06.spells", "h06.decorators", "h06.constants");
    private static final Map<String, String> SOLUTION_PACKAGE = Map.ofEntries(
        Map.entry("GameConstants", "h06.constants"),
        Map.entry("TargetType", "h06.constants"),
        Map.entry("Spell", "h06.spells"),
        Map.entry("OffensiveSpell", "h06.spells"),
        Map.entry("SupportSpell", "h06.spells"),
        Map.entry("IceLanceSpell", "h06.spells"),
        Map.entry("FireballSpell", "h06.spells"),
        Map.entry("HealSpell", "h06.spells"),
        Map.entry("SpellDecorator", "h06.decorators"),
        Map.entry("PowerBoostDecorator", "h06.decorators"),
        Map.entry("ManaBoostDecorator", "h06.decorators"),
        Map.entry("SilenceDecorator", "h06.decorators"),
        Map.entry("SpellBook", "h06")
    );
    private static final double MIN_SIMILARITY = 0.8;
    private static final List<String> TARGET_TYPES = List.of("SINGLE_TARGET", "AREA_OF_EFFECT", "SELF");
    private static final Map<String, Class<?>> TYPES = new HashMap<>();

    private Links() {
    }

    // ------------------------------------------------------------------------------------------------------------ types

    /**
     * Returns the student's class with the given simple name or fails the test.
     */
    public static Class<?> type(String simpleName) {
        Class<?> type = findType(simpleName);
        if (type == null) {
            return fail(contextBuilder()
                .add("searched in", "package h06 and all of its sub-packages")
                .add("package of the class in the reference solution", SOLUTION_PACKAGE.getOrDefault(simpleName, "h06"))
                .build(), r -> "Class " + simpleName + " was not found");
        }
        return type;
    }

    /**
     * Returns the student's class with the given simple name or null if it does not exist.
     */
    public static Class<?> findType(String simpleName) {
        if (TYPES.containsKey(simpleName)) {
            return TYPES.get(simpleName);
        }
        Class<?> type = lookup(simpleName);
        TYPES.put(simpleName, type);
        return type;
    }

    private static Class<?> lookup(String simpleName) {
        TestCycle cycle = TestCycleResolver.getTestCycle();
        if (cycle == null) {
            for (String pkg : PACKAGES) {
                try {
                    return Class.forName(pkg + "." + simpleName);
                } catch (ClassNotFoundException ignored) {
                    // try the next package
                }
            }
            return null;
        }
        String preferred = SOLUTION_PACKAGE.getOrDefault(simpleName, "h06") + "." + simpleName;
        List<String> classes = cycle.getClassLoader().getClassNames().stream()
            .filter(name -> name.startsWith("h06.") && !name.contains("$"))
            .filter(name -> cycle.getSubmission().getSourceFile(name.replace('.', '/') + ".java") != null)
            .sorted(Comparator.comparing((String name) -> !name.equals(preferred)).thenComparing(name -> name))
            .toList();
        String name = classes.stream()
            .filter(c -> simpleName(c).equals(simpleName))
            .findFirst()
            .orElseGet(() -> similarClass(simpleName, classes));
        return name == null ? null : cycle.getClassLoader().loadClass(name);
    }

    /**
     * Returns the class whose simple name is most similar to the given class name of the sheet (at least
     * {@link #MIN_SIMILARITY}, case is ignored) or null, so that a typo in a class name (e.g. FireBallSpell) does not
     * cost the points of every test that needs the class. Classes with the exact name of another class of the sheet
     * are not considered, and a class is only used for the sheet name it is most similar to. The names of the sheet
     * are at most 0.74 similar to each other (PowerBoostDecorator, ManaBoostDecorator).
     */
    private static String similarClass(String simpleName, List<String> classes) {
        return classes.stream()
            .filter(name -> !SOLUTION_PACKAGE.containsKey(simpleName(name)))
            .filter(name -> similarity(simpleName, name) >= MIN_SIMILARITY)
            .filter(name -> SOLUTION_PACKAGE.keySet().stream()
                .allMatch(other -> similarity(other, name) <= similarity(simpleName, name)))
            .max(Comparator.comparingDouble(name -> similarity(simpleName, name)))
            .orElse(null);
    }

    private static double similarity(String sheetName, String className) {
        return MatchingUtils.similarity(sheetName, simpleName(className));
    }

    private static String simpleName(String className) {
        return className.substring(className.lastIndexOf('.') + 1);
    }

    /**
     * Returns the constant of the student's enum TargetType that the tests use for the given constant of the sheet
     * (see {@link #targetTypes()}) or fails the test if TargetType is no enum with constants.
     */
    public static Object targetType(String name) {
        Object constant = targetTypes().get(name);
        if (constant == null) {
            throw new IllegalArgumentException("no TargetType constant on the sheet: " + name);
        }
        return constant;
    }

    /**
     * Describes the constant used for the given constant of the sheet, e.g. "AREA_OF_EFECT (your constant used for
     * AREA_OF_EFFECT)" if the student's enum has no constant with the exact name.
     */
    public static String describeTargetType(String name) {
        if (name == null) {
            return "null";
        }
        String used = ((Enum<?>) targetType(name)).name();
        return used.equals(name) ? name : used + " (your constant used for " + name + ")";
    }

    /**
     * Maps the constants of the sheet to the constants of the student's enum TargetType. A constant with the exact
     * name is used if it exists. Otherwise the most similar constant that no other sheet constant uses is taken (or
     * the most similar one if all are used), so that a typo in TargetType only costs the TargetType criterion and not
     * every test that needs a target type. Only the TargetType test checks the names.
     */
    public static Map<String, Object> targetTypes() {
        Class<?> type = type("TargetType");
        Object[] constants = type.isEnum() ? type.getEnumConstants() : new Object[0];
        if (constants.length == 0) {
            return fail(contextBuilder().add("class", type.getName()).build(),
                r -> "TargetType is no enum with constants, so the test cannot create target types");
        }
        Map<String, Object> result = new HashMap<>();
        Set<Object> used = Collections.newSetFromMap(new IdentityHashMap<>());
        for (String name : TARGET_TYPES) {
            for (Object constant : constants) {
                if (((Enum<?>) constant).name().equals(name)) {
                    result.put(name, constant);
                    used.add(constant);
                }
            }
        }
        for (String name : TARGET_TYPES) {
            if (result.containsKey(name)) {
                continue;
            }
            List<Object> candidates = Arrays.stream(constants).filter(c -> !used.contains(c)).toList();
            Object best = (candidates.isEmpty() ? Arrays.asList(constants) : candidates).stream()
                .max(Comparator.comparingDouble(c -> MatchingUtils.similarity(name, ((Enum<?>) c).name())))
                .orElseThrow();
            result.put(name, best);
            used.add(best);
        }
        return result;
    }

    // ----------------------------------------------------------------------------------------------------------- fields

    /**
     * Returns the field with the given name declared in the given class or one of its superclasses or null.
     */
    public static Field findField(Class<?> type, String name) {
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field field = c.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // search the superclass
            }
        }
        return null;
    }

    /**
     * Returns the field with the given name declared in the given class or one of its superclasses or fails the test.
     */
    public static Field field(Class<?> type, String name) {
        Field field = findField(type, name);
        if (field == null) {
            return fail(contextBuilder()
                .add("class", type.getName())
                .add("declared fields", describeFields(type))
                .build(), r -> "Attribute " + name + " was not found in class " + type.getSimpleName()
                + " or one of its superclasses");
        }
        return field;
    }

    /**
     * Reads the (accessible) field.
     */
    public static Object read(Field field, Object target) {
        try {
            return field.get(target);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Writes the (accessible) field or fails the test if the value does not fit the type of the field.
     */
    public static void write(Field field, Object target, Object value) {
        try {
            field.set(target, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        } catch (IllegalArgumentException e) {
            fail(contextBuilder()
                .add("attribute", field.getDeclaringClass().getSimpleName() + "." + field.getName())
                .add("type of the attribute", field.getType().getSimpleName())
                .add("value", String.valueOf(value))
                .build(), r -> "The test cannot set the attribute " + field.getName() + " (wrong type?)");
        }
    }

    public static String describeFields(Class<?> type) {
        return Arrays.stream(type.getDeclaredFields())
            .filter(f -> !f.isSynthetic())
            .map(f -> (Modifier.toString(f.getModifiers()) + " " + f.getType().getSimpleName() + " " + f.getName()).trim())
            .collect(Collectors.joining(", ", "[", "]"));
    }

    // ---------------------------------------------------------------------------------------------- methods and ctors

    /**
     * Returns the method declared in the given class or one of its superclasses or null.
     */
    public static Method findMethod(Class<?> type, String name, Class<?>... parameterTypes) {
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method method = c.getDeclaredMethod(name, parameterTypes);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                // search the superclass
            }
        }
        return null;
    }

    /**
     * Returns the method with the given signature declared in the given class or one of its superclasses or fails
     * the test.
     */
    public static Method method(Class<?> type, String name, Class<?>... parameterTypes) {
        Method method = findMethod(type, name, parameterTypes);
        if (method == null) {
            return fail(contextBuilder()
                .add("class", type.getName())
                .add("declared methods", Arrays.stream(type.getDeclaredMethods())
                    .filter(m -> !m.isSynthetic())
                    .map(Links::signature)
                    .sorted()
                    .collect(Collectors.joining(", ", "[", "]")))
                .build(), r -> "Method " + signature(name, parameterTypes) + " was not found in class "
                + type.getSimpleName() + " or one of its superclasses");
        }
        return method;
    }

    /**
     * Returns the constructor with the given parameter types or fails the test.
     */
    public static Constructor<?> constructor(Class<?> type, Class<?>... parameterTypes) {
        try {
            Constructor<?> constructor = type.getDeclaredConstructor(parameterTypes);
            constructor.setAccessible(true);
            return constructor;
        } catch (NoSuchMethodException e) {
            return fail(contextBuilder()
                .add("class", type.getName())
                .add("declared constructors", Arrays.stream(type.getDeclaredConstructors())
                    .map(c -> signature(type.getSimpleName(), c.getParameterTypes()))
                    .collect(Collectors.joining(", ", "[", "]")))
                .build(), r -> "Constructor " + signature(type.getSimpleName(), parameterTypes) + " was not found");
        }
    }

    /**
     * Invokes the method and rethrows exceptions thrown by the invoked method unchanged.
     */
    public static Object invoke(Method method, Object target, Object... args) throws Throwable {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    /**
     * Calls the constructor and rethrows exceptions thrown by the constructor unchanged.
     */
    public static Object construct(Constructor<?> constructor, Object... args) throws Throwable {
        try {
            return constructor.newInstance(args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    public static String signature(Method method) {
        return signature(method.getName(), method.getParameterTypes());
    }

    public static String signature(String name, Class<?>... parameterTypes) {
        return name + Arrays.stream(parameterTypes).map(Class::getSimpleName).collect(Collectors.joining(", ", "(", ")"));
    }

    // -------------------------------------------------------------------------------------------------------- helpers

    /**
     * Fails if the given class does not directly extend the given superclass.
     */
    public static void assertDirectSuperclass(Class<?> type, Class<?> superclass, Context context) {
        if (type.getSuperclass() != superclass) {
            fail(contextBuilder().add(context)
                .add("expected superclass", superclass.getName())
                .add("actual superclass", type.getSuperclass() == null ? "none" : type.getSuperclass().getName())
                .build(), r -> type.getSimpleName() + " does not directly extend " + superclass.getSimpleName());
        }
    }

    /**
     * Fails if the given class does not declare a non-static attribute with the given name, type and visibility.
     */
    public static Field assertAttribute(Class<?> type, String name, Class<?> fieldType, int visibility, Context context) {
        Field field;
        try {
            field = type.getDeclaredField(name);
            field.setAccessible(true);
        } catch (NoSuchFieldException e) {
            return fail(contextBuilder().add(context)
                .add("declared attributes", describeFields(type))
                .build(), r -> type.getSimpleName() + " does not declare the attribute " + name);
        }
        int modifiers = field.getModifiers();
        String expected = Modifier.toString(visibility) + " " + fieldType.getSimpleName() + " " + name;
        String actual = (Modifier.toString(modifiers) + " " + field.getType().getSimpleName() + " " + name).trim();
        boolean visibilityOk = (modifiers & (Modifier.PUBLIC | Modifier.PROTECTED | Modifier.PRIVATE)) == visibility;
        if (field.getType() != fieldType || !visibilityOk || Modifier.isStatic(modifiers)) {
            fail(contextBuilder().add(context)
                .add("expected attribute", expected + " (not static)")
                .add("actual attribute", actual)
                .build(), r -> "The attribute " + name + " of " + type.getSimpleName()
                + " has the wrong type, visibility or is static");
        }
        return field;
    }

    @SuppressWarnings("unchecked")
    static <E extends Throwable> RuntimeException sneakyThrow(Throwable throwable) throws E {
        throw (E) throwable;
    }
}
