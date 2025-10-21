package fr.univartois.butinfo.lensymphony.notes;

import java.util.ArrayList;
import java.util.List;

/**
 * The TiedNote class represents a group of notes that are tied together.
 * It implements the Composite pattern: each TiedNote is composed of several Note objects.
 *
 * @author Nahel Delille
 * @version 0.1.1
 */
public class TiedNote implements Note {

    private final List<Note> tiedNotes = new ArrayList<>();

    /**
     * Creates a tied note containing an initial list of notes.
     *
     * @param notes The notes to tie together.
     */
    public TiedNote(List<Note> notes) {
        if (notes == null || notes.isEmpty()) {
            throw new IllegalArgumentException("A tied note must contain at least one note.");
        }
        this.tiedNotes.addAll(notes);
    }

    /**
     * Adds a note to this tied note.
     *
     * @param note The note to add.
     */
    public void add(Note note) {
        if (note == null) {
            throw new IllegalArgumentException("Note cannot be null.");
        }
        this.tiedNotes.add(note);
    }

    /**
     * Removes a note from this tied note.
     *
     * @param note The note to remove.
     */
    public void remove(Note note) {
        this.tiedNotes.remove(note);
    }

    /**
     * Returns the list of tied notes.
     *
     * @return the list of tied notes.
     */
    public List<Note> getTiedNotes() {
        return new ArrayList<>(tiedNotes);
    }

    /**
     * Returns the frequency of the tied note.
     * all tied notes have the same pitch, so we take the first one.
     *
     * @return the frequency of the first note.
     */
    @Override
    public double getFrequency() {
        if (tiedNotes.isEmpty()) {
            throw new IllegalStateException("No notes in this tied note.");
        }
        return tiedNotes.getFirst().getFrequency();
    }

    /**
     * Returns the total duration of all tied notes, at the given tempo.
     *
     * @param tempo The tempo in beats per minute.
     * @return the total duration.
     */
    @Override
    public int getDuration(int tempo) {
        int totalDuration = 0;
        for (Note note : tiedNotes) {
            totalDuration += note.getDuration(tempo);
        }
        return totalDuration;
    }
}
