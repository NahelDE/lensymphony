package fr.univartois.butinfo.lensymphony.notes;

/**
 * The MusicalNote class represent a Note. It uses the enum NoteValue,
 * and the NotePitch class. It implements the Note interface.
 *
 * @author Nahel Delille
 * @version 0.1.0
 */

public class MusicalNote implements Note {

    private final NotePitch pitch;
    private final NoteValue value;

    /**
     * Creates a new MusicalNote with a given pitch and value.
     *
     * @param pitch The pitch of the note
     * @param value The value of the note
     */
    public MusicalNote(NotePitch pitch, NoteValue value) {
        if (pitch == null || value == null) {
            throw new IllegalArgumentException("Pitch and value cannot be null");
        }
        this.pitch = pitch;
        this.value = value;
    }

    /**
     * Returns the NotePitch of this note.
     *
     * @return the pitch
     */
    public NotePitch getPitch() {
        return pitch;
    }

    /**
     * Returns the NoteValue of this note.
     *
     * @return the value
     */
    public NoteValue getValue() {
        return value;
    }

    @Override
    public double getFrequency() {
        return pitch.frequency();
    }

    @Override
    public int getDuration(int tempo) {
        return value.duration(tempo);
    }
}
