package h06;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.opentest4j.AssertionFailedError;
import org.sourcegrade.jagr.api.rubric.TestForSubmission;
import org.tudalgo.algoutils.tutor.general.callable.ObjectCallable;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

/**
 * Protects the time budget of the whole grading run against endless loops. Jagr fails a call after 10 s, but every
 * further parameter set of the same test would run into the same loop and use up the 150 s total budget, so that tests of
 * other tasks would fail as well. Once a call with a key has timed out in a test method, later calls with the same key
 * in the same test method fail immediately. Other test methods still run the code, so that the result of a test does
 * not depend on the tests that ran before it.
 */
public final class Guard {

    private static final Set<String> TIMED_OUT = new HashSet<>();

    private Guard() {
    }

    /**
     * Runs the callable unless an earlier call with the same key timed out in the running test method.
     */
    public static <T> T call(String key, ObjectCallable<T> callable) throws Throwable {
        return guard(currentTest() + " | " + key, key, callable);
    }

    /**
     * Runs the callable unless an earlier call with the same key timed out in any test. Only for set-up calls whose
     * failure the caller handles without failing the test (e.g. creating a SpellBook without its constructor).
     */
    public static <T> T callAcrossTests(String key, ObjectCallable<T> callable) throws Throwable {
        return guard(key, key, callable);
    }

    private static <T> T guard(String scopedKey, String key, ObjectCallable<T> callable) throws Throwable {
        if (TIMED_OUT.contains(scopedKey)) {
            throw new AssertionFailedError("Not executed: an earlier call of " + key
                + " exceeded the time limit (endless loop?)");
        }
        try {
            return callable.call();
        } catch (Throwable t) {
            if (isTimeout(t)) {
                TIMED_OUT.add(scopedKey);
            }
            throw t;
        }
    }

    /**
     * Returns the JUnit test method that is running (the outermost frame of a test class that belongs to a method
     * annotated with {@link Test} or {@link ParameterizedTest}) or an empty string outside of a test.
     */
    private static String currentTest() {
        return StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).walk(frames -> frames
            .filter(frame -> frame.getDeclaringClass().isAnnotationPresent(TestForSubmission.class))
            .filter(Guard::isTestMethod)
            .map(frame -> frame.getDeclaringClass().getSimpleName() + "." + frame.getMethodName())
            .reduce((inner, outer) -> outer)
            .orElse(""));
    }

    private static boolean isTestMethod(StackWalker.StackFrame frame) {
        try {
            Method method = frame.getDeclaringClass().getDeclaredMethod(frame.getMethodName(),
                frame.getMethodType().parameterArray());
            return method.isAnnotationPresent(Test.class) || method.isAnnotationPresent(ParameterizedTest.class);
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    static boolean isTimeout(Throwable throwable) {
        for (Throwable t = throwable; t != null; t = t.getCause()) {
            if (t instanceof AssertionFailedError && t.getMessage() != null
                && (t.getMessage().startsWith("Timeout after") || t.getMessage().startsWith("Total timeout after"))) {
                return true;
            }
        }
        return false;
    }
}
