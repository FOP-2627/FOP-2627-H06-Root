package h06;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.sourcegrade.jagr.api.rubric.TestForSubmission;
import org.tudalgo.algoutils.tutor.general.assertions.Context;
import org.tudalgo.algoutils.tutor.general.json.JsonParameterSet;
import org.tudalgo.algoutils.tutor.general.json.JsonParameterSetTest;

import java.lang.reflect.Modifier;

import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.assertEquals;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.assertTrue;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.contextBuilder;

@TestForSubmission
public class SupportSpellTests {

    @Tag("H6.2.4")
    @Test
    public void testClassStructure() {
        Class<?> support = Links.type("SupportSpell");
        Context context = contextBuilder().add("class", support.getName()).build();
        assertTrue(Modifier.isAbstract(support.getModifiers()) && !support.isInterface(), context,
            r -> "SupportSpell is not an abstract class");
        Links.assertDirectSuperclass(support, Links.type("Spell"), context);
        Links.assertAttribute(support, "effectDuration", int.class, Modifier.PROTECTED, context);
    }

    @Tag("H6.2.4")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.2/H6.2.4.json")
    public void testConstructorAndGetter(JsonParameterSet params) {
        OffensiveSpellTests.assertPassesParametersToSpell("SupportSpell", params.getInt("manaCost"),
            params.getString("spellName"));

        Class<?> support = Links.type("SupportSpell");
        int effectDuration = params.getInt("effectDuration");
        Object spell = Instances.withoutConstructor(support);
        Links.write(Links.field(support, "effectDuration"), spell, effectDuration);
        Context context = contextBuilder()
            .add("attribute effectDuration", effectDuration)
            .add("note", "the attribute was set directly, no constructor was called")
            .build();
        assertEquals(effectDuration, Calls.invoke(support, "getEffectDuration", spell, context), context,
            r -> "getEffectDuration() returned the wrong value");
    }
}
