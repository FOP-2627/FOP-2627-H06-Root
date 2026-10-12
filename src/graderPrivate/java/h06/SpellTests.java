package h06;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.sourcegrade.jagr.api.rubric.TestForSubmission;
import org.tudalgo.algoutils.tutor.general.assertions.Context;
import org.tudalgo.algoutils.tutor.general.json.JsonParameterSet;
import org.tudalgo.algoutils.tutor.general.json.JsonParameterSetTest;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.assertEquals;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.assertSame;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.assertTrue;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.contextBuilder;

@TestForSubmission
public class SpellTests {

    private static final String[][] GETTERS = {
        {"getSpellName", "spellName"},
        {"getTargetType", "targetType"},
        {"getManaCost", "manaCost"},
        {"isActive", "isActive"},
        {"getEffectStrength", "effectStrength"},
    };

    @Tag("H6.2.1")
    @Test
    public void testClassStructure() {
        Class<?> spell = Links.type("Spell");
        Class<?> targetType = Links.type("TargetType");
        Context context = contextBuilder().add("class", spell.getName()).build();
        assertTrue(Modifier.isAbstract(spell.getModifiers()) && !spell.isInterface(), context,
            r -> "Spell is not an abstract class");
        Links.assertAttribute(spell, "spellName", String.class, Modifier.PROTECTED, context);
        Links.assertAttribute(spell, "targetType", targetType, Modifier.PROTECTED, context);
        Links.assertAttribute(spell, "manaCost", int.class, Modifier.PROTECTED, context);
        Links.assertAttribute(spell, "isActive", boolean.class, Modifier.PROTECTED, context);
        Links.assertAttribute(spell, "effectStrength", int.class, Modifier.PROTECTED, context);
    }

    @Tag("H6.2.1")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.2/H6.2.1-constructor.json")
    public void testConstructor(JsonParameterSet params) {
        Class<?> spell = Links.type("Spell");
        int manaCost = params.getInt("manaCost");
        String spellName = params.getString("spellName");
        Context context = contextBuilder()
            .add("call", "Spell(" + manaCost + ", \"" + spellName + "\")")
            .add("note", "Spell is abstract, the test uses an anonymous subclass that only calls this constructor")
            .build();
        Object object = Calls.construct(spell, new Class<?>[]{int.class, String.class}, context, manaCost, spellName);
        assertEquals(manaCost, Links.read(Links.field(spell, "manaCost"), object), context,
            r -> "The constructor did not store manaCost correctly");
        assertEquals(spellName, Links.read(Links.field(spell, "spellName"), object), context,
            r -> "The constructor did not store spellName correctly");
        assertEquals(true, Links.read(Links.field(spell, "isActive"), object), context,
            r -> "The constructor did not set isActive to true");
    }

    @Tag("H6.2.1")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.2/H6.2.1-getters.json")
    public void testGetters(JsonParameterSet params) {
        Class<?> spell = Links.type("Spell");
        Object object = Instances.withoutConstructor(spell);
        Object[] values = {
            params.getString("spellName"),
            Links.targetType(params.getString("targetType")),
            params.getInt("manaCost"),
            params.getBoolean("isActive"),
            params.getInt("effectStrength"),
        };
        Context.Builder<?> builder = contextBuilder();
        for (int i = 0; i < GETTERS.length; i++) {
            Links.write(Links.field(spell, GETTERS[i][1]), object, values[i]);
            builder.add("attribute " + GETTERS[i][1], values[i]);
        }
        Context context = builder
            .add("note", "the attributes were set directly, no constructor was called")
            .build();
        for (int i = 0; i < GETTERS.length; i++) {
            String getter = GETTERS[i][0];
            Method method = Links.method(spell, getter);
            assertTrue(Modifier.isPublic(method.getModifiers()), context, r -> getter + "() is not public");
            Object actual = Calls.invoke(spell, getter, object, context);
            Object expected = values[i];
            if (expected instanceof Enum<?>) {
                assertSame(expected, actual, context, r -> getter + "() returned the wrong value");
            } else {
                assertEquals(expected, actual, context, r -> getter + "() returned the wrong value");
            }
        }
    }
}
