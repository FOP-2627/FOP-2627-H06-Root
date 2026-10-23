package h06;

import h06.constants.GameConstants;
import h06.constants.TargetType;
import h06.decorators.ManaBoostDecorator;
import h06.decorators.PowerBoostDecorator;
import h06.decorators.SilenceDecorator;
import h06.spells.FireballSpell;
import h06.spells.IceLanceSpell;
import h06.spells.Spell;
import org.tudalgo.algoutils.student.annotation.StudentCreationRequired;

/**
 * Verwaltet die gelernten Zaubersprueche eines Magiers mithilfe eines
 * internen Arrays fester Groesse.
 */
@StudentCreationRequired
public class SpellBook {

    private Spell[] spells;

    public SpellBook() {
        this.spells = new Spell[GameConstants.MAX_SPELLBOOK_SIZE];
    }

    /**
     * Fuegt einen Zauberspruch an der ersten freien Position hinzu.
     *
     * @return true, wenn das Hinzufuegen erfolgreich war, false wenn das Buch voll ist.
     */
    public boolean addSpell(Spell spell) {
        if(spell == null){
            return false;
        }
        for (int i = 0; i < spells.length; i++) {
            if (spells[i] == null) {
                spells[i] = spell;
                return true;
            }
        }
        return false;
    }

    /**
     * Fuegt einen Zauberspruch an einem spezifischen Index ein.
     * Ein dort bereits vorhandener Zauber wird ueberschrieben.
     * Ungueltige Indizes werden stillschweigend ignoriert.
     */
    public void addSpell(Spell spell, int idx) {
        if (isValidIndex(idx)) {
            spells[idx] = spell;
        }
    }

    /**
     * Setzt das Element am uebergebenen Index auf null.
     * Ungueltige Indizes werden stillschweigend ignoriert.
     */
    public void deleteSpell(int idx) {
        if (isValidIndex(idx)) {
            spells[idx] = null;
        }
    }

    /**
     * Berechnet die Summe der Manakosten aller vorhandenen Zaubersprueche.
     * Leere Plaetze (null) werden ignoriert.
     */
    public int calculateTotalManaCost() {
        int total = 0;
        for (Spell spell : spells) {
            if (spell != null) {
                total += spell.getManaCost();
            }
        }
        return total;
    }

    /**
     * Gibt die Namen aller aktuell im Buch befindlichen Zaubersprueche aus.
     * Leere Plaetze werden als "[Leerer Slot]" ausgegeben.
     */
    public void printSpellBook() {
        for (Spell spell : spells) {
            if (spell == null) {
                System.out.println("[Leerer Slot]");
            } else {
                System.out.println(spell.getSpellName());
            }
        }
    }

    /**
     * Loescht alle FireballSpell-Instanzen restlos aus dem Buch und
     * verstaerkt alle IceLanceSpell-Instanzen mittels PowerBoostDecorator.
     *
     * Achtung: Nach Anwendung sind die verstaerkten Eiszauber nicht mehr
     * "instanceof IceLanceSpell" - ein erneuter Aufruf von iceCrown() haette
     * auf sie keinen Effekt mehr.
     */
    public void iceCrown() {
        for (int i = 0; i < spells.length; i++) {
            Spell spell = spells[i];
            if (spell instanceof FireballSpell) {
                spells[i] = null;
            } else if (spell instanceof IceLanceSpell) {
                spells[i] = new PowerBoostDecorator(spell, 50);
            }
        }
    }

    /**
     * Huellt jeden Zauberspruch im uebergebenen Buch in einen
     * SilenceDecorator ein, um alle Zauber des Ziels zu blockieren.
     *
     * Da antiMage() eine statische Methode derselben Klasse SpellBook ist,
     * darf sie direkt auf das private Attribut spells des uebergebenen
     * book-Objekts zugreifen - private gilt in Java auf Klassenebene,
     * nicht auf Objektebene.
     */
    public static void antiMage(SpellBook book) {
        for (int i = 0; i < book.spells.length; i++) {
            if (book.spells[i] != null) {
                book.spells[i] = new SilenceDecorator(book.spells[i], true);
            }
        }
    }

    /**
     * Erhoeht Effekt aller Zaubern mit TargetType gleich SINGLE_TARGET oder AREA_OF_EFFECT um 2 und
     * verringert gleichzeitig deren Manakosten um 2.
     */
    public void inspiration() {
        for (int i = 0; i < spells.length; i++) {
            Spell spell = spells[i];
            if (spell == null) {
                continue;
            }
            TargetType type = spell.getTargetType();
            if (type == TargetType.SINGLE_TARGET || type == TargetType.AREA_OF_EFFECT) {
                Spell powered = new PowerBoostDecorator(spell, 2);
                spells[i] = new ManaBoostDecorator(powered, Math.max(0, spell.getManaCost() - 2));
            }
        }
    }

    private boolean isValidIndex(int idx) {
        return idx >= 0 && idx < spells.length;
    }
}
