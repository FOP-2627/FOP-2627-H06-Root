package h06.spells;

import org.tudalgo.algoutils.student.annotation.StudentCreationRequired;

/**
 * Abstrakte Basisklasse fuer alle unterstuetzenden Zauber (z. B. Heilung,
 * Segen, Schilde). Die "Staerke" solcher Zauber wird weiterhin ueber das
 * von Spell geerbte Feld effectStrength abgebildet; effectDuration ergaenzt
 * dies um eine zeitliche Komponente.
 */
@StudentCreationRequired
public abstract class SupportSpell extends Spell {

    protected int effectDuration;

    public SupportSpell(int manaCost, String spellName) {
        super(manaCost, spellName);
    }

    public int getEffectDuration() {
        return effectDuration;
    }
}
