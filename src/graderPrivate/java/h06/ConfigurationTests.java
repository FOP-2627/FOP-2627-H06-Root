package h06;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.sourcegrade.jagr.api.rubric.TestForSubmission;
import org.tudalgo.algoutils.tutor.general.assertions.Context;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.assertEquals;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.assertTrue;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.contextBuilder;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.fail;

@TestForSubmission
public class ConfigurationTests {

    private static final Map<String, Integer> CONSTANTS = new LinkedHashMap<>();

    static {
        CONSTANTS.put("ICE_SPEAR_DAMAGE", 15);
        CONSTANTS.put("FIRE_BALL_DAMAGE", 25);
        CONSTANTS.put("BURN_DAMAGE", 5);
        CONSTANTS.put("MAX_SPELLBOOK_SIZE", 42);
    }

    @Tag("H6.1.1")
    @Test
    public void testGameConstants() {
        Class<?> type = Links.type("GameConstants");
        Context classContext = contextBuilder().add("class", type.getName()).build();
        assertTrue(Modifier.isPublic(type.getModifiers()), classContext, r ->
            "GameConstants is not public, so its constants are not accessible from every package");
        for (Map.Entry<String, Integer> constant : CONSTANTS.entrySet()) {
            String name = constant.getKey();
            Context context = contextBuilder()
                .add("class", type.getName())
                .add("expected constant", "public static final int " + name + " = " + constant.getValue())
                .build();
            Field field;
            try {
                field = type.getDeclaredField(name);
                field.setAccessible(true);
            } catch (NoSuchFieldException e) {
                fail(contextBuilder().add(context).add("declared attributes", Links.describeFields(type)).build(),
                    r -> "GameConstants does not declare the constant " + name);
                return;
            }
            int modifiers = field.getModifiers();
            Context fieldContext = contextBuilder().add(context)
                .add("actual attribute", (Modifier.toString(modifiers) + " " + field.getType().getSimpleName() + " "
                    + name).trim())
                .build();
            assertTrue(Modifier.isPublic(modifiers) && Modifier.isStatic(modifiers), fieldContext, r ->
                name + " must be public and static so that it can be accessed without an instance from every package");
            assertTrue(Modifier.isFinal(modifiers), fieldContext, r -> name + " is not a constant (final is missing)");
            assertTrue(field.getType() == int.class, fieldContext, r -> name + " does not have the type int");
            Object value = Links.read(field, null);
            assertEquals(constant.getValue(), value, fieldContext, r -> name + " has the wrong value");
        }
    }

    @Tag("H6.1.2")
    @Test
    public void testTargetType() {
        Class<?> type = Links.type("TargetType");
        Set<String> expected = new TreeSet<>(Set.of("SINGLE_TARGET", "AREA_OF_EFFECT", "SELF"));
        Context context = contextBuilder()
            .add("class", type.getName())
            .add("expected constants (any order)", expected.toString())
            .build();
        assertTrue(type.isEnum(), context, r -> "TargetType is not an enum");
        Set<String> actual = Arrays.stream(type.getEnumConstants())
            .map(c -> ((Enum<?>) c).name())
            .collect(Collectors.toCollection(TreeSet::new));
        assertEquals(expected, actual, context, r -> "TargetType does not have exactly the expected constants");
    }
}
