package h06;

import org.mockito.Answers;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Intercepts every construction of the given decorator classes while it is open (Mockito.mockConstruction). The
 * student's decorator constructors are not run; instead every created object records its constructor arguments and
 * its getters behave like a correct decorator. This way the SpellBook tests check which decorators were created
 * with which arguments, independent of the student's decorator implementations.
 */
public final class DecoratorCapture implements AutoCloseable {

    public static final String POWER = "PowerBoostDecorator";
    public static final String MANA = "ManaBoostDecorator";
    public static final String SILENCE = "SilenceDecorator";

    private final Map<Object, Construction> constructions = new IdentityHashMap<>();
    private final List<MockedConstruction<?>> mocked = new ArrayList<>();

    /**
     * Starts intercepting the constructors of the given decorator classes (simple names). Created objects are
     * registered in the spell fixture so that they appear in the test context.
     */
    public DecoratorCapture(SpellFixture spells, String... decorators) {
        try {
            for (String decorator : decorators) {
                Class<?> type = Links.type(decorator);
                mocked.add(Mockito.mockConstruction(type,
                    context -> Mockito.withSettings().defaultAnswer(new ReferenceAnswer(decorator,
                        Collections.unmodifiableList(new ArrayList<>(context.arguments())))),
                    (mock, context) -> {
                        Construction construction = new Construction(decorator,
                            Collections.unmodifiableList(new ArrayList<>(context.arguments())));
                        constructions.put(mock, construction);
                        spells.register(mock, construction.describe(spells));
                    }));
            }
        } catch (RuntimeException | Error e) {
            close();
            throw e;
        }
    }

    /**
     * Returns how the given object was created or null if it is no intercepted decorator.
     */
    public Construction construction(Object object) {
        return object == null ? null : constructions.get(object);
    }

    @Override
    public void close() {
        mocked.forEach(MockedConstruction::close);
    }

    /**
     * The decorator class and the constructor arguments of an intercepted construction.
     */
    public record Construction(String decorator, List<Object> arguments) {

        public Object wrapped() {
            return arguments.isEmpty() ? null : arguments.get(0);
        }

        public Object value() {
            return arguments.size() < 2 ? null : arguments.get(1);
        }

        String describe(SpellFixture spells) {
            return "new " + decorator + arguments.stream()
                .map(a -> a instanceof Integer || a instanceof Boolean ? String.valueOf(a) : spells.describe(a))
                .collect(Collectors.joining(", ", "(", ")"));
        }
    }

    /**
     * Getters of a correct decorator, evaluated with the recorded constructor arguments.
     */
    private record ReferenceAnswer(String decorator, List<Object> arguments) implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            String name = invocation.getMethod().getName();
            Object wrapped = arguments.isEmpty() ? null : arguments.get(0);
            Object value = arguments.size() < 2 ? null : arguments.get(1);
            if (invocation.getArguments().length != 0 || wrapped == null) {
                return Answers.RETURNS_DEFAULTS.answer(invocation);
            }
            switch (name) {
                case "getEffectStrength":
                    if (decorator.equals(POWER) && value instanceof Integer bonus) {
                        return (Integer) delegate(wrapped, name) + bonus;
                    }
                    return delegate(wrapped, name);
                case "getManaCost":
                    if (decorator.equals(MANA) && value instanceof Integer newManaCost) {
                        return newManaCost;
                    }
                    return delegate(wrapped, name);
                case "isActive":
                    if (decorator.equals(SILENCE) && value instanceof Boolean silenced && silenced) {
                        return false;
                    }
                    return delegate(wrapped, name);
                case "getSpellName":
                case "getTargetType":
                    return delegate(wrapped, name);
                default:
                    return Answers.RETURNS_DEFAULTS.answer(invocation);
            }
        }

        private static Object delegate(Object wrapped, String getter) throws Throwable {
            Method method = Links.findMethod(wrapped.getClass(), getter);
            if (method == null) {
                method = Links.method(Links.type("Spell"), getter);
            }
            return Links.invoke(method, wrapped);
        }
    }
}
