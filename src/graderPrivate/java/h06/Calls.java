package h06;

import org.tudalgo.algoutils.tutor.general.assertions.Context;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.stream.Collectors;

import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.call;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.callObject;

/**
 * Calls of student code that report exceptions (and timeouts) with the test context.
 */
public final class Calls {

    private Calls() {
    }

    /**
     * Calls the constructor of the given class (see {@link Instances#construct}).
     */
    public static Object construct(Class<?> type, Class<?>[] parameterTypes, Context context, Object... args) {
        String label = "new " + type.getSimpleName() + Arrays.stream(args)
            .map(a -> a instanceof String s ? "\"" + s + "\"" : a instanceof Number || a instanceof Boolean
                ? String.valueOf(a) : a == null ? "null" : "spell")
            .collect(Collectors.joining(", ", "(", ")"));
        return callObject(() -> Guard.call("new " + Links.signature(type.getSimpleName(), parameterTypes),
                () -> Instances.construct(type, parameterTypes, args)),
            context, r -> label + " threw an exception");
    }

    /**
     * Returns true if the given Spell class has no constructor (int, String) but one with the parameters (String, int).
     * The tests of the other classes then use the student's parameter order, so that a swapped order in Spell is only
     * counted in H6.2.1.
     */
    public static boolean swappedSpellConstructor(Class<?> type) {
        return !hasConstructor(type, int.class, String.class) && hasConstructor(type, String.class, int.class);
    }

    /**
     * Calls the constructor (int manaCost, String spellName) of the given class or, if {@code swapped} is true, the
     * constructor (String spellName, int manaCost).
     */
    public static Object constructSpell(Class<?> type, boolean swapped, int manaCost, String spellName,
                                        Context context) {
        return swapped
            ? construct(type, new Class<?>[]{String.class, int.class}, context, spellName, manaCost)
            : construct(type, new Class<?>[]{int.class, String.class}, context, manaCost, spellName);
    }

    private static boolean hasConstructor(Class<?> type, Class<?>... parameterTypes) {
        try {
            type.getDeclaredConstructor(parameterTypes);
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    /**
     * Invokes the method with the given name and parameter types (searched in {@code owner} and its superclasses).
     */
    public static Object invoke(Class<?> owner, String name, Class<?>[] parameterTypes, Object target, Context context,
                                Object... args) {
        Method method = Links.method(owner, name, parameterTypes);
        String signature = owner.getSimpleName() + "." + Links.signature(method);
        return callObject(() -> Guard.call(signature, () -> Links.invoke(method, target, args)), context,
            r -> signature + " threw an exception");
    }

    /**
     * Invokes the parameterless method with the given name.
     */
    public static Object invoke(Class<?> owner, String name, Object target, Context context) {
        return invoke(owner, name, new Class<?>[0], target, context);
    }

    /**
     * Invokes a void method and only checks that it does not throw.
     */
    public static void run(Method method, Object target, Context context, Object... args) {
        String signature = method.getDeclaringClass().getSimpleName() + "." + Links.signature(method);
        call(() -> Guard.call(signature, () -> Links.invoke(method, target, args)), context,
            r -> signature + " threw an exception");
    }
}
