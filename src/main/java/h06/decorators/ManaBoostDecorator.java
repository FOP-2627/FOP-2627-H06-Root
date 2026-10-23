package h06.decorators;

import h06.spells.Spell;
import org.tudalgo.algoutils.student.annotation.StudentCreationRequired;

/**
 * Setzt die Manakosten eines Zaubers auf einen neuen, absoluten Wert.
 * Im Gegensatz zu PowerBoostDecorator (additiv) ersetzt dieser Decorator
 * den urspruenglichen Wert vollstaendig statt ihn zu veraendern.
 */
@StudentCreationRequired
public class ManaBoostDecorator extends SpellDecorator {

    private int newManaCost;

    public ManaBoostDecorator(Spell wrappedSpell, int newManaValue) {
        super(wrappedSpell);
        this.newManaCost = newManaValue;
    }

    @Override
    public int getManaCost() {
        return newManaCost;
    }
}
