package fr.univartois.butinfo.lensymphony.notes;

/**
 * The Silence interface implements NoteValue and PitchClass to be created
 *
 * @author Léo Leconte
 * @version 0.1.0
 */
public class Rest implements Note {

    /**
     * The rhythmic value of this rest (whole, half, quarter, etc.).
     */
    private final NoteValue noteValue;


    /**
     * Creates a new {@code Rest} instance with the given rhythmic value.
     */
    public Rest(NoteValue noteValue) {
        this.noteValue = noteValue;
    }

    /**
     * A rest produces no sound, so its frequency is always {@code 0.0 Hz}.
     *
     * @return {@code 0.0}, since a rest has no pitch.
     */
    @Override
    public double getFrequency() {
        return 0.0;
    }


    /**
     * Computes the duration of this rest, in milliseconds, given a tempo
     * expressed in beats per minute.
     *
     * @param tempo The tempo in beats per minute.
     * @return The duration of the rest in milliseconds.
     */

    @Override
    public int getDuration(int tempo) {
        return noteValue.duration(tempo);
    }
}
