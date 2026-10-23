package h06.spells;

import h06.constants.TargetType;
import org.tudalgo.algoutils.student.annotation.StudentCreationRequired;

/**
 * Abstrakte Basisklasse fuer alle Zaubersprueche.
 *
 * Hinweis: targetType und effectStrength werden bewusst NICHT ueber den
 * Konstruktor gesetzt, sondern entweder direkt in der jeweiligen Unterklasse
 * zugewiesen (dank protected-Sichtbarkeit) oder ueber eine ueberschriebene
 * Gettermethode bereitgestellt (siehe z. B. OffensiveSpell).
 */
@StudentCreationRequired
public abstract class Spell {

    protected String spellName;
    protected TargetType targetType;
    protected int manaCost;
    protected boolean isActive;
    protected int effectStrength;

    public Spell(int manaCost, String spellName) {
        this.manaCost = manaCost;
        this.spellName = spellName;
        this.isActive = true;
    }

    public String getSpellName() {
        return spellName;
    }

    public TargetType getTargetType() {
        return targetType;
    }

    public int getManaCost() {
        return manaCost;
    }

    public boolean isActive() {
        return isActive;
    }

    public int getEffectStrength() {
        return effectStrength;
    }
}
