package fr.univartois.butinfo.lensymphony.notes;

/**
 * The {@code DottedNote} class is a decorator that adds a dot to a note.
 * This class implements the {@link Note} interface and delegates the
 * frequency to the inner note while adjusting its duration by increasing it of 50%.
 *
 * @author Léo Leconte
 * @version 0.1.0
 */
public class DottedNote implements Note {

    /**
     * The note that is being decorated (the base note).
     */
    private final Note inner;

    /**
     * Creates a new dotted note that decorates the given base note.
     *
     * @param inner The note to decorate. Must not be {@code null}.
     */
    public DottedNote(Note inner) {
        this.inner = inner;
    }

    /**
     * Returns the same frequency as the decorated note.
     *
     * @return The frequency of the underlying note.
     */
    @Override
    public double getFrequency() {
        return inner.getFrequency();
    }

    /**
     * Returns the duration of the decorated note, increased by 50%.
     * <p>
     * This method multiplies the base note's duration by 1.5 and rounds
     * the result to the nearest integer.
     * </p>
     *
     * @param tempo The tempo in beats per minute.
     * @return The duration of the dotted note, in milliseconds.
     */
    @Override
    public int getDuration(int tempo) {
        double base = inner.getDuration(tempo) * 1.5;
        return (int) Math.round(base);
    }
}
