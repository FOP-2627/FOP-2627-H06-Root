package h06;

import com.fasterxml.jackson.databind.JsonNode;
import org.mockito.MockSettings;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.tudalgo.algoutils.tutor.general.assertions.Context;
import org.tudalgo.algoutils.tutor.general.json.JsonParameterSet;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.contextBuilder;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.fail;

/**
 * A SpellBook whose array {@code spells} is filled with the spells of a JSON parameter set. The book is a Mockito
 * spy: all methods run the student's code except the methods passed as {@code replaced}, which run reference
 * implementations, so that a tested method does not depend on the student's other SpellBook methods.
 */
public final class BookFixture {

    public static final String ADD = "addSpell(Spell)";
    public static final String ADD_AT = "addSpell(Spell, int)";
    public static final String DELETE = "deleteSpell(int)";
    public static final Set<String> MODIFIERS = Set.of(ADD, ADD_AT, DELETE);

    public final SpellFixture spells;
    public final Class<?> bookClass;
    public final Class<?> spellClass;
    public final Field spellsField;
    public final Object book;
    public final Object[] initialSlots;
    private final Set<String> replaced;
    private String constructionNote;

    private BookFixture(JsonNode root, Set<String> replaced, Set<String> requiredKinds) {
        this.bookClass = Links.type("SpellBook");
        this.spellClass = Links.type("Spell");
        this.spellsField = spellsField(bookClass, spellClass);
        this.spells = SpellFixture.of(root.get("spells"), requiredKinds);
        this.replaced = new TreeSet<>(replaced);

        JsonNode slotNodes = root.get("slots");
        Object array = Array.newInstance(spellClass, slotNodes.size());
        for (int i = 0; i < slotNodes.size(); i++) {
            Array.set(array, i, slotNodes.get(i).isNull() ? null : spells.get(slotNodes.get(i).asInt()));
        }
        this.initialSlots = ((Object[]) array).clone();
        this.book = createBook();
        Links.write(spellsField, book, array);
    }

    public static BookFixture of(JsonParameterSet params, Set<String> replaced) {
        return new BookFixture(params.getRootNode(), replaced, Set.of());
    }

    public static BookFixture of(JsonParameterSet params, Set<String> replaced, Set<String> requiredKinds) {
        return new BookFixture(params.getRootNode(), replaced, requiredKinds);
    }

    /**
     * Returns the attribute spells (or the only attribute of type Spell[] if there is no attribute with this name).
     */
    public static Field spellsField(Class<?> bookClass, Class<?> spellClass) {
        Class<?> arrayType = spellClass.arrayType();
        try {
            Field field = bookClass.getDeclaredField("spells");
            if (field.getType() == arrayType && !java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                field.setAccessible(true);
                return field;
            }
        } catch (NoSuchFieldException ignored) {
            // look for another array attribute below
        }
        Field[] candidates = Arrays.stream(bookClass.getDeclaredFields())
            .filter(f -> f.getType() == arrayType && !java.lang.reflect.Modifier.isStatic(f.getModifiers()))
            .toArray(Field[]::new);
        if (candidates.length != 1) {
            return fail(contextBuilder()
                .add("declared attributes", Links.describeFields(bookClass))
                .build(), r -> "SpellBook needs an attribute spells of type Spell[] to run this test");
        }
        candidates[0].setAccessible(true);
        return candidates[0];
    }

    private Object createBook() {
        Object real = null;
        Constructor<?> constructor;
        try {
            constructor = bookClass.getDeclaredConstructor();
            constructor.setAccessible(true);
            Constructor<?> c = constructor;
            real = Guard.callAcrossTests("new SpellBook() (book set-up)", () -> Links.construct(c));
        } catch (NoSuchMethodException e) {
            constructionNote = "SpellBook has no parameterless constructor, so the book was created without a constructor call";
        } catch (Throwable t) {
            constructionNote = "new SpellBook() threw " + t + ", so the book was created without a constructor call";
        }
        MockSettings settings = Mockito.withSettings().defaultAnswer(this::answer);
        if (real != null) {
            settings = settings.spiedInstance(real);
        }
        return Mockito.mock(bookClass, settings);
    }

    private Object answer(InvocationOnMock invocation) throws Throwable {
        String signature = Links.signature(invocation.getMethod());
        if (replaced.contains(signature)) {
            return reference(signature, invocation.getMock(), invocation.getArguments());
        }
        return invocation.callRealMethod();
    }

    private Object reference(String signature, Object target, Object[] args) {
        Object[] array = (Object[]) Links.read(spellsField, target);
        switch (signature) {
            case ADD -> {
                if (args[0] == null) {
                    return false;
                }
                for (int i = 0; i < array.length; i++) {
                    if (array[i] == null) {
                        array[i] = args[0];
                        return true;
                    }
                }
                return false;
            }
            case ADD_AT -> {
                int idx = (int) args[1];
                if (idx >= 0 && idx < array.length) {
                    array[idx] = args[0];
                }
                return null;
            }
            case DELETE -> {
                int idx = (int) args[0];
                if (idx >= 0 && idx < array.length) {
                    array[idx] = null;
                }
                return null;
            }
            default -> throw new IllegalStateException("no reference implementation for " + signature);
        }
    }

    /**
     * Returns a copy of the current content of the attribute spells.
     */
    public Object[] slots() {
        Object value = Links.read(spellsField, book);
        return value == null ? null : ((Object[]) value).clone();
    }

    /**
     * Converts a JSON array of spell indices (or null) to the expected slot contents.
     */
    public Object[] expectedSlots(JsonNode expected) {
        Object[] result = new Object[expected.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = expected.get(i).isNull() ? null : spells.get(expected.get(i).asInt());
        }
        return result;
    }

    public String describe(Object[] slots) {
        return spells.describeArray(slots);
    }

    /**
     * The context every SpellBook test reports: the spells, the book before the call and the replaced methods.
     */
    public Context.Builder<?> context() {
        Context.Builder<?> builder = contextBuilder()
            .add("spells (mocks, only their getters are used)", spells.describeAll())
            .add("book.spells before the call", describe(initialSlots));
        if (!replaced.isEmpty()) {
            builder.add("replaced methods", "In this test, " + replaced.stream().map(s -> "SpellBook." + s)
                .collect(Collectors.joining(", ")) + " ran a reference implementation instead of your code");
        }
        if (constructionNote != null) {
            builder.add("note", constructionNote);
        }
        return builder;
    }

    /**
     * Returns the indices at which the two arrays differ (compared by identity).
     */
    public static String differences(Object[] expected, Object[] actual, SpellFixture spells) {
        if (actual == null) {
            return "book.spells is null";
        }
        if (expected.length != actual.length) {
            return "book.spells has length " + actual.length + " instead of " + expected.length;
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < expected.length; i++) {
            if (expected[i] != actual[i]) {
                if (!builder.isEmpty()) {
                    builder.append("; ");
                }
                builder.append("slot ").append(i).append(": expected ").append(spells.describe(expected[i]))
                    .append(", actual ").append(spells.describe(actual[i]));
            }
        }
        return builder.toString();
    }
}
