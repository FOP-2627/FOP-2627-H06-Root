package h06;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.sourcegrade.jagr.api.rubric.TestForSubmission;
import org.tudalgo.algoutils.tutor.general.assertions.Context;
import org.tudalgo.algoutils.tutor.general.assertions.actual.Actual;
import org.tudalgo.algoutils.tutor.general.assertions.expected.Expected;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.assertEquals;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.contextBuilder;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.fail;

/**
 * IceLanceSpell, FireballSpell (H6.2.3) and HealSpell (H6.2.5). The attributes set by the superclass constructor are
 * compared with what the student's own superclass constructor stores for the required arguments, so that a mistake in
 * Spell, OffensiveSpell or SupportSpell is not counted again here. A damage value may be the sheet value or the value of
 * the student's own constant in GameConstants. As the hint in H6.2.1 allows, targetType and effectStrength may also be
 * provided by a getter that overrides the getter of Spell.
 */
@TestForSubmission
public class ConcreteSpellTests {

    @Tag("H6.2.3")
    @Test
    public void testIceLanceSpell() {
        Object spell = createAndCheckSuperCall("IceLanceSpell", "OffensiveSpell", 3, "IceLance");
        Context context = context("IceLanceSpell");
        Class<?> offensive = Links.type("OffensiveSpell");
        assertConstant(offensive, spell, "baseDamage", 15, "ICE_SPEAR_DAMAGE", context);
        assertEquals(0, Links.read(Links.field(offensive, "secondaryDamage"), spell), context,
            r -> "IceLanceSpell has the wrong secondaryDamage");
        assertAttributeOrGetter("IceLanceSpell", spell, "targetType", "getTargetType",
            Links.targetType("SINGLE_TARGET"), context);
    }

    @Tag("H6.2.3")
    @Test
    public void testFireballSpell() {
        Object spell = createAndCheckSuperCall("FireballSpell", "OffensiveSpell", 4, "FireBall");
        Context context = context("FireballSpell");
        Class<?> offensive = Links.type("OffensiveSpell");
        assertConstant(offensive, spell, "baseDamage", 25, "FIRE_BALL_DAMAGE", context);
        assertConstant(offensive, spell, "secondaryDamage", 5, "BURN_DAMAGE", context);
        assertAttributeOrGetter("FireballSpell", spell, "targetType", "getTargetType",
            Links.targetType("AREA_OF_EFFECT"), context);
    }

    @Tag("H6.2.5")
    @Test
    public void testHealSpell() {
        Object spell = createAndCheckSuperCall("HealSpell", "SupportSpell", 2, "HealSpell");
        Context context = context("HealSpell");
        assertAttributeOrGetter("HealSpell", spell, "effectStrength", "getEffectStrength", 2, context);
        assertEquals(4, Links.read(Links.field(Links.type("SupportSpell"), "effectDuration"), spell), context,
            r -> "HealSpell has the wrong effectDuration");
        assertAttributeOrGetter("HealSpell", spell, "targetType", "getTargetType", Links.targetType("SELF"), context);
    }

    private static Context context(String className) {
        return contextBuilder().add("call", "new " + className + "()").build();
    }

    /**
     * Checks the superclass, creates an object with the parameterless constructor and checks manaCost and spellName
     * against the student's own superclass constructor called with the required arguments (in the parameter order of
     * the student's superclass constructor, see {@link Calls#swappedSpellConstructor}).
     */
    private static Object createAndCheckSuperCall(String className, String superName, int manaCost, String spellName) {
        Class<?> type = Links.type(className);
        Class<?> superType = Links.type(superName);
        Class<?> spellType = Links.type("Spell");
        boolean swapped = Calls.swappedSpellConstructor(superType);
        Context context = contextBuilder()
            .add("call", "new " + className + "()")
            .add("expected superclass constructor call", superName + "("
                + (swapped ? "\"" + spellName + "\", " + manaCost : manaCost + ", \"" + spellName + "\"") + ")")
            .build();
        Links.assertDirectSuperclass(type, superType, context);
        Object spell = Calls.construct(type, new Class<?>[0], context);
        Object reference = Calls.constructSpell(superType, swapped, manaCost, spellName, context);
        for (String attribute : new String[]{"manaCost", "spellName"}) {
            Field field = Links.field(spellType, attribute);
            Context attributeContext = contextBuilder().add(context)
                .add("expected " + attribute, Links.read(field, reference) + " (the value your " + superName
                    + " constructor stores for these arguments)")
                .build();
            assertEquals(Links.read(field, reference), Links.read(field, spell), attributeContext,
                r -> className + " has the wrong " + attribute);
        }
        return spell;
    }

    /**
     * The attribute must have the sheet value or the value of the student's constant (constants are inlined).
     */
    private static void assertConstant(Class<?> owner, Object spell, String attribute, int sheetValue, String constant,
                                       Context context) {
        Object actual = Links.read(Links.field(owner, attribute), spell);
        Set<Integer> allowed = new LinkedHashSet<>();
        allowed.add(sheetValue);
        Integer studentValue = Instances.constant(constant);
        if (studentValue != null) {
            allowed.add(studentValue);
        }
        if (allowed.stream().noneMatch(v -> Objects.equals(v, actual))) {
            fail(Expected.of(sheetValue + " (GameConstants." + constant + ")"), Actual.of(actual, false),
                contextBuilder().add(context).add("attribute", attribute).build(),
                r -> spell.getClass().getSimpleName() + " has the wrong " + attribute);
        }
    }

    /**
     * The attribute of Spell must have the expected value, or a class below Spell overrides the getter and the getter
     * returns the expected value (the hint in H6.2.1 allows both). The getter of Spell itself is not called, so a
     * mistake in Spell is not counted again here.
     */
    private static void assertAttributeOrGetter(String className, Object spell, String attribute, String getter,
                                                Object expected, Context context) {
        Class<?> spellType = Links.type("Spell");
        Object attributeValue = Links.read(Links.field(spellType, attribute), spell);
        if (Objects.equals(expected, attributeValue)) {
            return;
        }
        Method method = Links.findMethod(spell.getClass(), getter);
        boolean overridden = method != null && method.getDeclaringClass() != spellType;
        Object getterValue = overridden ? Calls.invoke(spell.getClass(), getter, spell, context) : null;
        if (overridden && Objects.equals(expected, getterValue)) {
            return;
        }
        fail(Expected.of(expected + " (in the attribute " + attribute + " or returned by an overridden " + getter
                + "())"),
            Actual.of("attribute " + attribute + " = " + attributeValue + ", " + (overridden
                ? getter + "() of " + method.getDeclaringClass().getSimpleName() + " returns " + getterValue
                : getter + "() is not overridden"), false),
            context, r -> className + " has the wrong " + attribute);
    }
}
