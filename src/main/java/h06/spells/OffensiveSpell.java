package h06.spells;

import org.tudalgo.algoutils.student.annotation.StudentCreationRequired;

/**
 * Abstrakte Basisklasse fuer alle offensiven (schadensverursachenden) Zauber.
 */
@StudentCreationRequired
public abstract class OffensiveSpell extends Spell {

    protected int baseDamage;
    protected int secondaryDamage;

    public OffensiveSpell(int manaCost, String spellName) {
        super(manaCost, spellName);
    }

    public int getBaseDamage() {
        return baseDamage;
    }

    public int getSecondaryDamage() {
        return secondaryDamage;
    }

    // Ueberschrieben statt ueber ein eigenes Feld gesetzt: die "Staerke"
    // eines Offensivzaubers ergibt sich direkt aus seinem Schaden.
    @Override
    public int getEffectStrength() {
        return baseDamage + secondaryDamage;
    }
}
