package h06;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.sourcegrade.jagr.api.rubric.TestForSubmission;
import org.tudalgo.algoutils.tutor.general.assertions.Context;
import org.tudalgo.algoutils.tutor.general.assertions.actual.Actual;
import org.tudalgo.algoutils.tutor.general.assertions.expected.Expected;
import org.tudalgo.algoutils.tutor.general.json.JsonParameterSet;
import org.tudalgo.algoutils.tutor.general.json.JsonParameterSetTest;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.assertTrue;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.callObject;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.contextBuilder;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.fail;

/**
 * H6.4.3. The constructors of the decorator classes are intercepted (see {@link DecoratorCapture}): the tests check
 * which decorators were created with which arguments, independent of the student's decorator implementations.
 */
@TestForSubmission
public class ArtifactTests {

    private static final int MAX_REPORTED = 6;

    @Tag("H6.4.3")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.4/H6.4.3-iceCrown.json")
    public void testIceCrown(JsonParameterSet params) {
        BookFixture fixture = BookFixture.of(params, BookFixture.MODIFIERS, Set.of("FireballSpell", "IceLanceSpell"));
        try (DecoratorCapture capture = new DecoratorCapture(fixture.spells, DecoratorCapture.POWER)) {
            Context context = fixture.context()
                .add("call", "book.iceCrown()")
                .add("decorators", interceptionNote("PowerBoostDecorator"))
                .add("hint", "spells that are already decorated are no FireballSpell or IceLanceSpell objects")
                .build();
            Calls.invoke(fixture.bookClass, "iceCrown", fixture.book, context);
            assertResult(fixture, capture, params.getRootNode().get("expected"), context,
                "iceCrown() did not remove exactly the FireballSpell objects and wrap exactly the IceLanceSpell "
                    + "objects in a new PowerBoostDecorator(spell, 50)");
        }
    }

    @Tag("H6.4.3")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.4/H6.4.3-antiMage.json")
    public void testAntiMage(JsonParameterSet params) {
        BookFixture fixture = BookFixture.of(params, BookFixture.MODIFIERS);
        Method antiMage = Links.method(fixture.bookClass, "antiMage", fixture.bookClass);
        try (DecoratorCapture capture = new DecoratorCapture(fixture.spells, DecoratorCapture.SILENCE)) {
            Context context = fixture.context()
                .add("call", "SpellBook.antiMage(book)")
                .add("decorators", interceptionNote("SilenceDecorator"))
                .build();
            assertTrue(Modifier.isStatic(antiMage.getModifiers()), context, r -> "antiMage(SpellBook) is not static");
            Calls.run(antiMage, null, context, fixture.book);
            assertResult(fixture, capture, params.getRootNode().get("expected"), context,
                "antiMage(SpellBook) did not wrap every spell of the book in a new SilenceDecorator(spell, true)");
        }
    }

    @Tag("H6.4.3")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.4/H6.4.3-inspiration.json")
    public void testInspiration(JsonParameterSet params) {
        BookFixture fixture = BookFixture.of(params, BookFixture.MODIFIERS);
        try (DecoratorCapture capture = new DecoratorCapture(fixture.spells, DecoratorCapture.POWER,
            DecoratorCapture.MANA)) {
            Context context = fixture.context()
                .add("call", "book.inspiration()")
                .add("decorators", interceptionNote("PowerBoostDecorator and ManaBoostDecorator"))
                .add("expected", "every spell with getTargetType() SINGLE_TARGET or AREA_OF_EFFECT is wrapped in "
                    + "PowerBoostDecorator/ManaBoostDecorator objects so that getEffectStrength() is 2 higher and "
                    + "getManaCost() is 2 lower but not below 0; all other slots are unchanged")
                .build();
            Calls.invoke(fixture.bookClass, "inspiration", fixture.book, context);
            assertResult(fixture, capture, params.getRootNode().get("expected"), context,
                "inspiration() did not modify exactly the spells with target type SINGLE_TARGET or AREA_OF_EFFECT "
                    + "correctly using the decorator classes");
        }
    }

    private static String interceptionNote(String decorators) {
        return "the constructor calls of " + decorators + " were intercepted: your decorator classes were not run, "
            + "the created objects record their constructor arguments and behave like correct decorators";
    }

    /**
     * Compares every slot with the expected content: null, an unchanged spell (index), a decorator created with
     * the given arguments or an inspired spell (a chain of Power-/ManaBoostDecorators with the given getter values).
     */
    private static void assertResult(BookFixture fixture, DecoratorCapture capture, JsonNode expected, Context context,
                                     String message) {
        Object[] actual = fixture.slots();
        if (actual == null || actual.length != expected.size()) {
            fail(Expected.of("an array of length " + expected.size()),
                Actual.of(actual == null ? "null" : "length " + actual.length, false), context, r -> message);
            return;
        }
        List<String> problems = new ArrayList<>();
        for (int i = 0; i < actual.length; i++) {
            Context slotContext = contextBuilder().add(context).add("slot", i).build();
            String problem = check(fixture, capture, expected.get(i), actual[i], slotContext);
            if (problem != null) {
                problems.add("slot " + i + ": " + problem);
            }
        }
        if (!problems.isEmpty()) {
            String shown = String.join("; ", problems.subList(0, Math.min(MAX_REPORTED, problems.size())))
                + (problems.size() > MAX_REPORTED ? "; ... (" + problems.size() + " wrong slots)" : "");
            fail(Expected.of("see the slots below"), Actual.of(shown, false), context, r -> message);
        }
    }

    private static String check(BookFixture fixture, DecoratorCapture capture, JsonNode expected, Object actual,
                                Context slotContext) {
        SpellFixture spells = fixture.spells;
        if (expected.isNull()) {
            return actual == null ? null : "expected null, actual " + spells.describe(actual);
        }
        if (expected.isInt()) {
            Object spell = spells.get(expected.asInt());
            return actual == spell ? null : "expected " + spells.describe(spell) + " (unchanged), actual "
                + spells.describe(actual);
        }
        if (expected.has("decorator")) {
            Object spell = spells.get(expected.get("wrapped").asInt());
            Object value = expected.get("arg").isBoolean() ? (Object) expected.get("arg").asBoolean()
                : (Object) expected.get("arg").asInt();
            String expectedText = "new " + expected.get("decorator").asText() + "(" + spells.describe(spell) + ", "
                + value + ")";
            DecoratorCapture.Construction construction = capture.construction(actual);
            boolean ok = construction != null
                && construction.decorator().equals(expected.get("decorator").asText())
                && construction.arguments().size() == 2
                && construction.wrapped() == spell
                && Objects.equals(construction.value(), value);
            return ok ? null : "expected " + expectedText + ", actual " + spells.describe(actual);
        }
        // inspired spell
        Object spell = spells.get(expected.get("inspired").asInt());
        int effect = expected.get("effect").asInt();
        int mana = expected.get("mana").asInt();
        String expectedText = spells.describe(spell) + " wrapped in decorators with getEffectStrength()=" + effect
            + " and getManaCost()=" + mana;
        Object current = actual;
        int decorators = 0;
        while (capture.construction(current) != null) {
            current = capture.construction(current).wrapped();
            decorators++;
        }
        if (decorators == 0 || current != spell) {
            return "expected " + expectedText + ", actual " + spells.describe(actual);
        }
        Class<?> spellType = Links.type("Spell");
        Context context = contextBuilder().add(slotContext).add("slot content", spells.describe(actual)).build();
        Object actualEffect = callObject(() -> Links.invoke(Links.method(spellType, "getEffectStrength"), actual),
            context, r -> "getEffectStrength() of the decorated spell threw an exception");
        Object actualMana = callObject(() -> Links.invoke(Links.method(spellType, "getManaCost"), actual),
            context, r -> "getManaCost() of the decorated spell threw an exception");
        if (!Objects.equals(effect, actualEffect) || !Objects.equals(mana, actualMana)) {
            return "expected " + expectedText + ", actual " + spells.describe(actual) + " with getEffectStrength()="
                + actualEffect + " and getManaCost()=" + actualMana;
        }
        return null;
    }
}
