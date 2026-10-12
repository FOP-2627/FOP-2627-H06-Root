package h06;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.sourcegrade.jagr.api.rubric.TestForSubmission;
import org.tudalgo.algoutils.tutor.general.assertions.Context;
import org.tudalgo.algoutils.tutor.general.assertions.actual.Actual;
import org.tudalgo.algoutils.tutor.general.assertions.expected.Expected;
import org.tudalgo.algoutils.tutor.general.json.JsonParameterSet;
import org.tudalgo.algoutils.tutor.general.json.JsonParameterSetTest;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.assertEquals;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.fail;

/**
 * H6.4.2. The spells are mocks; some of them are already decorated, i.e. their mana cost is only available via
 * getManaCost() (see the spell descriptions in the context).
 */
@TestForSubmission
public class SpellBookAnalysisTests {

    private static final String EMPTY_SLOT = "[Leerer Slot]";

    @Tag("H6.4.2")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.4/H6.4.2-totalManaCost.json")
    public void testCalculateTotalManaCost(JsonParameterSet params) {
        BookFixture fixture = BookFixture.of(params, BookFixture.MODIFIERS);
        Context context = fixture.context().add("call", "book.calculateTotalManaCost()").build();
        Object actual = Calls.invoke(fixture.bookClass, "calculateTotalManaCost", fixture.book, context);
        assertEquals(params.getInt("expected"), actual, context,
            r -> "calculateTotalManaCost() did not return the sum of getManaCost() of all spells in the book");
    }

    @Tag("H6.4.2")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.4/H6.4.2-printSpellBook.json")
    public void testPrintSpellBook(JsonParameterSet params) {
        BookFixture fixture = BookFixture.of(params, BookFixture.MODIFIERS);
        List<String> expected = new ArrayList<>();
        params.getRootNode().get("expectedLines").forEach(line -> expected.add(line.asText()));
        Context context = fixture.context()
            .add("call", "book.printSpellBook()")
            .add("expected format", "one line per slot (" + expected.size() + " lines): the name of the spell "
                + "(getSpellName()) or " + EMPTY_SLOT + " for an empty slot")
            .build();
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            Calls.invoke(fixture.bookClass, "printSpellBook", fixture.book, context);
        } finally {
            System.out.flush();
            System.setOut(original);
        }
        List<String> actual = new ArrayList<>(Arrays.asList(buffer.toString(StandardCharsets.UTF_8).split("\\R", -1)));
        if (!actual.isEmpty() && actual.get(actual.size() - 1).isEmpty()) {
            actual.remove(actual.size() - 1);
        }
        for (int i = 0; i < Math.max(expected.size(), actual.size()); i++) {
            String expectedLine = i < expected.size() ? expected.get(i) : "(no further line)";
            String actualLine = i < actual.size() ? actual.get(i) : "(no further line)";
            if (!expectedLine.equals(actualLine)) {
                int line = i + 1;
                fail(Expected.of("line " + line + ": \"" + expectedLine + "\""),
                    Actual.of("line " + line + ": \"" + actualLine + "\" (" + actual.size() + " lines in total)", false),
                    context, r -> "printSpellBook() printed a wrong line");
            }
        }
    }
}
