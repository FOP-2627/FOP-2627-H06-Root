package h06.spells;

import h06.constants.GameConstants;
import h06.constants.TargetType;
import org.tudalgo.algoutils.student.annotation.StudentCreationRequired;

/**
 * Konkreter Flaechenzauber mit zusaetzlichem Verbrennungsschaden.
 */
@StudentCreationRequired
public class FireballSpell extends OffensiveSpell {

    public FireballSpell() {
        super(4, "FireBall");
        this.baseDamage = GameConstants.FIRE_BALL_DAMAGE;
        this.secondaryDamage = GameConstants.BURN_DAMAGE;
        this.targetType = TargetType.AREA_OF_EFFECT;
    }
}
