package h06;

import com.fasterxml.jackson.databind.JsonNode;
import org.mockito.Answers;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Builds spells from the JSON spell specs (see the generator script). Every spell is a Mockito mock of the student's
 * class whose getters return the values of a {@link State}, so the tests of other classes do not depend on the
 * student's spell implementations.
 */
public final class SpellFixture {

    private final List<Object> spells = new ArrayList<>();
    private final List<String> descriptions = new ArrayList<>();
    private final Map<Object, String> names = new IdentityHashMap<>();

    /**
     * Creates the spells for the given array of spell specs. Kinds in {@code requiredKinds} must exist as classes,
     * for all other kinds a missing class is replaced by a mock of Spell.
     */
    public static SpellFixture of(JsonNode specs, Set<String> requiredKinds) {
        SpellFixture fixture = new SpellFixture();
        if (specs != null) {
            for (JsonNode spec : specs) {
                fixture.add(spec, requiredKinds);
            }
        }
        return fixture;
    }

    private void add(JsonNode spec, Set<String> requiredKinds) {
        String kind = spec.path("kind").asText("Spell");
        Class<?> type = requiredKinds.contains(kind) ? Links.type(kind) : Links.findType(kind);
        if (type == null) {
            type = Links.type("Spell");
        }
        State state = State.of(spec);
        boolean decorated = spec.path("decorated").asBoolean(false);
        int id = spells.size();
        Object spell = mock(type, state);
        if (decorated) {
            setSpellFields(spell, state.name, null, spec.path("fieldMana").asInt(), true, 0);
        }
        spells.add(spell);
        names.put(spell, "#" + id);
        descriptions.add("#" + id + " = " + (decorated ? "already decorated spell" : type.getSimpleName())
            + state.describe()
            + (decorated ? " (its own Spell attributes are those of a SpellDecorator: targetType=null, manaCost="
            + spec.path("fieldMana").asInt() + ", so only the getters return the values listed)" : ""));
    }

    public Object get(int id) {
        return spells.get(id);
    }

    public int size() {
        return spells.size();
    }

    /**
     * Registers a short description for an object created during the test, e.g. a decorator.
     */
    public void register(Object object, String description) {
        names.put(object, description);
    }

    /**
     * Returns "#id" for a spell of this fixture, the registered description of another object or its class.
     */
    public String describe(Object object) {
        if (object == null) {
            return "null";
        }
        String name = names.get(object);
        return name != null ? name : "object of class " + object.getClass().getSimpleName();
    }

    /**
     * Describes all spells of this fixture with the values their getters return.
     */
    public String describeAll() {
        return spells.isEmpty() ? "none" : String.join("; ", descriptions);
    }

    /**
     * Describes the occupied slots of a spell array.
     */
    public String describeArray(Object[] slots) {
        if (slots == null) {
            return "null";
        }
        String content = IntStream.range(0, slots.length)
            .filter(i -> slots[i] != null)
            .mapToObj(i -> i + "=" + describe(slots[i]))
            .collect(Collectors.joining(", "));
        return "length " + slots.length + ", " + (content.isEmpty() ? "all slots null"
            : "occupied slots {" + content + "}, all other slots null");
    }

    // ------------------------------------------------------------------------------------------------------- mocking

    /**
     * Creates a mock of the given spell class whose getters return the values of the state at call time. The Spell
     * attributes of the mock are set to the same values.
     */
    public static Object mock(Class<?> type, State state) {
        Object spell = Mockito.mock(type, Mockito.withSettings().defaultAnswer(new StateAnswer(state)).stubOnly());
        setSpellFields(spell, state.name, state.target == null ? null : Links.targetType(state.target), state.mana,
            state.active, state.effect);
        return spell;
    }

    /**
     * Sets the attributes declared in the student's class Spell, as far as they exist with a matching type.
     */
    public static void setSpellFields(Object spell, String name, Object target, int mana, boolean active, int effect) {
        Class<?> spellType = Links.type("Spell");
        trySet(spellType, spell, "spellName", name);
        trySet(spellType, spell, "targetType", target);
        trySet(spellType, spell, "manaCost", mana);
        trySet(spellType, spell, "isActive", active);
        trySet(spellType, spell, "effectStrength", effect);
    }

    static void trySet(Class<?> type, Object target, String name, Object value) {
        Field field = Links.findField(type, name);
        if (field == null || java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
            return;
        }
        try {
            field.set(target, value);
        } catch (IllegalArgumentException | IllegalAccessException ignored) {
            // attribute with another type: the attribute test reports this
        }
    }

    /**
     * The values the getters of a mocked spell return.
     */
    public static final class State {

        public String name;
        public String target;
        public int mana;
        public int effect;
        public boolean active;

        /**
         * Reads a spell spec; missing values get the defaults of the generator script.
         */
        public static State of(JsonNode spec) {
            State state = new State();
            state.name = spec.path("name").asText();
            state.target = spec.path("target").asText("SINGLE_TARGET");
            state.mana = spec.path("mana").asInt(1);
            state.effect = spec.path("effect").asInt(0);
            state.active = spec.path("active").asBoolean(true);
            return state;
        }

        public String describe() {
            return "{getSpellName()=\"" + name + "\", getTargetType()=" + Links.describeTargetType(target)
                + ", getManaCost()=" + mana + ", getEffectStrength()=" + effect + ", isActive()=" + active + "}";
        }
    }

    private record StateAnswer(State state) implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            if (invocation.getArguments().length == 0) {
                switch (invocation.getMethod().getName()) {
                    case "getSpellName":
                        return state.name;
                    case "getTargetType":
                        return state.target == null ? null : Links.targetType(state.target);
                    case "getManaCost":
                        return state.mana;
                    case "isActive":
                        return state.active;
                    case "getEffectStrength":
                        return state.effect;
                    default:
                        break;
                }
            }
            return Answers.RETURNS_DEFAULTS.answer(invocation);
        }
    }
}
