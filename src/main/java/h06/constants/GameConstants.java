package h06.constants;

import org.tudalgo.algoutils.student.annotation.StudentCreationRequired;

/**
 * Zentrale, nicht instanziierbare Konstantenklasse fuer globale Spielwerte.
 * Verhindert "Magic Numbers" im restlichen Code.
 */
@StudentCreationRequired
public final class GameConstants {

    // Privater Konstruktor verhindert, dass irgendwo im Projekt
    // versehentlich ein Objekt dieser reinen Konstantenklasse erzeugt wird.
    private GameConstants() {
    }

    public static final int ICE_SPEAR_DAMAGE = 15;
    public static final int FIRE_BALL_DAMAGE = 25;
    public static final int BURN_DAMAGE = 5;
    public static final int MAX_SPELLBOOK_SIZE = 42;
}
