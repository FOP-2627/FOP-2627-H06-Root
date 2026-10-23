package h06.decorators;

import h06.constants.TargetType;
import h06.spells.Spell;
import org.tudalgo.algoutils.student.annotation.StudentCreationRequired;

/**
 * Abstrakte Basisklasse fuer alle Decorator, die einen Spell zur Laufzeit
 * modifizieren, ohne dessen konkrete Klasse zu veraendern (Decorator Pattern).
 *
 * Achtung: SpellDecorator erbt direkt von Spell (nicht von OffensiveSpell
 * oder SupportSpell). Ein dekoriertes Objekt ist daher z. B. kein
 * "instanceof OffensiveSpell" mehr - siehe SpellBook fuer die praktischen
 * Konsequenzen dieser Design-Entscheidung.
 */
@StudentCreationRequired
public abstract class SpellDecorator extends Spell {

    protected Spell wrappedSpell;

    public SpellDecorator(Spell wrappedSpell) {
        super(wrappedSpell.getManaCost(), wrappedSpell.getSpellName());
        this.wrappedSpell = wrappedSpell;
    }

    @Override
    public String getSpellName() {
        return wrappedSpell.getSpellName();
    }

    @Override
    public TargetType getTargetType() {
        return wrappedSpell.getTargetType();
    }

    @Override
    public int getManaCost() {
        return wrappedSpell.getManaCost();
    }

    @Override
    public boolean isActive() {
        return wrappedSpell.isActive();
    }

    @Override
    public int getEffectStrength() {
        return wrappedSpell.getEffectStrength();
    }
}
