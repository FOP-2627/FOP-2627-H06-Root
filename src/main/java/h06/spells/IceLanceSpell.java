package h06.spells;

import h06.constants.GameConstants;
import h06.constants.TargetType;

/**
 * Konkreter, gezielter Eiszauber mit geringen Manakosten.
 */
public class IceLanceSpell extends OffensiveSpell {

    public IceLanceSpell() {
        super(3, "IceLance");
        this.baseDamage = GameConstants.ICE_SPEAR_DAMAGE;
        this.secondaryDamage = 0;
        this.targetType = TargetType.SINGLE_TARGET;
    }
}
