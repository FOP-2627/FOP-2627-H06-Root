package h06;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.sourcegrade.jagr.api.rubric.TestForSubmission;
import org.tudalgo.algoutils.tutor.general.assertions.Context;
import org.tudalgo.algoutils.tutor.general.json.JsonParameterSet;
import org.tudalgo.algoutils.tutor.general.json.JsonParameterSetTest;

import java.lang.reflect.Field;
import java.util.function.Consumer;

import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.assertEquals;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.assertSame;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.contextBuilder;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.fail;

/**
 * PowerBoostDecorator (H6.3.2), ManaBoostDecorator (H6.3.3) and SilenceDecorator (H6.3.4).
 */
@TestForSubmission
public class ConcreteDecoratorTests {

    // -------------------------------------------------------------------------------------------------- constructors

    @Tag("H6.3.2")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.3/H6.3.2.json")
    public void testPowerBoostConstructor(JsonParameterSet params) {
        assertConstructor("PowerBoostDecorator", "bonusValue", int.class, params.getInt("bonusValue"), params);
    }

    @Tag("H6.3.3")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.3/H6.3.3.json")
    public void testManaBoostConstructor(JsonParameterSet params) {
        assertConstructor("ManaBoostDecorator", "newManaCost", int.class, params.getInt("newManaCost"), params);
    }

    @Tag("H6.3.4")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.3/H6.3.4.json")
    public void testSilenceConstructor(JsonParameterSet params) {
        assertConstructor("SilenceDecorator", "silenceState", boolean.class, params.getBoolean("silenceState"), params);
    }

    // ------------------------------------------------------------------------------------------------------- getters

    @Tag("H6.3.2")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.3/H6.3.2.json")
    public void testPowerBoostGetEffectStrength(JsonParameterSet params) {
        int after = params.getInt("effectAfter");
        assertGetter("PowerBoostDecorator", "bonusValue", int.class, params.getInt("bonusValue"), params,
            state -> state.effect = after, "getEffectStrength() of the wrapped spell returns " + after,
            "getEffectStrength", params.getInt("expected"),
            "getEffectStrength() does not return the effect strength of the wrapped spell plus bonusValue");
    }

    @Tag("H6.3.3")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.3/H6.3.3.json")
    public void testManaBoostGetManaCost(JsonParameterSet params) {
        int after = params.getInt("manaAfter");
        assertGetter("ManaBoostDecorator", "newManaCost", int.class, params.getInt("newManaCost"), params,
            state -> state.mana = after, "getManaCost() of the wrapped spell returns " + after,
            "getManaCost", params.getInt("expected"), "getManaCost() does not return newManaCost");
    }

    @Tag("H6.3.4")
    @ParameterizedTest
    @JsonParameterSetTest("/H6.3/H6.3.4.json")
    public void testSilenceIsActive(JsonParameterSet params) {
        boolean after = params.getBoolean("activeAfter");
        boolean silenceState = params.getBoolean("silenceState");
        assertGetter("SilenceDecorator", "silenceState", boolean.class, silenceState, params,
            state -> state.active = after, "isActive() of the wrapped spell returns " + after,
            "isActive", params.getBoolean("expected"), silenceState
                ? "isActive() must return false if silenceState is true"
                : "isActive() must return isActive() of the wrapped spell if silenceState is false");
    }

    // ------------------------------------------------------------------------------------------------------- helpers

    /**
     * Checks the superclass, that the constructor passes the wrapped spell to SpellDecorator (compared with what the
     * student's own SpellDecorator constructor stores) and that it stores the value in the attribute.
     */
    private static void assertConstructor(String className, String attribute, Class<?> valueType, Object value,
                                          JsonParameterSet params) {
        Class<?> type = Links.type(className);
        Class<?> decorator = Links.type("SpellDecorator");
        Class<?> spell = Links.type("Spell");
        SpellFixture.State state = SpellFixture.State.of(params.getRootNode().get("wrapped"));
        Object wrapped = SpellFixture.mock(spell, state);
        Context context = contextBuilder()
            .add("wrapped spell (mock)", state.describe())
            .add("call", "new " + className + "(wrapped spell, " + value + ")")
            .build();
        Links.assertDirectSuperclass(type, decorator, context);
        Object reference = Calls.construct(decorator, new Class<?>[]{spell}, context, wrapped);
        Object object = Calls.construct(type, new Class<?>[]{spell, valueType}, context, wrapped, value);
        Field wrappedField = Links.field(decorator, "wrappedSpell");
        assertSame(Links.read(wrappedField, reference), Links.read(wrappedField, object),
            contextBuilder().add(context).add("expected", "wrappedSpell has the same value as after your own "
                + "constructor call SpellDecorator(wrapped spell)").build(),
            r -> "The constructor does not pass the wrapped spell on to the constructor of SpellDecorator");
        Field field = attribute(type, attribute, valueType, context);
        assertEquals(value, Links.read(field, object), context,
            r -> "The constructor does not store the parameter in the attribute " + attribute);
    }

    private static Field attribute(Class<?> type, String attribute, Class<?> valueType, Context context) {
        try {
            Field field = type.getDeclaredField(attribute);
            field.setAccessible(true);
            if (field.getType() != valueType) {
                return fail(contextBuilder().add(context).add("declared attributes", Links.describeFields(type)).build(),
                    r -> "The attribute " + attribute + " of " + type.getSimpleName() + " does not have the type "
                        + valueType.getSimpleName());
            }
            return field;
        } catch (NoSuchFieldException e) {
            return fail(contextBuilder().add(context).add("declared attributes", Links.describeFields(type)).build(),
                r -> type.getSimpleName() + " does not declare the attribute " + attribute);
        }
    }

    /**
     * Creates the decorator without a constructor call (wrappedSpell and the value attribute are set directly). If the
     * value attribute does not exist, the decorator is created with its constructor instead. Then the wrapped spell
     * changes and the getter is called.
     */
    private static void assertGetter(String className, String attribute, Class<?> valueType, Object value,
                                     JsonParameterSet params, Consumer<SpellFixture.State> change, String changeText,
                                     String getter, Object expected, String message) {
        Class<?> type = Links.type(className);
        Class<?> decorator = Links.type("SpellDecorator");
        Class<?> spell = Links.type("Spell");
        SpellFixture.State state = SpellFixture.State.of(params.getRootNode().get("wrapped"));
        Object wrapped = SpellFixture.mock(spell, state);
        Context.Builder<?> builder = contextBuilder()
            .add("wrapped spell (mock) at creation", state.describe())
            .add(attribute, value);
        Object object;
        Field field = Links.findField(type, attribute);
        if (field != null && field.getDeclaringClass() == type && field.getType() == valueType) {
            object = Instances.withoutConstructor(type);
            Links.write(Links.field(decorator, "wrappedSpell"), object, wrapped);
            Links.write(field, object, value);
            builder.add("note", "the decorator was created without a constructor call, wrappedSpell and "
                + attribute + " were set directly");
        } else {
            Context context = builder.build();
            object = Calls.construct(type, new Class<?>[]{spell, valueType}, context, wrapped, value);
            Links.write(Links.field(decorator, "wrappedSpell"), object, wrapped);
            builder.add("note", "the decorator was created with new " + className + "(wrapped spell, " + value + ")");
        }
        change.accept(state);
        Context context = builder.add("before the call", changeText).build();
        assertEquals(expected, Calls.invoke(type, getter, object, context), context, r -> message);
    }
}
