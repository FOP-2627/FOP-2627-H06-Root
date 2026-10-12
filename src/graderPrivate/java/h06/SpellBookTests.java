package h06;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.sourcegrade.jagr.api.rubric.TestForSubmission;
import org.tudalgo.algoutils.tutor.general.assertions.Context;
import org.tudalgo.algoutils.tutor.general.assertions.actual.Actual;
import org.tudalgo.algoutils.tutor.general.assertions.expected.Expected;
import org.tudalgo.algoutils.tutor.general.json.JsonParameterSet;
import org.tudalgo.algoutils.tutor.general.json.JsonParameterSetTest;
import spoon.reflect.declaration.CtExecutable;
import spoon.reflect.declaration.CtType;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.assertEquals;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.assertNotNull;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.assertTrue;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.contextBuilder;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.fail;

/**
 * H6.4.1. Every test fills the attribute spells directly and replaces the other SpellBook methods that change the
 * book by reference implementations (see {@link BookFixture}).
 */
@TestForSubmission
public class SpellBookTests {

    private static final Set<String> CATCH_TYPES = Set.of("ArrayIndexOutOfBoundsException",
        "IndexOutOfBoundsException", "RuntimeException", "Exception", "Throwable");

    @Tag("H6.4.1")
    @Test
    public void testAttributeAndConstructor() {
        Class<?> book = Links.type("SpellBook");
        Class<?> spell = Links.type("Spell");
        Context context = contextBuilder().add("class", book.getName()).add("call", "new SpellBook()").build();
        Field field = Links.assertAttribute(book, "spells", spell.arrayType(), Modifier.PRIVATE, context);
        Object object = Calls.construct(book, new Class<?>[0], context);
        Object value = Links.read(field, object);
        assertNotNull(value, context, r -> "The constructor did not initialize the array spells");
        Object[] array = (Object[]) value;
        Integer studentSize = Instances.constant("MAX_SPELLBOOK_SIZE");
        boolean lengthOk = array.length == 42 || studentSize != null && array.length == studentSize;
        if (!lengthOk) {
            fail(Expected.of("42 (GameConstants.MAX_SPELLBOOK_SIZE)"), Actual.of(array.length, false), context,
                r -> "The array spells has the wrong length");
        }
        assertTrue(Arrays.stream(array).allMatch(Objects::isNull), context,
            r -> "The array spells of a new book is not empty (all slots must be null)");
    }

    @Tag("H6.4.1")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.4/H6.4.1-addSpell.json")
    public void testAddSpell(JsonParameterSet params) {
        BookFixture fixture = BookFixture.of(params, Set.of(BookFixture.ADD_AT, BookFixture.DELETE));
        Object spell = fixture.spells.get(params.getInt("spell"));
        Context context = fixture.context().add("call", "book.addSpell(" + fixture.spells.describe(spell) + ")").build();
        Object result = Calls.invoke(fixture.bookClass, "addSpell", new Class<?>[]{fixture.spellClass}, fixture.book,
            context, spell);
        assertEquals(true, result, context, r -> "addSpell(Spell) did not return true although the book is not full");
        assertSlots(fixture, params.getRootNode().get("expectedSlots"), context,
            "addSpell(Spell) did not put the spell at the first free position (or changed other slots)");
    }

    @Tag("H6.4.1")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.4/H6.4.1-addSpellFull.json")
    public void testAddSpellFullBook(JsonParameterSet params) {
        BookFixture fixture = BookFixture.of(params, Set.of(BookFixture.ADD_AT, BookFixture.DELETE));
        Object spell = fixture.spells.get(params.getInt("spell"));
        boolean control = params.getRootNode().path("control").asBoolean(false);
        Context context = fixture.context().add("call", "book.addSpell(" + fixture.spells.describe(spell) + ")").build();
        Object result = Calls.invoke(fixture.bookClass, "addSpell", new Class<?>[]{fixture.spellClass}, fixture.book,
            context, spell);
        if (control) {
            assertEquals(true, result, context,
                r -> "addSpell(Spell) did not return true although the book still has a free slot");
            return;
        }
        assertEquals(false, result, context, r -> "addSpell(Spell) did not return false although the book is full");
        assertSlots(fixture, params.getRootNode().get("expectedSlots"), context,
            "addSpell(Spell) changed the book although it is full");
    }

    @Tag("H6.4.1")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.4/H6.4.1-addSpellAt.json")
    public void testAddSpellAtIndex(JsonParameterSet params) {
        BookFixture fixture = BookFixture.of(params, Set.of(BookFixture.ADD, BookFixture.DELETE));
        Object spell = fixture.spells.get(params.getInt("spell"));
        int idx = params.getInt("idx");
        Context context = fixture.context()
            .add("call", "book.addSpell(" + fixture.spells.describe(spell) + ", " + idx + ")")
            .build();
        Calls.invoke(fixture.bookClass, "addSpell", new Class<?>[]{fixture.spellClass, int.class}, fixture.book,
            context, spell, idx);
        assertSlots(fixture, params.getRootNode().get("expectedSlots"), context,
            "addSpell(Spell, int) did not put the spell at the index (or changed other slots)");
    }

    @Tag("H6.4.1")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.4/H6.4.1-deleteSpell.json")
    public void testDeleteSpell(JsonParameterSet params) {
        BookFixture fixture = BookFixture.of(params, Set.of(BookFixture.ADD, BookFixture.ADD_AT));
        int idx = params.getInt("idx");
        Context context = fixture.context().add("call", "book.deleteSpell(" + idx + ")").build();
        Calls.invoke(fixture.bookClass, "deleteSpell", new Class<?>[]{int.class}, fixture.book, context, idx);
        assertSlots(fixture, params.getRootNode().get("expectedSlots"), context,
            "deleteSpell(int) did not set the slot at the index to null (or changed other slots)");
    }

    @Tag("H6.4.1")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.4/H6.4.1-invalidIndex.json")
    public void testInvalidIndex(JsonParameterSet params) {
        BookFixture fixture = BookFixture.of(params, Set.of(BookFixture.ADD));
        JsonNode root = params.getRootNode();
        int idx = params.getInt("idx");
        boolean add = params.getString("method").equals("addSpell");
        boolean control = root.path("control").asBoolean(false);
        Object spell = add ? fixture.spells.get(params.getInt("spell")) : null;
        String call = add ? "book.addSpell(" + fixture.spells.describe(spell) + ", " + idx + ")"
            : "book.deleteSpell(" + idx + ")";
        Context context = fixture.context().add("call", call)
            .add("index", (idx >= 0 && idx < fixture.initialSlots.length ? "valid" : "invalid")
                + (control ? " (this call checks that a valid index is not rejected)" : ""))
            .build();
        Method method = add
            ? Links.method(fixture.bookClass, "addSpell", fixture.spellClass, int.class)
            : Links.method(fixture.bookClass, "deleteSpell", int.class);
        if (add) {
            Calls.run(method, fixture.book, context, spell, idx);
        } else {
            Calls.run(method, fixture.book, context, idx);
        }
        Object[] actual = fixture.slots();
        if (control) {
            assertTrue(!Arrays.equals(fixture.initialSlots, actual), context,
                r -> call + " did not change the book although the index is valid");
            return;
        }
        String differences = BookFixture.differences(fixture.initialSlots, actual, fixture.spells);
        if (!differences.isEmpty()) {
            fail(Expected.of("unchanged book"), Actual.of(differences, false), context,
                r -> call + " changed the book although the index is invalid");
        }
    }

    @Tag("H6.4.1")
    @Test
    public void testIndexCheckedBeforeAccess() {
        Class<?> book = Links.type("SpellBook");
        CtType<?> type = SubmissionSources.type(book);
        List<CtExecutable<?>> methods = SubmissionSources.reachable(List.of(
            SubmissionSources.method(type, "addSpell", "Spell", "int"),
            SubmissionSources.method(type, "deleteSpell", "int")));
        List<String> catches = SubmissionSources.catches(methods, CATCH_TYPES);
        Context context = contextBuilder()
            .add("checked methods", "SpellBook.addSpell(Spell, int), SpellBook.deleteSpell(int) and all methods of "
                + "your submission they call")
            .add("found", catches.toString())
            .build();
        assertTrue(catches.isEmpty(), context, r -> "The index must be checked before the array access; catching "
            + "the ArrayIndexOutOfBoundsException (or a supertype of it) does not fulfil this requirement");
    }

    static void assertSlots(BookFixture fixture, JsonNode expectedNode, Context context, String message) {
        Object[] expected = fixture.expectedSlots(expectedNode);
        Object[] actual = fixture.slots();
        String differences = BookFixture.differences(expected, actual, fixture.spells);
        if (!differences.isEmpty()) {
            fail(Expected.of(fixture.describe(expected)), Actual.of(differences, false), context, r -> message);
        }
    }
}
