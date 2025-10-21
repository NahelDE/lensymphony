package fr.univartois.butinfo.lensymphony.music;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.synthesizer.Instrument;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Represents a staff (sequence of notes played by an instrument)
 *  @author Abderahmane Bouzara
 *   @version 0.1.0
 */
public class Staff implements Iterable<Note> {

    private final List<Note> notes; // Internal list of notes
    private final Instrument instrument; // Instrument associated with this staff

    /**
     * Constructor
     * @param instrument Instrument of the staff
     */
    public Staff(Instrument instrument) {
        this.instrument = instrument;
        this.notes = new ArrayList<>();
    }

    /**
     * Adds a note to the staff
     * @param note Note to add
     */
    public void addNote(Note note) {
        notes.add(note);
    }

    /**
     * Returns the instrument of the staff
     * @return instrument
     */
    public Instrument getInstrument() {
        return instrument;
    }

    /**
     * Returns an iterator over the notes in the staff
     */
    @Override
    public Iterator<Note> iterator() {
        return notes.iterator();
    }

    /**
     * Returns the number of notes in the staff
     */
    public int size() {
        return notes.size();
    }
}
