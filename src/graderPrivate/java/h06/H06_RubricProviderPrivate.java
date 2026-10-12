package h06;

import org.sourcegrade.jagr.api.rubric.Criterion;
import org.sourcegrade.jagr.api.rubric.JUnitTestRef;
import org.sourcegrade.jagr.api.rubric.Rubric;
import org.sourcegrade.jagr.api.rubric.RubricProvider;
import org.sourcegrade.jagr.api.testing.ClassTransformerOrder;
import org.sourcegrade.jagr.api.testing.RubricConfiguration;
import org.tudalgo.algoutils.tutor.general.json.JsonParameterSet;

import static org.tudalgo.algoutils.tutor.general.jagr.RubricUtils.criterion;

public class H06_RubricProviderPrivate implements RubricProvider {

    // ============================================================================
    //                                    H6.1
    // ============================================================================

    private static final Criterion H6_1_1 = Criterion.builder()
        .shortDescription("H6.1.1 | Spielkonstanten")
        .maxPoints(1)
        .minPoints(0)
        .addChildCriteria(
            criterion("Alle vier Konstanten sind global zugänglich und haben die korrekten Typen und Werte.",
                JUnitTestRef.ofMethod(() -> ConfigurationTests.class.getDeclaredMethod("testGameConstants")))
        )
        .build();

    private static final Criterion H6_1_2 = Criterion.builder()
        .shortDescription("H6.1.2 | Zieltypen des Zaubers")
        .maxPoints(1)
        .minPoints(0)
        .addChildCriteria(
            criterion("Die Enumeration TargetType wurde vollständig und korrekt erstellt.",
                JUnitTestRef.ofMethod(() -> ConfigurationTests.class.getDeclaredMethod("testTargetType")))
        )
        .build();

    // ============================================================================
    //                                    H6.2
    // ============================================================================

    private static final Criterion H6_2_1 = Criterion.builder()
        .shortDescription("H6.2.1 | Basisklasse für Spells")
        .maxPoints(3)
        .minPoints(0)
        .addChildCriteria(
            criterion("Die Klasse Spell ist abstrakt und besitzt alle fünf Attribute mit korrektem Typ und korrekter Sichtbarkeit.",
                JUnitTestRef.ofMethod(() -> SpellTests.class.getDeclaredMethod("testClassStructure"))),
            criterion("Der Konstruktor initialisiert manaCost und spellName korrekt und setzt isActive auf true.",
                JUnitTestRef.ofMethod(() -> SpellTests.class.getDeclaredMethod("testConstructor", JsonParameterSet.class))),
            criterion("Alle Getter-Methoden sind public und geben die korrekten Werte zurück.",
                JUnitTestRef.ofMethod(() -> SpellTests.class.getDeclaredMethod("testGetters", JsonParameterSet.class)))
        )
        .build();
    private static final Criterion H6_2_2 = Criterion.builder()
        .shortDescription("H6.2.2 | Basisklasse für OffensiveSpell")
        .maxPoints(3)
        .minPoints(0)
        .addChildCriteria(
            criterion("Die Klasse OffensiveSpell ist abstrakt, erbt von Spell und besitzt die protected Attribute baseDamage und secondaryDamage.",
                JUnitTestRef.ofMethod(() -> OffensiveSpellTests.class.getDeclaredMethod("testClassStructure"))),
            criterion("Der Konstruktor reicht die Parameter an Spell weiter. " +
                    "Die Getter getBaseDamage() und getSecondaryDamage() sind korrekt implementiert.",
                JUnitTestRef.ofMethod(() -> OffensiveSpellTests.class.getDeclaredMethod(
                    "testConstructor", JsonParameterSet.class)),
                JUnitTestRef.ofMethod(() -> OffensiveSpellTests.class.getDeclaredMethod(
                    "testDamageGetters", JsonParameterSet.class))),
            criterion("getEffectStrength() wurde überschrieben und gibt die Summe aus baseDamage und secondaryDamage zurück.",
                JUnitTestRef.ofMethod(() -> OffensiveSpellTests.class.getDeclaredMethod(
                    "testGetEffectStrength", JsonParameterSet.class)))
        )
        .build();
    private static final Criterion H6_2_3 = Criterion.builder()
        .shortDescription("H6.2.3 | Konkrete Klassen für OffensiveSpell")
        .maxPoints(2)
        .minPoints(0)
        .addChildCriteria(
            criterion("IceLanceSpell erbt von OffensiveSpell und wurde mit allen korrekten Werten initialisiert.",
                JUnitTestRef.ofMethod(() -> ConcreteSpellTests.class.getDeclaredMethod("testIceLanceSpell"))),
            criterion("FireballSpell erbt von OffensiveSpell und wurde mit allen korrekten Werten initialisiert.",
                JUnitTestRef.ofMethod(() -> ConcreteSpellTests.class.getDeclaredMethod("testFireballSpell")))
        )
        .build();
    private static final Criterion H6_2_4 = Criterion.builder()
        .shortDescription("H6.2.4 | Basisklasse für SupportSpell")
        .maxPoints(1)
        .minPoints(0)
        .addChildCriteria(
            criterion("Die Klasse SupportSpell ist abstrakt und erbt von Spell. " +
                    "Das Attribut, der Konstruktor und der Getter wurden korrekt implementiert.",
                JUnitTestRef.ofMethod(() -> SupportSpellTests.class.getDeclaredMethod("testClassStructure")),
                JUnitTestRef.ofMethod(() -> SupportSpellTests.class.getDeclaredMethod(
                    "testConstructorAndGetter", JsonParameterSet.class)))
        )
        .build();
    private static final Criterion H6_2_5 = Criterion.builder()
        .shortDescription("H6.2.5 | Konkrete Klasse für SupportSpell")
        .maxPoints(1)
        .minPoints(0)
        .addChildCriteria(
            criterion("HealSpell erbt von SupportSpell und wurde mit allen korrekten Werten initialisiert.",
                JUnitTestRef.ofMethod(() -> ConcreteSpellTests.class.getDeclaredMethod("testHealSpell")))
        )
        .build();

    // ============================================================================
    //                                    H6.3
    // ============================================================================

    private static final Criterion H6_3_1 = Criterion.builder()
        .shortDescription("H6.3.1 | Abstrakter Basis-Decorator")
        .maxPoints(4)
        .minPoints(0)
        .addChildCriteria(
            criterion("Die Klasse SpellDecorator ist abstrakt, erbt von Spell und besitzt das protected Attribut wrappedSpell.",
                JUnitTestRef.ofMethod(() -> SpellDecoratorTests.class.getDeclaredMethod("testClassStructure"))),
            criterion("Der Konstruktor initialisiert wrappedSpell und ruft den Konstruktor von Spell mit den korrekten Werten auf.",
                JUnitTestRef.ofMethod(() -> SpellDecoratorTests.class.getDeclaredMethod(
                    "testConstructor", JsonParameterSet.class))),
            criterion("getSpellName(), getTargetType() und getManaCost() sind korrekt überschrieben.",
                JUnitTestRef.ofMethod(() -> SpellDecoratorTests.class.getDeclaredMethod(
                    "testNameTargetManaDelegation", JsonParameterSet.class))),
            criterion("isActive() und getEffectStrength() sind korrekt überschrieben.",
                JUnitTestRef.ofMethod(() -> SpellDecoratorTests.class.getDeclaredMethod(
                    "testActiveEffectDelegation", JsonParameterSet.class)))
        )
        .build();
    private static final Criterion H6_3_2 = Criterion.builder()
        .shortDescription("H6.3.2 | PowerBoostDecorator")
        .maxPoints(2)
        .minPoints(0)
        .addChildCriteria(
            criterion("Die Klasse erbt von SpellDecorator. Der Konstruktor wurde korrekt implementiert.",
                JUnitTestRef.ofMethod(() -> ConcreteDecoratorTests.class.getDeclaredMethod(
                    "testPowerBoostConstructor", JsonParameterSet.class))),
            criterion("getEffectStrength() ist korrekt überschrieben.",
                JUnitTestRef.ofMethod(() -> ConcreteDecoratorTests.class.getDeclaredMethod(
                    "testPowerBoostGetEffectStrength", JsonParameterSet.class)))
        )
        .build();
    private static final Criterion H6_3_3 = Criterion.builder()
        .shortDescription("H6.3.3 | ManaBoostDecorator")
        .maxPoints(2)
        .minPoints(0)
        .addChildCriteria(
            criterion("Die Klasse erbt von SpellDecorator. Der Konstruktor wurde korrekt implementiert.",
                JUnitTestRef.ofMethod(() -> ConcreteDecoratorTests.class.getDeclaredMethod(
                    "testManaBoostConstructor", JsonParameterSet.class))),
            criterion("getManaCost() ist korrekt überschrieben.",
                JUnitTestRef.ofMethod(() -> ConcreteDecoratorTests.class.getDeclaredMethod(
                    "testManaBoostGetManaCost", JsonParameterSet.class)))
        )
        .build();

    private static final Criterion H6_3_4 = Criterion.builder()
        .shortDescription("H6.3.4 | SilenceDecorator")
        .maxPoints(2)
        .minPoints(0)
        .addChildCriteria(
            criterion("Die Klasse erbt von SpellDecorator. Der Konstruktor wurde korrekt implementiert.",
                JUnitTestRef.ofMethod(() -> ConcreteDecoratorTests.class.getDeclaredMethod(
                    "testSilenceConstructor", JsonParameterSet.class))),
            criterion("isActive() gibt bei silenceState == true immer false zurück und bei silenceState == false den Zustand des wrappedSpell.",
                JUnitTestRef.ofMethod(() -> ConcreteDecoratorTests.class.getDeclaredMethod(
                    "testSilenceIsActive", JsonParameterSet.class)))
        )
        .build();

    // ============================================================================
    //                                    H6.4
    // ============================================================================


    private static final Criterion H6_4_1 = Criterion.builder()
        .shortDescription("H6.4.1 | Erstellung des Basis-Zauberbuchs")
        .maxPoints(6)
        .minPoints(0)
        .addChildCriteria(
            criterion("Das private Attribut spells wurde korrekt erstellt. " +
                    "Der Konstruktor initialisiert das Array mit der Größe MAX_SPELLBOOK_SIZE.",
                JUnitTestRef.ofMethod(() -> SpellBookTests.class.getDeclaredMethod("testAttributeAndConstructor"))),
            criterion("addSpell(Spell) fügt den Zauberspruch an der ersten freien Position hinzu und gibt true zurück.",
                JUnitTestRef.ofMethod(() -> SpellBookTests.class.getDeclaredMethod("testAddSpell", JsonParameterSet.class))),
            criterion("addSpell(Spell) gibt false zurück und verändert das Buch nicht, wenn das Buch voll ist.",
                JUnitTestRef.ofMethod(() -> SpellBookTests.class.getDeclaredMethod(
                    "testAddSpellFullBook", JsonParameterSet.class))),
            criterion("addSpell(Spell, int) fügt den Zauberspruch am gültigen Index ein und, bei Bedarf, überschreibt einen vorhandenen Zauber.",
                JUnitTestRef.ofMethod(() -> SpellBookTests.class.getDeclaredMethod(
                    "testAddSpellAtIndex", JsonParameterSet.class))),
            criterion("deleteSpell(int) setzt das Element am gültigen Index auf null.",
                JUnitTestRef.ofMethod(() -> SpellBookTests.class.getDeclaredMethod("testDeleteSpell", JsonParameterSet.class))),
            criterion("Ungültige Indizes werden vor dem Array-Zugriff geprüft und es wird keine ArrayIndexOutOfBoundsException geworfen.",
                JUnitTestRef.ofMethod(() -> SpellBookTests.class.getDeclaredMethod("testInvalidIndex", JsonParameterSet.class)),
                JUnitTestRef.ofMethod(() -> SpellBookTests.class.getDeclaredMethod("testIndexCheckedBeforeAccess")))
        )
        .build();

    private static final Criterion H6_4_2 = Criterion.builder()
        .shortDescription("H6.4.2 |  Zusätzliche Funktionalitäten")
        .maxPoints(2)
        .minPoints(0)
        .addChildCriteria(
            criterion("calculateTotalManaCost() berechnet die Summe der Manakosten und ignoriert leere Plätze.",
                JUnitTestRef.ofMethod(() -> SpellBookAnalysisTests.class.getDeclaredMethod(
                    "testCalculateTotalManaCost", JsonParameterSet.class))),
            criterion("printSpellBook() gibt in die Konsole alle Zaubersprüche in gegebenen Weise aus.",
                JUnitTestRef.ofMethod(() -> SpellBookAnalysisTests.class.getDeclaredMethod(
                    "testPrintSpellBook", JsonParameterSet.class)))
        )
        .build();

    private static final Criterion H6_4_3 = Criterion.builder()
        .shortDescription("H6.4.3 | Magische Artefakte")
        .maxPoints(2)
        .minPoints(0)
        .addChildCriteria(
            criterion("iceCrown() entfernt alle FireballSpell-Instanzen. " +
                "iceCrown() umhüllt alle IceLanceSpell-Instanzen mit einem PowerBoostDecorator. " +
                "antiMage(SpellBook) umhüllt alle Zauber, die nicht null sind, mit einem SilenceDecorator mit dem Zustand true.",
                JUnitTestRef.ofMethod(() -> ArtifactTests.class.getDeclaredMethod("testIceCrown", JsonParameterSet.class)),
                JUnitTestRef.ofMethod(() -> ArtifactTests.class.getDeclaredMethod("testAntiMage", JsonParameterSet.class))),
            criterion("inspiration() modifiziert genau die Zauber mit Zieltyp SINGLE_TARGET oder AREA_OF_EFFECT mithilfe der Decorator-Klassen." +
                "Die Manakosten werden dabei nicht kleiner als 0.",
                JUnitTestRef.ofMethod(() -> ArtifactTests.class.getDeclaredMethod("testInspiration", JsonParameterSet.class)))
        )
        .build();

    // ============================================================================
    //                                  Criterion
    // ============================================================================
    private static final Criterion H6_1 = Criterion.builder()
        .shortDescription("H6.1 | Zentrale Konfiguration & Spielmetadaten")
        .addChildCriteria(H6_1_1, H6_1_2)
        .build();

    private static final Criterion H6_2 = Criterion.builder()
        .shortDescription("H6.2 | Zauberhierarchie")
        .addChildCriteria(H6_2_1, H6_2_2, H6_2_3, H6_2_4, H6_2_5)
        .build();

    private static final Criterion H6_3 = Criterion.builder()
        .shortDescription("H6.3 | So wendet man Buffs oder Debuffs an")
        .addChildCriteria(H6_3_1, H6_3_2, H6_3_3, H6_3_4)
        .build();

    private static final Criterion H6_4 = Criterion.builder()
        .shortDescription("H6.4 |  Das Zauberbuch")
        .addChildCriteria(H6_4_1, H6_4_2, H6_4_3)
        .build();

    public static final Rubric RUBRIC = Rubric.builder()
        .title("H06 | FOPius Gate 3")
        .addChildCriteria(H6_1, H6_2, H6_3, H6_4)
        .build();

    @Override
    public Rubric getRubric() {
        return RUBRIC;
    }

    @Override
    public void configure(RubricConfiguration configuration) {
        configuration.addTransformer(new ProgressCliNeutralizer(), ClassTransformerOrder.PRE);
    }
}
