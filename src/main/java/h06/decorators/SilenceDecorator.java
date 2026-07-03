package h06.decorators;

import h06.spells.Spell;

/**
 * Kann einen Zauber stummschalten (deaktivieren). Bei silenceState = true
 * ist der Zauber unabhaengig vom eigentlichen Zustand blockiert.
 */
public class SilenceDecorator extends SpellDecorator {

    private boolean silenceState;

    public SilenceDecorator(Spell wrappedSpell, boolean silenceState) {
        super(wrappedSpell);
        this.silenceState = silenceState;
    }

    @Override
    public boolean isActive() {
        if (silenceState) {
            return false;
        }
        return wrappedSpell.isActive();
    }
}
