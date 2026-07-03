package h06.spells;

import h06.constants.TargetType;

/**
 * Konkreter Heilzauber, der auf den Zaubernden selbst wirkt.
 */
public class HealSpell extends SupportSpell {

    public HealSpell() {
        super(2, "HealSpell");
        this.effectStrength = 2;
        this.effectDuration = 4;
        this.targetType = TargetType.SELF;
    }
}
