package fr.univartois.butinfo.lensymphony.notes;

/**
 * The MusicalNote class represent a Note. It uses the enum NoteValue,
 * and the NotePitch class. It implements the Note interface.
 *
 * @author Nahel Delille
 * @version 0.1.0
 */

public class MusicalNote implements Note {

    @Override
    public double getFrequency() {
        return 0;
    }

    @Override
    public int getDuration(int tempo) {
        return 0;
    }
}
