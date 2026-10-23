package h06.decorators;

import h06.spells.Spell;
import org.tudalgo.algoutils.student.annotation.StudentCreationRequired;

/**
 * Erhoeht die Effektstaerke eines beliebigen Zaubers additiv um bonusValue -
 * unabhaengig davon, ob es sich um einen Offensiv- oder Support-Zauber handelt.
 */
@StudentCreationRequired
public class PowerBoostDecorator extends SpellDecorator {

    private int bonusValue;

    public PowerBoostDecorator(Spell wrappedSpell, int bonusValue) {
        super(wrappedSpell);
        this.bonusValue = bonusValue;
    }

    @Override
    public int getEffectStrength() {
        return wrappedSpell.getEffectStrength() + bonusValue;
    }
}
