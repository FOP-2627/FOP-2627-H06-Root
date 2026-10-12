package h06;

import org.mockito.Answers;
import org.mockito.Mockito;
import org.mockito.exceptions.base.MockitoException;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;

/**
 * Creates objects of the student's classes.
 */
public final class Instances {

    private Instances() {
    }

    /**
     * Calls the constructor with the given parameter types. Abstract classes are instantiated as Mockito mocks that
     * run the real constructor and the real methods.
     */
    public static Object construct(Class<?> type, Class<?>[] parameterTypes, Object... args) throws Throwable {
        Constructor<?> constructor = Links.constructor(type, parameterTypes);
        if (!Modifier.isAbstract(type.getModifiers())) {
            return Links.construct(constructor, args);
        }
        try {
            return Mockito.mock(type, Mockito.withSettings().useConstructor(args).defaultAnswer(Answers.CALLS_REAL_METHODS));
        } catch (MockitoException e) {
            throw unwrap(e);
        }
    }

    /**
     * Creates an object of the given class without calling a constructor. Methods use the given answer.
     */
    public static Object withoutConstructor(Class<?> type, Answer<?> answer) {
        return Mockito.mock(type, Mockito.withSettings().defaultAnswer(answer));
    }

    /**
     * Creates an object of the given class without calling a constructor. All methods run the student's code.
     */
    public static Object withoutConstructor(Class<?> type) {
        return withoutConstructor(type, Answers.CALLS_REAL_METHODS);
    }

    /**
     * Returns the value of the int constant of the student's GameConstants or null if it does not exist.
     */
    public static Integer constant(String name) {
        Class<?> type = Links.findType("GameConstants");
        if (type == null) {
            return null;
        }
        try {
            Field field = type.getDeclaredField(name);
            field.setAccessible(true);
            if (!Modifier.isStatic(field.getModifiers()) || field.getType() != int.class) {
                return null;
            }
            return field.getInt(null);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            return null;
        }
    }

    private static Throwable unwrap(Throwable throwable) {
        Throwable t = throwable;
        while ((t instanceof MockitoException || t instanceof InvocationTargetException
            || t instanceof org.mockito.creation.instance.InstantiationException) && t.getCause() != null) {
            t = t.getCause();
        }
        return t;
    }
}
