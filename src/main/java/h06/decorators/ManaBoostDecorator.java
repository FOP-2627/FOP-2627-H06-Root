package h06.decorators;

import h06.spells.Spell;

/**
 * Setzt die Manakosten eines Zaubers auf einen neuen, absoluten Wert.
 * Im Gegensatz zu PowerBoostDecorator (additiv) ersetzt dieser Decorator
 * den urspruenglichen Wert vollstaendig statt ihn zu veraendern.
 */
public class ManaBoostDecorator extends SpellDecorator {

    private int newManaValue;

    public ManaBoostDecorator(Spell wrappedSpell, int newManaValue) {
        super(wrappedSpell);
        this.newManaValue = newManaValue;
    }

    @Override
    public int getManaCost() {
        return newManaValue;
    }
}
