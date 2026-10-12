package h06;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.sourcegrade.jagr.api.rubric.TestForSubmission;
import org.tudalgo.algoutils.tutor.general.assertions.Context;
import org.tudalgo.algoutils.tutor.general.json.JsonParameterSet;
import org.tudalgo.algoutils.tutor.general.json.JsonParameterSetTest;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.assertEquals;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.assertSame;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.assertTrue;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.contextBuilder;

@TestForSubmission
public class SpellDecoratorTests {

    @Tag("H6.3.1")
    @Test
    public void testClassStructure() {
        Class<?> decorator = Links.type("SpellDecorator");
        Context context = contextBuilder().add("class", decorator.getName()).build();
        assertTrue(Modifier.isAbstract(decorator.getModifiers()) && !decorator.isInterface(), context,
            r -> "SpellDecorator is not an abstract class");
        Links.assertDirectSuperclass(decorator, Links.type("Spell"), context);
        Links.assertAttribute(decorator, "wrappedSpell", Links.type("Spell"), Modifier.PROTECTED, context);
    }

    @Tag("H6.3.1")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.3/H6.3.1-constructor.json")
    public void testConstructor(JsonParameterSet params) {
        Class<?> decorator = Links.type("SpellDecorator");
        Class<?> spell = Links.type("Spell");
        SpellFixture.State state = SpellFixture.State.of(params.getRootNode().get("wrapped"));
        Object wrapped = SpellFixture.mock(spell, state);
        boolean swapped = Calls.swappedSpellConstructor(spell);
        Context context = contextBuilder()
            .add("wrapped spell (mock)", state.describe())
            .add("call", "SpellDecorator(wrapped spell)")
            .add("expected", "wrappedSpell is the wrapped spell; manaCost and spellName have the values your own "
                + "constructor call Spell(" + (swapped ? "\"" + state.name + "\", " + state.mana
                : state.mana + ", \"" + state.name + "\"") + ") stores")
            .build();
        Object reference = Calls.constructSpell(spell, swapped, state.mana, state.name, context);
        Object object = Calls.construct(decorator, new Class<?>[]{spell}, context, wrapped);
        assertSame(wrapped, Links.read(Links.field(decorator, "wrappedSpell"), object), context,
            r -> "The constructor did not store the wrapped spell in wrappedSpell");
        for (String attribute : new String[]{"manaCost", "spellName"}) {
            Field field = Links.field(spell, attribute);
            assertEquals(Links.read(field, reference), Links.read(field, object), context,
                r -> "The constructor did not call the constructor of Spell with the values of the wrapped spell ("
                    + attribute + " differs)");
        }
    }

    @Tag("H6.3.1")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.3/H6.3.1-delegation.json")
    public void testNameTargetManaDelegation(JsonParameterSet params) {
        assertDelegation(params, "getSpellName", "getTargetType", "getManaCost");
    }

    @Tag("H6.3.1")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.3/H6.3.1-delegation.json")
    public void testActiveEffectDelegation(JsonParameterSet params) {
        assertDelegation(params, "isActive", "getEffectStrength");
    }

    /**
     * Creates a SpellDecorator without calling a constructor, sets wrappedSpell to a mock and the inherited Spell
     * attributes to different values and checks that the getters return the values of the wrapped spell.
     */
    private static void assertDelegation(JsonParameterSet params, String... getters) {
        Class<?> decorator = Links.type("SpellDecorator");
        Class<?> spell = Links.type("Spell");
        JsonNode root = params.getRootNode();
        SpellFixture.State state = SpellFixture.State.of(root.get("wrapped"));
        SpellFixture.State own = SpellFixture.State.of(root.get("own"));
        Object wrapped = SpellFixture.mock(spell, state);
        Object object = Instances.withoutConstructor(decorator);
        Links.write(Links.field(decorator, "wrappedSpell"), object, wrapped);
        SpellFixture.setSpellFields(object, own.name, Links.targetType(own.target), own.mana, own.active, own.effect);
        Context context = contextBuilder()
            .add("wrapped spell (mock)", state.describe())
            .add("attributes of the decorator inherited from Spell", "spellName=\"" + own.name + "\", targetType="
                + Links.describeTargetType(own.target) + ", manaCost=" + own.mana + ", isActive=" + own.active
                + ", effectStrength=" + own.effect)
            .add("note", "the decorator was created without a constructor call, wrappedSpell was set directly")
            .build();
        Object[] expected = {state.name, Links.targetType(state.target), state.mana, state.active, state.effect};
        String[] all = {"getSpellName", "getTargetType", "getManaCost", "isActive", "getEffectStrength"};
        for (String getter : getters) {
            int index = java.util.Arrays.asList(all).indexOf(getter);
            Object actual = Calls.invoke(decorator, getter, object, context);
            assertEquals(expected[index], actual, context,
                r -> getter + "() does not return the value of the wrapped spell");
        }
    }
}
