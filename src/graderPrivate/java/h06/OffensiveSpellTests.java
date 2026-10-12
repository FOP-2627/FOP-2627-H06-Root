package h06;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.Answers;
import org.sourcegrade.jagr.api.rubric.TestForSubmission;
import org.tudalgo.algoutils.tutor.general.assertions.Context;
import org.tudalgo.algoutils.tutor.general.json.JsonParameterSet;
import org.tudalgo.algoutils.tutor.general.json.JsonParameterSetTest;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.assertEquals;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.assertTrue;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.contextBuilder;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.fail;

@TestForSubmission
public class OffensiveSpellTests {

    @Tag("H6.2.2")
    @Test
    public void testClassStructure() {
        Class<?> offensive = Links.type("OffensiveSpell");
        Context context = contextBuilder().add("class", offensive.getName()).build();
        assertTrue(Modifier.isAbstract(offensive.getModifiers()) && !offensive.isInterface(), context,
            r -> "OffensiveSpell is not an abstract class");
        Links.assertDirectSuperclass(offensive, Links.type("Spell"), context);
        Links.assertAttribute(offensive, "baseDamage", int.class, Modifier.PROTECTED, context);
        Links.assertAttribute(offensive, "secondaryDamage", int.class, Modifier.PROTECTED, context);
    }

    @Tag("H6.2.2")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.2/H6.2.2-constructor.json")
    public void testConstructor(JsonParameterSet params) {
        assertPassesParametersToSpell("OffensiveSpell", params.getInt("manaCost"), params.getString("spellName"));
    }

    @Tag("H6.2.2")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.2/H6.2.2-getters.json")
    public void testDamageGetters(JsonParameterSet params) {
        Class<?> offensive = Links.type("OffensiveSpell");
        int baseDamage = params.getInt("baseDamage");
        int secondaryDamage = params.getInt("secondaryDamage");
        Object spell = Instances.withoutConstructor(offensive);
        Links.write(Links.field(offensive, "baseDamage"), spell, baseDamage);
        Links.write(Links.field(offensive, "secondaryDamage"), spell, secondaryDamage);
        Context context = contextBuilder()
            .add("attribute baseDamage", baseDamage)
            .add("attribute secondaryDamage", secondaryDamage)
            .add("note", "the attributes were set directly, no constructor was called")
            .build();
        assertEquals(baseDamage, Calls.invoke(offensive, "getBaseDamage", spell, context), context,
            r -> "getBaseDamage() returned the wrong value");
        assertEquals(secondaryDamage, Calls.invoke(offensive, "getSecondaryDamage", spell, context), context,
            r -> "getSecondaryDamage() returned the wrong value");
    }

    @Tag("H6.2.2")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.2/H6.2.2-effect.json")
    public void testGetEffectStrength(JsonParameterSet params) {
        Class<?> offensive = Links.type("OffensiveSpell");
        Context.Builder<?> builder = contextBuilder()
            .add("attribute baseDamage", params.getInt("baseDamage"))
            .add("attribute secondaryDamage", params.getInt("secondaryDamage"))
            .add("attribute effectStrength (inherited from Spell)", params.getInt("effectStrength"))
            .add("note", "the attributes were set directly, no constructor was called; getBaseDamage() and "
                + "getSecondaryDamage() ran a reference implementation that returns the attribute");
        Context context = builder.build();
        try {
            offensive.getDeclaredMethod("getEffectStrength");
        } catch (NoSuchMethodException e) {
            fail(context, r -> "OffensiveSpell does not override getEffectStrength()");
        }
        Field base = Links.field(offensive, "baseDamage");
        Field secondary = Links.field(offensive, "secondaryDamage");
        Object spell = Instances.withoutConstructor(offensive, invocation -> {
            if (invocation.getArguments().length == 0 && invocation.getMethod().getName().equals("getBaseDamage")) {
                return Links.read(base, invocation.getMock());
            }
            if (invocation.getArguments().length == 0 && invocation.getMethod().getName().equals("getSecondaryDamage")) {
                return Links.read(secondary, invocation.getMock());
            }
            return Answers.CALLS_REAL_METHODS.answer(invocation);
        });
        Links.write(base, spell, params.getInt("baseDamage"));
        Links.write(secondary, spell, params.getInt("secondaryDamage"));
        SpellFixture.trySet(Links.type("Spell"), spell, "effectStrength", params.getInt("effectStrength"));
        assertEquals(params.getInt("expected"), Calls.invoke(offensive, "getEffectStrength", spell, context), context,
            r -> "getEffectStrength() did not return baseDamage + secondaryDamage");
    }

    /**
     * Checks that the constructor of the given subclass of Spell stores the same values as the student's own
     * Spell(int, String) constructor, i.e. that it passes its parameters on unchanged. If the student's Spell only
     * has a constructor (String, int), the subclass must have the same parameter order (as the sheet requires).
     */
    static void assertPassesParametersToSpell(String className, int manaCost, String spellName) {
        Class<?> type = Links.type(className);
        Class<?> spell = Links.type("Spell");
        boolean swapped = Calls.swappedSpellConstructor(spell);
        String arguments = swapped ? "\"" + spellName + "\", " + manaCost : manaCost + ", \"" + spellName + "\"";
        Context.Builder<?> builder = contextBuilder()
            .add("call", className + "(" + arguments + ")")
            .add("expected", "the attributes manaCost and spellName have the same values as after your own "
                + "constructor call Spell(" + arguments + ")");
        if (swapped) {
            builder.add("note", "your Spell constructor has the parameters (String, int), so the test calls the "
                + "constructor of " + className + " with the same order");
        }
        Context context = builder.build();
        Object reference = Calls.constructSpell(spell, swapped, manaCost, spellName, context);
        Object object = Calls.constructSpell(type, swapped, manaCost, spellName, context);
        for (String attribute : new String[]{"manaCost", "spellName"}) {
            Field field = Links.field(spell, attribute);
            assertEquals(Links.read(field, reference), Links.read(field, object), context,
                r -> "The constructor of " + className + " does not pass " + attribute + " on to Spell");
        }
    }
}
